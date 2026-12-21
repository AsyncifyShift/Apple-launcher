package com.example.controlcenter

import android.app.NotificationManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings

interface DeviceControls {
    fun readState(): ControlCenterState
    fun openWifiPanel(): String?
    fun openBluetoothSettings(): String?
    fun openAirplaneSettings(): String?
    fun openMobileDataPanel(): String?
    fun toggleFlashlight(current: Boolean): Pair<Boolean, String?>
    fun toggleRotationLock(current: Boolean): Pair<Boolean, String?>
    fun toggleDnd(current: Boolean): Pair<Boolean, String?>
    fun setBrightness(fraction: Float): Pair<Float, String?>
    fun setVolume(fraction: Float): Float
    fun openScreenRecordShortcut(): String?
    fun openCameraShortcut(): String?
}

class SystemController(private val context: Context) : DeviceControls {

    private var cachedTorchId: String? = null
    private var localTorchState: Boolean = false

    override fun readState(): ControlCenterState {
        val wifiMgr = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val wifiOn = runCatching { wifiMgr?.isWifiEnabled ?: false }.getOrDefault(false)

        val btMgr = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val btOn = runCatching { btMgr?.adapter?.isEnabled ?: false }.getOrDefault(false)

        val airplaneOn = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) == 1
        }.getOrDefault(false)

        val connMgr = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val cellularOn = runCatching {
            val active = connMgr?.activeNetwork ?: return@runCatching false
            val caps = connMgr.getNetworkCapabilities(active) ?: return@runCatching false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        }.getOrDefault(false)

        val autoRotate = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1)
        }.getOrDefault(1)

        val notifMgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val dndOn = runCatching {
            val filter = notifMgr?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
            filter != NotificationManager.INTERRUPTION_FILTER_ALL
        }.getOrDefault(false)

        val brightnessInt = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 165)
        }.getOrDefault(165)

        val audioMgr = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val maxVol = (audioMgr?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val curVol = audioMgr?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 7

        return ControlCenterState(
            wifiEnabled = wifiOn,
            bluetoothEnabled = btOn,
            airplaneModeEnabled = airplaneOn,
            mobileDataEnabled = cellularOn,
            flashlightEnabled = localTorchState,
            rotationLocked = autoRotate == 0,
            dndEnabled = dndOn,
            brightness = (brightnessInt / 255f).coerceIn(0.05f, 1f),
            volume = (curVol.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f)
        )
    }

    override fun openWifiPanel(): String? {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
        return launchIntent(intent, "Opened Wi-Fi panel")
    }

    override fun openBluetoothSettings(): String? {
        return launchIntent(Intent(Settings.ACTION_BLUETOOTH_SETTINGS), "Opened Bluetooth settings")
    }

    override fun openAirplaneSettings(): String? {
        return launchIntent(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS), "Opened Airplane mode settings")
    }

    override fun openMobileDataPanel(): String? {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_DATA_ROAMING_SETTINGS)
        }
        return launchIntent(intent, "Opened Internet panel")
    }

    override fun toggleFlashlight(current: Boolean): Pair<Boolean, String?> {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            ?: return current to "Flashlight unavailable on this device"
        val cameraId = cachedTorchId ?: runCatching {
            cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull().also { cachedTorchId = it }

        if (cameraId == null) {
            return current to "No camera flash hardware detected"
        }

        val next = !current
        return runCatching {
            cm.setTorchMode(cameraId, next)
            localTorchState = next
            next to null
        }.getOrElse {
            current to "Torch busy or unavailable"
        }
    }

    override fun toggleRotationLock(current: Boolean): Pair<Boolean, String?> {
        if (!Settings.System.canWrite(context)) {
            return current to "Grant Modify System Settings to toggle rotation lock"
        }
        val nextLocked = !current
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                if (nextLocked) 0 else 1
            )
            nextLocked to null
        }.getOrElse {
            current to "Could not update rotation setting"
        }
    }

    override fun toggleDnd(current: Boolean): Pair<Boolean, String?> {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return current to "Notification service unavailable"
        if (!nm.isNotificationPolicyAccessGranted) {
            launchIntent(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS), null)
            return current to "Grant Do Not Disturb access to toggle silently"
        }
        val next = !current
        return runCatching {
            nm.setInterruptionFilter(
                if (next) NotificationManager.INTERRUPTION_FILTER_PRIORITY
                else NotificationManager.INTERRUPTION_FILTER_ALL
            )
            next to null
        }.getOrElse {
            current to "Could not change Do Not Disturb mode"
        }
    }

    override fun setBrightness(fraction: Float): Pair<Float, String?> {
        val clamped = fraction.coerceIn(0.05f, 1f)
        if (!Settings.System.canWrite(context)) {
            return clamped to "Grant Modify System Settings to change display brightness"
        }
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                (clamped * 255f).toInt().coerceIn(10, 255)
            )
            clamped to null
        }.getOrElse {
            clamped to "Unable to write brightness value"
        }
    }

    override fun setVolume(fraction: Float): Float {
        val clamped = fraction.coerceIn(0f, 1f)
        val audioMgr = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return clamped
        val maxVol = audioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (clamped * maxVol).toInt().coerceIn(0, maxVol)
        runCatching { audioMgr.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0) }
        return clamped
    }

    override fun openScreenRecordShortcut(): String? {
        return launchIntent(Intent(Settings.ACTION_DISPLAY_SETTINGS), "Use system Quick Settings tile to record screen")
    }

    override fun openCameraShortcut(): String? {
        return launchIntent(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA), null)
            ?: launchIntent(Intent(MediaStore.ACTION_IMAGE_CAPTURE), null)
    }

    private fun launchIntent(intent: Intent, notice: String?): String? {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            notice
        }.getOrElse {
            "System screen unavailable on this device"
        }
    }
}
