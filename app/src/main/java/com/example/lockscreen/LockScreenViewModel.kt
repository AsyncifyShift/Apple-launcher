package com.example.lockscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.controlcenter.DeviceControls
import com.example.controlcenter.GlassNotificationListenerService
import com.example.controlcenter.MediaPlaybackState
import com.example.controlcenter.NotificationCardItem
import com.example.core.data.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LockScreenViewModel(
    private val settingsStore: SettingsStore,
    private val controls: DeviceControls,
    private val notificationsFlow: StateFlow<List<NotificationCardItem>> = GlassNotificationListenerService.notifications,
    private val mediaStateFlow: StateFlow<MediaPlaybackState> = GlassNotificationListenerService.mediaState
) : ViewModel() {

    private val flashlightOn = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LockScreenUiState> = combine(
        settingsStore.settings,
        notificationsFlow,
        mediaStateFlow,
        flashlightOn,
        statusMessage
    ) { settings, items, media, torch, notice ->
        val grouped = items
            .groupBy { it.groupKey }
            .values
            .map { group ->
                GroupedNotification(
                    groupKey = group.first().groupKey,
                    appName = group.first().appName,
                    items = group.sortedByDescending { it.timestamp }
                )
            }
            .sortedByDescending { it.items.firstOrNull()?.timestamp ?: 0L }

        LockScreenUiState(
            wallpaperId = settings.lockWallpaperId,
            customWallpaperUri = settings.lockCustomWallpaperUri,
            depthBlur = settings.lockDepthBlur,
            clockStyle = settings.lockClockStyle,
            clockWeight = settings.lockClockWeight,
            clockColorHex = settings.lockClockColorHex,
            showSeconds = settings.showSecondsOnLock,
            showFlowPill = settings.showFlowPill,
            showScamSafetyTip = settings.showScamSafetyTip,
            appPinEnabled = settings.appPinEnabled,
            biometricForAppPin = settings.biometricForAppPin,
            flashlightOn = torch,
            media = media,
            groupedNotifications = grouped,
            statusMessage = notice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LockScreenUiState()
    )

    fun toggleFlashlight() {
        val (next, notice) = controls.toggleFlashlight(flashlightOn.value)
        flashlightOn.value = next
        statusMessage.value = notice
    }

    fun openCamera() {
        statusMessage.value = controls.openCameraShortcut()
    }

    fun dismissNotification(key: String) {
        GlassNotificationListenerService.dismiss(key)
    }

    fun clearAllNotifications() {
        GlassNotificationListenerService.clearAll()
    }

    fun hideScamSafetyTip() {
        viewModelScope.launch {
            settingsStore.setShowScamSafetyTip(false)
        }
    }

    fun toggleMediaPlayPause() = GlassNotificationListenerService.togglePlayPause()
    fun skipMediaNext() = GlassNotificationListenerService.skipNext()

    fun triggerSafeModeEscape() {
        viewModelScope.launch {
            settingsStore.triggerSafeModeEscape()
            statusMessage.value = "Safe mode activated — custom lock screen disabled"
        }
    }

    fun clearMessage() {
        statusMessage.value = null
    }
}
