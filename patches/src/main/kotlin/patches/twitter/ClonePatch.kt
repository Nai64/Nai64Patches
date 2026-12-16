package patches.twitter

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.util.logging.Logger
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import patches.universal.ads.util.findMutableMethodOf

private const val ORIGINAL_PACKAGE = "com.twitter.android"
private const val KEY_PACKAGE = "twitterClonePackage"
private const val KEY_LABEL = "twitterCloneLabel"

private val authorityReplacements = mutableListOf<Pair<String, String>>()

private fun NodeList.forEachElement(action: (Element) -> Unit) {
    for (i in 0 until length) {
        action(item(i) as? Element ?: continue)
    }
}

private val cloneResourcePatch = resourcePatch(
    name = "Twitter Clone Manifest (internal)",
    default = false,
) {
    val packageName by stringOption(
        key = KEY_PACKAGE,
        title = "Package name",
        default = "com.nai.x",
        required = true,
    )
    val appLabel by stringOption(
        key = KEY_LABEL,
        title = "App label",
        default = "X",
        required = true,
    )

    execute {
        val newPackage = (packageName ?: "com.nai.x").trim()
        require(newPackage.matches(Regex("^[a-z]\\w*(\\.[a-z]\\w*)+$"))) {
            "Invalid package name '$newPackage'"
        }
        val label = (appLabel ?: "X").trim().ifEmpty { "X" }
        authorityReplacements.clear()

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            root.setAttribute("package", newPackage)

            val permissions = manifest.getElementsByTagName("permission")
            val usesPermissions = manifest.getElementsByTagName("uses-permission")
            permissions.forEachElement { permission ->
                val oldName = permission.getAttribute("android:name")
                if (oldName.isEmpty() || oldName.startsWith(".")) return@forEachElement
                val newName = oldName.replace(ORIGINAL_PACKAGE, newPackage)
                permission.setAttribute("android:name", newName)
                for (i in 0 until usesPermissions.length) {
                    val use = usesPermissions.item(i) as? Element ?: continue
                    if (use.getAttribute("android:name") == oldName) {
                        use.setAttribute("android:name", newName)
                    }
                }
            }

            val application = root.getElementsByTagName("application").item(0) as? Element
            application?.getElementsByTagName("provider")?.forEachElement { provider ->
                val oldAuthority = provider.getAttribute("android:authorities")
                if (oldAuthority.isEmpty()) return@forEachElement
                val newAuthority = if (oldAuthority.startsWith("$ORIGINAL_PACKAGE.")) {
                    oldAuthority.replaceFirst(ORIGINAL_PACKAGE, newPackage)
                } else {
                    "${newPackage}_$oldAuthority"
                }
                provider.setAttribute("android:authorities", newAuthority)
                authorityReplacements.add(oldAuthority to newAuthority)
            }
            application?.setAttribute("android:label", label)
        }

        runCatching {
            document("res/values/strings.xml").use { strings ->
                strings.documentElement.childNodes.forEachElement { entry ->
                    val name = entry.getAttribute("name")
                    if (!name.startsWith("account_type")) return@forEachElement
                    val value = entry.textContent
                    if (value.contains(ORIGINAL_PACKAGE)) {
                        entry.textContent = value.replace(ORIGINAL_PACKAGE, newPackage)
                    }
                }
            }
        }

        runCatching {
            document("res/xml/shortcuts.xml").use { shortcuts ->
                shortcuts.getElementsByTagName("intent").forEachElement { intent ->
                    if (intent.getAttribute("android:targetPackage") == ORIGINAL_PACKAGE) {
                        intent.setAttribute("android:targetPackage", newPackage)
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val clonePatch = bytecodePatch(
    name = "Clone",
    description = "Changes the package name and app label so the patched app installs alongside the original.",
    default = false,
) {
    compatibleWith(COMPAT)
    dependsOn(cloneResourcePatch, twitterSettingsExtensionPatch, twitterSettingsResourcePatch, twitterDrawerPatch)

    val packageName by stringOption(
        key = KEY_PACKAGE,
        title = "Package name",
        default = "com.nai.x",
        required = true,
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val newPackage = (packageName ?: "com.nai.x").trim()
        var patched = 0
        classDefForEach { classDef ->
            val mutableClass by lazy { mutableClassDefBy(classDef) }
            for (method in classDef.methods) {
                val impl = method.implementation ?: continue
                val mutableMethod by lazy { mutableClass.findMutableMethodOf(method) }
                for ((index, insn) in impl.instructions.toList().withIndex()) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? StringReference ?: continue
                    val register = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    val replaced = when {
                        ref.string == ORIGINAL_PACKAGE -> newPackage
                        else -> authorityReplacements.firstOrNull { ref.string.contains(it.first) }?.let {
                            ref.string.replaceFirst(it.first, it.second)
                        }
                    } ?: continue
                    mutableMethod.replaceInstruction(
                        index,
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            register,
                            ImmutableStringReference(replaced),
                        ),
                    )
                    patched++
                }
            }
        }
        if (patched > 0) logger.info("Clone: replaced $patched string(s)")
        else logger.warning("Clone: no matching strings found in bytecode. Manifest was still changed.")
    }
}
