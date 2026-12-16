package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

private object ChirpEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/twitter/core/ui/styles/typography/implementation/experiments/a;",
    name = "a",
    parameters = emptyList(),
    returnType = "Z",
)

@Suppress("unused")
val disableChirpFontPatch = bytecodePatch(
    name = "Disable chirp font",
    default = false,
) {
    compatibleWith(COMPAT)
    dependsOn(twitterSettingsExtensionPatch, twitterSettingsResourcePatch, twitterDrawerPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        ChirpEnabledFingerprint.method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        logger.info("Disable chirp font: af_ui_chirp_enabled forced off")
    }
}
