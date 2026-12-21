package com.example.core.permissions

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.example.controlcenter.ControlCenterAccessibilityService
import com.example.controlcenter.GlassNotificationListenerService

class PermissionHelper(private val context: Context) {

    fun getAllStatuses(): List<PermissionItem> = listOf(
        PermissionItem(
            kind = PermissionKind.OVERLAY,
            title = "Display Over Other Apps",
            shortWhy = "Shows the Control Center overlay above active apps.",
            detailWhy = "Allows GlassUI to float the frosted Control Center drawer when summoned from the screen edge or Quick Settings tile. Never captures keystrokes.",
            isGranted = hasOverlayPermission()
        ),
        PermissionItem(
            kind = PermissionKind.ACCESSIBILITY,
            title = "Accessibility Edge Service",
            shortWhy = "Powers the global top-right swipe handle.",
            detailWhy = "Hosts a secure TYPE_ACCESSIBILITY_OVERLAY panel with window-content reading explicitly turned OFF (canRetrieveWindowContent = false).",
            isGranted = isAccessibilityServiceEnabled()
        ),
        PermissionItem(
            kind = PermissionKind.NOTIFICATION_LISTENER,
            title = "Notification & Media Access",
            shortWhy = "Displays Lock Screen alerts and active media card.",
            detailWhy = "Reads active notifications and media playback sessions locally on device so the Lock Screen and Control Center stay live. Nothing ever leaves your phone.",
            isGranted = isNotificationListenerEnabled()
        ),
        PermissionItem(
            kind = PermissionKind.WRITE_SETTINGS,
            title = "Modify System Settings",
            shortWhy = "Enables live brightness and rotation lock sliders.",
            detailWhy = "Needed so the Control Center brightness bar and rotation lock toggle update your actual device display settings immediately.",
            isGranted = hasWriteSettingsPermission()
        ),
        PermissionItem(
            kind = PermissionKind.BATTERY_OPTIMIZATION,
            title = "Unrestricted Background",
            shortWhy = "Prevents OEMs from stopping gestures overnight.",
            detailWhy = "Keeps the screen-off listener and overlay handle responsive without being aggressively killed by power-saving managers.",
            isGranted = isIgnoringBatteryOptimizations()
        ),
        PermissionItem(
            kind = PermissionKind.DEFAULT_LAUNCHER,
            title = "Set as Default Home",
            shortWhy = "Makes GlassUI your primary Home Screen.",
            detailWhy = "Pressing the Home button or swiping up from any app brings you directly to the GlassUI grid, dock, folders, and widgets.",
            isGranted = isDefaultLauncher()
        )
    )

    fun hasOverlayPermission(): Boolean = Settings.canDrawOverlays(context)

    fun hasWriteSettingsPermission(): Boolean = Settings.System.canWrite(context)

    fun isIgnoringBatteryOptimizations(): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun isAccessibilityServiceEnabled(): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager ?: return false
        val enabled = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        val expectedComponent = ComponentName(context, ControlCenterAccessibilityService::class.java)
        return enabled.any { info ->
            val serviceInfo = info.resolveInfo?.serviceInfo ?: return@any false
            ComponentName(serviceInfo.packageName, serviceInfo.name) == expectedComponent
        }
    }

    fun isNotificationListenerEnabled(): Boolean {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
        val expected = ComponentName(context, GlassNotificationListenerService::class.java).flattenToString()
        val shortExpected = ComponentName(context, GlassNotificationListenerService::class.java).flattenToShortString()
        return flat.contains(expected) || flat.contains(shortExpected)
    }

    fun isDefaultLauncher(): Boolean {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(
                homeIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun createIntent(kind: PermissionKind): Intent = when (kind) {
        PermissionKind.OVERLAY -> Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        PermissionKind.ACCESSIBILITY -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        PermissionKind.NOTIFICATION_LISTENER -> Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        PermissionKind.WRITE_SETTINGS -> Intent(
            Settings.ACTION_MANAGE_WRITE_SETTINGS,
            Uri.parse("package:${context.packageName}")
        )
        PermissionKind.BATTERY_OPTIMIZATION -> Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:${context.packageName}")
        )
        PermissionKind.DEFAULT_LAUNCHER -> Intent(Settings.ACTION_HOME_SETTINGS)
    }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun launchSafely(kind: PermissionKind): Boolean {
        return runCatching {
            context.startActivity(createIntent(kind))
            true
        }.getOrElse {
            runCatching {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${context.packageName}")
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                true
            }.getOrDefault(false)
        }
    }
}
