package com.example.launcher

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import com.example.core.data.IconShapeStyle
import com.example.core.data.LauncherFolderData

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap? = null,
    val isSystemApp: Boolean = false
)

data class LauncherUiState(
    val allApps: List<InstalledApp> = emptyList(),
    val visibleApps: List<InstalledApp> = emptyList(),
    val hiddenApps: List<InstalledApp> = emptyList(),
    val dockApps: List<InstalledApp> = emptyList(),
    val smartSuggestions: List<InstalledApp> = emptyList(),
    val folders: List<LauncherFolderData> = emptyList(),
    val searchQuery: String = "",
    val isDrawerOpen: Boolean = false,
    val activeFolderId: String? = null,
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val showBatteryWidget: Boolean = true,
    val showCalendarWidget: Boolean = true,
    val showSearchPill: Boolean = true,
    val showSmartSuggestions: Boolean = true,
    val isLoading: Boolean = true
)

fun IconShapeStyle.toComposeShape(): Shape = when (this) {
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(percent = 30)
    IconShapeStyle.ROUNDED -> RoundedCornerShape(percent = 20)
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomEndPercent = 50,
        bottomStartPercent = 16
    )
}
