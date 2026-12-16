package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

private object ShareSessionTokenFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;", "L", "Ljava/lang/String;"),
    custom = { _, classDef ->
        classDef.methods.any { method ->
            val impl = method.implementation ?: return@any false
            val strings = impl.instructions.mapNotNull {
                (it as? ReferenceInstruction)?.reference as? StringReference
            }.map { it.string }
            "shareParam" in strings && "sessionToken" in strings
        }
    },
)

@Suppress("unused")
val clearTrackingParamsPatch = bytecodePatch(
    name = "Clear tracking params",
    description = "Removes tracking parameters when sharing links.",
    default = false,
) {
    compatibleWith(COMPAT)
    dependsOn(twitterSettingsExtensionPatch, twitterSettingsResourcePatch, twitterDrawerPatch)
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        try {
            val method = ShareSessionTokenFingerprint.method
            val returns = method.implementation!!.instructions.mapIndexedNotNull { index, instruction ->
                if (instruction.opcode == Opcode.RETURN_OBJECT) {
                    index to (instruction as OneRegisterInstruction).registerA
                } else {
                    null
                }
            }
            check(returns.isNotEmpty()) { "No String return found in share token method" }

            val isStatic = (method.accessFlags and AccessFlags.STATIC.value) != 0
            val originalParam = if (isStatic) 0 else 1

            for ((index, register) in returns.asReversed()) {
                method.removeInstruction(index)
                method.addInstructions(
                    index,
                    """
                        invoke-static {v$register, p$originalParam}, Lnai64/twitter/settings/SettingsPrefs;->choose(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$register
                        return-object v$register
                    """.trimIndent(),
                )
            }
            logger.info("Clear tracking params: ${returns.size} return(s) made runtime conditional")
        } catch (e: Exception) {
            logger.warning("Clear tracking params: no matching method found. No changes applied. ${e.message}")
        }
    }
}
