package patches.twitter

import app.morphe.patcher.patch.resourcePatch
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val selectableTextPatch = resourcePatch(
    name = "Selectable Text",
    description = "Makes the profile name and bio selectable.",
    default = false,
) {
    compatibleWith(COMPAT)
    dependsOn(twitterSettingsExtensionPatch, twitterSettingsResourcePatch, twitterDrawerPatch)
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val targets = setOf("@id/user_name", "@id/user_bio")
        var patched = 0
        document("res/layout/profile_details.xml").use { layout ->
            val nodes = layout.getElementsByTagName("com.twitter.ui.components.text.legacy.TypefacesTextView")
            for (i in 0 until nodes.length) {
                val node = nodes.item(i) as? Element ?: continue
                if (node.getAttribute("android:id") !in targets) continue
                node.setAttribute("android:textIsSelectable", "true")
                patched++
            }
        }
        if (patched > 0) logger.info("Selectable Text: enabled on $patched view(s)")
        else logger.warning("Selectable Text: no matching views found. No changes applied.")
    }
}
