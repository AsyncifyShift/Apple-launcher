package com.example.controlcenter

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.GlassUiApplication
import com.example.core.data.GlassSettings
import com.example.ui.theme.GlassUITheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import kotlin.math.roundToInt

class ControlCenterAccessibilityService : AccessibilityService() {

    private var windowManager: WindowManager? = null
    private var edgeHandleView: View? = null
    private var overlayWindowManager: OverlayWindowManager? = null
    private var serviceScope: CoroutineScope? = null
    private val settingsState = MutableStateFlow(GlassSettings())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instanceRef = WeakReference(this)
        windowManager = getSystemService(WINDOW_SERVICE) as? WindowManager
        overlayWindowManager = OverlayWindowManager(this)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        serviceScope = scope

        val container = (application as? GlassUiApplication)?.container
        if (container != null) {
            scope.launch {
                container.settingsRepository.settings.collect { settings ->
                    settingsState.value = settings
                    if (settings.controlCenterEnabled) addTopRightEdgeHandle()
                    else removeTopRightEdgeHandle()
                }
            }
        } else {
            addTopRightEdgeHandle()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() {
        overlayWindowManager?.dismissPanel()
    }

    override fun onDestroy() {
        removeTopRightEdgeHandle()
        overlayWindowManager?.release()
        overlayWindowManager = null
        serviceScope?.cancel()
        serviceScope = null
        if (instanceRef?.get() === this) instanceRef = null
        super.onDestroy()
    }

    fun toggleOverlayPanel() {
        val manager = overlayWindowManager ?: return
        if (manager.isShowing) {
            manager.dismissPanel()
            return
        }
        val container = (application as? GlassUiApplication)?.container ?: return
        val vm = ControlCenterViewModel(container.systemController)
        val currentSettings = settingsState.value
        val blurPx = if (currentSettings.reduceEffects) 0 else (currentSettings.blurStrength * 84f).roundToInt()

        manager.showPanel(blurRadiusPx = blurPx) {
            val settings by settingsState.collectAsState()
            val state by vm.state.collectAsState()
            GlassUITheme(
                themeMode = settings.themeMode,
                accentColor = settings.resolvedAccentColor,
                blurStrength = settings.blurStrength,
                transparency = settings.glassTransparency,
                cornerRadiusDp = settings.cornerRadiusDp,
                reduceEffects = settings.reduceEffects,
                easyMode = settings.easyMode
            ) {
                ControlCenterPanelContent(
                    state = state,
                    tileDensity = settings.tileDensity,
                    tileOrder = settings.tileOrder,
                    wallpaperId = settings.homeWallpaperId,
                    customWallpaperUri = settings.homeCustomWallpaperUri,
                    isSystemOverlay = true,
                    onTileOrderChange = { newOrder ->
                        serviceScope?.launch {
                            container.settingsRepository.updateTileOrder(newOrder)
                        }
                    },
                    onWifi = vm::onWifiClicked,
                    onBluetooth = vm::onBluetoothClicked,
                    onAirplane = vm::onAirplaneClicked,
                    onMobileData = vm::onMobileDataClicked,
                    onFlashlight = vm::onFlashlightClicked,
                    onRotationLock = vm::onRotationLockClicked,
                    onDnd = vm::onDndClicked,
                    onScreenRecord = vm::onScreenRecordClicked,
                    onBrightnessChange = vm::onBrightnessChanged,
                    onVolumeChange = vm::onVolumeChanged,
                    onMediaPrev = vm::onMediaPrev,
                    onMediaPlayPause = vm::onMediaPlayPause,
                    onMediaNext = vm::onMediaNext,
                    onClearNotice = vm::clearNotice,
                    onDismiss = { manager.dismissPanel() }
                )
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun addTopRightEdgeHandle() {
        if (edgeHandleView != null) return
        val wm = windowManager ?: return
        val density = resources.displayMetrics.density
        val widthPx = (96 * density).toInt()
        val heightPx = (28 * density).toInt()

        var downY = 0f
        val handle = View(this).apply {
            setOnTouchListener { _, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        downY = event.rawY
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (event.rawY - downY > 42 * density) {
                            downY = Float.MAX_VALUE
                            toggleOverlayPanel()
                        }
                        true
                    }
                    else -> false
                }
            }
        }

        val params = WindowManager.LayoutParams(
            widthPx,
            heightPx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
        }

        runCatching {
            wm.addView(handle, params)
            edgeHandleView = handle
        }
    }

    private fun removeTopRightEdgeHandle() {
        val handle = edgeHandleView ?: return
        runCatching { windowManager?.removeViewImmediate(handle) }
        edgeHandleView = null
    }

    companion object {
        private var instanceRef: WeakReference<ControlCenterAccessibilityService>? = null

        fun isConnected(): Boolean = instanceRef?.get() != null

        fun togglePanel(): Boolean {
            val svc = instanceRef?.get() ?: return false
            svc.toggleOverlayPanel()
            return true
        }
    }
}
