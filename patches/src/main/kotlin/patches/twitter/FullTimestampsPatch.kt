package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private object RelativeTimeFingerprint : Fingerprint(
    definingClass = "Lcom/twitter/util/datetime/d;",
    name = "k",
    parameters = listOf("Landroid/content/res/Resources;", "J", "J"),
    returnType = "Ljava/lang/String;",
)

private object ComposeMinutesFingerprint : Fingerprint(
    definingClass = "Lcom/x/android/utils/y1;",
    name = "i",
    parameters = listOf("Lkotlin/time/Instant;", "Landroid/content/res/Resources;", "Lcom/x/clock/c;"),
    returnType = "Ljava/lang/String;",
)

private object ComposeDaysFingerprint : Fingerprint(
    definingClass = "Lcom/x/android/utils/y1;",
    name = "k",
    parameters = listOf("Lkotlin/time/Instant;", "Landroid/content/res/Resources;", "Lcom/x/clock/c;"),
    returnType = "Ljava/lang/String;",
)

@Suppress("unused")
val fullTimestampsPatch = bytecodePatch(
    name = "Full timestamps",
    default = false,
) {
    compatibleWith(COMPAT)
    dependsOn(twitterSettingsExtensionPatch, twitterSettingsResourcePatch, twitterDrawerPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var patched = 0

        try {
            val method = RelativeTimeFingerprint.method
            val returns = method.implementation!!.instructions.mapIndexedNotNull { index, instruction ->
                if (instruction.opcode == Opcode.RETURN_OBJECT) {
                    index to (instruction as OneRegisterInstruction).registerA
                } else {
                    null
                }
            }
            check(returns.isNotEmpty()) { "no String return found" }
            for ((index, register) in returns.asReversed()) {
                method.removeInstruction(index)
                method.addInstructions(
                    index,
                    """
                        invoke-static {p0, p3, p4, v$register}, Lnai64/twitter/settings/TimeFormatter;->fullOrOriginal(Landroid/content/res/Resources;JJLjava/lang/String;)Ljava/lang/String;
                        move-result-object v$register
                        return-object v$register
                    """.trimIndent(),
                )
            }
            patched++
        } catch (e: Exception) {
            logger.warning("Full timestamps: legacy formatter not patched. ${e.message}")
        }

        for (fingerprint in listOf(ComposeMinutesFingerprint, ComposeDaysFingerprint)) {
            try {
                val method = fingerprint.method
                val returns = method.implementation!!.instructions.mapIndexedNotNull { index, instruction ->
                    if (instruction.opcode == Opcode.RETURN_OBJECT) {
                        index to (instruction as OneRegisterInstruction).registerA
                    } else {
                        null
                    }
                }
                check(returns.isNotEmpty()) { "no String return found" }
                for ((index, register) in returns.asReversed()) {
                    method.removeInstruction(index)
                    method.addInstructions(
                        index,
                        """
                            invoke-static {p0, p1, v$register}, Lnai64/twitter/settings/TimeFormatter;->fullInstantOrOriginal(Ljava/lang/Object;Landroid/content/res/Resources;Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$register
                            return-object v$register
                        """.trimIndent(),
                    )
                }
                patched++
            } catch (e: Exception) {
                logger.warning("Full timestamps: Compose formatter not patched. ${e.message}")
            }
        }

        if (patched > 0) logger.info("Full timestamps: $patched formatter(s) made conditional")
        else logger.warning("Full timestamps: no formatter patched")
    }
}
