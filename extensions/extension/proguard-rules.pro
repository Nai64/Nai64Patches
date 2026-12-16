# The patcher merges these classes into the target APK's dex and the patch
# addresses them by name, so R8 must not rename or strip anything here.
-keep class nai64.universaloverlay.** { *; }
-keep interface nai64.universaloverlay.** { *; }
-keep class dev.nai64.** { *; }
-keep class app.morphe.extension.shared.** { *; }
-keep interface app.morphe.extension.shared.** { *; }
-keep class app.morphe.extension.twitter.** { *; }
-keep interface app.morphe.extension.twitter.** { *; }
-keep class nai64.twitter.** { *; }
-keep interface nai64.twitter.** { *; }

-dontwarn nai64.universaloverlay.**
-dontwarn dev.nai64.**
-dontwarn app.morphe.extension.shared.**
-dontwarn nai64.twitter.**
