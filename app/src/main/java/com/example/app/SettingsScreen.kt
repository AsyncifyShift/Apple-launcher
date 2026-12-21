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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.data.ClockWeightStyle
import com.example.core.data.GlassAccent
import com.example.core.data.GlassModule
import com.example.core.data.GlassSettings
import com.example.core.data.GlassThemeMode
import com.example.core.data.IconShapeStyle
import com.example.core.data.TileLayoutDensity
import com.example.core.data.WallpaperPreset
import com.example.core.ui.GlassCard
import com.example.core.ui.GlassSectionTitle
import com.example.core.ui.WallpaperBackground
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.SignalActiveAmber
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: GlassSettings,
    toastMessage: String?,
    onBack: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onOpenLockPreview: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onThemeModeChange: (GlassThemeMode) -> Unit,
    onAccentChange: (GlassAccent) -> Unit,
    onBlurChange: (Float) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onTileDensityChange: (TileLayoutDensity) -> Unit,
    onIconShapeChange: (IconShapeStyle) -> Unit,
    onHomeWallpaperPreset: (WallpaperPreset) -> Unit,
    onHomeCustomWallpaper: (android.net.Uri) -> Unit,
    onLockWallpaperPreset: (WallpaperPreset) -> Unit,
    onLockCustomWallpaper: (android.net.Uri) -> Unit,
    onApplySystemLockWallpaper: () -> Unit,
    onLockDepthBlurChange: (Float) -> Unit,
    onLockClockWeightChange: (ClockWeightStyle) -> Unit,
    onLockClockColorChange: (Long) -> Unit,
    onModuleToggle: (GlassModule, Boolean) -> Unit,
    onWidgetToggle: (Boolean?, Boolean?, Boolean?) -> Unit,
    onUnhidePackage: (String) -> Unit,
    onClearSafeMode: () -> Unit,
    onClearToast: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    var showOemTips by remember { mutableStateOf(false) }

    val homePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onHomeCustomWallpaper(uri)
        }
    }

    val lockPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onLockCustomWallpaper(uri)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackground(
            presetId = settings.homeWallpaperId,
            customUri = settings.homeCustomWallpaperUri,
            blurStrength = 0.52f,
            scrimAlpha = if (palette.isDark) 0.42f else 0.28f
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
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = palette.contentPrimary
                    )
                }
                Text(
                    text = "GlassUI Studio",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.contentPrimary
                )
                IconButton(onClick = onOpenControlCenter) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = stringResource(R.string.cd_open_control_center),
                        tint = palette.contentPrimary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!toastMessage.isNullOrBlank()) {
                    GlassCard(elevated = true, contentPadding = 12.dp, onClick = onClearToast) {
                        Text(
                            text = toastMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.accentColor
                        )
                    }
                }

                // Safe-mode alert banner if activated
                if (settings.safeModeLockedOff) {
                    GlassCard(elevated = true, contentPadding = 14.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Safe-Mode Escape Active",
                                style = MaterialTheme.typography.titleSmall,
                                color = SignalActiveAmber
                            )
                            Text(
                                text = "Custom Lock Screen was disabled via volume-button escape or settings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.contentSecondary
                            )
                            TextButton(onClick = onClearSafeMode) {
                                Text("Reset Safe Mode", color = tokens.accentColor)
                            }
                        }
                    }
                }

                // Quick Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCard(
                        onClick = onOpenOnboarding,
                        elevated = true,
                        modifier = Modifier.weight(1f),
                        contentPadding = 12.dp
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = tokens.accentColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Permissions", style = MaterialTheme.typography.labelLarge, color = palette.contentPrimary)
                        }
                    }
                    GlassCard(
                        onClick = onOpenLockPreview,
                        elevated = true,
                        modifier = Modifier.weight(1f),
                        contentPadding = 12.dp
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = tokens.accentColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Lock Preview", style = MaterialTheme.typography.labelLarge, color = palette.contentPrimary)
                        }
                    }
                }

                // Modules Enable/Disable
                GlassSectionTitle("Modules")
                GlassCard(elevated = true, contentPadding = 14.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModuleSwitchRow(
                            title = "Launcher Home",
                            subtitle = "Grid, dock, folders, search, widgets",
                            checked = settings.launcherEnabled,
                            onCheckedChange = { onModuleToggle(GlassModule.LAUNCHER, it) }
                        )
                        ModuleSwitchRow(
                            title = "Control Center Overlay",
                            subtitle = "Global top-right swipe panel",
                            checked = settings.controlCenterEnabled,
                            onCheckedChange = { onModuleToggle(GlassModule.CONTROL_CENTER, it) }
                        )
                        ModuleSwitchRow(
                            title = "Custom Lock Screen",
                            subtitle = "Shows over secure system keyguard",
                            checked = settings.lockScreenEnabled,
                            onCheckedChange = { onModuleToggle(GlassModule.LOCK_SCREEN, it) }
                        )
                    }
                }

                // Glass Appearance
                GlassSectionTitle("Glass Appearance")
                GlassCard(elevated = true, contentPadding = 14.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Theme Mode", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    label = { Text(mode.label) }
                                )
                            }
                        }

                        Text("Accent Tint", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            GlassAccent.entries.forEach { accent ->
                                val selected = settings.accent == accent
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(accent.color)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) Color.White else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { onAccentChange(accent) }
                                )
                            }
                        }

                        SliderRow(
                            title = "Blur Strength",
                            valueText = "${(settings.blurStrength * 100).roundToInt()}%",
                            value = settings.blurStrength,
                            range = 0f..1f,
                            onValueChange = onBlurChange
                        )

                        SliderRow(
                            title = "Corner Radius",
                            valueText = "${settings.cornerRadiusDp.roundToInt()} dp",
                            value = settings.cornerRadiusDp,
                            range = 12f..36f,
                            onValueChange = onCornerRadiusChange
                        )
                    }
                }

                // Control Center & Launcher Layout
                GlassSectionTitle("Layout & Icons")
                GlassCard(elevated = true, contentPadding = 14.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Control Center Tile Layout", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TileLayoutDensity.entries.forEach { density ->
                                FilterChip(
                                    selected = settings.tileDensity == density,
                                    onClick = { onTileDensityChange(density) },
                                    label = { Text(density.label) }
                                )
                            }
                        }

                        Text("Themed Icon Shape", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconShapeStyle.entries.forEach { shape ->
                                FilterChip(
                                    selected = settings.iconShape == shape,
                                    onClick = { onIconShapeChange(shape) },
                                    label = { Text(shape.label) }
                                )
                            }
                        }

                        ModuleSwitchRow(
                            title = "Battery Ring Widget",
                            subtitle = "Live battery arc on Home",
                            checked = settings.showBatteryWidget,
                            onCheckedChange = { onWidgetToggle(it, null, null) }
                        )
                        ModuleSwitchRow(
                            title = "Calendar Widget",
                            subtitle = "Date card on Home",
                            checked = settings.showCalendarWidget,
                            onCheckedChange = { onWidgetToggle(null, it, null) }
                        )
                        ModuleSwitchRow(
                            title = "Search Pill",
                            subtitle = "Quick app search above dock",
                            checked = settings.showSearchPill,
                            onCheckedChange = { onWidgetToggle(null, null, it) }
                        )
                    }
                }

                // Home Wallpaper
                GlassSectionTitle("Home Wallpaper")
                GlassCard(elevated = true, contentPadding = 14.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        WallpaperPresetStrip(
                            selectedId = settings.homeWallpaperId,
                            hasCustom = settings.homeCustomWallpaperUri != null,
                            onSelect = onHomeWallpaperPreset
                        )
                        TextButton(
                            onClick = {
                                homePhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Choose Photo for Home", color = tokens.accentColor)
                        }
                    }
                }

                // Lock Screen Styling
                GlassSectionTitle("Lock Screen Style")
                GlassCard(elevated = true, contentPadding = 14.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        WallpaperPresetStrip(
                            selectedId = settings.lockWallpaperId,
                            hasCustom = settings.lockCustomWallpaperUri != null,
                            onSelect = onLockWallpaperPreset
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = {
                                    lockPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            ) {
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

                        SliderRow(
                            title = "Depth / Blur Effect",
                            valueText = "${(settings.lockDepthBlur * 100).roundToInt()}%",
                            value = settings.lockDepthBlur,
                            range = 0f..1f,
                            onValueChange = onLockDepthBlurChange
                        )

                        Text("Clock Font Weight", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClockWeightStyle.entries.forEach { weight ->
                                FilterChip(
                                    selected = settings.lockClockWeight == weight,
                                    onClick = { onLockClockWeightChange(weight) },
                                    label = { Text(weight.label) }
                                )
                            }
                        }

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
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) tokens.accentColor else Color.White.copy(alpha = 0.4f),
                                            shape = CircleShape
                                        )
                                        .clickable { onLockClockColorChange(hex) }
                                )
                            }
                        }
                    }
                }

                // Hidden Apps
                if (settings.hiddenPackages.isNotEmpty()) {
                    GlassSectionTitle("Hidden Apps")
                    GlassCard(elevated = true, contentPadding = 14.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            settings.hiddenPackages.forEach { pkg ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = pkg.substringAfterLast('.'),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.contentPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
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

                // Reliability & OEM Guide
                GlassCard(
                    onClick = { showOemTips = true },
                    elevated = true,
                    contentPadding = 14.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BatteryAlert, contentDescription = null, tint = tokens.accentColor)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Brand Battery Optimization Tips", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                            Text("Keep gestures active on Xiaomi, Samsung, Huawei & Oppo", style = MaterialTheme.typography.bodyMedium, color = palette.contentSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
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
    val palette = LocalGlassTokens.current.palette
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
            Text(text = valueText, style = MaterialTheme.typography.labelLarge, color = LocalGlassTokens.current.accentColor)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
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
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSelect(preset) }
            ) {
                Image(
                    painter = painterResource(preset.drawableRes),
                    contentDescription = preset.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(72.dp)
                        .height(112.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) accent else palette.surfaceBorderBottom,
                            shape = RoundedCornerShape(16.dp)
                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = preset.title.substringBefore(' '),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.contentPrimary
                )
            }
        }
    }
}
