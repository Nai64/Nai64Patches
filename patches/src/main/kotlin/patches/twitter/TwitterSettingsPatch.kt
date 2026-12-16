package patches.twitter

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.all.misc.extension.sharedExtensionPatch
import org.w3c.dom.Element

private const val NS_ANDROID = "http://schemas.android.com/apk/res/android"
private const val SETTINGS_ACTIVITY = "nai64.twitter.TwitterSettingsActivity"

internal val twitterSettingsExtensionPatch = sharedExtensionPatch()

internal val twitterSettingsResourcePatch = resourcePatch(
    default = false,
) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.documentElement.getElementsByTagName("application").item(0) as? Element
                ?: return@use
            val existing = app.getElementsByTagName("activity")
            for (i in 0 until existing.length) {
                if ((existing.item(i) as? Element)?.getAttributeNS(NS_ANDROID, "name") == SETTINGS_ACTIVITY) {
                    return@use
                }
            }
            val activity = doc.createElement("activity")
            activity.setAttributeNS(NS_ANDROID, "android:name", SETTINGS_ACTIVITY)
            activity.setAttributeNS(NS_ANDROID, "android:label", "Nai's Patches")
            activity.setAttributeNS(NS_ANDROID, "android:exported", "true")
            activity.setAttributeNS(NS_ANDROID, "android:theme", "@android:style/Theme.Material.NoActionBar")
            app.appendChild(activity)
        }
    }
}
