package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private object CommunityNoteStateFingerprint : Fingerprint(
    definingClass = "Lcom/x/urt/items/post/communitynote/d;",
    name = "a",
    parameters = listOf("Landroidx/compose/runtime/Composer;"),
    returnType = "Lcom/x/urt/items/post/communitynote/j;",
)

@Suppress("unused")
val hideCommunityNotesPatch = bytecodePatch(
    name = "Hide Community Notes",
    default = false,
) {
    compatibleWith(COMPAT)
    dependsOn(twitterSettingsExtensionPatch, twitterSettingsResourcePatch, twitterDrawerPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val method = CommunityNoteStateFingerprint.method
        val index = method.implementation!!.instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@indexOfFirst false
            reference.name == "getCommunityNote"
        }
        check(index >= 0) { "Community Note lookup not found" }

        method.addInstructions(
            index + 2,
            """
                invoke-static {v2}, Lnai64/twitter/settings/SettingsPrefs;->noteOrNull(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v2
                check-cast v2, Lcom/x/models/communitynotes/CommunityNote;
            """.trimIndent(),
        )
        logger.info("Hide Community Notes: note state made conditional")
    }
}
