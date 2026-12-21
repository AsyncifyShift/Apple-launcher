package com.example.core.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class GlassThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark Glass"),
    LIGHT("Light Glass")
}

enum class GlassAccent(val label: String, val hex: Long) {
    CYAN("Glacier Cyan", 0xFF38BDF8),
    COBALT("Sapphire", 0xFF3B82F6),
    VIOLET("Prism Violet", 0xFFA78BFA),
    MINT("Seafoam Mint", 0xFF2DD4BF),
    CORAL("Sunset Coral", 0xFFFB7185),
    AMBER("Warm Amber", 0xFFFBBF24);

    val color: Color get() = Color(hex)
}

enum class IconShapeStyle(val label: String) {
    SQUIRCLE("Squircle"),
    ROUNDED("Rounded"),
    CIRCLE("Circle"),
    TEARDROP("Drop")
}

enum class TileLayoutDensity(val label: String, val columns: Int) {
    COMPACT("Compact (4 col)", 4),
    BALANCED("Balanced (2+4)", 2),
    SPACIOUS("Spacious (2 col)", 2)
}

enum class ClockWeightStyle(val label: String, val numericWeight: Int) {
    THIN("Thin", 200),
    LIGHT("Light", 300),
    REGULAR("Regular", 400),
    SEMIBOLD("Semibold", 600),
    BOLD("Bold", 700)
}

enum class WallpaperPreset(
    val id: String,
    val title: String,
    @param:DrawableRes val drawableRes: Int,
    val prefersLightGlass: Boolean
) {
    AURORA("aurora", "Aurora Glass", R.drawable.img_wallpaper_aurora, false),
    PRISM("prism", "Opal Prism", R.drawable.img_wallpaper_prism, true),
    MIDNIGHT("midnight", "Smoked Midnight", R.drawable.img_wallpaper_midnight, false),
    SUNRISE("sunrise", "Amber Arches", R.drawable.img_wallpaper_sunrise, false);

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
    val accent: GlassAccent = GlassAccent.CYAN,
    val blurStrength: Float = 0.72f,
    val cornerRadiusDp: Float = 26f,
    val tileDensity: TileLayoutDensity = TileLayoutDensity.BALANCED,
    val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val homeWallpaperId: String = WallpaperPreset.AURORA.id,
    val homeCustomWallpaperUri: String? = null,
    val lockWallpaperId: String = WallpaperPreset.AURORA.id,
    val lockCustomWallpaperUri: String? = null,
    val lockDepthBlur: Float = 0.25f,
    val lockClockWeight: ClockWeightStyle = ClockWeightStyle.LIGHT,
    val lockClockColorHex: Long = 0xFFFFFFFF,
    val showSecondsOnLock: Boolean = false,
    val launcherEnabled: Boolean = true,
    val controlCenterEnabled: Boolean = true,
    val lockScreenEnabled: Boolean = false,
    val safeModeLockedOff: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val hiddenPackages: Set<String> = emptySet(),
    val dockPackages: List<String> = emptyList(),
    val folders: List<LauncherFolderData> = emptyList(),
    val showBatteryWidget: Boolean = true,
    val showCalendarWidget: Boolean = true,
    val showSearchPill: Boolean = true
)
