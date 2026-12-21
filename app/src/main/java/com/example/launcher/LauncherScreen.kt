package com.example.launcher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.data.IconShapeStyle
import com.example.core.data.LauncherFolderData
import com.example.core.ui.GlassCard
import com.example.ui.theme.LocalGlassTokens

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherScreen(
    uiState: LauncherUiState,
    wallpaperId: String,
    customWallpaperUri: String?,
    onLaunchApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onToggleHideApp: (String) -> Unit,
    onPinDock: (String) -> Unit,
    onCreateOrAddFolder: (String, String) -> Unit,
    onRemoveFromFolder: (String, String) -> Unit,
    onRenameFolder: (String, String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onOpenFolder: (String?) -> Unit,
    onSetDrawerOpen: (Boolean) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenLockPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    var contextApp by remember { mutableStateOf<InstalledApp?>(null) }
    var folderDialogApp by remember { mutableStateOf<InstalledApp?>(null) }
    var newFolderName by remember { mutableStateOf("Favorites") }

    val homeApps = remember(uiState.visibleApps, uiState.folders) {
        val foldedPackages = uiState.folders.flatMap { it.packageNames }.toSet()
        uiState.visibleApps.filter { it.packageName !in foldedPackages }
    }
    val pagedChunks = remember(homeApps) {
        if (homeApps.isEmpty()) listOf(emptyList())
        else homeApps.chunked(12).take(4)
    }
    val pagerState = rememberPagerState(pageCount = { pagedChunks.size })

    var verticalDragAccum by remember { mutableFloatStateOf(0f) }

    Box(modifier = modifier.fillMaxSize()) {
        com.example.core.ui.WallpaperBackground(
            presetId = wallpaperId,
            customUri = customWallpaperUri,
            blurStrength = if (uiState.isDrawerOpen || uiState.activeFolderId != null) 0.55f else 0f,
            scrimAlpha = if (palette.isDark) 0.24f else 0.14f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { verticalDragAccum = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            verticalDragAccum += dragAmount
                            if (verticalDragAccum > 90f && change.position.x > size.width * 0.45f) {
                                verticalDragAccum = 0f
                                onOpenControlCenter()
                            } else if (verticalDragAccum < -110f) {
                                verticalDragAccum = 0f
                                onSetDrawerOpen(true)
                            }
                        }
                    )
                }
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            // Top bar with Control Center trigger & Settings/Permissions pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassCard(
                        onClick = onOpenPermissions,
                        cornerRadius = 24.dp,
                        contentPadding = 10.dp,
                        modifier = Modifier.testTag("home_permissions_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = stringResource(R.string.action_permissions),
                                tint = tokens.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Setup",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.contentPrimary
                            )
                        }
                    }

                    GlassCard(
                        onClick = onOpenSettings,
                        cornerRadius = 24.dp,
                        contentPadding = 10.dp,
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_open_settings),
                                tint = palette.contentPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Settings",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.contentPrimary
                            )
                        }
                    }
                }

                GlassCard(
                    onClick = onOpenControlCenter,
                    cornerRadius = 24.dp,
                    contentPadding = 10.dp,
                    elevated = true,
                    modifier = Modifier.testTag("home_control_center_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.cd_open_control_center),
                            tint = palette.contentPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Controls",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.contentPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            GlassClockHero(onOpenLockPreview = onOpenLockPreview)

            Spacer(modifier = Modifier.height(14.dp))

            GlassWidgetRow(
                batteryPercent = uiState.batteryPercent,
                isCharging = uiState.isCharging,
                showBattery = uiState.showBatteryWidget,
                showCalendar = uiState.showCalendarWidget,
                onOpenControlCenter = onOpenControlCenter,
                onOpenSettings = onOpenSettings
            )

            if (uiState.folders.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    uiState.folders.take(4).forEach { folder ->
                        FolderTile(
                            folder = folder,
                            allApps = uiState.allApps,
                            iconShape = uiState.iconShape,
                            onClick = { onOpenFolder(folder.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pageIndex ->
                val pageApps = pagedChunks[pageIndex]
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Top
                ) {
                    val rows = pageApps.chunked(4)
                    rows.forEach { rowApps ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowApps.forEach { app ->
                                AppGridIcon(
                                    app = app,
                                    iconShape = uiState.iconShape,
                                    onClick = { onLaunchApp(app.packageName) },
                                    onLongClick = { contextApp = app },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(4 - rowApps.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    if (pageApps.isEmpty()) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = null,
                                    tint = palette.contentSecondary,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Ready for your apps",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.contentPrimary
                                )
                                Text(
                                    text = "Swipe up or tap Search to explore installed apps.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.contentSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Page indicator & Search pill
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (pagerState.pageCount > 1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(pagerState.pageCount) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(if (selected) 18.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) palette.contentPrimary
                                        else palette.contentSecondary.copy(alpha = 0.45f)
                                    )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                if (uiState.showSearchPill) {
                    GlassCard(
                        onClick = { onSetDrawerOpen(true) },
                        cornerRadius = 24.dp,
                        contentPadding = 10.dp,
                        modifier = Modifier.testTag("home_search_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.cd_search_apps),
                                tint = palette.contentPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Search & Apps",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.contentPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Floating frosted Glass Dock
                GlassDockBar(
                    dockApps = uiState.dockApps,
                    iconShape = uiState.iconShape,
                    onLaunchApp = onLaunchApp,
                    onLongPressApp = { contextApp = it },
                    onOpenDrawer = { onSetDrawerOpen(true) },
                    onOpenControlCenter = onOpenControlCenter
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // App Drawer Overlay
        AnimatedVisibility(
            visible = uiState.isDrawerOpen,
            enter = fadeIn() + slideInVertically(
                initialOffsetY = { it / 3 },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 3 })
        ) {
            LauncherAppDrawer(
                apps = uiState.visibleApps,
                searchQuery = uiState.searchQuery,
                iconShape = uiState.iconShape,
                onSearchChange = onSearchChange,
                onLaunchApp = onLaunchApp,
                onLongPressApp = { contextApp = it },
                onClose = { onSetDrawerOpen(false) }
            )
        }

        // Folder Expansion Dialog
        val activeFolder = uiState.folders.firstOrNull { it.id == uiState.activeFolderId }
        if (activeFolder != null) {
            FolderOverlayDialog(
                folder = activeFolder,
                allApps = uiState.allApps,
                iconShape = uiState.iconShape,
                onLaunchApp = onLaunchApp,
                onRenameFolder = { onRenameFolder(activeFolder.id, it) },
                onRemoveApp = { onRemoveFromFolder(activeFolder.id, it) },
                onDeleteFolder = { onDeleteFolder(activeFolder.id) },
                onDismiss = { onOpenFolder(null) }
            )
        }

        // App Long-Press Action Dialog
        contextApp?.let { app ->
            val isPinned = uiState.dockApps.any { it.packageName == app.packageName }
            AlertDialog(
                onDismissRequest = { contextApp = null },
                title = { Text(text = app.label) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = {
                                onPinDock(app.packageName)
                                contextApp = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.PushPin, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isPinned) "Unpin from Dock" else "Pin to Dock")
                        }
                        TextButton(
                            onClick = {
                                folderDialogApp = app
                                contextApp = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.CreateNewFolder, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add to Folder")
                        }
                        TextButton(
                            onClick = {
                                onToggleHideApp(app.packageName)
                                contextApp = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.VisibilityOff, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hide App")
                        }
                        TextButton(
                            onClick = {
                                onOpenAppInfo(app.packageName)
                                contextApp = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("App Info")
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { contextApp = null }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }

        folderDialogApp?.let { app ->
            AlertDialog(
                onDismissRequest = { folderDialogApp = null },
                title = { Text("Add ${app.label} to folder") },
                text = {
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        singleLine = true,
                        label = { Text("Folder name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        onCreateOrAddFolder(newFolderName, app.packageName)
                        folderDialogApp = null
                    }) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { folderDialogApp = null }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppGridIcon(
    app: InstalledApp,
    iconShape: IconShapeStyle,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassTokens.current.palette
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier
                    .size(56.dp)
                    .clip(iconShape.toComposeShape())
            )
        } else {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(iconShape.toComposeShape())
                    .background(palette.inactiveTileFill),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = app.label,
                    tint = palette.contentPrimary
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.contentPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FolderTile(
    folder: LauncherFolderData,
    allApps: List<InstalledApp>,
    iconShape: IconShapeStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassTokens.current.palette
    val previewApps = remember(folder, allApps) {
        val map = allApps.associateBy { it.packageName }
        folder.packageNames.take(4).mapNotNull { map[it] }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        GlassCard(
            cornerRadius = 18.dp,
            contentPadding = 6.dp,
            modifier = Modifier.size(56.dp)
        ) {
            if (previewApps.isEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = folder.name,
                    tint = palette.contentPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    previewApps.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            row.forEach { app ->
                                app.icon?.let { bmp ->
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = app.label,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(iconShape.toComposeShape())
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = folder.name,
            style = MaterialTheme.typography.labelMedium,
            color = palette.contentPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GlassDockBar(
    dockApps: List<InstalledApp>,
    iconShape: IconShapeStyle,
    onLaunchApp: (String) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenControlCenter: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val dockShape = RoundedCornerShape((tokens.cornerRadius * 1.15f).coerceAtLeast(24.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(dockShape)
            .background(palette.dockFill)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(palette.surfaceBorderTop, palette.surfaceBorderBottom)
                ),
                shape = dockShape
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.take(4).forEach { app ->
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(iconShape.toComposeShape())
                        .combinedClickable(
                            onClick = { onLaunchApp(app.packageName) },
                            onLongClick = { onLongPressApp(app) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (app.icon != null) {
                        Image(
                            bitmap = app.icon,
                            contentDescription = app.label,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Rounded.Apps, contentDescription = app.label, tint = palette.contentPrimary)
                    }
                }
            }

            if (dockApps.isEmpty()) {
                DockActionIcon(
                    icon = Icons.Rounded.Apps,
                    contentDescription = stringResource(R.string.cd_app_drawer),
                    onClick = onOpenDrawer
                )
                DockActionIcon(
                    icon = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.cd_search_apps),
                    onClick = onOpenDrawer
                )
                DockActionIcon(
                    icon = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.cd_open_control_center),
                    onClick = onOpenControlCenter
                )
            } else {
                DockActionIcon(
                    icon = Icons.Rounded.Apps,
                    contentDescription = stringResource(R.string.cd_app_drawer),
                    onClick = onOpenDrawer
                )
            }
        }
    }
}

@Composable
private fun DockActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val palette = LocalGlassTokens.current.palette
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.45f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.contentPrimary,
            modifier = Modifier.size(26.dp)
        )
    }
}
