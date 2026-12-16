package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private object DefaultTabsFingerprint : Fingerprint(
    definingClass = "Lcom/twitter/main/a;",
    name = "a",
    parameters = emptyList(),
    returnType = "Ljava/util/List;",
)

private object CustomTabsFingerprint : Fingerprint(
    definingClass = "Lcom/twitter/subscriptions/tabcustomization/implementation/a;",
    name = "a",
    parameters = emptyList(),
    returnType = "Ljava/util/List;",
)

private object LiteTabFingerprint : Fingerprint(
    definingClass = "Lcom/x/main/d3;",
    name = "b",
    parameters = listOf(
        "Lcom/x/navigation/MainLandingArgs\$TabType;",
        "Lcom/x/main/api/MainLandingComponent\$h;",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
    returnType = "V",
)

@Suppress("unused")
val hideNavigationTabsPatch = bytecodePatch(
    name = "Hide navigation tabs",
    default = false,
) {
    compatibleWith(COMPAT)
    dependsOn(twitterSettingsExtensionPatch, twitterSettingsResourcePatch, twitterDrawerPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var patched = 0

        for (fingerprint in listOf(DefaultTabsFingerprint, CustomTabsFingerprint)) {
            try {
                val method = fingerprint.method
                val returns = method.implementation!!.instructions.mapIndexedNotNull { index, instruction ->
                    if (instruction.opcode == Opcode.RETURN_OBJECT) {
                        index to (instruction as OneRegisterInstruction).registerA
                    } else {
                        null
                    }
                }
                check(returns.isNotEmpty()) { "no List return found" }

                for ((index, register) in returns.asReversed()) {
                    method.removeInstruction(index)
                    method.addInstructions(
                        index,
                        """
                            invoke-static {v$register}, Lnai64/twitter/settings/TabPrefs;->filter(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$register
                            return-object v$register
                        """.trimIndent(),
                    )
                }
                patched++
            } catch (e: Exception) {
                logger.warning("Hide navigation tabs: tab provider not patched. ${e.message}")
            }
        }

        try {
            LiteTabFingerprint.method.addInstructions(
                0,
                """
                    invoke-static {p0}, Lnai64/twitter/settings/TabPrefs;->isHiddenTab(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :nai_show
                    return-void
                    :nai_show
                """.trimIndent(),
            )
            patched++
        } catch (e: Exception) {
            logger.warning("Hide navigation tabs: Lite tab renderer not patched. ${e.message}")
        }

        if (patched > 0) logger.info("Hide navigation tabs: $patched tab provider(s) hooked")
        else logger.warning("Hide navigation tabs: no providers patched")
    }
}
