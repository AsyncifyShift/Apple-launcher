package com.example.lockscreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NotificationsNone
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.ui.GlassCard
import com.example.core.ui.GlassCircleButton
import com.example.core.ui.WallpaperBackground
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
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state.showSeconds) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(if (state.showSeconds) 1_000L else 15_000L)
        }
    }

    val timePattern = if (state.showSeconds) "HH:mm:ss" else "HH:mm"
    val timeText = remember(nowMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(nowMillis))
    }

    val clockWeight = remember(state.clockWeight) { FontWeight(state.clockWeight.numericWeight) }
    val clockColor = remember(state.clockColorHex) { Color(state.clockColorHex) }
    val palette = LocalGlassTokens.current.palette

    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragOffsetY < -140f) {
                            onSwipeUnlock()
                        }
                        dragOffsetY = 0f
                    },
                    onDragCancel = { dragOffsetY = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        if (dragAmount < 0 || dragOffsetY < 0) {
                            dragOffsetY = (dragOffsetY + dragAmount).coerceIn(-360f, 0f)
                        }
                    }
                )
            }
    ) {
        WallpaperBackground(
            presetId = state.wallpaperId,
            customUri = state.customWallpaperUri,
            blurStrength = state.depthBlur,
            scrimAlpha = 0.2f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, (dragOffsetY * 0.45f).roundToInt()) }
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            if (isPreviewMode) {
                GlassCard(
                    onClick = onSwipeUnlock,
                    cornerRadius = 20.dp,
                    contentPadding = 10.dp,
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("lock_preview_close")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close preview",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Exit Preview",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = dateText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.4.sp
                ),
                color = clockColor.copy(alpha = 0.92f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = InterFontFamily,
                    fontSize = if (state.showSeconds) 62.sp else 86.sp,
                    lineHeight = 92.sp,
                    fontWeight = clockWeight,
                    fontFeatureSettings = "tnum"
                ),
                color = clockColor
            )

            state.statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                GlassCard(elevated = true, contentPadding = 10.dp) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.contentPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Notification stack grouped by app
            if (state.groupedNotifications.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    TextButton(onClick = onClearAll) {
                        Text(text = "Clear all", color = Color.White.copy(alpha = 0.9f))
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.groupedNotifications.forEach { group ->
                        items(group.items, key = { it.key }) { item ->
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value != SwipeToDismissBoxValue.Settled) {
                                        onDismissNotification(item.key)
                                        true
                                    } else false
                                }
                            )
                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {},
                                content = {
                                    GlassCard(
                                        elevated = true,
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
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    androidx.compose.animation.AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
                        GlassCard(
                            contentPadding = 14.dp,
                            modifier = Modifier.padding(bottom = 18.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsNone,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "All caught up • Grant Notification Access for live alerts",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom quick action corners + Swipe-up unlock bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleButton(
                    icon = Icons.Rounded.FlashlightOn,
                    contentDescription = stringResource(R.string.cd_flashlight_shortcut),
                    active = state.flashlightOn,
                    activeColor = Color.White,
                    size = 56.dp,
                    tag = "lock_flashlight_button",
                    onClick = onToggleFlashlight
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.hint_swipe_unlock),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(110.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.72f))
                    )
                }

                GlassCircleButton(
                    icon = Icons.Rounded.CameraAlt,
                    contentDescription = stringResource(R.string.cd_camera_shortcut),
                    active = false,
                    size = 56.dp,
                    tag = "lock_camera_button",
                    onClick = onOpenCamera
                )
            }

            Text(
                text = "Hold Vol+ and Vol- together for safe-mode escape",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.56f),
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}
