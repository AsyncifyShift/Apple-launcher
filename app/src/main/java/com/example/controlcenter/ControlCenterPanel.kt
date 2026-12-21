package com.example.controlcenter

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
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
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.data.TileLayoutDensity
import com.example.core.ui.GlassCard
import com.example.core.ui.GlassCircleButton
import com.example.core.ui.GlassToggleTile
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
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(
            initialOffsetY = { -it / 4 },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.8f)
        ),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 4 })
    ) {
        ControlCenterPanelContent(
            state = state,
            tileDensity = tileDensity,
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
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassTokens.current.palette
    val accent = LocalGlassTokens.current.accentColor
    var swipeUpAccum by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (palette.isDark) 0.56f else 0.34f))
            .clickable(onClick = onDismiss)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { swipeUpAccum = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        swipeUpAccum += dragAmount
                        if (swipeUpAccum < -100f) {
                            swipeUpAccum = 0f
                            onDismiss()
                        }
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .clickable(enabled = false) {}
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Control Center",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "Swipe up or tap outside to close",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cc_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_control_center),
                        tint = Color.White
                    )
                }
            }

            if (!state.statusNotice.isNullOrBlank()) {
                GlassCard(
                    elevated = true,
                    contentPadding = 12.dp,
                    onClick = onClearNotice
                ) {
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
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss notice",
                            tint = palette.contentSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Top Section: Connectivity Capsule + Media Player Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 2x2 Connectivity Capsule
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(172.dp),
                    elevated = true,
                    contentPadding = 14.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            GlassCircleButton(
                                icon = Icons.Rounded.Wifi,
                                contentDescription = "Wi-Fi panel",
                                active = state.wifiEnabled,
                                activeColor = SignalActiveBlue,
                                size = 56.dp,
                                tag = "cc_wifi_tile",
                                onClick = onWifi
                            )
                            GlassCircleButton(
                                icon = Icons.Rounded.Bluetooth,
                                contentDescription = "Bluetooth settings",
                                active = state.bluetoothEnabled,
                                activeColor = SignalActiveBlue,
                                size = 56.dp,
                                tag = "cc_bluetooth_tile",
                                onClick = onBluetooth
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            GlassCircleButton(
                                icon = Icons.Rounded.AirplanemodeActive,
                                contentDescription = "Airplane mode settings",
                                active = state.airplaneModeEnabled,
                                activeColor = SignalActiveAmber,
                                size = 56.dp,
                                tag = "cc_airplane_tile",
                                onClick = onAirplane
                            )
                            GlassCircleButton(
                                icon = Icons.Rounded.SignalCellularAlt,
                                contentDescription = "Mobile data panel",
                                active = state.mobileDataEnabled,
                                activeColor = SignalActiveGreen,
                                size = 56.dp,
                                tag = "cc_data_tile",
                                onClick = onMobileData
                            )
                        }
                    }
                }

                // Media Player Card
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(172.dp),
                    elevated = true,
                    contentPadding = 14.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (state.media.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = accent,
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
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = stringResource(R.string.cd_skip_prev),
                                    tint = palette.contentPrimary
                                )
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
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = stringResource(R.string.cd_skip_next),
                                    tint = palette.contentPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Middle Section: Vertical Sliders + Quick Utility Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Brightness vertical capsule slider
                GlassVerticalSlider(
                    value = state.brightness,
                    icon = Icons.Rounded.Brightness6,
                    contentDescription = stringResource(R.string.cd_brightness_slider),
                    onValueChange = onBrightnessChange,
                    modifier = Modifier
                        .weight(1f)
                        .height(170.dp)
                        .testTag("cc_brightness_slider")
                )
                // Volume vertical capsule slider
                GlassVerticalSlider(
                    value = state.volume,
                    icon = Icons.Rounded.VolumeUp,
                    contentDescription = stringResource(R.string.cd_volume_slider),
                    onValueChange = onVolumeChange,
                    modifier = Modifier
                        .weight(1f)
                        .height(170.dp)
                        .testTag("cc_volume_slider")
                )
            }

            // Bottom Quick Utility Grid adapts to tileDensity
            if (tileDensity == TileLayoutDensity.COMPACT) {
                GlassCard(elevated = true, contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        GlassCircleButton(
                            icon = Icons.Rounded.FlashlightOn,
                            contentDescription = "Flashlight",
                            active = state.flashlightEnabled,
                            activeColor = SignalActiveAmber,
                            tag = "cc_flashlight_tile",
                            onClick = onFlashlight
                        )
                        GlassCircleButton(
                            icon = Icons.Rounded.ScreenLockRotation,
                            contentDescription = "Rotation lock",
                            active = state.rotationLocked,
                            activeColor = accent,
                            tag = "cc_rotation_tile",
                            onClick = onRotationLock
                        )
                        GlassCircleButton(
                            icon = Icons.Rounded.DoNotDisturbOn,
                            contentDescription = "Do Not Disturb",
                            active = state.dndEnabled,
                            activeColor = Color(0xFF7C3AED),
                            tag = "cc_dnd_tile",
                            onClick = onDnd
                        )
                        GlassCircleButton(
                            icon = Icons.Rounded.Videocam,
                            contentDescription = "Screen record shortcut",
                            active = false,
                            tag = "cc_record_tile",
                            onClick = onScreenRecord
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassToggleTile(
                        title = "Flashlight",
                        subtitle = if (state.flashlightEnabled) "On" else "Off",
                        icon = Icons.Rounded.FlashlightOn,
                        active = state.flashlightEnabled,
                        activeColor = SignalActiveAmber,
                        tag = "cc_flashlight_tile",
                        onClick = onFlashlight,
                        modifier = Modifier.weight(1f)
                    )
                    GlassToggleTile(
                        title = "Rotation",
                        subtitle = if (state.rotationLocked) "Locked" else "Auto",
                        icon = Icons.Rounded.ScreenLockRotation,
                        active = state.rotationLocked,
                        activeColor = accent,
                        tag = "cc_rotation_tile",
                        onClick = onRotationLock,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassToggleTile(
                        title = "Do Not Disturb",
                        subtitle = if (state.dndEnabled) "Silenced" else "Normal",
                        icon = Icons.Rounded.DoNotDisturbOn,
                        active = state.dndEnabled,
                        activeColor = Color(0xFF7C3AED),
                        tag = "cc_dnd_tile",
                        onClick = onDnd,
                        modifier = Modifier.weight(1f)
                    )
                    GlassToggleTile(
                        title = "Screen Record",
                        subtitle = "Shortcut",
                        icon = Icons.Rounded.Videocam,
                        active = false,
                        tag = "cc_record_tile",
                        onClick = onScreenRecord,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(56.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.45f))
            )
        }
    }
}

@Composable
private fun GlassVerticalSlider(
    value: Float,
    icon: ImageVector,
    contentDescription: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape((tokens.cornerRadius * 1.1f).coerceAtLeast(24.dp))
    val fillFraction = value.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.surfaceFillElevated)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(palette.surfaceBorderTop, palette.surfaceBorderBottom)
                ),
                shape = shape
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val next = (1f - (change.position.y / size.height.toFloat())).coerceIn(0.02f, 1f)
                        onValueChange(next)
                    },
                    onDragEnd = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(fillFraction)
                .align(Alignment.BottomCenter)
                .background(Color.White.copy(alpha = if (palette.isDark) 0.9f else 0.95f))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${(fillFraction * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = if (fillFraction > 0.34f) Color(0xFF0F172A) else palette.contentPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (fillFraction > 0.22f) Color(0xFF0F172A) else palette.contentPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
