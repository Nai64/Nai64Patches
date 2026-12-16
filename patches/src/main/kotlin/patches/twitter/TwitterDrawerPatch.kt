package patches.twitter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

private const val DRAWER_CLASS = "Lcom/x/main/drawer/d0;"
private const val HELP_CENTER_RES = 0x7f150cf7
private const val ROW_METHOD =
    "Lcom/x/main/drawer/u0;->n(Ljava/lang/String;Lcom/x/icons/b;Lkotlin/jvm/functions/Function0;" +
        "Landroidx/compose/ui/Modifier\$a;Landroidx/compose/runtime/Composer;I)V"

private object DrawerFingerprint : Fingerprint(
    definingClass = DRAWER_CLASS,
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val twitterDrawerPatch = bytecodePatch(
    name = "Settings menu",
    default = false,
) {
    compatibleWith(COMPAT)
    dependsOn(twitterSettingsExtensionPatch, twitterSettingsResourcePatch)

    execute {
        val method = DrawerFingerprint.method
        val insertIndex = method.implementation!!.instructions.indexOfFirst { instruction ->
            (instruction as? NarrowLiteralInstruction)?.narrowLiteral == HELP_CENTER_RES
        }
        check(insertIndex >= 0) { "Twitter drawer Help Center row not found" }

        method.addInstructions(
            insertIndex,
            """
                const-string v5, "Nai's Patches"
                sget-object v6, Lcom/x/icons/a;->G4:Lcom/x/icons/b;
                new-instance v7, Lnai64/twitter/settings/SettingsClick;
                invoke-direct {v7}, Lnai64/twitter/settings/SettingsClick;-><init>()V
                move-object/from16 v9, v11
                invoke-static/range {v5..v10}, $ROW_METHOD
            """.trimIndent(),
        )
    }
}
