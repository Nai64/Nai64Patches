package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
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
        val method = RelativeTimeFingerprint.method
        val isStatic = (method.accessFlags and AccessFlags.STATIC.value) != 0
        val resourcesRegister = if (isStatic) 0 else 1
        val postRegister = if (isStatic) 3 else 4

        method.addInstructions(
            0,
            """
                invoke-static {p$resourcesRegister, p$postRegister, p${postRegister + 1}}, Lnai64/twitter/settings/TimeFormatter;->full(Landroid/content/res/Resources;JJ)Ljava/lang/String;
                move-result-object p$resourcesRegister
                return-object p$resourcesRegister
            """.trimIndent(),
        )
        for (fingerprint in listOf(ComposeMinutesFingerprint, ComposeDaysFingerprint)) {
            try {
                fingerprint.method.addInstructions(
                    0,
                    """
                        invoke-static {p0, p1}, Lnai64/twitter/settings/TimeFormatter;->fullInstant(Ljava/lang/Object;Landroid/content/res/Resources;)Ljava/lang/String;
                        move-result-object p0
                        return-object p0
                    """.trimIndent(),
                )
            } catch (e: Exception) {
                logger.warning("Full timestamps: Compose formatter not patched. ${e.message}")
            }
        }
        logger.info("Full timestamps: relative formatters replaced")
    }
}
