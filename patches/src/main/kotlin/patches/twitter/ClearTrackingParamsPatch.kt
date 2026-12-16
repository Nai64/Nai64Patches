package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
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
            ShareSessionTokenFingerprint.method.addInstruction(0, "return-object p0")
            logger.info("Clear tracking params: share token method neutralized")
        } catch (e: Exception) {
            logger.warning("Clear tracking params: no matching method found. No changes applied.")
        }
    }
}
