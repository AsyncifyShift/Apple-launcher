package com.example.launcher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.data.IconShapeStyle
import com.example.core.data.LauncherFolderData
import com.example.core.data.WallpaperPreset
import com.example.core.ui.FloatingIslandNavBar
import com.example.core.ui.GlassCard
import com.example.core.ui.IslandDestination
import com.example.core.ui.WallpaperBackground
import com.example.ui.theme.FlowMotion
import com.example.ui.theme.LocalGlassTokens
import kotlinx.coroutines.delay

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
    onSelectWallpaperPreset: (WallpaperPreset) -> Unit,
    onOpenControlCenter: () -> Unit,
    onNavigateIsland: (IslandDestination) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLockPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    var contextApp by remember { mutableStateOf<InstalledApp?>(null) }
    var folderDialogApp by remember { mutableStateOf<InstalledApp?>(null) }
    var newFolderName by remember { mutableStateOf("Favorites") }
    var zoomingPackage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(zoomingPackage) {
        val pkg = zoomingPackage ?: return@LaunchedEffect
        delay(120L)
        onLaunchApp(pkg)
        zoomingPackage = null
    }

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
        WallpaperBackground(
            presetId = wallpaperId,
            customUri = customWallpaperUri,
            blurStrength = if (uiState.isDrawerOpen || uiState.activeFolderId != null) {
                tokens.blurStrength.coerceAtLeast(0.75f)
            } else {
                (tokens.blurStrength * 0.24f).coerceAtMost(0.32f)
            },
            scrimAlpha = if (palette.isDark) 0.18f else 0.10f,
            meshOverlayAlpha = 0.28f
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

            // Always-visible quick wallpaper/theme swatch strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCard(cornerRadius = 32.dp, shape = CircleShape, contentPadding = 6.dp) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        WallpaperPreset.entries.forEach { preset ->
                            val selected = customWallpaperUri == null && wallpaperId == preset.id
                            Image(
                                painter = painterResource(preset.drawableRes),
                                contentDescription = preset.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(if (selected) 30.dp else 26.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) tokens.accentColor else Color.White.copy(alpha = 0.48f),
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectWallpaperPreset(preset) }
                            )
                        }
                    }
                }

                GlassCard(
                    onClick = onOpenControlCenter,
                    cornerRadius = 32.dp,
                    shape = CircleShape,
                    contentPadding = 10.dp,
                    elevated = true,
                    activeGlow = true,
                    modifier = Modifier.testTag("home_control_center_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Apps, contentDescription = stringResource(R.string.cd_open_control_center), tint = palette.contentPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Flow Panel", style = MaterialTheme.typography.labelLarge, color = palette.contentPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            GlassClockHero(onOpenLockPreview = onOpenLockPreview)
            Spacer(modifier = Modifier.height(10.dp))

            GlassWidgetRow(
                batteryPercent = uiState.batteryPercent,
                isCharging = uiState.isCharging,
                showBattery = uiState.showBatteryWidget,
                showCalendar = uiState.showCalendarWidget,
                onOpenControlCenter = onOpenControlCenter,
                onOpenSettings = onOpenSettings
            )

            // Pinned-based Smart Suggestions Widget (honest, no fake AI)
            if (uiState.showSmartSuggestions && uiState.smartSuggestions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                GlassCard(
                    elevated = true,
                    cornerRadius = tokens.cornerRadius.coerceAtLeast(28.dp),
                    contentPadding = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pinned Quick Picks",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.contentSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            uiState.smartSuggestions.forEach { app ->
                                AppGridIcon(
                                    app = app,
                                    iconShape = uiState.iconShape,
                                    isZooming = zoomingPackage == app.packageName,
                                    onClick = { zoomingPackage = app.packageName },
                                    onLongClick = { contextApp = app },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.folders.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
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

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pageIndex ->
                val pageApps = pagedChunks[pageIndex]
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Top) {
                    pageApps.chunked(4).forEach { rowApps ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowApps.forEach { app ->
                                AppGridIcon(
                                    app = app,
                                    iconShape = uiState.iconShape,
                                    isZooming = zoomingPackage == app.packageName,
                                    onClick = { zoomingPackage = app.packageName },
                                    onLongClick = { contextApp = app },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(4 - rowApps.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                    if (pageApps.isEmpty()) {
                        GlassCard(
                            elevated = true,
                            cornerRadius = tokens.cornerRadius.coerceAtLeast(28.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp)
                            ) {
                                Icon(Icons.Rounded.Apps, contentDescription = null, tint = palette.contentSecondary, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Your apps appear here", style = MaterialTheme.typography.titleSmall, color = palette.contentPrimary)
                                Text(
                                    text = "Swipe up or tap Search to browse installed apps.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.contentSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Page dots + Search pill + Floating Island Nav Bar (Launcher Dock)
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                if (pagerState.pageCount > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        repeat(pagerState.pageCount) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(if (selected) 18.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) palette.contentPrimary else palette.contentSecondary.copy(alpha = 0.4f))
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (uiState.showSearchPill) {
                    GlassCard(
                        onClick = { onSetDrawerOpen(true) },
                        cornerRadius = 32.dp,
                        shape = CircleShape,
                        elevated = true,
                        contentPadding = 10.dp,
                        modifier = Modifier.testTag("home_search_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_search_apps), tint = palette.contentPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Search & Apps", style = MaterialTheme.typography.labelLarge, color = palette.contentPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                FloatingIslandNavBar(
                    currentRoute = IslandDestination.HOME.route,
                    isControlCenterOpen = false,
                    onSelect = onNavigateIsland
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // Blurred App Drawer Overlay
        AnimatedVisibility(
            visible = uiState.isDrawerOpen,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 }, animationSpec = FlowMotion.bouncySpring()),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 3 })
        ) {
            LauncherAppDrawer(
                apps = uiState.visibleApps,
                searchQuery = uiState.searchQuery,
                iconShape = uiState.iconShape,
                onSearchChange = onSearchChange,
                onLaunchApp = { zoomingPackage = it },
                onLongPressApp = { contextApp = it },
                onClose = { onSetDrawerOpen(false) }
            )
        }

        // Spring-expanding Folder Dialog
        val activeFolder = uiState.folders.firstOrNull { it.id == uiState.activeFolderId }
        AnimatedVisibility(
            visible = activeFolder != null,
            enter = fadeIn() + scaleIn(initialScale = 0.72f, animationSpec = FlowMotion.bouncySpring()),
            exit = fadeOut() + scaleOut(targetScale = 0.78f, animationSpec = FlowMotion.snappySpring())
        ) {
            activeFolder?.let { folder ->
                FolderOverlayDialog(
                    folder = folder,
                    allApps = uiState.allApps,
                    iconShape = uiState.iconShape,
                    onLaunchApp = { zoomingPackage = it },
                    onRenameFolder = { onRenameFolder(folder.id, it) },
                    onRemoveApp = { onRemoveFromFolder(folder.id, it) },
                    onDeleteFolder = { onDeleteFolder(folder.id) },
                    onDismiss = { onOpenFolder(null) }
                )
            }
        }

        contextApp?.let { app ->
            val isPinned = uiState.dockApps.any { it.packageName == app.packageName }
            AlertDialog(
                onDismissRequest = { contextApp = null },
                title = { Text(text = app.label) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { onPinDock(app.packageName); contextApp = null }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.PushPin, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isPinned) "Unpin from Quick Picks" else "Pin to Quick Picks")
                        }
                        TextButton(onClick = { folderDialogApp = app; contextApp = null }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.CreateNewFolder, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add to Folder")
                        }
                        TextButton(onClick = { onToggleHideApp(app.packageName); contextApp = null }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.VisibilityOff, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hide App")
                        }
                        TextButton(onClick = { onOpenAppInfo(app.packageName); contextApp = null }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Info, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("App Info")
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { contextApp = null }) { Text(stringResource(R.string.action_cancel)) }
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
                    }) { Text("Save") }
                },
                dismissButton = {
                    TextButton(onClick = { folderDialogApp = null }) { Text(stringResource(R.string.action_cancel)) }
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
    isZooming: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassTokens.current.palette
    val iconSize = if (LocalGlassTokens.current.easyMode) 64.dp else 54.dp
    val zoomScale by animateFloatAsState(
        targetValue = if (isZooming) 1.38f else 1f,
        animationSpec = FlowMotion.snappySpring(),
        label = "app_open_zoom"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .graphicsLayer {
                scaleX = zoomScale
                scaleY = zoomScale
                alpha = if (isZooming) 0.55f else 1f
            }
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier
                    .size(iconSize)
                    .clip(iconShape.toComposeShape())
            )
        } else {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(iconShape.toComposeShape())
                    .background(palette.inactiveTileFill)
                    .border(1.dp, palette.surfaceBorderTop.copy(alpha = 0.5f), iconShape.toComposeShape()),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Apps, contentDescription = app.label, tint = palette.contentPrimary)
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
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
            cornerRadius = 22.dp,
            elevated = true,
            contentPadding = 6.dp,
            modifier = Modifier.size(56.dp)
        ) {
            if (previewApps.isEmpty()) {
                Icon(Icons.Rounded.Folder, contentDescription = folder.name, tint = palette.contentPrimary, modifier = Modifier.align(Alignment.Center))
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
