package com.example.controlcenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ControlCenterViewModel(
    private val controls: DeviceControls,
    private val mediaStateFlow: StateFlow<MediaPlaybackState> = GlassNotificationListenerService.mediaState
) : ViewModel() {

    private val _state = MutableStateFlow(ControlCenterState())
    val state: StateFlow<ControlCenterState> = _state.asStateFlow()

    init {
        refresh()
        viewModelScope.launch {
            mediaStateFlow.collect { media ->
                _state.update { it.copy(media = media) }
            }
        }
    }

    fun refresh() {
        val currentMedia = mediaStateFlow.value
        _state.value = controls.readState().copy(media = currentMedia)
    }

    fun onWifiClicked() {
        val notice = controls.openWifiPanel()
        _state.update { it.copy(statusNotice = notice) }
    }

    fun onBluetoothClicked() {
        val notice = controls.openBluetoothSettings()
        _state.update { it.copy(statusNotice = notice) }
    }

    fun onAirplaneClicked() {
        val notice = controls.openAirplaneSettings()
        _state.update { it.copy(statusNotice = notice) }
    }

    fun onMobileDataClicked() {
        val notice = controls.openMobileDataPanel()
        _state.update { it.copy(statusNotice = notice) }
    }

    fun onFlashlightClicked() {
        val (next, notice) = controls.toggleFlashlight(_state.value.flashlightEnabled)
        _state.update { it.copy(flashlightEnabled = next, statusNotice = notice) }
    }

    fun onRotationLockClicked() {
        val (next, notice) = controls.toggleRotationLock(_state.value.rotationLocked)
        _state.update { it.copy(rotationLocked = next, statusNotice = notice) }
    }

    fun onDndClicked() {
        val (next, notice) = controls.toggleDnd(_state.value.dndEnabled)
        _state.update { it.copy(dndEnabled = next, statusNotice = notice) }
    }

    fun onScreenRecordClicked() {
        val notice = controls.openScreenRecordShortcut()
        _state.update { it.copy(statusNotice = notice) }
    }

    fun onBrightnessChanged(value: Float) {
        val (applied, notice) = controls.setBrightness(value)
        _state.update { it.copy(brightness = applied, statusNotice = notice) }
    }

    fun onVolumeChanged(value: Float) {
        val applied = controls.setVolume(value)
        _state.update { it.copy(volume = applied) }
    }

    fun onMediaPlayPause() = GlassNotificationListenerService.togglePlayPause()
    fun onMediaNext() = GlassNotificationListenerService.skipNext()
    fun onMediaPrev() = GlassNotificationListenerService.skipPrevious()

    fun clearNotice() {
        _state.update { it.copy(statusNotice = null) }
    }
}
