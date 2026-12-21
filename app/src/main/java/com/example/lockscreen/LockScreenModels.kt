package com.example.lockscreen

import com.example.controlcenter.NotificationCardItem
import com.example.core.data.ClockWeightStyle
import com.example.core.data.WallpaperPreset

data class GroupedNotification(
    val groupKey: String,
    val appName: String,
    val items: List<NotificationCardItem>
)

data class LockScreenUiState(
    val wallpaperId: String = WallpaperPreset.AURORA.id,
    val customWallpaperUri: String? = null,
    val depthBlur: Float = 0.25f,
    val clockWeight: ClockWeightStyle = ClockWeightStyle.LIGHT,
    val clockColorHex: Long = 0xFFFFFFFF,
    val showSeconds: Boolean = false,
    val flashlightOn: Boolean = false,
    val groupedNotifications: List<GroupedNotification> = emptyList(),
    val statusMessage: String? = null
)
