package com.example.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ui.GlassCard
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.SignalActiveGreen
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GlassClockHero(
    modifier: Modifier = Modifier,
    onOpenLockPreview: () -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(nowMillis))
    }
    val palette = LocalGlassTokens.current.palette

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = dateText.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = palette.contentSecondary,
            letterSpacing = 1.4.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 62.sp,
                    lineHeight = 66.sp,
                    fontWeight = FontWeight.Light
                ),
                color = palette.contentPrimary
            )
            GlassCard(
                onClick = onOpenLockPreview,
                contentPadding = 12.dp
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Lock screen preview",
                        tint = palette.contentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Lock",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.contentPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun GlassWidgetRow(
    batteryPercent: Int,
    isCharging: Boolean,
    showBattery: Boolean,
    showCalendar: Boolean,
    onOpenControlCenter: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!showBattery && !showCalendar) return

    val todayDay = remember { SimpleDateFormat("d", Locale.getDefault()).format(Date()) }
    val todayWeekday = remember { SimpleDateFormat("EEE", Locale.getDefault()).format(Date()).uppercase() }
    val todayMonth = remember { SimpleDateFormat("MMMM", Locale.getDefault()).format(Date()) }
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showBattery) {
            GlassCard(
                modifier = Modifier.weight(1f),
                onClick = onOpenControlCenter,
                contentPadding = 14.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.size(50.dp), contentAlignment = Alignment.Center) {
                        val trackColor = palette.sliderTrack
                        val arcColor = if (isCharging) SignalActiveGreen else tokens.accentColor
                        Canvas(modifier = Modifier.size(50.dp)) {
                            val stroke = 5.dp.toPx()
                            val inset = stroke / 2f
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = arcColor,
                                startAngle = -90f,
                                sweepAngle = (batteryPercent / 100f) * 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        if (isCharging) {
                            Icon(
                                imageVector = Icons.Rounded.BatteryChargingFull,
                                contentDescription = "Charging",
                                tint = SignalActiveGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = "$batteryPercent",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.contentPrimary
                            )
                        }
                    }
                    Column {
                        Text(
                            text = if (isCharging) "Charging" else "Battery",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.contentPrimary
                        )
                        Text(
                            text = "$batteryPercent% left",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.contentSecondary
                        )
                    }
                }
            }
        }

        if (showCalendar) {
            GlassCard(
                modifier = Modifier.weight(1f),
                onClick = onOpenSettings,
                contentPadding = 14.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = todayWeekday,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.accentColor
                        )
                        Text(
                            text = todayDay,
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp),
                            color = palette.contentPrimary
                        )
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "Calendar",
                                tint = palette.contentSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = todayMonth,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.contentPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Customize",
                                tint = palette.contentSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Customize",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.contentSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
