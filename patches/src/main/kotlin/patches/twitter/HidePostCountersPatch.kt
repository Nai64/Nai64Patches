package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val COUNT_FORMATTER =
    "Lcom/x/android/utils/v1;->d(JLandroid/content/res/Resources;)Ljava/lang/String;"

private object InlineActionFingerprint : Fingerprint(
    definingClass = "Lcom/x/inlineactionbar/p;",
    name = "d",
    parameters = listOf(
        "Lcom/x/models/InlineActionEntry;",
        "Lcom/x/inlineactionbar/c1;",
        "J",
        "F",
        "Ldev/chrisbanes/haze/c0;",
        "J",
        "Landroidx/compose/foundation/layout/f4;",
        "Lkotlin/jvm/functions/Function1;",
        "Landroidx/compose/ui/Modifier;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
    returnType = "V",
)

@Suppress("unused")
val hidePostCountersPatch = bytecodePatch(
    name = "Hide post counters",
    default = false,
) {
    compatibleWith(COMPAT)
    dependsOn(twitterSettingsExtensionPatch, twitterSettingsResourcePatch, twitterDrawerPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val method = InlineActionFingerprint.method
        val instructions = method.implementation!!.instructions
        val callIndex = instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@indexOfFirst false
            reference.toString() == COUNT_FORMATTER
        }
        check(callIndex >= 0) { "Compose count formatter call not found" }

        val result = instructions[callIndex + 1] as? OneRegisterInstruction
            ?: error("Count formatter result instruction not found")
        val register = result.registerA

        method.addInstructions(
            callIndex + 2,
            """
                invoke-static {v$register}, Lnai64/twitter/settings/SettingsPrefs;->blankIfEnabled(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$register
            """.trimIndent(),
        )
        logger.info("Hide post counters: Compose count text made conditional")
    }
}
