package patches.twitter

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

private const val PACKAGE = "com.twitter.android"

internal val COMPAT = Compatibility(
    packageName = PACKAGE,
    name = "Twitter",
    apkFileType = ApkFileType.APKM,
    targets = listOf(
        AppTarget(version = "12.19.1-release.0"),
    ),
)
