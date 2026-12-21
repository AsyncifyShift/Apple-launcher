package com.example.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.glassDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "glass_ui_settings"
)

interface SettingsStore {
    val settings: Flow<GlassSettings>
    suspend fun updateThemeMode(mode: GlassThemeMode)
    suspend fun updateAccent(accent: GlassAccent)
    suspend fun setDynamicWallpaperColor(enabled: Boolean, extractedHex: Long? = null)
    suspend fun updateBlurStrength(value: Float)
    suspend fun updateGlassTransparency(value: Float)
    suspend fun updateCornerRadius(value: Float)
    suspend fun setReduceEffects(enabled: Boolean)
    suspend fun setEasyMode(enabled: Boolean)
    suspend fun updateTileDensity(density: TileLayoutDensity)
    suspend fun updateTileOrder(order: List<ControlTileId>)
    suspend fun updateIconShape(shape: IconShapeStyle)
    suspend fun updateHomeWallpaper(presetId: String, customUri: String? = null)
    suspend fun updateLockWallpaper(presetId: String, customUri: String? = null)
    suspend fun updateLockDepthBlur(value: Float)
    suspend fun updateLockClockStyle(style: LockClockStyle)
    suspend fun updateLockClockWeight(weight: ClockWeightStyle)
    suspend fun updateLockClockColor(colorHex: Long)
    suspend fun setShowFlowPill(show: Boolean)
    suspend fun setShowScamSafetyTip(show: Boolean)
    suspend fun setShowSmartSuggestions(show: Boolean)
    suspend fun setModuleEnabled(module: GlassModule, enabled: Boolean)
    suspend fun triggerSafeModeEscape()
    suspend fun clearSafeMode()
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setAppPinEnabled(enabled: Boolean)
    suspend fun setBiometricForAppPin(enabled: Boolean)
    suspend fun toggleHiddenPackage(packageName: String)
    suspend fun setDockPackages(packages: List<String>)
    suspend fun saveFolders(folders: List<LauncherFolderData>)
    suspend fun setWidgetVisibility(battery: Boolean? = null, calendar: Boolean? = null, search: Boolean? = null)

