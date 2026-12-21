package com.example.app

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.data.ClockWeightStyle
import com.example.core.data.GlassAccent
import com.example.core.data.GlassModule
import com.example.core.data.GlassSettings
import com.example.core.data.GlassThemeMode
import com.example.core.data.IconShapeStyle
import com.example.core.data.LockClockStyle
import com.example.core.data.TileLayoutDensity
import com.example.core.data.WallpaperPreset
import com.example.core.ui.FloatingIslandNavBar
import com.example.core.ui.GlassCard
import com.example.core.ui.GlassCircleButton
import com.example.core.ui.GlassSectionTitle
import com.example.core.ui.IslandDestination
import com.example.core.ui.LuminousMeshGradient
import com.example.core.ui.WallpaperBackground
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.SignalActiveAmber
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: GlassSettings,
    toastMessage: String?,
    onBack: () -> Unit,
    onNavigateIsland: (IslandDestination) -> Unit,
    onOpenOnboarding: () -> Unit,
    onOpenLockPreview: () -> Unit,
    onOpenPinSetup: () -> Unit,
    onRemoveAppPin: () -> Unit,
    onBiometricToggle: (Boolean) -> Unit,
    onOpenControlCenter: () -> Unit,
    onThemeModeChange: (GlassThemeMode) -> Unit,
    onDynamicColorToggle: (Boolean) -> Unit,
    onAccentChange: (GlassAccent) -> Unit,
    onBlurChange: (Float) -> Unit,
    onTransparencyChange: (Float) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onReduceEffectsToggle: (Boolean) -> Unit,
    onEasyModeToggle: (Boolean) -> Unit,
    onTileDensityChange: (TileLayoutDensity) -> Unit,
    onResetTileOrder: () -> Unit,
    onIconShapeChange: (IconShapeStyle) -> Unit,
    onHomeWallpaperPreset: (WallpaperPreset) -> Unit,
    onHomeCustomWallpaper: (android.net.Uri) -> Unit,
    onLockWallpaperPreset: (WallpaperPreset) -> Unit,
    onLockCustomWallpaper: (android.net.Uri) -> Unit,
    onApplySystemLockWallpaper: () -> Unit,
    onLockDepthBlurChange: (Float) -> Unit,
    onLockClockStyleChange: (LockClockStyle) -> Unit,
    onLockClockWeightChange: (ClockWeightStyle) -> Unit,
    onLockClockColorChange: (Long) -> Unit,
    onShowFlowPillToggle: (Boolean) -> Unit,
    onShowScamTipToggle: (Boolean) -> Unit,
    onShowSmartSuggestionsToggle: (Boolean) -> Unit,
    onModuleToggle: (GlassModule, Boolean) -> Unit,
    onWidgetToggle: (Boolean?, Boolean?, Boolean?) -> Unit,
    onUnhidePackage: (String) -> Unit,
    onClearSafeMode: () -> Unit,
    onClearToast: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val cardRadius = tokens.cornerRadius.coerceAtLeast(28.dp)
    var showOemTips by remember { mutableStateOf(false) }

    val homePhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            onHomeCustomWallpaper(uri)
        }
    }
    val lockPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            onLockCustomWallpaper(uri)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Real-time blurred colorful wallpaper + mesh gradient driven directly by Settings blurStrength
        WallpaperBackground(
            presetId = settings.homeWallpaperId,
            customUri = settings.homeCustomWallpaperUri,
            blurStrength = if (settings.reduceEffects) 0f else settings.blurStrength,
            scrimAlpha = if (palette.isDark) 0.22f else 0.12f,
            meshOverlayAlpha = 0.34f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GlassCircleButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    size = 48.dp,
                    tag = "settings_back_button",
                    onClick = onBack
                )
                Text(
                    text = "GlassUI Studio",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = palette.contentPrimary
                )
                GlassCircleButton(
                    icon = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.cd_open_control_center),
                    size = 48.dp,
                    onClick = onOpenControlCenter
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!toastMessage.isNullOrBlank()) {
                    GlassCard(elevated = true, cornerRadius = cardRadius, contentPadding = 12.dp, onClick = onClearToast) {
                        Text(text = toastMessage, style = MaterialTheme.typography.bodyMedium, color = tokens.accentColor)
                    }
                }

                // Live Interactive Preview over vivid colorful orbs so glass alpha/border/shadow/blur shine immediately
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                        .clip(RoundedCornerShape(cardRadius))
                        .border(1.dp, palette.surfaceBorderTop, RoundedCornerShape(cardRadius))
                ) {
                    LuminousMeshGradient(
                        presetId = settings.homeWallpaperId,
                        isDark = palette.isDark,
                        alpha = 1f
                    )
                    GlassCard(
                        elevated = true,
                        activeGlow = true,
                        cornerRadius = cardRadius,
                        contentPadding = 16.dp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "LIVE GLASS PREVIEW • ${settings.lockClockStyle.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.contentSecondary
                            )
                            val basePreview = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = InterFontFamily,
                                fontSize = 46.sp,
                                fontWeight = FontWeight(settings.lockClockWeight.numericWeight)
                            )
                            val previewStyle = if (settings.lockClockStyle == LockClockStyle.OUTLINED) {
                                basePreview.copy(drawStyle = Stroke(width = 3f))
                            } else basePreview
                            Text("10:42", style = previewStyle, color = Color(settings.lockClockColorHex))
                            Text(
                                text = "Blur ${(settings.blurStrength * 100).roundToInt()}%  •  Alpha ${((1f - settings.glassTransparency) * 100).roundToInt()}%  •  ${settings.cornerRadiusDp.roundToInt()}dp",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.accentColor
                            )
                        }
                    }
                }

                if (settings.safeModeLockedOff) {
                    GlassCard(elevated = true, cornerRadius = cardRadius, contentPadding = 14.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Safe-Mode Escape Active", style = MaterialTheme.typography.titleSmall, color = SignalActiveAmber)
                            Text("Custom Lock Screen was disabled via volume-button escape or settings.", style = MaterialTheme.typography.bodyMedium, color = palette.contentSecondary)
                            TextButton(onClick = onClearSafeMode) { Text("Reset Safe Mode", color = tokens.accentColor) }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassCard(onClick = onOpenOnboarding, elevated = true, cornerRadius = cardRadius, modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = tokens.accentColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Permissions", style = MaterialTheme.typography.labelLarge, color = palette.contentPrimary)
                        }
                    }
                    GlassCard(onClick = onOpenLockPreview, elevated = true, cornerRadius = cardRadius, modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = tokens.accentColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Lock Preview", style = MaterialTheme.typography.labelLarge, color = palette.contentPrimary)
                        }
                    }
                }

                // Luminous Surface & Performance
                GlassSectionTitle("Luminous Glass & Motion")
                GlassCard(elevated = true, cornerRadius = cardRadius, contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Theme Mode", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassThemeMode.entries.forEach { mode ->
                                FilterChip(selected = settings.themeMode == mode, onClick = { onThemeModeChange(mode) }, label = { Text(mode.label) })
                            }
                        }

                        ModuleSwitchRow(
                            title = "Wallpaper Dynamic Color",
                            subtitle = "Derives luminous accent tint from wallpaper",
                            checked = settings.dynamicWallpaperColor,
                            onCheckedChange = onDynamicColorToggle
                        )

                        Text("Manual Accent Tint", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassAccent.entries.forEach { accent ->
                                val selected = !settings.dynamicWallpaperColor && settings.accent == accent
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(accent.color)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                            shape = CircleShape
                                        )
                                        .clickable { onAccentChange(accent) }
                                )
                            }
                        }

                        SliderRow("Blur Strength", "${(settings.blurStrength * 100).roundToInt()}%", settings.blurStrength, 0f..1f, onBlurChange)
                        SliderRow("Glass Transparency", "${(settings.glassTransparency * 100).roundToInt()}%", settings.glassTransparency, 0.15f..0.9f, onTransparencyChange)
                        SliderRow("Corner Radius", "${settings.cornerRadiusDp.roundToInt()} dp", settings.cornerRadiusDp, 28f..36f, onCornerRadiusChange)

                        ModuleSwitchRow(
                            title = "Reduce Effects",
                            subtitle = "Uses opaque tinted glass & skips blur/shadows",
                            checked = settings.reduceEffects,
                            onCheckedChange = onReduceEffectsToggle
                        )
                        ModuleSwitchRow(
                            title = "Easy Mode",
                            subtitle = "Larger text, icons, and keypad buttons",
                            checked = settings.easyMode,
                            onCheckedChange = onEasyModeToggle
                        )
                    }
                }

                // Secondary App PIN Layer
                GlassSectionTitle("GlassUI PIN (Optional Extra Layer)")
                GlassCard(elevated = true, cornerRadius = cardRadius, contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "This never reads, checks, or replaces your real Android PIN. After entering your GlassUI PIN, Android's own PIN or biometric keyguard is still required.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.contentSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = onOpenPinSetup, modifier = Modifier.testTag("settings_setup_pin_button")) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (settings.appPinEnabled) "Change GlassUI PIN" else "Set GlassUI PIN", color = tokens.accentColor)
                            }
                            if (settings.appPinEnabled) {
                                TextButton(onClick = onRemoveAppPin) {
                                    Text("Disable", color = SignalActiveAmber)
                                }
                            }
                        }
                        if (settings.appPinEnabled) {
                            ModuleSwitchRow(
                                title = "Biometric Shortcut",
                                subtitle = "Allow BiometricPrompt for the GlassUI layer",
                                checked = settings.biometricForAppPin,
                                onCheckedChange = onBiometricToggle
                            )
                        }
                    }
                }

                // Lock Screen Clock & Flow Pill
                GlassSectionTitle("Lock Screen Style")
                GlassCard(elevated = true, cornerRadius = cardRadius, contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        WallpaperPresetStrip(settings.lockWallpaperId, settings.lockCustomWallpaperUri != null, onLockWallpaperPreset)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { lockPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Pick Photo", color = tokens.accentColor)
                            }
                            TextButton(onClick = onApplySystemLockWallpaper) {
                                Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Apply to System", color = tokens.accentColor)
                            }
                        }
                        Text("Clock Style", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LockClockStyle.entries.forEach { style ->
                                FilterChip(selected = settings.lockClockStyle == style, onClick = { onLockClockStyleChange(style) }, label = { Text(style.label) })
                            }
                        }
                        Text("Clock Font Weight", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ClockWeightStyle.entries.forEach { weight ->
                                FilterChip(selected = settings.lockClockWeight == weight, onClick = { onLockClockWeightChange(weight) }, label = { Text(weight.label) })
                            }
                        }
                        SliderRow("Depth / Blur Effect", "${(settings.lockDepthBlur * 100).roundToInt()}%", settings.lockDepthBlur, 0f..1f, onLockDepthBlurChange)
                        Text("Clock Color", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        val clockPalette = listOf(0xFFFFFFFFL, 0xFF38BDF8L, 0xFFA78BFAL, 0xFFFDE68AL, 0xFFFDA4AFL, 0xFF6EE7B7L)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            clockPalette.forEach { hex ->
                                val selected = settings.lockClockColorHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(if (selected) 3.dp else 1.dp, if (selected) tokens.accentColor else Color.White.copy(alpha = 0.4f), CircleShape)
                                        .clickable { onLockClockColorChange(hex) }
                                )
                            }
                        }
                        ModuleSwitchRow("Flow Pill", "Live media & alert pill at top of lock screen", settings.showFlowPill, onShowFlowPillToggle)
                        ModuleSwitchRow("Scam-Safety Tip Card", "Static awareness tip (no call monitoring)", settings.showScamSafetyTip, onShowScamTipToggle)
                    }
                }

                // Modules & Launcher Layout
                GlassSectionTitle("Modules & Bento Layout")
                GlassCard(elevated = true, cornerRadius = cardRadius, contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModuleSwitchRow("Launcher Home", "Grid, dock, folders, search, widgets", settings.launcherEnabled) { onModuleToggle(GlassModule.LAUNCHER, it) }
                        ModuleSwitchRow("Control Center Overlay", "Top-right swipe bento panel", settings.controlCenterEnabled) { onModuleToggle(GlassModule.CONTROL_CENTER, it) }
                        ModuleSwitchRow("Custom Lock Screen", "Shows over secure system keyguard", settings.lockScreenEnabled) { onModuleToggle(GlassModule.LOCK_SCREEN, it) }
                        Text("Control Center Layout", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TileLayoutDensity.entries.forEach { density ->
                                FilterChip(selected = settings.tileDensity == density, onClick = { onTileDensityChange(density) }, label = { Text(density.label) })
                            }
                        }
                        TextButton(onClick = onResetTileOrder) { Text("Reset Bento Tile Order", color = tokens.accentColor) }
                        Text("Icon Shape", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconShapeStyle.entries.forEach { shape ->
                                FilterChip(selected = settings.iconShape == shape, onClick = { onIconShapeChange(shape) }, label = { Text(shape.label) })
                            }
                        }
                        ModuleSwitchRow("Pinned Quick Picks", "Shows pinned & next apps on Home", settings.showSmartSuggestions, onShowSmartSuggestionsToggle)
                        ModuleSwitchRow("Battery Ring Widget", "Live battery arc on Home", settings.showBatteryWidget) { onWidgetToggle(it, null, null) }
                        ModuleSwitchRow("Calendar Widget", "Date card on Home", settings.showCalendarWidget) { onWidgetToggle(null, it, null) }
                        ModuleSwitchRow("Search Pill", "Quick app search above dock", settings.showSearchPill) { onWidgetToggle(null, null, it) }
                    }
                }

                // Home Wallpaper
                GlassSectionTitle("Home Wallpaper")
                GlassCard(elevated = true, cornerRadius = cardRadius, contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        WallpaperPresetStrip(settings.homeWallpaperId, settings.homeCustomWallpaperUri != null, onHomeWallpaperPreset)
                        TextButton(onClick = { homePhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Choose Photo for Home", color = tokens.accentColor)
                        }
                    }
                }

                if (settings.hiddenPackages.isNotEmpty()) {
                    GlassSectionTitle("Hidden Apps")
                    GlassCard(elevated = true, cornerRadius = cardRadius, contentPadding = 16.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            settings.hiddenPackages.forEach { pkg ->
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(pkg.substringAfterLast('.'), style = MaterialTheme.typography.bodyMedium, color = palette.contentPrimary, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { onUnhidePackage(pkg) }) {
                                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Restore", color = tokens.accentColor)
                                    }
                                }
                            }
                        }
                    }
                }

                GlassCard(onClick = { showOemTips = true }, elevated = true, cornerRadius = cardRadius, contentPadding = 16.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BatteryAlert, contentDescription = null, tint = tokens.accentColor)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Brand Battery Optimization Tips", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                            Text("Keep gestures active on Xiaomi, Samsung, Huawei & Oppo", style = MaterialTheme.typography.bodyMedium, color = palette.contentSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                FloatingIslandNavBar(
                    currentRoute = IslandDestination.STYLE.route,
                    isControlCenterOpen = false,
                    onSelect = onNavigateIsland
                )
            }
        }
    }

    if (showOemTips) {
        OemBatteryTipsDialog(onDismiss = { showOemTips = false })
    }
}

@Composable
private fun ModuleSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalGlassTokens.current.palette
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.contentSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SliderRow(
    title: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
            Text(text = valueText, style = MaterialTheme.typography.labelLarge, color = tokens.accentColor)
        }
        Slider(
            value = value.coerceIn(range),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = tokens.accentColor,
                inactiveTrackColor = palette.sliderTrack
            )
        )
    }
}

@Composable
private fun WallpaperPresetStrip(
    selectedId: String,
    hasCustom: Boolean,
    onSelect: (WallpaperPreset) -> Unit
) {
    val accent = LocalGlassTokens.current.accentColor
    val palette = LocalGlassTokens.current.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        WallpaperPreset.entries.forEach { preset ->
            val selected = !hasCustom && selectedId == preset.id
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onSelect(preset) }) {
                Image(
                    painter = painterResource(preset.drawableRes),
                    contentDescription = preset.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(72.dp)
                        .height(112.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(if (selected) 2.5.dp else 1.dp, if (selected) accent else palette.surfaceBorderBottom, RoundedCornerShape(18.dp))
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = preset.title.substringBefore(' '), style = MaterialTheme.typography.labelSmall, color = palette.contentPrimary)
            }
        }
    }
}
