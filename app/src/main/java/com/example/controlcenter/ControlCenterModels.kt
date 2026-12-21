package com.example.controlcenter

data class MediaPlaybackState(
    val title: String = "No Active Media",
    val artist: String = "Open a music or video app",
    val appName: String = "",
    val isPlaying: Boolean = false,
    val hasSession: Boolean = false
)

data class NotificationCardItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestamp: Long,
    val groupKey: String
)

data class ControlCenterState(
    val wifiEnabled: Boolean = false,
    val bluetoothEnabled: Boolean = false,
    val airplaneModeEnabled: Boolean = false,
    val mobileDataEnabled: Boolean = false,
    val flashlightEnabled: Boolean = false,
    val rotationLocked: Boolean = false,
    val dndEnabled: Boolean = false,
    val brightness: Float = 0.65f,
    val volume: Float = 0.5f,
    val media: MediaPlaybackState = MediaPlaybackState(),
    val statusNotice: String? = null
)
