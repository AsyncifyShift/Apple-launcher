package com.example

import com.example.controlcenter.ControlCenterState
import com.example.controlcenter.DeviceControls
import com.example.controlcenter.MediaPlaybackState
import com.example.controlcenter.NotificationCardItem
import com.example.core.data.ClockWeightStyle
import com.example.core.data.ControlTileId
import com.example.core.data.GlassAccent
import com.example.core.data.GlassModule
import com.example.core.data.GlassSettings
import com.example.core.data.GlassThemeMode
import com.example.core.data.IconShapeStyle
import com.example.core.data.LauncherFolderData
import com.example.core.data.LockClockStyle
import com.example.core.data.SettingsStore
import com.example.core.data.TileLayoutDensity
import com.example.lockscreen.LockScreenViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LockScreenViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    class FakeSettingsStore : SettingsStore {
        val state = MutableStateFlow(GlassSettings(lockScreenEnabled = true))
        private var pinBlob: String? = null
        private var failedAttempts = 0
        private var lockedUntil = 0L

        override val settings: Flow<GlassSettings> = state
        override suspend fun updateThemeMode(mode: GlassThemeMode) { state.value = state.value.copy(themeMode = mode) }
        override suspend fun updateAccent(accent: GlassAccent) { state.value = state.value.copy(accent = accent, dynamicWallpaperColor = false) }
        override suspend fun setDynamicWallpaperColor(enabled: Boolean, extractedHex: Long?) {
            state.value = state.value.copy(dynamicWallpaperColor = enabled, dynamicColorHex = extractedHex ?: state.value.dynamicColorHex)
        }
        override suspend fun updateBlurStrength(value: Float) { state.value = state.value.copy(blurStrength = value) }
        override suspend fun updateGlassTransparency(value: Float) { state.value = state.value.copy(glassTransparency = value) }
        override suspend fun updateCornerRadius(value: Float) { state.value = state.value.copy(cornerRadiusDp = value) }
        override suspend fun setReduceEffects(enabled: Boolean) { state.value = state.value.copy(reduceEffects = enabled) }
        override suspend fun setEasyMode(enabled: Boolean) { state.value = state.value.copy(easyMode = enabled) }
        override suspend fun updateTileDensity(density: TileLayoutDensity) { state.value = state.value.copy(tileDensity = density) }
        override suspend fun updateTileOrder(order: List<ControlTileId>) { state.value = state.value.copy(tileOrder = order) }
        override suspend fun updateIconShape(shape: IconShapeStyle) { state.value = state.value.copy(iconShape = shape) }
        override suspend fun updateHomeWallpaper(presetId: String, customUri: String?) { state.value = state.value.copy(homeWallpaperId = presetId, homeCustomWallpaperUri = customUri) }
        override suspend fun updateLockWallpaper(presetId: String, customUri: String?) { state.value = state.value.copy(lockWallpaperId = presetId, lockCustomWallpaperUri = customUri) }
        override suspend fun updateLockDepthBlur(value: Float) { state.value = state.value.copy(lockDepthBlur = value) }
        override suspend fun updateLockClockStyle(style: LockClockStyle) { state.value = state.value.copy(lockClockStyle = style) }
        override suspend fun updateLockClockWeight(weight: ClockWeightStyle) { state.value = state.value.copy(lockClockWeight = weight) }
        override suspend fun updateLockClockColor(colorHex: Long) { state.value = state.value.copy(lockClockColorHex = colorHex) }
        override suspend fun setShowFlowPill(show: Boolean) { state.value = state.value.copy(showFlowPill = show) }
        override suspend fun setShowScamSafetyTip(show: Boolean) { state.value = state.value.copy(showScamSafetyTip = show) }
        override suspend fun setShowSmartSuggestions(show: Boolean) { state.value = state.value.copy(showSmartSuggestions = show) }
        override suspend fun setModuleEnabled(module: GlassModule, enabled: Boolean) {
            state.value = when (module) {
                GlassModule.LAUNCHER -> state.value.copy(launcherEnabled = enabled)
                GlassModule.CONTROL_CENTER -> state.value.copy(controlCenterEnabled = enabled)
                GlassModule.LOCK_SCREEN -> state.value.copy(lockScreenEnabled = enabled)
            }
        }
        override suspend fun triggerSafeModeEscape() {
            state.value = state.value.copy(lockScreenEnabled = false, safeModeLockedOff = true)
        }
        override suspend fun clearSafeMode() { state.value = state.value.copy(safeModeLockedOff = false) }
        override suspend fun setOnboardingCompleted(completed: Boolean) { state.value = state.value.copy(onboardingCompleted = completed) }
        override suspend fun setAppPinEnabled(enabled: Boolean) { state.value = state.value.copy(appPinEnabled = enabled) }
        override suspend fun setBiometricForAppPin(enabled: Boolean) { state.value = state.value.copy(biometricForAppPin = enabled) }
        override suspend fun toggleHiddenPackage(packageName: String) {
            val next = state.value.hiddenPackages.toMutableSet()
            if (!next.add(packageName)) next.remove(packageName)
            state.value = state.value.copy(hiddenPackages = next)
        }
        override suspend fun setDockPackages(packages: List<String>) { state.value = state.value.copy(dockPackages = packages) }
        override suspend fun saveFolders(folders: List<LauncherFolderData>) { state.value = state.value.copy(folders = folders) }
        override suspend fun setWidgetVisibility(battery: Boolean?, calendar: Boolean?, search: Boolean?) {
            state.value = state.value.copy(
                showBatteryWidget = battery ?: state.value.showBatteryWidget,
                showCalendarWidget = calendar ?: state.value.showCalendarWidget,
                showSearchPill = search ?: state.value.showSearchPill
            )
        }
        override suspend fun savePinRecord(encryptedBlobBase64: String?) {
            pinBlob = encryptedBlobBase64
            state.value = state.value.copy(appPinEnabled = encryptedBlobBase64 != null)
            if (encryptedBlobBase64 == null) { failedAttempts = 0; lockedUntil = 0L }
        }
        override suspend fun readPinRecord(): String? = pinBlob
        override suspend fun savePinLockoutState(failedAttempts: Int, lockedUntilMillis: Long) {
            this.failedAttempts = failedAttempts
            this.lockedUntil = lockedUntilMillis
        }
        override suspend fun readPinLockoutState(): Pair<Int, Long> = failedAttempts to lockedUntil
    }

    private class StubControls : DeviceControls {
        override fun readState() = ControlCenterState()
        override fun openWifiPanel() = null
        override fun openBluetoothSettings() = null
        override fun openAirplaneSettings() = null
        override fun openMobileDataPanel() = null
        override fun toggleFlashlight(current: Boolean) = (!current) to null
        override fun toggleRotationLock(current: Boolean) = (!current) to null
        override fun toggleDnd(current: Boolean) = (!current) to null
        override fun setBrightness(fraction: Float) = fraction to null
        override fun setVolume(fraction: Float) = fraction
        override fun openScreenRecordShortcut() = null
        override fun openCameraShortcut() = null
    }

    @Before
    fun setup() { Dispatchers.setMain(testDispatcher) }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `safe mode escape disables custom lock screen groups notifications and exposes flow media`() = runTest {
        val store = FakeSettingsStore()
        val notifications = MutableStateFlow(
            listOf(
                NotificationCardItem("1", "com.msg", "Messages", "Hi", "Ready?", 100L, "msg"),
                NotificationCardItem("2", "com.msg", "Messages", "Follow up", "See you at 5", 200L, "msg")
            )
        )
        val media = MutableStateFlow(MediaPlaybackState(title = "Horizon", artist = "Flow", isPlaying = true, hasSession = true))
        val vm = LockScreenViewModel(store, StubControls(), notifications, media)

        val state = vm.uiState.first { it.groupedNotifications.isNotEmpty() }
        assertEquals(1, state.groupedNotifications.size)
        assertEquals(2, state.groupedNotifications.first().items.size)
        assertEquals("Horizon", state.media.title)

        vm.triggerSafeModeEscape()
        assertFalse(store.state.value.lockScreenEnabled)
        assertTrue(store.state.value.safeModeLockedOff)
    }
}
