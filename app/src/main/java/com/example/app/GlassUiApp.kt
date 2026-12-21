package com.example.app

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import com.example.core.ui.IslandDestination
import com.example.launcher.LauncherScreen
import com.example.launcher.LauncherViewModel
import com.example.lockscreen.GlassPinKeypadScreen
import com.example.lockscreen.LockScreenContent
import com.example.lockscreen.LockScreenViewModel
import com.example.ui.theme.FlowMotion
import com.example.ui.theme.GlassUITheme

object GlassRoutes {
    const val LAUNCHER = "launcher"
    const val SETTINGS = "settings"
    const val ONBOARDING = "onboarding"
    const val LOCK_PREVIEW = "lock_preview"
    const val PIN_SETUP = "pin_setup"
}

@Composable
fun GlassUiApp(
    container: AppContainer,
    initialOpenControlCenter: Boolean = false
) {
    val context = LocalContext.current
    val navController = rememberNavController()

    val settingsVm = remember(container) { SettingsViewModel(container.settingsRepository, container.pinManager) }
    val launcherVm = remember(container) { LauncherViewModel(container.appRepository, container.settingsRepository) }
    val controlVm = remember(container) { ControlCenterViewModel(container.systemController) }
    val lockVm = remember(container) { LockScreenViewModel(container.settingsRepository, container.systemController) }

    val settings by settingsVm.settings.collectAsStateWithLifecycle()
    val toastMsg by settingsVm.toastMessage.collectAsStateWithLifecycle()
    val launcherState by launcherVm.uiState.collectAsStateWithLifecycle()
    val controlState by controlVm.state.collectAsStateWithLifecycle()
    val lockState by lockVm.uiState.collectAsStateWithLifecycle()

    var showControlCenter by remember { mutableStateOf(initialOpenControlCenter) }
    var showPreviewPinPad by remember { mutableStateOf(false) }

    val navigateIsland: (IslandDestination) -> Unit = { dest ->
        when (dest) {
            IslandDestination.HOME -> {
                showControlCenter = false
                navController.navigate(GlassRoutes.LAUNCHER) {
                    popUpTo(GlassRoutes.LAUNCHER) { inclusive = false }
                    launchSingleTop = true
                }
            }
            IslandDestination.CONTROLS -> {
                controlVm.refresh()
                showControlCenter = true
            }
            IslandDestination.STYLE -> {
                showControlCenter = false
                navController.navigate(GlassRoutes.SETTINGS) { launchSingleTop = true }
            }
            IslandDestination.SETUP -> {
                showControlCenter = false
                navController.navigate(GlassRoutes.ONBOARDING) { launchSingleTop = true }
            }
        }
    }

    LaunchedEffect(initialOpenControlCenter) {
        if (initialOpenControlCenter) {
            controlVm.refresh()
            showControlCenter = true
        }
    }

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
        accentColor = settings.resolvedAccentColor,
        blurStrength = settings.blurStrength,
        transparency = settings.glassTransparency,
        cornerRadiusDp = settings.cornerRadiusDp,
        reduceEffects = settings.reduceEffects,
        easyMode = settings.easyMode
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = GlassRoutes.LAUNCHER,
                enterTransition = { fadeIn() + scaleIn(initialScale = 0.96f, animationSpec = FlowMotion.snappySpring()) },
                exitTransition = { fadeOut() + scaleOut(targetScale = 1.02f, animationSpec = FlowMotion.snappySpring()) },
                popEnterTransition = { fadeIn() + scaleIn(initialScale = 0.96f, animationSpec = FlowMotion.snappySpring()) },
                popExitTransition = { fadeOut() + scaleOut(targetScale = 0.95f, animationSpec = FlowMotion.snappySpring()) }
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
                        onSelectWallpaperPreset = settingsVm::setHomeWallpaperPreset,
                        onOpenControlCenter = {
                            controlVm.refresh()
                            showControlCenter = true
                        },
                        onNavigateIsland = navigateIsland,
                        onOpenSettings = { navController.navigate(GlassRoutes.SETTINGS) },
                        onOpenLockPreview = {
                            showPreviewPinPad = false
                            navController.navigate(GlassRoutes.LOCK_PREVIEW)
                        }
                    )
                }

                composable(GlassRoutes.SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        toastMessage = toastMsg,
                        onBack = { navController.popBackStack() },
                        onNavigateIsland = navigateIsland,
                        onOpenOnboarding = { navController.navigate(GlassRoutes.ONBOARDING) },
                        onOpenLockPreview = {
                            showPreviewPinPad = false
                            navController.navigate(GlassRoutes.LOCK_PREVIEW)
                        },
                        onOpenPinSetup = { navController.navigate(GlassRoutes.PIN_SETUP) },
                        onRemoveAppPin = settingsVm::removeAppPin,
                        onBiometricToggle = settingsVm::setBiometricForAppPin,
                        onOpenControlCenter = {
                            controlVm.refresh()
                            showControlCenter = true
                        },
                        onThemeModeChange = settingsVm::setThemeMode,
                        onDynamicColorToggle = settingsVm::setDynamicWallpaperColor,
                        onAccentChange = settingsVm::setAccent,
                        onBlurChange = settingsVm::setBlurStrength,
                        onTransparencyChange = settingsVm::setGlassTransparency,
                        onCornerRadiusChange = settingsVm::setCornerRadius,
                        onReduceEffectsToggle = settingsVm::setReduceEffects,
                        onEasyModeToggle = settingsVm::setEasyMode,
                        onTileDensityChange = settingsVm::setTileDensity,
                        onResetTileOrder = settingsVm::resetTileOrder,
                        onIconShapeChange = settingsVm::setIconShape,
                        onHomeWallpaperPreset = settingsVm::setHomeWallpaperPreset,
                        onHomeCustomWallpaper = { uri -> settingsVm.setHomeCustomWallpaper(context, uri) },
                        onLockWallpaperPreset = settingsVm::setLockWallpaperPreset,
                        onLockCustomWallpaper = settingsVm::setLockCustomWallpaper,
                        onApplySystemLockWallpaper = { settingsVm.applyLockWallpaperToSystem(context) },
                        onLockDepthBlurChange = settingsVm::setLockDepthBlur,
                        onLockClockStyleChange = settingsVm::setLockClockStyle,
                        onLockClockWeightChange = settingsVm::setLockClockWeight,
                        onLockClockColorChange = settingsVm::setLockClockColor,
                        onShowFlowPillToggle = settingsVm::setShowFlowPill,
                        onShowScamTipToggle = settingsVm::setShowScamSafetyTip,
                        onShowSmartSuggestionsToggle = settingsVm::setShowSmartSuggestions,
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
                    if (showPreviewPinPad && settings.appPinEnabled) {
                        GlassPinKeypadScreen(
                            title = "GlassUI PIN",
                            subtitle = "Preview keypad • FLAG_SECURE active",
                            wallpaperId = settings.lockWallpaperId,
                            customWallpaperUri = settings.lockCustomWallpaperUri,
                            biometricEnabled = settings.biometricForAppPin,
                            isSetupMode = false,
                            pinManager = container.pinManager,
                            onAuthenticated = {
                                showPreviewPinPad = false
                                navController.popBackStack()
                            },
                            onCancel = { showPreviewPinPad = false }
                        )
                    } else {
                        LockScreenContent(
                            state = lockState,
                            isPreviewMode = true,
                            onToggleFlashlight = lockVm::toggleFlashlight,
                            onOpenCamera = lockVm::openCamera,
                            onDismissNotification = lockVm::dismissNotification,
                            onClearAll = lockVm::clearAllNotifications,
                            onSwipeUnlock = {
                                if (settings.appPinEnabled) showPreviewPinPad = true
                                else navController.popBackStack()
                            },
                            onMediaPlayPause = lockVm::toggleMediaPlayPause,
                            onMediaNext = lockVm::skipMediaNext,
                            onDismissScamTip = lockVm::hideScamSafetyTip
                        )
                    }
                }

                composable(GlassRoutes.PIN_SETUP) {
                    GlassPinKeypadScreen(
                        title = "Set GlassUI PIN",
                        subtitle = "Choose 4–6 digits (separate from phone PIN)",
                        wallpaperId = settings.homeWallpaperId,
                        customWallpaperUri = settings.homeCustomWallpaperUri,
                        biometricEnabled = false,
                        isSetupMode = true,
                        pinManager = container.pinManager,
                        onPinSaved = settingsVm::showMessage,
                        onAuthenticated = { navController.popBackStack() },
                        onCancel = { navController.popBackStack() }
                    )
                }
            }

            ControlCenterOverlay(
                visible = showControlCenter,
                state = controlState,
                tileDensity = settings.tileDensity,
                tileOrder = settings.tileOrder,
                wallpaperId = settings.homeWallpaperId,
                customWallpaperUri = settings.homeCustomWallpaperUri,
                onTileOrderChange = settingsVm::setTileOrder,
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
