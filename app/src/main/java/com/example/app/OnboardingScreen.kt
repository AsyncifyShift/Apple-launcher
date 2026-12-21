package com.example.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.core.permissions.PermissionHelper
import com.example.core.permissions.PermissionItem
import com.example.core.permissions.PermissionKind
import com.example.core.ui.GlassCard
import com.example.core.ui.GlassSectionTitle
import com.example.core.ui.WallpaperBackground
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.SignalActiveGreen

@Composable
fun OnboardingScreen(
    wallpaperId: String,
    customWallpaperUri: String?,
    permissionHelper: PermissionHelper,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {
    var permissions by remember { mutableStateOf(permissionHelper.getAllStatuses()) }
    var currentStep by remember { mutableIntStateOf(0) }
    var showOemTips by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissions = permissionHelper.getAllStatuses()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val grantedCount = permissions.count { it.isGranted }
    val activeItem = permissions.getOrElse(currentStep) { permissions.first() }

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackground(
            presetId = wallpaperId,
            customUri = customWallpaperUri,
            blurStrength = tokens.blurStrength.coerceAtLeast(0.48f),
            scrimAlpha = if (palette.isDark) 0.22f else 0.12f,
            meshOverlayAlpha = 0.30f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("onboarding_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = palette.contentPrimary
                    )
                }
                Text(
                    text = "Permissions Setup",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.contentPrimary
                )
                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.testTag("onboarding_skip_all")
                ) {
                    Text(
                        text = stringResource(R.string.action_done),
                        color = tokens.accentColor
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Progress Summary
                GlassCard(elevated = true, contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$grantedCount of ${permissions.size} active",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.contentPrimary
                            )
                            Text(
                                text = "Step ${currentStep + 1} / ${permissions.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.accentColor
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            permissions.forEachIndexed { idx, item ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                item.isGranted -> SignalActiveGreen
                                                idx == currentStep -> tokens.accentColor
                                                else -> palette.sliderTrack
                                            }
                                        )
                                )
                            }
                        }
                        Text(
                            text = "Every permission is optional. If denied, GlassUI degrades gracefully and never crashes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.contentSecondary
                        )
                    }
                }

                // Active Step Hero Card
                AnimatedContent(targetState = activeItem, label = "onboarding_step") { item ->
                    GlassCard(elevated = true, contentPadding = 20.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (item.isGranted) SignalActiveGreen.copy(alpha = 0.22f)
                                            else tokens.accentColor.copy(alpha = 0.22f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.kind.icon(),
                                        contentDescription = item.title,
                                        tint = if (item.isGranted) SignalActiveGreen else tokens.accentColor,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = palette.contentPrimary
                                    )
                                    Text(
                                        text = if (item.isGranted) "Enabled on this device" else "Tap below to grant in System Settings",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (item.isGranted) SignalActiveGreen else palette.contentSecondary
                                    )
                                }
                            }

                            Text(
                                text = item.detailWhy,
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.contentPrimary
                            )

                            if (item.kind == PermissionKind.BATTERY_OPTIMIZATION) {
                                TextButton(onClick = { showOemTips = true }) {
                                    Text("See Xiaomi / Samsung / Huawei / Oppo guide", color = tokens.accentColor)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        permissionHelper.launchSafely(item.kind)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (item.isGranted) SignalActiveGreen else tokens.accentColor,
                                        contentColor = Color(0xFF041322)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("onboarding_grant_button")
                                ) {
                                    Text(if (item.isGranted) "Review Setting" else stringResource(R.string.action_grant))
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (currentStep < permissions.lastIndex) currentStep++
                                        else onFinish()
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("onboarding_next_button")
                                ) {
                                    Text(
                                        text = if (currentStep < permissions.lastIndex) stringResource(R.string.action_next)
                                        else stringResource(R.string.action_finish),
                                        color = palette.contentPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Checklist
                GlassSectionTitle("Live Checklist")
                GlassCard(elevated = false, contentPadding = 12.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        permissions.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { currentStep = idx }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (item.isGranted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (item.isGranted) "Granted" else "Not granted",
                                    tint = if (item.isGranted) SignalActiveGreen else palette.contentSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.contentPrimary
                                    )
                                    Text(
                                        text = item.shortWhy,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.contentSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showOemTips) {
        OemBatteryTipsDialog(onDismiss = { showOemTips = false })
    }
}

private fun PermissionKind.icon(): ImageVector = when (this) {
    PermissionKind.OVERLAY -> Icons.Rounded.Layers
    PermissionKind.ACCESSIBILITY -> Icons.Rounded.AccessibilityNew
    PermissionKind.NOTIFICATION_LISTENER -> Icons.Rounded.NotificationsActive
    PermissionKind.WRITE_SETTINGS -> Icons.Rounded.Tune
    PermissionKind.BATTERY_OPTIMIZATION -> Icons.Rounded.BatteryChargingFull
    PermissionKind.DEFAULT_LAUNCHER -> Icons.Rounded.Home
}