    // Encrypted PIN verifier blob + attempt/lockout metadata
    suspend fun savePinRecord(encryptedBlobBase64: String?)
    suspend fun readPinRecord(): String?
    suspend fun savePinLockoutState(failedAttempts: Int, lockedUntilMillis: Long)
    suspend fun readPinLockoutState(): Pair<Int, Long>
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
        val DYNAMIC_WALLPAPER_COLOR = booleanPreferencesKey("dynamic_wallpaper_color")
        val DYNAMIC_COLOR_HEX = longPreferencesKey("dynamic_color_hex")
        val BLUR_STRENGTH = floatPreferencesKey("blur_strength")
        val GLASS_TRANSPARENCY = floatPreferencesKey("glass_transparency")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")
        val REDUCE_EFFECTS = booleanPreferencesKey("reduce_effects")
        val EASY_MODE = booleanPreferencesKey("easy_mode")
        val TILE_DENSITY = stringPreferencesKey("tile_density")
        val TILE_ORDER = stringPreferencesKey("tile_order")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val HOME_WALLPAPER_ID = stringPreferencesKey("home_wallpaper_id")
        val HOME_WALLPAPER_URI = stringPreferencesKey("home_wallpaper_uri")
        val LOCK_WALLPAPER_ID = stringPreferencesKey("lock_wallpaper_id")
        val LOCK_WALLPAPER_URI = stringPreferencesKey("lock_wallpaper_uri")
        val LOCK_DEPTH_BLUR = floatPreferencesKey("lock_depth_blur")
        val LOCK_CLOCK_STYLE = stringPreferencesKey("lock_clock_style")
        val LOCK_CLOCK_WEIGHT = stringPreferencesKey("lock_clock_weight")
        val LOCK_CLOCK_COLOR = longPreferencesKey("lock_clock_color")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_FLOW_PILL = booleanPreferencesKey("show_flow_pill")
        val SHOW_SCAM_TIP = booleanPreferencesKey("show_scam_safety_tip")
        val SHOW_SMART_SUGGESTIONS = booleanPreferencesKey("show_smart_suggestions")
        val LAUNCHER_ENABLED = booleanPreferencesKey("launcher_enabled")
        val CONTROL_CENTER_ENABLED = booleanPreferencesKey("control_center_enabled")
        val LOCK_SCREEN_ENABLED = booleanPreferencesKey("lock_screen_enabled")
        val SAFE_MODE = booleanPreferencesKey("safe_mode_locked_off")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val APP_PIN_ENABLED = booleanPreferencesKey("app_pin_enabled")
        val BIOMETRIC_FOR_PIN = booleanPreferencesKey("biometric_for_app_pin")
        val PIN_ENCRYPTED_RECORD = stringPreferencesKey("pin_encrypted_record")
        val PIN_FAILED_ATTEMPTS = intPreferencesKey("pin_failed_attempts")
        val PIN_LOCKED_UNTIL = longPreferencesKey("pin_locked_until_millis")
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
        } ?: GlassAccent.SKY

        val tileDensity = this[Keys.TILE_DENSITY]?.let { name ->
            TileLayoutDensity.entries.firstOrNull { it.name == name }
        } ?: TileLayoutDensity.BALANCED

        val parsedOrder = this[Keys.TILE_ORDER]
            ?.split(",")
            ?.mapNotNull { token -> ControlTileId.entries.firstOrNull { it.name == token.trim() } }
            ?.distinct()
            ?.takeIf { it.isNotEmpty() }
            ?: ControlTileId.entries
        val completeOrder = parsedOrder + ControlTileId.entries.filterNot { it in parsedOrder }

        val iconShape = this[Keys.ICON_SHAPE]?.let { name ->
            IconShapeStyle.entries.firstOrNull { it.name == name }
        } ?: IconShapeStyle.SQUIRCLE

        val clockStyle = this[Keys.LOCK_CLOCK_STYLE]?.let { name ->
            LockClockStyle.entries.firstOrNull { it.name == name }
        } ?: LockClockStyle.STACKED

        val clockWeight = this[Keys.LOCK_CLOCK_WEIGHT]?.let { name ->
            ClockWeightStyle.entries.firstOrNull { it.name == name }
        } ?: ClockWeightStyle.LIGHT

        val dockList = this[Keys.DOCK_PACKAGES]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()

        return GlassSettings(
            themeMode = themeMode,
            accent = accent,
            dynamicWallpaperColor = this[Keys.DYNAMIC_WALLPAPER_COLOR] ?: true,
            dynamicColorHex = this[Keys.DYNAMIC_COLOR_HEX],
            blurStrength = this[Keys.BLUR_STRENGTH] ?: 0.78f,
            glassTransparency = this[Keys.GLASS_TRANSPARENCY] ?: 0.55f,
            cornerRadiusDp = (this[Keys.CORNER_RADIUS] ?: 30f).coerceIn(20f, 36f),
            reduceEffects = this[Keys.REDUCE_EFFECTS] ?: false,
            easyMode = this[Keys.EASY_MODE] ?: false,
            tileDensity = tileDensity,
            tileOrder = completeOrder,
            iconShape = iconShape,
            homeWallpaperId = this[Keys.HOME_WALLPAPER_ID] ?: WallpaperPreset.AURORA.id,
            homeCustomWallpaperUri = this[Keys.HOME_WALLPAPER_URI]?.takeIf { it.isNotBlank() },
            lockWallpaperId = this[Keys.LOCK_WALLPAPER_ID] ?: WallpaperPreset.AURORA.id,
            lockCustomWallpaperUri = this[Keys.LOCK_WALLPAPER_URI]?.takeIf { it.isNotBlank() },
            lockDepthBlur = this[Keys.LOCK_DEPTH_BLUR] ?: 0.22f,
            lockClockStyle = clockStyle,
            lockClockWeight = clockWeight,
            lockClockColorHex = this[Keys.LOCK_CLOCK_COLOR] ?: 0xFFFFFFFF,
            showSecondsOnLock = this[Keys.SHOW_SECONDS] ?: false,
            showFlowPill = this[Keys.SHOW_FLOW_PILL] ?: true,
            showScamSafetyTip = this[Keys.SHOW_SCAM_TIP] ?: true,
            showSmartSuggestions = this[Keys.SHOW_SMART_SUGGESTIONS] ?: true,
            launcherEnabled = this[Keys.LAUNCHER_ENABLED] ?: true,
            controlCenterEnabled = this[Keys.CONTROL_CENTER_ENABLED] ?: true,
            lockScreenEnabled = this[Keys.LOCK_SCREEN_ENABLED] ?: false,
            safeModeLockedOff = this[Keys.SAFE_MODE] ?: false,
            onboardingCompleted = this[Keys.ONBOARDING_COMPLETED] ?: false,
            appPinEnabled = this[Keys.APP_PIN_ENABLED] ?: false,
            biometricForAppPin = this[Keys.BIOMETRIC_FOR_PIN] ?: true,
            hiddenPackages = this[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            dockPackages = dockList,
            folders = decodeFolders(this[Keys.FOLDERS_ENCODED].orEmpty()),
            showBatteryWidget = this[Keys.SHOW_BATTERY_WIDGET] ?: true,
            showCalendarWidget = this[Keys.SHOW_CALENDAR_WIDGET] ?: true,
            showSearchPill = this[Keys.SHOW_SEARCH_PILL] ?: true
        )
    }

    override suspend fun updateThemeMode(mode: GlassThemeMode) {
        context.glassDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun updateAccent(accent: GlassAccent) {
        context.glassDataStore.edit {
            it[Keys.ACCENT] = accent.name
            it[Keys.DYNAMIC_WALLPAPER_COLOR] = false
        }
    }

    override suspend fun setDynamicWallpaperColor(enabled: Boolean, extractedHex: Long?) {
        context.glassDataStore.edit {
            it[Keys.DYNAMIC_WALLPAPER_COLOR] = enabled
            if (extractedHex != null) it[Keys.DYNAMIC_COLOR_HEX] = extractedHex
        }
    }

    override suspend fun updateBlurStrength(value: Float) {
        context.glassDataStore.edit { it[Keys.BLUR_STRENGTH] = value.coerceIn(0f, 1f) }
    }

    override suspend fun updateGlassTransparency(value: Float) {
        context.glassDataStore.edit { it[Keys.GLASS_TRANSPARENCY] = value.coerceIn(0.15f, 0.9f) }
    }

    override suspend fun updateCornerRadius(value: Float) {
        context.glassDataStore.edit { it[Keys.CORNER_RADIUS] = value.coerceIn(20f, 36f) }
    }

    override suspend fun setReduceEffects(enabled: Boolean) {
        context.glassDataStore.edit { it[Keys.REDUCE_EFFECTS] = enabled }
    }

    override suspend fun setEasyMode(enabled: Boolean) {
        context.glassDataStore.edit { it[Keys.EASY_MODE] = enabled }
    }

    override suspend fun updateTileDensity(density: TileLayoutDensity) {
        context.glassDataStore.edit { it[Keys.TILE_DENSITY] = density.name }
    }

    override suspend fun updateTileOrder(order: List<ControlTileId>) {
        val merged = (order.distinct() + ControlTileId.entries.filterNot { it in order })
        context.glassDataStore.edit { it[Keys.TILE_ORDER] = merged.joinToString(",") { id -> id.name } }
    }

    override suspend fun updateIconShape(shape: IconShapeStyle) {
        context.glassDataStore.edit { it[Keys.ICON_SHAPE] = shape.name }
    }

    override suspend fun updateHomeWallpaper(presetId: String, customUri: String?) {
        val presetHex = WallpaperPreset.fromId(presetId).dynamicAccentHex
        context.glassDataStore.edit {
            it[Keys.HOME_WALLPAPER_ID] = presetId
            if (customUri == null) {
                it.remove(Keys.HOME_WALLPAPER_URI)
                it[Keys.DYNAMIC_COLOR_HEX] = presetHex
            } else {
                it[Keys.HOME_WALLPAPER_URI] = customUri
            }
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

    override suspend fun updateLockClockStyle(style: LockClockStyle) {
        context.glassDataStore.edit { it[Keys.LOCK_CLOCK_STYLE] = style.name }
    }

    override suspend fun updateLockClockWeight(weight: ClockWeightStyle) {
        context.glassDataStore.edit { it[Keys.LOCK_CLOCK_WEIGHT] = weight.name }
    }

    override suspend fun updateLockClockColor(colorHex: Long) {
        context.glassDataStore.edit { it[Keys.LOCK_CLOCK_COLOR] = colorHex }
    }

    override suspend fun setShowFlowPill(show: Boolean) {
        context.glassDataStore.edit { it[Keys.SHOW_FLOW_PILL] = show }
    }

    override suspend fun setShowScamSafetyTip(show: Boolean) {
        context.glassDataStore.edit { it[Keys.SHOW_SCAM_TIP] = show }
    }

    override suspend fun setShowSmartSuggestions(show: Boolean) {
        context.glassDataStore.edit { it[Keys.SHOW_SMART_SUGGESTIONS] = show }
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

    override suspend fun setAppPinEnabled(enabled: Boolean) {
        context.glassDataStore.edit { it[Keys.APP_PIN_ENABLED] = enabled }
    }

    override suspend fun setBiometricForAppPin(enabled: Boolean) {
        context.glassDataStore.edit { it[Keys.BIOMETRIC_FOR_PIN] = enabled }
    }

    override suspend fun toggleHiddenPackage(packageName: String) {
        context.glassDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(packageName)) current.remove(packageName)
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

    override suspend fun savePinRecord(encryptedBlobBase64: String?) {
        context.glassDataStore.edit { prefs ->
            if (encryptedBlobBase64 == null) {
                prefs.remove(Keys.PIN_ENCRYPTED_RECORD)
                prefs[Keys.APP_PIN_ENABLED] = false
                prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
                prefs[Keys.PIN_LOCKED_UNTIL] = 0L
            } else {
                prefs[Keys.PIN_ENCRYPTED_RECORD] = encryptedBlobBase64
                prefs[Keys.APP_PIN_ENABLED] = true
            }
        }
    }

    override suspend fun readPinRecord(): String? {
        return context.glassDataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .first()[Keys.PIN_ENCRYPTED_RECORD]
    }

    override suspend fun savePinLockoutState(failedAttempts: Int, lockedUntilMillis: Long) {
        context.glassDataStore.edit { prefs ->
            prefs[Keys.PIN_FAILED_ATTEMPTS] = failedAttempts.coerceAtLeast(0)
            prefs[Keys.PIN_LOCKED_UNTIL] = lockedUntilMillis.coerceAtLeast(0L)
        }
    }

    override suspend fun readPinLockoutState(): Pair<Int, Long> {
        val prefs = context.glassDataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .first()
        return (prefs[Keys.PIN_FAILED_ATTEMPTS] ?: 0) to (prefs[Keys.PIN_LOCKED_UNTIL] ?: 0L)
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
