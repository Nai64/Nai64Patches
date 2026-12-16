package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

private object TimelineTrendsStateFingerprint : Fingerprint(
    definingClass = "Lcom/x/urt/q0\$d;",
    name = "<init>",
    parameters = listOf(
        "Lcom/x/models/timelines/TimelineType;",
        "Lkotlinx/collections/immutable/c;",
        "Lcom/x/urt/q0\$d\$a;",
        "Z",
        "Z",
    ),
    returnType = "V",
)

@Suppress("unused")
val hideTrendsModulePatch = bytecodePatch(
    name = "Hide trends module",
    default = false,
) {
    compatibleWith(COMPAT)
    dependsOn(twitterSettingsExtensionPatch, twitterSettingsResourcePatch, twitterDrawerPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val method = TimelineTrendsStateFingerprint.method
        val index = method.implementation!!.instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                ?: return@indexOfFirst false
            reference.name == "b" && reference.type == "Lkotlinx/collections/immutable/c;"
        }
        check(index >= 0) { "Timeline item field not found" }

        method.addInstructions(
            index,
            """
                const/4 v0, 0x1
                invoke-static {p2, v0}, Lnai64/twitter/settings/TimelineModuleFilter;->filter(Ljava/util/List;I)Ljava/util/List;
                move-result-object p2
                check-cast p2, Lkotlinx/collections/immutable/c;
            """.trimIndent(),
        )
        logger.info("Hide trends module: timeline state filtered")
    }
}
