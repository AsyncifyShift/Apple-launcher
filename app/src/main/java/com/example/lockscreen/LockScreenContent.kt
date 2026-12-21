package com.example.lockscreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.data.LockClockStyle
import com.example.core.ui.GlassCard
import com.example.core.ui.GlassCircleButton
import com.example.core.ui.WallpaperBackground
import com.example.ui.theme.FlowMotion
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalGlassTokens
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockScreenContent(
    state: LockScreenUiState,
    isPreviewMode: Boolean,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAll: () -> Unit,
    onSwipeUnlock: () -> Unit,
    modifier: Modifier = Modifier,
    onMediaPlayPause: () -> Unit = {},
    onMediaNext: () -> Unit = {},
    onDismissScamTip: () -> Unit = {}
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state.showSeconds) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(if (state.showSeconds) 1_000L else 15_000L)
        }
    }

    val hourText = remember(nowMillis) { SimpleDateFormat("HH", Locale.getDefault()).format(Date(nowMillis)) }
    val minuteText = remember(nowMillis) { SimpleDateFormat("mm", Locale.getDefault()).format(Date(nowMillis)) }
    val timeText = remember(nowMillis, state.showSeconds) {
        val pattern = if (state.showSeconds) "HH:mm:ss" else "HH:mm"
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(nowMillis))
    }

    val clockWeight = remember(state.clockWeight) { FontWeight(state.clockWeight.numericWeight) }
    val clockColor = remember(state.clockColorHex) { Color(state.clockColorHex) }
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val cardRadius = tokens.cornerRadius.coerceAtLeast(28.dp)

    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var isUnlockingMorph by remember { mutableStateOf(false) }
    var flowExpanded by remember { mutableStateOf(false) }

    // Fluid shared-style clock morph toward top-left home position when unlocking
    val unlockProgress by animateFloatAsState(
        targetValue = if (isUnlockingMorph) 1f else 0f,
        animationSpec = FlowMotion.snappySpring(),
        label = "clock_unlock_morph"
    )

    LaunchedEffect(isUnlockingMorph) {
        if (isUnlockingMorph) {
            delay(180L)
            isUnlockingMorph = false
            onSwipeUnlock()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragOffsetY < -130f) {
                            isUnlockingMorph = true
                        }
                        dragOffsetY = 0f
                    },
                    onDragCancel = { dragOffsetY = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        if (dragAmount < 0 || dragOffsetY < 0) {
                            dragOffsetY = (dragOffsetY + dragAmount).coerceIn(-380f, 0f)
                        }
                    }
                )
            }
    ) {
        WallpaperBackground(
            presetId = state.wallpaperId,
            customUri = state.customWallpaperUri,
            blurStrength = state.depthBlur.coerceAtLeast(tokens.blurStrength * 0.16f),
            scrimAlpha = if (palette.isDark) 0.16f else 0.10f,
            meshOverlayAlpha = 0.28f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, (dragOffsetY * 0.42f).roundToInt()) }
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Top Flow Pill built on reusable GlassCard + optional Preview Exit pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.showFlowPill) {
                    val hasMedia = state.media.hasSession
                    GlassCard(
                        onClick = { flowExpanded = !flowExpanded },
                        elevated = true,
                        activeGlow = hasMedia && state.media.isPlaying,
                        cornerRadius = 32.dp,
                        contentPadding = 12.dp,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .animateContentSize(animationSpec = FlowMotion.bouncySpring())
                            .testTag("lock_flow_pill")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (hasMedia && state.media.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                    contentDescription = "Flow activity",
                                    tint = tokens.accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (hasMedia) state.media.title else "Flow • ${state.groupedNotifications.sumOf { it.items.size }} updates",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.contentPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (flowExpanded && hasMedia) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = state.media.artist.ifBlank { state.media.appName },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.contentSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    IconButton(onClick = onMediaPlayPause) {
                                        Icon(
                                            imageVector = if (state.media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = stringResource(R.string.cd_play_pause),
                                            tint = palette.contentPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(onClick = onMediaNext) {
                                        Icon(
                                            imageVector = Icons.Rounded.SkipNext,
                                            contentDescription = stringResource(R.string.cd_skip_next),
                                            tint = palette.contentPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                if (isPreviewMode) {
                    Spacer(modifier = Modifier.width(10.dp))
                    GlassCard(
                        onClick = { isUnlockingMorph = true },
                        cornerRadius = 32.dp,
                        shape = CircleShape,
                        elevated = true,
                        contentPadding = 10.dp,
                        modifier = Modifier.testTag("lock_preview_close")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Exit preview", tint = palette.contentPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Exit", style = MaterialTheme.typography.labelLarge, color = palette.contentPrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Clock Hero supporting 5 styles with unlock morph
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val scale = 1f - (unlockProgress * 0.32f)
                        scaleX = scale
                        scaleY = scale
                        translationY = -unlockProgress * 90f
                        translationX = -unlockProgress * 85f
                        alpha = 1f - (unlockProgress * 0.55f)
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.5.sp
                        ),
                        color = clockColor.copy(alpha = 0.90f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LockClockRenderer(
                        style = state.clockStyle,
                        hourText = hourText,
                        minuteText = minuteText,
                        timeText = timeText,
                        weight = clockWeight,
                        color = clockColor
                    )
                }
            }

            state.statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                GlassCard(elevated = true, cornerRadius = cardRadius, contentPadding = 10.dp) {
                    Text(text = msg, style = MaterialTheme.typography.labelMedium, color = palette.contentPrimary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Notification stack + honest Scam-Safety Tip Card
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.showScamSafetyTip) {
                    item(key = "scam_safety_tip") {
                        GlassCard(
                            elevated = true,
                            cornerRadius = cardRadius,
                            contentPadding = 14.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = "Safety tip",
                                    tint = tokens.accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Safety Tip",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.contentPrimary
                                    )
                                    Text(
                                        text = "Never share one-time codes or screen access with unexpected callers. Banks won't ask for your PIN.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.contentSecondary
                                    )
                                }
                                IconButton(onClick = onDismissScamTip) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss tip",
                                        tint = palette.contentSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (state.groupedNotifications.isNotEmpty()) {
                    item(key = "notif_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Notifications",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.contentPrimary
                            )
                            TextButton(onClick = onClearAll) {
                                Text(text = "Clear all", color = palette.contentPrimary)
                            }
                        }
                    }

                    state.groupedNotifications.forEach { group ->
                        items(group.items, key = { it.key }) { item ->
                            val dismissState = rememberSwipeToDismissBoxState()
                            LaunchedEffect(dismissState.currentValue) {
                                if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
                                    onDismissNotification(item.key)
                                }
                            }
                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {},
                                content = {
                                    GlassCard(
                                        elevated = true,
                                        cornerRadius = cardRadius,
                                        contentPadding = 14.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = group.appName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = palette.contentSecondary
                                                )
                                                IconButton(onClick = { onDismissNotification(item.key) }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = stringResource(R.string.cd_dismiss_notification),
                                                        tint = palette.contentSecondary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = palette.contentPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (item.text.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = item.text,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = palette.contentSecondary,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                } else {
                    item(key = "empty_notif") {
                        AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
                            GlassCard(elevated = true, cornerRadius = cardRadius, contentPadding = 14.dp) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.NotificationsNone, contentDescription = null, tint = palette.contentSecondary, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "All caught up • Swipe up to unlock",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.contentPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom elastic shortcuts + swipe-up hint
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleButton(
                    icon = Icons.Rounded.FlashlightOn,
                    contentDescription = stringResource(R.string.cd_flashlight_shortcut),
                    active = state.flashlightOn,
                    activeColor = Color.White,
                    size = 58.dp,
                    tag = "lock_flashlight_button",
                    onClick = onToggleFlashlight
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { isUnlockingMorph = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null,
                        tint = palette.contentPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (state.appPinEnabled) "Swipe up for PIN pad" else stringResource(R.string.hint_swipe_unlock),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.contentPrimary.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(116.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(palette.contentPrimary.copy(alpha = 0.78f))
                    )
                }

                GlassCircleButton(
                    icon = Icons.Rounded.CameraAlt,
                    contentDescription = stringResource(R.string.cd_camera_shortcut),
                    active = false,
                    size = 58.dp,
                    tag = "lock_camera_button",
                    onClick = onOpenCamera
                )
            }

            Text(
                text = "Hold Vol+ and Vol- together for safe-mode escape",
                style = MaterialTheme.typography.labelSmall,
                color = palette.contentSecondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun LockClockRenderer(
    style: LockClockStyle,
    hourText: String,
    minuteText: String,
    timeText: String,
    weight: FontWeight,
    color: Color
) {
    when (style) {
        LockClockStyle.STACKED -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = hourText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = InterFontFamily,
                        fontSize = 104.sp,
                        lineHeight = 96.sp,
                        fontWeight = weight,
                        fontFeatureSettings = "tnum"
                    ),
                    color = color
                )
                Text(
                    text = minuteText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = InterFontFamily,
                        fontSize = 104.sp,
                        lineHeight = 94.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = color.copy(alpha = 0.92f)
                )
            }
        }
        LockClockStyle.OUTLINED -> {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = InterFontFamily,
                    fontSize = 84.sp,
                    lineHeight = 88.sp,
                    fontWeight = FontWeight.Bold,
                    drawStyle = Stroke(width = 4f),
                    fontFeatureSettings = "tnum"
                ),
                color = color,
                textAlign = TextAlign.Center
            )
        }
        LockClockStyle.BOLD -> {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = InterFontFamily,
                    fontSize = 90.sp,
                    lineHeight = 94.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-4).sp,
                    fontFeatureSettings = "tnum"
                ),
                color = color
            )
        }
        LockClockStyle.MINIMAL -> {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = InterFontFamily,
                    fontSize = 68.sp,
                    lineHeight = 72.sp,
                    fontWeight = FontWeight.Thin,
                    letterSpacing = 1.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = color
            )
        }
        LockClockStyle.DEPTH -> {
            Box(contentAlignment = Alignment.BottomCenter) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = InterFontFamily,
                        fontSize = 96.sp,
                        lineHeight = 100.sp,
                        fontWeight = weight,
                        letterSpacing = (-3).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = color,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                ) {
                    val path = Path().apply {
                        moveTo(0f, size.height * 0.65f)
                        quadraticTo(size.width * 0.35f, 0f, size.width * 0.65f, size.height * 0.45f)
                        quadraticTo(size.width * 0.85f, size.height * 0.72f, size.width, size.height * 0.25f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)
                        )
                    )
                }
            }
        }
    }
}
