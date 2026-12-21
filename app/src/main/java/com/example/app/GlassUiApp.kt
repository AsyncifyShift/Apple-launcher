package com.example.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.controlcenter.ControlCenterOverlay
import com.example.controlcenter.ControlCenterViewModel
import com.example.controlcenter.GlassKeepAliveService
import com.example.core.di.AppContainer
import com.example.launcher.LauncherScreen
import com.example.launcher.LauncherViewModel
import com.example.lockscreen.LockScreenContent
import com.example.lockscreen.LockScreenViewModel
import com.example.ui.theme.GlassUITheme

object GlassRoutes {
    const val LAUNCHER = "launcher"
    const val SETTINGS = "settings"
    const val ONBOARDING = "onboarding"
    const val LOCK_PREVIEW = "lock_preview"
}

@Composable
fun GlassUiApp(
    container: AppContainer,
    initialOpenControlCenter: Boolean = false
) {
    val context = LocalContext.current
    val navController = rememberNavController()

    val settingsVm = remember(container) { SettingsViewModel(container.settingsRepository) }
    val launcherVm = remember(container) { LauncherViewModel(container.appRepository, container.settingsRepository) }
    val controlVm = remember(container) { ControlCenterViewModel(container.systemController) }
    val lockVm = remember(container) { LockScreenViewModel(container.settingsRepository, container.systemController) }

    val settings by settingsVm.settings.collectAsStateWithLifecycle()
    val toastMsg by settingsVm.toastMessage.collectAsStateWithLifecycle()
    val launcherState by launcherVm.uiState.collectAsStateWithLifecycle()
    val controlState by controlVm.state.collectAsStateWithLifecycle()
    val lockState by lockVm.uiState.collectAsStateWithLifecycle()

    var showControlCenter by remember { mutableStateOf(initialOpenControlCenter) }

    LaunchedEffect(initialOpenControlCenter) {
        if (initialOpenControlCenter) {
            controlVm.refresh()
            showControlCenter = true
        }
    }

    // Start keep-alive foreground service only when lock screen module is actively enabled
    LaunchedEffect(settings.lockScreenEnabled, settings.safeModeLockedOff) {
        if (settings.lockScreenEnabled && !settings.safeModeLockedOff) {
            GlassKeepAliveService.start(context)
        } else {
            GlassKeepAliveService.stop(context)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                launcherVm.refreshBattery(context)
                controlVm.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    GlassUITheme(
        themeMode = settings.themeMode,
        accentColor = settings.accent.color,
        blurStrength = settings.blurStrength,
        cornerRadiusDp = settings.cornerRadiusDp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = GlassRoutes.LAUNCHER
            ) {
                composable(GlassRoutes.LAUNCHER) {
                    LauncherScreen(
                        uiState = launcherState,
                        wallpaperId = settings.homeWallpaperId,
                        customWallpaperUri = settings.homeCustomWallpaperUri,
                        onLaunchApp = launcherVm::launchApp,
                        onOpenAppInfo = launcherVm::openAppInfo,
                        onToggleHideApp = launcherVm::toggleHideApp,
                        onPinDock = launcherVm::pinOrUnpinDock,
                        onCreateOrAddFolder = launcherVm::createOrAddToFolder,
                        onRemoveFromFolder = launcherVm::removeFromFolder,
                        onRenameFolder = launcherVm::renameFolder,
                        onDeleteFolder = launcherVm::deleteFolder,
                        onOpenFolder = launcherVm::openFolder,
                        onSetDrawerOpen = launcherVm::setDrawerOpen,
                        onSearchChange = launcherVm::setSearchQuery,
                        onOpenControlCenter = {
                            controlVm.refresh()
                            showControlCenter = true
                        },
                        onOpenSettings = { navController.navigate(GlassRoutes.SETTINGS) },
                        onOpenPermissions = { navController.navigate(GlassRoutes.ONBOARDING) },
                        onOpenLockPreview = { navController.navigate(GlassRoutes.LOCK_PREVIEW) }
                    )
                }

                composable(GlassRoutes.SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        toastMessage = toastMsg,
                        onBack = { navController.popBackStack() },
                        onOpenOnboarding = { navController.navigate(GlassRoutes.ONBOARDING) },
                        onOpenLockPreview = { navController.navigate(GlassRoutes.LOCK_PREVIEW) },
                        onOpenControlCenter = {
                            controlVm.refresh()
                            showControlCenter = true
                        },
                        onThemeModeChange = settingsVm::setThemeMode,
                        onAccentChange = settingsVm::setAccent,
                        onBlurChange = settingsVm::setBlurStrength,
                        onCornerRadiusChange = settingsVm::setCornerRadius,
                        onTileDensityChange = settingsVm::setTileDensity,
                        onIconShapeChange = settingsVm::setIconShape,
                        onHomeWallpaperPreset = settingsVm::setHomeWallpaperPreset,
                        onHomeCustomWallpaper = settingsVm::setHomeCustomWallpaper,
                        onLockWallpaperPreset = settingsVm::setLockWallpaperPreset,
                        onLockCustomWallpaper = settingsVm::setLockCustomWallpaper,
                        onApplySystemLockWallpaper = { settingsVm.applyLockWallpaperToSystem(context) },
                        onLockDepthBlurChange = settingsVm::setLockDepthBlur,
                        onLockClockWeightChange = settingsVm::setLockClockWeight,
                        onLockClockColorChange = settingsVm::setLockClockColor,
                        onModuleToggle = settingsVm::setModuleEnabled,
                        onWidgetToggle = settingsVm::setWidgetVisibility,
                        onUnhidePackage = settingsVm::unhidePackage,
                        onClearSafeMode = settingsVm::clearSafeMode,
                        onClearToast = settingsVm::clearToast
                    )
                }

                composable(GlassRoutes.ONBOARDING) {
                    OnboardingScreen(
                        wallpaperId = settings.homeWallpaperId,
                        customWallpaperUri = settings.homeCustomWallpaperUri,
                        permissionHelper = container.permissionHelper,
                        onFinish = {
                            settingsVm.completeOnboarding()
                            navController.popBackStack(GlassRoutes.LAUNCHER, inclusive = false)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(GlassRoutes.LOCK_PREVIEW) {
                    LockScreenContent(
                        state = lockState,
                        isPreviewMode = true,
                        onToggleFlashlight = lockVm::toggleFlashlight,
                        onOpenCamera = lockVm::openCamera,
                        onDismissNotification = lockVm::dismissNotification,
                        onClearAll = lockVm::clearAllNotifications,
                        onSwipeUnlock = { navController.popBackStack() }
                    )
                }
            }

            ControlCenterOverlay(
                visible = showControlCenter,
                state = controlState,
                tileDensity = settings.tileDensity,
                onWifi = controlVm::onWifiClicked,
                onBluetooth = controlVm::onBluetoothClicked,
                onAirplane = controlVm::onAirplaneClicked,
                onMobileData = controlVm::onMobileDataClicked,
                onFlashlight = controlVm::onFlashlightClicked,
                onRotationLock = controlVm::onRotationLockClicked,
                onDnd = controlVm::onDndClicked,
                onScreenRecord = controlVm::onScreenRecordClicked,
                onBrightnessChange = controlVm::onBrightnessChanged,
                onVolumeChange = controlVm::onVolumeChanged,
                onMediaPrev = controlVm::onMediaPrev,
                onMediaPlayPause = controlVm::onMediaPlayPause,
                onMediaNext = controlVm::onMediaNext,
                onClearNotice = controlVm::clearNotice,
                onDismiss = { showControlCenter = false }
            )
        }
    }
}
