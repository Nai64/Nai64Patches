package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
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
        val method = ChirpEnabledFingerprint.method
        val returns = method.implementation!!.instructions.mapIndexedNotNull { index, instruction ->
            if (instruction.opcode == Opcode.RETURN) {
                index to (instruction as OneRegisterInstruction).registerA
            } else {
                null
            }
        }
        check(returns.isNotEmpty()) { "No boolean return found in chirp flag method" }

        for ((index, register) in returns.asReversed()) {
            method.removeInstruction(index)
            method.addInstructions(
                index,
                """
                    invoke-static {v$register}, Lnai64/twitter/settings/SettingsPrefs;->disableChirp(Z)Z
                    move-result v$register
                    return v$register
                """.trimIndent(),
            )
        }
        logger.info("Disable chirp font: ${returns.size} return(s) made conditional")
    }
}
