# GlassUI ProGuard & R8 Rules

# Preserve line numbers for readable crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep DataStore protobuf / preferences runtime classes
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Keep Android service components referenced from AndroidManifest.xml
-keep public class com.example.controlcenter.ControlCenterAccessibilityService { *; }
-keep public class com.example.controlcenter.GlassNotificationListenerService { *; }
-keep public class com.example.controlcenter.GlassQuickSettingsTileService { *; }
-keep public class com.example.controlcenter.GlassKeepAliveService { *; }
-keep public class com.example.lockscreen.LockScreenActivity { *; }

# Keep Parcelable creators
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# Suppress harmless warnings from optional Kotlin coroutines debug tooling
-dontwarn kotlinx.coroutines.debug.**
-dontwarn org.slf4j.**
