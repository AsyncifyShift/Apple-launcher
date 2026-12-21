package com.example

import com.example.controlcenter.ControlCenterState
import com.example.controlcenter.ControlCenterViewModel
import com.example.controlcenter.DeviceControls
import com.example.controlcenter.MediaPlaybackState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ControlCenterViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeDeviceControls : DeviceControls {
        var torchState = false
        var rotationLocked = false
        var dnd = false
        var brightness = 0.5f
        var volume = 0.4f

        override fun readState() = ControlCenterState(
            wifiEnabled = true,
            brightness = brightness,
            volume = volume
        )

        override fun openWifiPanel() = "Opened Wi-Fi"
        override fun openBluetoothSettings() = "Opened Bluetooth"
        override fun openAirplaneSettings() = "Opened Airplane"
        override fun openMobileDataPanel() = "Opened Data"
        override fun toggleFlashlight(current: Boolean): Pair<Boolean, String?> {
            torchState = !current
            return torchState to null
        }

        override fun toggleRotationLock(current: Boolean): Pair<Boolean, String?> {
            rotationLocked = !current
            return rotationLocked to null
        }

        override fun toggleDnd(current: Boolean): Pair<Boolean, String?> {
            dnd = !current
            return dnd to null
        }

        override fun setBrightness(fraction: Float): Pair<Float, String?> {
            brightness = fraction.coerceIn(0.05f, 1f)
            return brightness to null
        }

        override fun setVolume(fraction: Float): Float {
            volume = fraction.coerceIn(0f, 1f)
            return volume
        }

        override fun openScreenRecordShortcut() = "Record"
        override fun openCameraShortcut() = null
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `flashlight brightness volume and media updates propagate`() = runTest {
        val fake = FakeDeviceControls()
        val media = MutableStateFlow(MediaPlaybackState(title = "Horizon", artist = "Aurora", isPlaying = true, hasSession = true))
        val vm = ControlCenterViewModel(fake, media)

        vm.onFlashlightClicked()
        vm.onBrightnessChanged(0.85f)
        vm.onVolumeChanged(0.25f)

        val state = vm.state.value
        assertTrue(state.flashlightEnabled)
        assertEquals(0.85f, state.brightness, 0.001f)
        assertEquals(0.25f, state.volume, 0.001f)
        assertEquals("Horizon", state.media.title)
    }
}
