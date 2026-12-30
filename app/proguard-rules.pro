# Keep Kotlin Serialization & Room models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.cyberos.launcher.**$$serializer { *; }
-keepclassmembers class com.cyberos.launcher.core.model.** { *; }
-keepclassmembers class com.cyberos.launcher.core.db.** { *; }
-keepclassmembers class com.cyberos.launcher.backup.** { *; }

# Keep Android Accessibility & Wallpaper Services
-keep public class com.cyberos.launcher.gestures.CyberAccessibilityService { *; }
-keep public class com.cyberos.launcher.wallpapers.CyberLiveWallpaperService { *; }
