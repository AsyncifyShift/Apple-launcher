package com.example.lockscreen

import com.example.controlcenter.MediaPlaybackState
import com.example.controlcenter.NotificationCardItem
import com.example.core.data.ClockWeightStyle
import com.example.core.data.LockClockStyle
import com.example.core.data.WallpaperPreset

data class GroupedNotification(
    val groupKey: String,
    val appName: String,
    val items: List<NotificationCardItem>
)

data class LockScreenUiState(
    val wallpaperId: String = WallpaperPreset.AURORA.id,
    val customWallpaperUri: String? = null,
    val depthBlur: Float = 0.22f,
    val clockStyle: LockClockStyle = LockClockStyle.STACKED,
    val clockWeight: ClockWeightStyle = ClockWeightStyle.LIGHT,
    val clockColorHex: Long = 0xFFFFFFFF,
    val showSeconds: Boolean = false,
    val showFlowPill: Boolean = true,
    val showScamSafetyTip: Boolean = true,
    val appPinEnabled: Boolean = false,
    val biometricForAppPin: Boolean = true,
    val flashlightOn: Boolean = false,
    val media: MediaPlaybackState = MediaPlaybackState(),
    val groupedNotifications: List<GroupedNotification> = emptyList(),
    val statusMessage: String? = null
)
