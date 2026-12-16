package patches.twitter

import app.morphe.patcher.patch.resourcePatch
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val bringBackTwitterPatch = resourcePatch(
    name = "Bring back twitter",
    description = "Restores the Twitter app label.",
    default = false,
) {
    compatibleWith(COMPAT)
    dependsOn(twitterSettingsExtensionPatch, twitterSettingsResourcePatch, twitterDrawerPatch)
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var applied = false
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.documentElement.getElementsByTagName("application").item(0) as? Element
            if (app != null) {
                app.setAttribute("android:label", "Twitter")
                applied = true
            }
        }
        if (applied) logger.info("Bring back twitter: app label set to Twitter")
        else logger.warning("Bring back twitter: no application element found")
    }
}
