package com.example.core.permissions

enum class PermissionKind {
    OVERLAY,
    ACCESSIBILITY,
    NOTIFICATION_LISTENER,
    WRITE_SETTINGS,
    BATTERY_OPTIMIZATION,
    DEFAULT_LAUNCHER
}

data class PermissionItem(
    val kind: PermissionKind,
    val title: String,
    val shortWhy: String,
    val detailWhy: String,
    val isGranted: Boolean,
    val isOptional: Boolean = true
)
