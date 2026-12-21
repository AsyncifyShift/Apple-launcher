package com.example.app

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.ClockWeightStyle
import com.example.core.data.ControlTileId
import com.example.core.data.GlassAccent
import com.example.core.data.GlassModule
import com.example.core.data.GlassSettings
import com.example.core.data.GlassThemeMode
import com.example.core.data.IconShapeStyle
import com.example.core.data.LockClockStyle
import com.example.core.data.SettingsStore
import com.example.core.data.TileLayoutDensity
import com.example.core.data.WallpaperPreset
import com.example.core.security.GlassPinManager
import com.example.core.ui.WallpaperAccentExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(
    private val settingsStore: SettingsStore,
    private val pinManager: GlassPinManager? = null
) : ViewModel() {

    val settings: StateFlow<GlassSettings> = settingsStore.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GlassSettings()
    )

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun setThemeMode(mode: GlassThemeMode) = viewModelScope.launch { settingsStore.updateThemeMode(mode) }
    fun setAccent(accent: GlassAccent) = viewModelScope.launch { settingsStore.updateAccent(accent) }
    fun setDynamicWallpaperColor(enabled: Boolean) = viewModelScope.launch { settingsStore.setDynamicWallpaperColor(enabled) }
    fun setBlurStrength(value: Float) = viewModelScope.launch { settingsStore.updateBlurStrength(value) }
    fun setGlassTransparency(value: Float) = viewModelScope.launch { settingsStore.updateGlassTransparency(value) }
    fun setCornerRadius(value: Float) = viewModelScope.launch { settingsStore.updateCornerRadius(value) }
    fun setReduceEffects(enabled: Boolean) = viewModelScope.launch { settingsStore.setReduceEffects(enabled) }
    fun setEasyMode(enabled: Boolean) = viewModelScope.launch { settingsStore.setEasyMode(enabled) }
    fun setTileDensity(density: TileLayoutDensity) = viewModelScope.launch { settingsStore.updateTileDensity(density) }
    fun setTileOrder(order: List<ControlTileId>) = viewModelScope.launch { settingsStore.updateTileOrder(order) }
    fun resetTileOrder() = viewModelScope.launch { settingsStore.updateTileOrder(ControlTileId.entries) }
    fun setIconShape(shape: IconShapeStyle) = viewModelScope.launch { settingsStore.updateIconShape(shape) }
    fun setHomeWallpaperPreset(preset: WallpaperPreset) = viewModelScope.launch { settingsStore.updateHomeWallpaper(preset.id, null) }

    fun setHomeCustomWallpaper(context: Context, uri: Uri) = viewModelScope.launch {
        val extracted = WallpaperAccentExtractor.extractFromUri(context, uri)
        settingsStore.updateHomeWallpaper(settings.value.homeWallpaperId, uri.toString())
        if (extracted != null && settings.value.dynamicWallpaperColor) {
            settingsStore.setDynamicWallpaperColor(true, extracted)
        }
    }

    fun setLockWallpaperPreset(preset: WallpaperPreset) = viewModelScope.launch { settingsStore.updateLockWallpaper(preset.id, null) }
    fun setLockCustomWallpaper(uri: Uri) = viewModelScope.launch { settingsStore.updateLockWallpaper(settings.value.lockWallpaperId, uri.toString()) }
    fun setLockDepthBlur(value: Float) = viewModelScope.launch { settingsStore.updateLockDepthBlur(value) }
    fun setLockClockStyle(style: LockClockStyle) = viewModelScope.launch { settingsStore.updateLockClockStyle(style) }
    fun setLockClockWeight(weight: ClockWeightStyle) = viewModelScope.launch { settingsStore.updateLockClockWeight(weight) }
    fun setLockClockColor(colorHex: Long) = viewModelScope.launch { settingsStore.updateLockClockColor(colorHex) }
    fun setShowFlowPill(show: Boolean) = viewModelScope.launch { settingsStore.setShowFlowPill(show) }
    fun setShowScamSafetyTip(show: Boolean) = viewModelScope.launch { settingsStore.setShowScamSafetyTip(show) }
    fun setShowSmartSuggestions(show: Boolean) = viewModelScope.launch { settingsStore.setShowSmartSuggestions(show) }
    fun setBiometricForAppPin(enabled: Boolean) = viewModelScope.launch { settingsStore.setBiometricForAppPin(enabled) }

    fun removeAppPin() = viewModelScope.launch {
        pinManager?.clearPin() ?: settingsStore.setAppPinEnabled(false)
        _toastMessage.value = "GlassUI PIN removed — swipe up goes straight to Android keyguard."
    }

    fun showMessage(message: String) { _toastMessage.value = message }
    fun setModuleEnabled(module: GlassModule, enabled: Boolean) = viewModelScope.launch { settingsStore.setModuleEnabled(module, enabled) }

    fun setWidgetVisibility(battery: Boolean? = null, calendar: Boolean? = null, search: Boolean? = null) =
        viewModelScope.launch { settingsStore.setWidgetVisibility(battery, calendar, search) }

    fun unhidePackage(packageName: String) = viewModelScope.launch { settingsStore.toggleHiddenPackage(packageName) }

    fun clearSafeMode() = viewModelScope.launch {
        settingsStore.clearSafeMode()
        _toastMessage.value = "Safe mode cleared — you can re-enable the Lock Screen module."
    }

    fun completeOnboarding() = viewModelScope.launch { settingsStore.setOnboardingCompleted(true) }

    fun applyLockWallpaperToSystem(context: Context) {
        viewModelScope.launch {
            val current = settings.value
            val message = withContext(Dispatchers.IO) {
                runCatching {
                    val wm = WallpaperManager.getInstance(context)
                    val bitmap = if (!current.lockCustomWallpaperUri.isNullOrBlank()) {
                        context.contentResolver.openInputStream(Uri.parse(current.lockCustomWallpaperUri))?.use {
                            BitmapFactory.decodeStream(it)
                        }
                    } else {
                        val preset = WallpaperPreset.fromId(current.lockWallpaperId)
                        BitmapFactory.decodeResource(context.resources, preset.drawableRes)
                    } ?: return@runCatching "Could not load selected wallpaper image."

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                    } else {
                        wm.setBitmap(bitmap)
                    }
                    "Applied wallpaper to system Lock Screen."
                }.getOrElse {
                    "WallpaperManager could not update lock wallpaper on this device."
                }
            }
            _toastMessage.value = message
        }
    }

    fun clearToast() { _toastMessage.value = null }
}
