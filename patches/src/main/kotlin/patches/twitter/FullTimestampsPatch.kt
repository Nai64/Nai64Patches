package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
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
            RelativeTimeFingerprint.method.addInstructions(
                0,
                """
                    invoke-static {p0, p3, p4}, Lnai64/twitter/settings/TimeFormatter;->fullIfEnabled(Landroid/content/res/Resources;JJ)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :nai_original
                    return-object v0
                    :nai_original
                """.trimIndent(),
            )
            patched++
        } catch (e: Exception) {
            logger.warning("Full timestamps: legacy formatter not patched. ${e.message}")
        }

        for (fingerprint in listOf(ComposeMinutesFingerprint, ComposeDaysFingerprint)) {
            try {
                fingerprint.method.addInstructions(
                    0,
                    """
                        invoke-static {p0, p1}, Lnai64/twitter/settings/TimeFormatter;->fullInstantIfEnabled(Ljava/lang/Object;Landroid/content/res/Resources;)Ljava/lang/String;
                        move-result-object v0
                        if-eqz v0, :nai_original
                        return-object v0
                        :nai_original
                    """.trimIndent(),
                )
                patched++
            } catch (e: Exception) {
                logger.warning("Full timestamps: Compose formatter not patched. ${e.message}")
            }
        }

        if (patched > 0) logger.info("Full timestamps: $patched formatter(s) hooked")
        else logger.warning("Full timestamps: no formatter hooked")
    }
}
