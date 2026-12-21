package com.example.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.glassDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "glass_ui_settings"
)

interface SettingsStore {
    val settings: Flow<GlassSettings>
    suspend fun updateThemeMode(mode: GlassThemeMode)
    suspend fun updateAccent(accent: GlassAccent)
    suspend fun updateBlurStrength(value: Float)
    suspend fun updateCornerRadius(value: Float)
    suspend fun updateTileDensity(density: TileLayoutDensity)
    suspend fun updateIconShape(shape: IconShapeStyle)
    suspend fun updateHomeWallpaper(presetId: String, customUri: String? = null)
    suspend fun updateLockWallpaper(presetId: String, customUri: String? = null)
    suspend fun updateLockDepthBlur(value: Float)
    suspend fun updateLockClockWeight(weight: ClockWeightStyle)
    suspend fun updateLockClockColor(colorHex: Long)
    suspend fun setModuleEnabled(module: GlassModule, enabled: Boolean)
    suspend fun triggerSafeModeEscape()
    suspend fun clearSafeMode()
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun toggleHiddenPackage(packageName: String)
    suspend fun setDockPackages(packages: List<String>)
    suspend fun saveFolders(folders: List<LauncherFolderData>)
    suspend fun setWidgetVisibility(battery: Boolean? = null, calendar: Boolean? = null, search: Boolean? = null)
}

enum class GlassModule {
    LAUNCHER,
    CONTROL_CENTER,
    LOCK_SCREEN
}

