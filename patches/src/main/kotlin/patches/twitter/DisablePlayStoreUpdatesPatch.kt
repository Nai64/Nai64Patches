package patches.twitter

import app.morphe.patcher.patch.resourcePatch
import java.util.logging.Logger

@Suppress("unused")
val disablePlayStoreUpdatesPatch = resourcePatch(
    name = "Disable Play Store updates",
    default = false,
) {
    compatibleWith(COMPAT)
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var applied = false
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val code = root.getAttribute("android:versionCode")
            if (code.isNotEmpty()) {
                root.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
                applied = true
            }
        }
        if (applied) logger.info("Disable Play Store updates: versionCode set to ${Int.MAX_VALUE}")
        else logger.warning("Disable Play Store updates: no versionCode found. No changes applied.")
    }
}
