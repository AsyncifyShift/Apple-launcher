package com.example.launcher

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.GlassSettings
import com.example.core.data.LauncherFolderData
import com.example.core.data.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class LauncherViewModel(
    private val appCatalog: AppCatalog,
    private val settingsStore: SettingsStore
) : ViewModel() {

    private val rawApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val isLoading = MutableStateFlow(true)
    private val searchQuery = MutableStateFlow("")
    private val isDrawerOpen = MutableStateFlow(false)
    private val activeFolderId = MutableStateFlow<String?>(null)
    private val batteryState = MutableStateFlow(100 to false)

    val uiState: StateFlow<LauncherUiState> = combine(
        rawApps,
        settingsStore.settings,
        searchQuery,
        isDrawerOpen,
        activeFolderId,
        batteryState,
        isLoading
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val apps = values[0] as List<InstalledApp>
        val settings = values[1] as GlassSettings
        val query = values[2] as String
        val drawerOpen = values[3] as Boolean
        val folderId = values[4] as String?
        @Suppress("UNCHECKED_CAST")
        val battery = values[5] as Pair<Int, Boolean>
        val loading = values[6] as Boolean

        val hiddenSet = settings.hiddenPackages
        val visible = apps.filter { it.packageName !in hiddenSet }
        val hidden = apps.filter { it.packageName in hiddenSet }

        val appByPkg = visible.associateBy { it.packageName }
        val dockApps = if (settings.dockPackages.isNotEmpty()) {
            settings.dockPackages.mapNotNull { appByPkg[it] }.take(4)
        } else {
            visible.take(4)
        }

        // Honest suggestions based purely on user's pinned dock apps + next visible apps (no fake AI)
        val pinnedSet = dockApps.map { it.packageName }.toSet()
        val suggestions = (dockApps + visible.filter { it.packageName !in pinnedSet }).take(4)

        val filteredVisible = if (query.isBlank()) {
            visible
        } else {
            val trimmed = query.trim()
            visible.filter {
                it.label.contains(trimmed, ignoreCase = true) ||
                    it.packageName.contains(trimmed, ignoreCase = true)
            }
        }

        LauncherUiState(
            allApps = apps,
            visibleApps = filteredVisible,
            hiddenApps = hidden,
            dockApps = dockApps,
            smartSuggestions = suggestions,
            folders = settings.folders,
            searchQuery = query,
            isDrawerOpen = drawerOpen,
            activeFolderId = folderId,
            batteryPercent = battery.first,
            isCharging = battery.second,
            iconShape = settings.iconShape,
            showBatteryWidget = settings.showBatteryWidget,
            showCalendarWidget = settings.showCalendarWidget,
            showSearchPill = settings.showSearchPill,
            showSmartSuggestions = settings.showSmartSuggestions,
            isLoading = loading
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    init {
        refreshApps()
    }

    fun refreshApps() {
        viewModelScope.launch {
            isLoading.value = true
            rawApps.value = runCatching { appCatalog.loadLaunchableApps() }.getOrDefault(emptyList())
            isLoading.value = false
        }
    }

    fun refreshBattery(context: Context) {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        batteryState.value = pct.coerceIn(0, 100) to charging
    }

    fun setSearchQuery(query: String) { searchQuery.value = query }

    fun setDrawerOpen(open: Boolean) {
        isDrawerOpen.value = open
        if (!open) searchQuery.value = ""
    }

    fun openFolder(folderId: String?) { activeFolderId.value = folderId }

    fun launchApp(packageName: String) {
        appCatalog.launchApp(packageName)
        isDrawerOpen.value = false
        activeFolderId.value = null
    }

    fun openAppInfo(packageName: String) { appCatalog.openAppInfo(packageName) }

    fun toggleHideApp(packageName: String) {
        viewModelScope.launch { settingsStore.toggleHiddenPackage(packageName) }
    }

    fun pinOrUnpinDock(packageName: String) {
        viewModelScope.launch {
            val current = uiState.value.dockApps.map { it.packageName }.toMutableList()
            if (current.contains(packageName)) current.remove(packageName)
            else {
                if (current.size >= 4) current.removeAt(0)
                current.add(packageName)
            }
            settingsStore.setDockPackages(current)
        }
    }

    fun createOrAddToFolder(name: String, packageName: String) {
        viewModelScope.launch {
            val existing = uiState.value.folders.toMutableList()
            val matchIndex = existing.indexOfFirst { it.name.equals(name.trim(), ignoreCase = true) }
            if (matchIndex >= 0) {
                val folder = existing[matchIndex]
                if (!folder.packageNames.contains(packageName)) {
                    existing[matchIndex] = folder.copy(packageNames = folder.packageNames + packageName)
                }
            } else {
                existing.add(
                    LauncherFolderData(
                        id = UUID.randomUUID().toString(),
                        name = name.trim().ifEmpty { "Folder" },
                        packageNames = listOf(packageName)
                    )
                )
            }
            settingsStore.saveFolders(existing)
        }
    }

    fun removeFromFolder(folderId: String, packageName: String) {
        viewModelScope.launch {
            val updated = uiState.value.folders.mapNotNull { folder ->
                if (folder.id != folderId) folder
                else {
                    val remaining = folder.packageNames.filterNot { it == packageName }
                    if (remaining.isEmpty()) null else folder.copy(packageNames = remaining)
                }
            }
            settingsStore.saveFolders(updated)
            if (updated.none { it.id == folderId }) {
                activeFolderId.update { if (it == folderId) null else it }
            }
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            settingsStore.saveFolders(uiState.value.folders.filterNot { it.id == folderId })
            if (activeFolderId.value == folderId) activeFolderId.value = null
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            settingsStore.saveFolders(
                uiState.value.folders.map { folder ->
                    if (folder.id == folderId) folder.copy(name = clean) else folder
                }
            )
        }
    }
}
