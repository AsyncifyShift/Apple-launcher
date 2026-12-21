package com.example.controlcenter

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.data.ControlTileId
import com.example.core.data.TileLayoutDensity
import com.example.core.data.WallpaperPreset
import com.example.core.ui.GlassCard
import com.example.core.ui.GlassCircleButton
import com.example.core.ui.GlassToggleTile
import com.example.core.ui.LuminousMeshGradient
import com.example.core.ui.WallpaperBackground
import com.example.core.ui.layeredGlassShadow
import com.example.ui.theme.FlowMotion
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.SignalActiveAmber
import com.example.ui.theme.SignalActiveBlue
import com.example.ui.theme.SignalActiveGreen
import kotlin.math.roundToInt

@Composable
fun ControlCenterOverlay(
    visible: Boolean,
    state: ControlCenterState,
    tileDensity: TileLayoutDensity,
    tileOrder: List<ControlTileId>,
    wallpaperId: String = WallpaperPreset.AURORA.id,
    customWallpaperUri: String? = null,
    onTileOrderChange: (List<ControlTileId>) -> Unit,
    onWifi: () -> Unit,
    onBluetooth: () -> Unit,
    onAirplane: () -> Unit,
    onMobileData: () -> Unit,
    onFlashlight: () -> Unit,
    onRotationLock: () -> Unit,
    onDnd: () -> Unit,
    onScreenRecord: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onClearNotice: () -> Unit,
    onDismiss: () -> Unit
) {
    // Floating-island scale & fade origin animation from top-right corner
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(
            initialScale = 0.88f,
            transformOrigin = TransformOrigin(0.9f, 0.08f),
            animationSpec = FlowMotion.bouncySpring()
        ),
        exit = fadeOut() + scaleOut(
            targetScale = 0.90f,
            transformOrigin = TransformOrigin(0.9f, 0.08f),
            animationSpec = FlowMotion.snappySpring()
        )
    ) {
        ControlCenterPanelContent(
            state = state,
            tileDensity = tileDensity,
            tileOrder = tileOrder,
            wallpaperId = wallpaperId,
            customWallpaperUri = customWallpaperUri,
            isSystemOverlay = false,
            onTileOrderChange = onTileOrderChange,
            onWifi = onWifi,
            onBluetooth = onBluetooth,
            onAirplane = onAirplane,
            onMobileData = onMobileData,
            onFlashlight = onFlashlight,
            onRotationLock = onRotationLock,
            onDnd = onDnd,
            onScreenRecord = onScreenRecord,
            onBrightnessChange = onBrightnessChange,
            onVolumeChange = onVolumeChange,
            onMediaPrev = onMediaPrev,
            onMediaPlayPause = onMediaPlayPause,
            onMediaNext = onMediaNext,
            onClearNotice = onClearNotice,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun ControlCenterPanelContent(
    state: ControlCenterState,
    tileDensity: TileLayoutDensity,
    tileOrder: List<ControlTileId>,
    onTileOrderChange: (List<ControlTileId>) -> Unit,
    onWifi: () -> Unit,
    onBluetooth: () -> Unit,
    onAirplane: () -> Unit,
    onMobileData: () -> Unit,
    onFlashlight: () -> Unit,
    onRotationLock: () -> Unit,
    onDnd: () -> Unit,
    onScreenRecord: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onClearNotice: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    wallpaperId: String = WallpaperPreset.AURORA.id,
    customWallpaperUri: String? = null,
    isSystemOverlay: Boolean = false
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val accent = tokens.accentColor
    val panelRadius = tokens.cornerRadius.coerceAtLeast(28.dp)
    var swipeUpAccum by remember { mutableFloatStateOf(0f) }
    var reorderMode by remember { mutableStateOf(false) }

    val jiggleAngle by rememberInfiniteTransition(label = "tile_jiggle").animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(140, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_jiggle_angle"
    )

    val orderedTiles = remember(tileOrder) {
        (tileOrder.distinct() + ControlTileId.entries.filterNot { it in tileOrder })
    }

    fun moveTile(index: Int, delta: Int) {
        val target = index + delta
        if (target !in orderedTiles.indices) return
        val mutable = orderedTiles.toMutableList()
        val item = mutable.removeAt(index)
        mutable.add(target, item)
        onTileOrderChange(mutable)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onDismiss)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { swipeUpAccum = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        swipeUpAccum += dragAmount
                        if (swipeUpAccum < -105f) {
                            swipeUpAccum = 0f
                            onDismiss()
                        }
                    }
                )
            }
    ) {
        if (isSystemOverlay) {
            // Let SurfaceFlinger real FLAG_BLUR_BEHIND show through with a soft colorful mesh wash
            LuminousMeshGradient(
                presetId = wallpaperId,
                isDark = palette.isDark,
                alpha = if (palette.isDark) 0.42f else 0.34f
            )
        } else {
            // Real hardware-blurred wallpaper + colorful mesh gradient directly behind the frosted bento cards
            WallpaperBackground(
                presetId = wallpaperId,
                customUri = customWallpaperUri,
                blurStrength = tokens.blurStrength.coerceAtLeast(0.55f),
                scrimAlpha = if (palette.isDark) 0.24f else 0.14f,
                meshOverlayAlpha = 0.34f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .clickable(enabled = false) {}
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with Reorder pill + Close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Control Center",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium),
                        color = palette.contentPrimary
                    )
                    Text(
                        text = if (reorderMode) "Tap arrows to reorder bento tiles" else "Swipe up or tap outside to close",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.contentSecondary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassCard(
                        onClick = { reorderMode = !reorderMode },
                        cornerRadius = 28.dp,
                        contentPadding = 10.dp,
                        elevated = true,
                        activeGlow = reorderMode,
                        modifier = Modifier.testTag("cc_reorder_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.DragIndicator,
                                contentDescription = "Reorder tiles",
                                tint = if (reorderMode) accent else palette.contentPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (reorderMode) "Done" else "Reorder",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (reorderMode) accent else palette.contentPrimary
                            )
                        }
                    }
                    GlassCircleButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_control_center),
                        size = 48.dp,
                        tag = "cc_close_button",
                        onClick = onDismiss
                    )
                }
            }

            if (!state.statusNotice.isNullOrBlank()) {
                GlassCard(elevated = true, cornerRadius = panelRadius, contentPadding = 12.dp, onClick = onClearNotice) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.statusNotice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.contentPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss notice", tint = palette.contentSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Bento Top Row: Connectivity Capsule + Media Player Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(186.dp),
                    elevated = true,
                    cornerRadius = panelRadius.coerceAtLeast(30.dp),
                    contentPadding = 14.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            GlassCircleButton(
                                icon = Icons.Rounded.Wifi,
                                contentDescription = "Wi-Fi panel",
                                active = state.wifiEnabled,
                                activeColor = SignalActiveBlue,
                                size = 58.dp,
                                tag = "cc_wifi_tile",
                                onClick = onWifi
                            )
                            GlassCircleButton(
                                icon = Icons.Rounded.Bluetooth,
                                contentDescription = "Bluetooth settings",
                                active = state.bluetoothEnabled,
                                activeColor = SignalActiveBlue,
                                size = 58.dp,
                                tag = "cc_bluetooth_tile",
                                onClick = onBluetooth
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            GlassCircleButton(
                                icon = Icons.Rounded.AirplanemodeActive,
                                contentDescription = "Airplane mode settings",
                                active = state.airplaneModeEnabled,
                                activeColor = SignalActiveAmber,
                                size = 58.dp,
                                tag = "cc_airplane_tile",
                                onClick = onAirplane
                            )
                            GlassCircleButton(
                                icon = Icons.Rounded.SignalCellularAlt,
                                contentDescription = "Mobile data panel",
                                active = state.mobileDataEnabled,
                                activeColor = SignalActiveGreen,
                                size = 58.dp,
                                tag = "cc_data_tile",
                                onClick = onMobileData
                            )
                        }
                    }
                }

                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(186.dp),
                    elevated = true,
                    cornerRadius = panelRadius.coerceAtLeast(30.dp),
                    activeGlow = state.media.isPlaying,
                    contentPadding = 14.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(accent.copy(alpha = 0.7f), tokens.accentGradientEnd.copy(alpha = 0.5f))
                                        )
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (state.media.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (state.media.appName.isNotBlank()) {
                                Text(
                                    text = state.media.appName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.contentSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Column {
                            Text(
                                text = state.media.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.contentPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.media.artist,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.contentSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onMediaPrev, modifier = Modifier.testTag("cc_media_prev")) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_skip_prev), tint = palette.contentPrimary)
                            }
                            IconButton(onClick = onMediaPlayPause, modifier = Modifier.testTag("cc_media_play")) {
                                Icon(
                                    imageVector = if (state.media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play_pause),
                                    tint = palette.contentPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            IconButton(onClick = onMediaNext, modifier = Modifier.testTag("cc_media_next")) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_skip_next), tint = palette.contentPrimary)
                            }
                        }
                    }
                }
            }

            // Middle Row: Tall, Thick, Fully Rounded Glossy Sliders with Elastic Rubber-Band
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ElasticVerticalSlider(
                    value = state.brightness,
                    icon = Icons.Rounded.Brightness6,
                    label = "Brightness",
                    fillColors = listOf(Color(0xFFFFFFFF), Color(0xFFFDE68A), Color(0xFFFBBF24)),
                    contentDescription = stringResource(R.string.cd_brightness_slider),
                    onValueChange = onBrightnessChange,
                    modifier = Modifier
                        .weight(1f)
                        .height(204.dp)
                        .testTag("cc_brightness_slider")
                )
                ElasticVerticalSlider(
                    value = state.volume,
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    label = "Volume",
                    fillColors = listOf(Color(0xFFFFFFFF), accent.copy(alpha = 0.92f), tokens.accentGradientEnd),
                    contentDescription = stringResource(R.string.cd_volume_slider),
                    onValueChange = onVolumeChange,
                    modifier = Modifier
                        .weight(1f)
                        .height(204.dp)
                        .testTag("cc_volume_slider")
                )
            }

            // Reorderable Utility Bento Grid
            val tileVisual: @Composable (ControlTileId, Int, Modifier) -> Unit = { id, index, mod ->
                val (title, subtitle, icon, active, activeColor, tag, onClick) = when (id) {
                    ControlTileId.FLASHLIGHT -> TileSpec(
                        "Flashlight", if (state.flashlightEnabled) "On" else "Off",
                        Icons.Rounded.FlashlightOn, state.flashlightEnabled, SignalActiveAmber,
                        "cc_flashlight_tile", onFlashlight
                    )
                    ControlTileId.ROTATION -> TileSpec(
                        "Rotation", if (state.rotationLocked) "Locked" else "Auto",
                        Icons.Rounded.ScreenLockRotation, state.rotationLocked, accent,
                        "cc_rotation_tile", onRotationLock
                    )
                    ControlTileId.DND -> TileSpec(
                        "Do Not Disturb", if (state.dndEnabled) "Silenced" else "Normal",
                        Icons.Rounded.DoNotDisturbOn, state.dndEnabled, Color(0xFF7C3AED),
                        "cc_dnd_tile", onDnd
                    )
                    ControlTileId.SCREEN_RECORD -> TileSpec(
                        "Screen Record", "Shortcut",
                        Icons.Rounded.Videocam, false, accent,
                        "cc_record_tile", onScreenRecord
                    )
                }

                Column(
                    modifier = mod.graphicsLayer {
                        rotationZ = if (reorderMode && !tokens.reduceEffects) jiggleAngle else 0f
                    }
                ) {
                    GlassToggleTile(
                        title = title,
                        subtitle = subtitle,
                        icon = icon,
                        active = active,
                        activeColor = activeColor,
                        tag = tag,
                        onClick = onClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (reorderMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            IconButton(
                                enabled = index > 0,
                                onClick = { moveTile(index, -1) }
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Move tile earlier", tint = palette.contentPrimary, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                enabled = index < orderedTiles.lastIndex,
                                onClick = { moveTile(index, 1) }
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Move tile later", tint = palette.contentPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            if (tileDensity == TileLayoutDensity.COMPACT && !reorderMode) {
                GlassCard(elevated = true, cornerRadius = panelRadius.coerceAtLeast(30.dp), contentPadding = 12.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        orderedTiles.forEach { id ->
                            val (icon, active, activeColor, tag, onClick) = when (id) {
                                ControlTileId.FLASHLIGHT -> CompactSpec(Icons.Rounded.FlashlightOn, state.flashlightEnabled, SignalActiveAmber, "cc_flashlight_tile", onFlashlight)
                                ControlTileId.ROTATION -> CompactSpec(Icons.Rounded.ScreenLockRotation, state.rotationLocked, accent, "cc_rotation_tile", onRotationLock)
                                ControlTileId.DND -> CompactSpec(Icons.Rounded.DoNotDisturbOn, state.dndEnabled, Color(0xFF7C3AED), "cc_dnd_tile", onDnd)
                                ControlTileId.SCREEN_RECORD -> CompactSpec(Icons.Rounded.Videocam, false, accent, "cc_record_tile", onScreenRecord)
                            }
                            GlassCircleButton(
                                icon = icon,
                                contentDescription = id.label,
                                active = active,
                                activeColor = activeColor,
                                tag = tag,
                                onClick = onClick
                            )
                        }
                    }
                }
            } else {
                orderedTiles.chunked(2).forEachIndexed { rowIdx, rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        rowItems.forEachIndexed { colIdx, id ->
                            tileVisual(id, rowIdx * 2 + colIdx, Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(64.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(palette.contentPrimary.copy(alpha = 0.45f))
            )
        }
    }
}

private data class TileSpec(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val active: Boolean,
    val activeColor: Color,
    val tag: String,
    val onClick: () -> Unit
)

private data class CompactSpec(
    val icon: ImageVector,
    val active: Boolean,
    val activeColor: Color,
    val tag: String,
    val onClick: () -> Unit
)

/**
 * Tall, thick, fully-rounded glossy vertical slider:
 * - Layered shadow + frosted glass track + 1dp gradient border
 * - Smooth vertical gradient filling from the bottom with a glossy vertical shine highlight
 * - Elastic rubber-band stretch on over-drag + haptics
 */
@Composable
private fun ElasticVerticalSlider(
    value: Float,
    icon: ImageVector,
    label: String,
    fillColors: List<Color>,
    contentDescription: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(tokens.sliderCornerRadius)
    val fillFraction = value.coerceIn(0f, 1f)
    val useFallback = !tokens.supportsRealtimeBlur || tokens.reduceEffects
    var overStretch by remember { mutableFloatStateOf(0f) }

    val animatedStretch by animateFloatAsState(
        targetValue = if (tokens.reduceEffects) 0f else overStretch,
        animationSpec = FlowMotion.bouncySpring(),
        label = "slider_rubber_stretch"
    )
    val borderBrush = remember(palette.surfaceBorderTop, palette.surfaceBorderBottom) {
        Brush.linearGradient(
            listOf(
                palette.surfaceBorderTop,
                palette.surfaceBorderTop.copy(alpha = palette.surfaceBorderTop.alpha * 0.4f),
                palette.surfaceBorderBottom
            )
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleY = 1f + kotlin.math.abs(animatedStretch) * 0.07f
                scaleX = 1f - kotlin.math.abs(animatedStretch) * 0.025f
                translationY = -animatedStretch * 12f
            }
            .then(
                if (!tokens.reduceEffects) {
                    Modifier.layeredGlassShadow(
                        cornerRadius = tokens.sliderCornerRadius,
                        ambientColor = palette.shadowAmbient,
                        tightColor = palette.shadowTight,
                        glowColor = fillColors.last().copy(alpha = fillFraction * 0.28f)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(
                if (useFallback) palette.fallbackFill else palette.sliderTrack
            )
            .background(
                Brush.verticalGradient(
                    0f to palette.specularGlow,
                    0.26f to Color.Transparent,
                    1f to Color.Transparent
                )
            )
            .border(width = tokens.borderWidth, brush = borderBrush, shape = shape)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val raw = 1f - (change.position.y / size.height.toFloat())
                        overStretch = when {
                            raw > 1f -> (raw - 1f).coerceIn(0f, 0.7f)
                            raw < 0f -> raw.coerceIn(-0.7f, 0f)
                            else -> 0f
                        }
                        onValueChange(raw.coerceIn(0.02f, 1f))
                    },
                    onDragEnd = {
                        overStretch = 0f
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onDragCancel = { overStretch = 0f }
                )
            }
    ) {
        // Bottom-to-top smooth gradient fill with glossy specular shine
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(fillFraction)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(colors = fillColors))
                .drawBehind {
                    // Subtle vertical glossy shine strip along the left edge
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0f to Color.White.copy(alpha = 0.34f),
                            0.24f to Color.White.copy(alpha = 0.08f),
                            0.45f to Color.Transparent,
                            1f to Color.Transparent
                        )
                    )
                    // Crisp top meniscus highlight line
                    val inset = 22.dp.toPx().coerceAtMost(size.width * 0.25f)
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.85f), Color.Transparent),
                            startX = inset,
                            endX = size.width - inset
                        ),
                        start = Offset(inset, 2.dp.toPx()),
                        end = Offset(size.width - inset, 2.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (fillFraction > 0.42f) Color(0xFF0F172A).copy(alpha = 0.72f) else palette.contentSecondary
            )
            Text(
                text = "${(fillFraction * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = if (fillFraction > 0.34f) Color(0xFF0F172A) else palette.contentPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (fillFraction > 0.22f) Color(0xFF0F172A) else palette.contentPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
