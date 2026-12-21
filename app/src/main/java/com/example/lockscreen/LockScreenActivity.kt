package com.example.lockscreen

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.GlassUiApplication
import com.example.R
import com.example.core.data.GlassSettings
import com.example.ui.theme.GlassUITheme

class LockScreenActivity : ComponentActivity() {

    private lateinit var viewModel: LockScreenViewModel
    private var volumeUpHeld = false
    private var volumeDownHeld = false
    private val safeModeHandler = Handler(Looper.getMainLooper())
    private val safeModeRunnable = Runnable {
        if (volumeUpHeld && volumeDownHeld) {
            viewModel.triggerSafeModeEscape()
            Toast.makeText(
                this,
                getString(R.string.label_safe_mode_triggered),
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureShowOverKeyguard()

        val container = (application as GlassUiApplication).container
        viewModel = LockScreenViewModel(container.settingsRepository, container.systemController)

        setContent {
            val state by viewModel.uiState.collectAsState()
            val settings by container.settingsRepository.settings.collectAsState(initial = GlassSettings())
            var showPinPad by remember { mutableStateOf(false) }

            GlassUITheme(
                themeMode = settings.themeMode,
                accentColor = settings.resolvedAccentColor,
                blurStrength = settings.blurStrength,
                transparency = settings.glassTransparency,
                cornerRadiusDp = settings.cornerRadiusDp,
                reduceEffects = settings.reduceEffects,
                easyMode = settings.easyMode
            ) {
                if (showPinPad && settings.appPinEnabled) {
                    GlassPinKeypadScreen(
                        title = "GlassUI PIN",
                        subtitle = "Enter your secondary app PIN",
                        wallpaperId = settings.lockWallpaperId,
                        customWallpaperUri = settings.lockCustomWallpaperUri,
                        biometricEnabled = settings.biometricForAppPin,
                        isSetupMode = false,
                        pinManager = container.pinManager,
                        onAuthenticated = {
                            showPinPad = false
                            requestSystemKeyguardDismiss()
                        },
                        onCancel = { showPinPad = false }
                    )
                } else {
                    LockScreenContent(
                        state = state,
                        isPreviewMode = false,
                        onToggleFlashlight = viewModel::toggleFlashlight,
                        onOpenCamera = viewModel::openCamera,
                        onDismissNotification = viewModel::dismissNotification,
                        onClearAll = viewModel::clearAllNotifications,
                        onSwipeUnlock = {
                            if (settings.appPinEnabled) showPinPad = true
                            else requestSystemKeyguardDismiss()
                        },
                        onMediaPlayPause = viewModel::toggleMediaPlayPause,
                        onMediaNext = viewModel::skipMediaNext,
                        onDismissScamTip = viewModel::hideScamSafetyTip
                    )
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) volumeUpHeld = true
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) volumeDownHeld = true
        if (volumeUpHeld && volumeDownHeld) {
            safeModeHandler.removeCallbacks(safeModeRunnable)
            safeModeHandler.postDelayed(safeModeRunnable, SAFE_MODE_HOLD_MS)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) volumeUpHeld = false
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) volumeDownHeld = false
        if (!volumeUpHeld || !volumeDownHeld) {
            safeModeHandler.removeCallbacks(safeModeRunnable)
        }
        return super.onKeyUp(keyCode, event)
    }

    override fun onDestroy() {
        safeModeHandler.removeCallbacks(safeModeRunnable)
        super.onDestroy()
    }

    private fun configureShowOverKeyguard() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }

    private fun requestSystemKeyguardDismiss() {
        val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && km != null && km.isKeyguardLocked) {
            km.requestDismissKeyguard(
                this,
                object : KeyguardManager.KeyguardDismissCallback() {
                    override fun onDismissSucceeded() {
                        finish()
                    }

                    override fun onDismissCancelled() {
                        // User cancelled system PIN/biometric prompt; keep surface safely visible
                    }
                }
            )
        } else {
            finish()
        }
    }

    companion object {
        private const val SAFE_MODE_HOLD_MS = 1_500L
    }
}
