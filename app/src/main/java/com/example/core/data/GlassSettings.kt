package com.example.core.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class GlassThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark Luminous"),
    LIGHT("Light Luminous")
}

enum class GlassAccent(val label: String, val hex: Long) {
    SKY("Flow Sky", 0xFF38BDF8),
    AZURE("Deep Azure", 0xFF2563EB),
    IRIS("Luminous Iris", 0xFF7C3AED),
    AURORA("Lagoon Teal", 0xFF14B8A6),
    ROSE("Quartz Rose", 0xFFF43F5E),
    APRICOT("Warm Amber", 0xFFF59E0B),
    EMERALD("Jade Mint", 0xFF10B981);

    val color: Color get() = Color(hex)
}

enum class IconShapeStyle(val label: String) {
    SQUIRCLE("Squircle"),
    ROUNDED("Pill Soft"),
    CIRCLE("Circle"),
    TEARDROP("Droplet")
}

enum class TileLayoutDensity(val label: String, val columns: Int) {
    COMPACT("Compact", 4),
    BALANCED("Bento (2+4)", 2),
    SPACIOUS("Spacious", 2)
}

enum class ClockWeightStyle(val label: String, val numericWeight: Int) {
    THIN("Thin", 200),
    LIGHT("Light", 300),
    REGULAR("Regular", 400),
    SEMIBOLD("Semibold", 600),
    BOLD("Bold", 700)
}

enum class LockClockStyle(val label: String) {
    STACKED("Stacked"),
    OUTLINED("Outlined"),
    BOLD("Bold"),
    MINIMAL("Minimal"),
    DEPTH("Depth")
}

enum class ControlTileId(val label: String) {
    FLASHLIGHT("Flashlight"),
    ROTATION("Rotation"),
    DND("Do Not Disturb"),
    SCREEN_RECORD("Screen Record")
}

enum class WallpaperPreset(
    val id: String,
    val title: String,
    @param:DrawableRes val drawableRes: Int,
    val prefersLightGlass: Boolean,
    val dynamicAccentHex: Long
) {
    AURORA("aurora", "Aurora Flow", R.drawable.img_wallpaper_aurora, false, 0xFF38BDF8),
    PRISM("prism", "Opal Mist", R.drawable.img_wallpaper_prism, true, 0xFF3B82F6),
    MIDNIGHT("midnight", "Smoked Depth", R.drawable.img_wallpaper_midnight, false, 0xFF14B8A6),
    SUNRISE("sunrise", "Quartz Dunes", R.drawable.img_wallpaper_sunrise, false, 0xFFFB7185);

    companion object {
        fun fromId(id: String): WallpaperPreset = entries.firstOrNull { it.id == id } ?: AURORA
    }
}

data class LauncherFolderData(
    val id: String,
    val name: String,
    val packageNames: List<String>
)

data class GlassSettings(
    val themeMode: GlassThemeMode = GlassThemeMode.DARK,
    val accent: GlassAccent = GlassAccent.SKY,
    val dynamicWallpaperColor: Boolean = true,
    val dynamicColorHex: Long? = null,
    val blurStrength: Float = 0.78f,
    val glassTransparency: Float = 0.55f,
    val cornerRadiusDp: Float = 30f,
    val reduceEffects: Boolean = false,
    val easyMode: Boolean = false,
    val tileDensity: TileLayoutDensity = TileLayoutDensity.BALANCED,
    val tileOrder: List<ControlTileId> = ControlTileId.entries,
    val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val homeWallpaperId: String = WallpaperPreset.AURORA.id,
    val homeCustomWallpaperUri: String? = null,
    val lockWallpaperId: String = WallpaperPreset.AURORA.id,
    val lockCustomWallpaperUri: String? = null,
    val lockDepthBlur: Float = 0.22f,
    val lockClockStyle: LockClockStyle = LockClockStyle.STACKED,
    val lockClockWeight: ClockWeightStyle = ClockWeightStyle.LIGHT,
    val lockClockColorHex: Long = 0xFFFFFFFF,
    val showSecondsOnLock: Boolean = false,
    val showFlowPill: Boolean = true,
    val showScamSafetyTip: Boolean = true,
    val showSmartSuggestions: Boolean = true,
    val launcherEnabled: Boolean = true,
    val controlCenterEnabled: Boolean = true,
    val lockScreenEnabled: Boolean = false,
    val safeModeLockedOff: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val appPinEnabled: Boolean = false,
    val biometricForAppPin: Boolean = true,
    val hiddenPackages: Set<String> = emptySet(),
    val dockPackages: List<String> = emptyList(),
    val folders: List<LauncherFolderData> = emptyList(),
    val showBatteryWidget: Boolean = true,
    val showCalendarWidget: Boolean = true,
    val showSearchPill: Boolean = true
) {
    val resolvedAccentColor: Color
        get() = if (dynamicWallpaperColor) {
            Color(dynamicColorHex ?: WallpaperPreset.fromId(homeWallpaperId).dynamicAccentHex)
        } else {
            accent.color
        }
}