class SettingsRepository(private val context: Context) : SettingsStore {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent")
        val BLUR_STRENGTH = floatPreferencesKey("blur_strength")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")
        val TILE_DENSITY = stringPreferencesKey("tile_density")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val HOME_WALLPAPER_ID = stringPreferencesKey("home_wallpaper_id")
        val HOME_WALLPAPER_URI = stringPreferencesKey("home_wallpaper_uri")
        val LOCK_WALLPAPER_ID = stringPreferencesKey("lock_wallpaper_id")
        val LOCK_WALLPAPER_URI = stringPreferencesKey("lock_wallpaper_uri")
        val LOCK_DEPTH_BLUR = floatPreferencesKey("lock_depth_blur")
        val LOCK_CLOCK_WEIGHT = stringPreferencesKey("lock_clock_weight")
        val LOCK_CLOCK_COLOR = longPreferencesKey("lock_clock_color")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val LAUNCHER_ENABLED = booleanPreferencesKey("launcher_enabled")
        val CONTROL_CENTER_ENABLED = booleanPreferencesKey("control_center_enabled")
        val LOCK_SCREEN_ENABLED = booleanPreferencesKey("lock_screen_enabled")
        val SAFE_MODE = booleanPreferencesKey("safe_mode_locked_off")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val DOCK_PACKAGES = stringPreferencesKey("dock_packages")
        val FOLDERS_ENCODED = stringPreferencesKey("folders_encoded")
        val SHOW_BATTERY_WIDGET = booleanPreferencesKey("show_battery_widget")
        val SHOW_CALENDAR_WIDGET = booleanPreferencesKey("show_calendar_widget")
        val SHOW_SEARCH_PILL = booleanPreferencesKey("show_search_pill")
    }

    override val settings: Flow<GlassSettings> = context.glassDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs -> prefs.toGlassSettings() }

    private fun Preferences.toGlassSettings(): GlassSettings {
        val themeMode = this[Keys.THEME_MODE]?.let { name ->
            GlassThemeMode.entries.firstOrNull { it.name == name }
        } ?: GlassThemeMode.DARK

        val accent = this[Keys.ACCENT]?.let { name ->
            GlassAccent.entries.firstOrNull { it.name == name }
        } ?: GlassAccent.CYAN

        val tileDensity = this[Keys.TILE_DENSITY]?.let { name ->
            TileLayoutDensity.entries.firstOrNull { it.name == name }
        } ?: TileLayoutDensity.BALANCED

        val iconShape = this[Keys.ICON_SHAPE]?.let { name ->
            IconShapeStyle.entries.firstOrNull { it.name == name }
        } ?: IconShapeStyle.SQUIRCLE

        val clockWeight = this[Keys.LOCK_CLOCK_WEIGHT]?.let { name ->
            ClockWeightStyle.entries.firstOrNull { it.name == name }
        } ?: ClockWeightStyle.LIGHT

        val dockList = this[Keys.DOCK_PACKAGES]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()

        val folders = decodeFolders(this[Keys.FOLDERS_ENCODED].orEmpty())

        return GlassSettings(
            themeMode = themeMode,
            accent = accent,
            blurStrength = this[Keys.BLUR_STRENGTH] ?: 0.72f,
            cornerRadiusDp = this[Keys.CORNER_RADIUS] ?: 26f,
            tileDensity = tileDensity,
            iconShape = iconShape,
            homeWallpaperId = this[Keys.HOME_WALLPAPER_ID] ?: WallpaperPreset.AURORA.id,
            homeCustomWallpaperUri = this[Keys.HOME_WALLPAPER_URI]?.takeIf { it.isNotBlank() },
            lockWallpaperId = this[Keys.LOCK_WALLPAPER_ID] ?: WallpaperPreset.AURORA.id,
            lockCustomWallpaperUri = this[Keys.LOCK_WALLPAPER_URI]?.takeIf { it.isNotBlank() },
            lockDepthBlur = this[Keys.LOCK_DEPTH_BLUR] ?: 0.25f,
            lockClockWeight = clockWeight,
            lockClockColorHex = this[Keys.LOCK_CLOCK_COLOR] ?: 0xFFFFFFFF,
            showSecondsOnLock = this[Keys.SHOW_SECONDS] ?: false,
            launcherEnabled = this[Keys.LAUNCHER_ENABLED] ?: true,
            controlCenterEnabled = this[Keys.CONTROL_CENTER_ENABLED] ?: true,
            lockScreenEnabled = this[Keys.LOCK_SCREEN_ENABLED] ?: false,
            safeModeLockedOff = this[Keys.SAFE_MODE] ?: false,
            onboardingCompleted = this[Keys.ONBOARDING_COMPLETED] ?: false,
            hiddenPackages = this[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            dockPackages = dockList,
            folders = folders,
            showBatteryWidget = this[Keys.SHOW_BATTERY_WIDGET] ?: true,
            showCalendarWidget = this[Keys.SHOW_CALENDAR_WIDGET] ?: true,
            showSearchPill = this[Keys.SHOW_SEARCH_PILL] ?: true
        )
    }

    override suspend fun updateThemeMode(mode: GlassThemeMode) {
        context.glassDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun updateAccent(accent: GlassAccent) {
        context.glassDataStore.edit { it[Keys.ACCENT] = accent.name }
    }

    override suspend fun updateBlurStrength(value: Float) {
        context.glassDataStore.edit { it[Keys.BLUR_STRENGTH] = value.coerceIn(0f, 1f) }
    }

    override suspend fun updateCornerRadius(value: Float) {
        context.glassDataStore.edit { it[Keys.CORNER_RADIUS] = value.coerceIn(12f, 36f) }
    }

    override suspend fun updateTileDensity(density: TileLayoutDensity) {
        context.glassDataStore.edit { it[Keys.TILE_DENSITY] = density.name }
    }

    override suspend fun updateIconShape(shape: IconShapeStyle) {
        context.glassDataStore.edit { it[Keys.ICON_SHAPE] = shape.name }
    }

    override suspend fun updateHomeWallpaper(presetId: String, customUri: String?) {
        context.glassDataStore.edit {
            it[Keys.HOME_WALLPAPER_ID] = presetId
            if (customUri == null) it.remove(Keys.HOME_WALLPAPER_URI) else it[Keys.HOME_WALLPAPER_URI] = customUri
        }
    }

    override suspend fun updateLockWallpaper(presetId: String, customUri: String?) {
        context.glassDataStore.edit {
            it[Keys.LOCK_WALLPAPER_ID] = presetId
            if (customUri == null) it.remove(Keys.LOCK_WALLPAPER_URI) else it[Keys.LOCK_WALLPAPER_URI] = customUri
        }
    }

    override suspend fun updateLockDepthBlur(value: Float) {
        context.glassDataStore.edit { it[Keys.LOCK_DEPTH_BLUR] = value.coerceIn(0f, 1f) }
    }

    override suspend fun updateLockClockWeight(weight: ClockWeightStyle) {
        context.glassDataStore.edit { it[Keys.LOCK_CLOCK_WEIGHT] = weight.name }
    }

    override suspend fun updateLockClockColor(colorHex: Long) {
        context.glassDataStore.edit { it[Keys.LOCK_CLOCK_COLOR] = colorHex }
    }

    override suspend fun setModuleEnabled(module: GlassModule, enabled: Boolean) {
        context.glassDataStore.edit { prefs ->
            when (module) {
                GlassModule.LAUNCHER -> prefs[Keys.LAUNCHER_ENABLED] = enabled
                GlassModule.CONTROL_CENTER -> prefs[Keys.CONTROL_CENTER_ENABLED] = enabled
                GlassModule.LOCK_SCREEN -> {
                    prefs[Keys.LOCK_SCREEN_ENABLED] = enabled
                    if (enabled) prefs[Keys.SAFE_MODE] = false
                }
            }
        }
    }

    override suspend fun triggerSafeModeEscape() {
        context.glassDataStore.edit {
            it[Keys.LOCK_SCREEN_ENABLED] = false
            it[Keys.SAFE_MODE] = true
        }
    }

    override suspend fun clearSafeMode() {
        context.glassDataStore.edit { it[Keys.SAFE_MODE] = false }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        context.glassDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    override suspend fun toggleHiddenPackage(packageName: String) {
        context.glassDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(packageName)) {
                current.remove(packageName)
            }
            prefs[Keys.HIDDEN_PACKAGES] = current
        }
    }

    override suspend fun setDockPackages(packages: List<String>) {
        context.glassDataStore.edit { prefs ->
            prefs[Keys.DOCK_PACKAGES] = packages.take(5).joinToString(",")
        }
    }

    override suspend fun saveFolders(folders: List<LauncherFolderData>) {
        context.glassDataStore.edit { prefs ->
            prefs[Keys.FOLDERS_ENCODED] = encodeFolders(folders)
        }
    }

    override suspend fun setWidgetVisibility(battery: Boolean?, calendar: Boolean?, search: Boolean?) {
        context.glassDataStore.edit { prefs ->
            battery?.let { prefs[Keys.SHOW_BATTERY_WIDGET] = it }
            calendar?.let { prefs[Keys.SHOW_CALENDAR_WIDGET] = it }
            search?.let { prefs[Keys.SHOW_SEARCH_PILL] = it }
        }
    }

    private fun encodeFolders(folders: List<LauncherFolderData>): String =
        folders.joinToString(";;") { folder ->
            val safeName = folder.name.replace("|", " ").replace(";;", " ")
            "${folder.id}|$safeName|${folder.packageNames.joinToString(",")}"
        }

    private fun decodeFolders(raw: String): List<LauncherFolderData> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";;").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size < 3) return@mapNotNull null
            val pkgs = parts[2].split(",").map { it.trim() }.filter { it.isNotEmpty() }
            LauncherFolderData(id = parts[0], name = parts[1], packageNames = pkgs)
        }
    }
}
