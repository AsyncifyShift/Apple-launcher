package com.example.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FlowMotion
import com.example.ui.theme.LocalGlassTokens

enum class IslandDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    HOME("launcher", "Home", Icons.Rounded.Home, "island_nav_home"),
    CONTROLS("controls", "Controls", Icons.Rounded.Tune, "island_nav_controls"),
    STYLE("settings", "Style", Icons.Rounded.Settings, "island_nav_style"),
    SETUP("onboarding", "Setup", Icons.Rounded.Shield, "island_nav_setup")
}

/**
 * Floating pill dock built directly on the shared GlassCard so it gets layered
 * shadows, real frosted white glass fill, 1dp gradient border, and top highlight.
 */
@Composable
fun FloatingIslandNavBar(
    currentRoute: String,
    isControlCenterOpen: Boolean,
    onSelect: (IslandDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val haptics = LocalHapticFeedback.current

    GlassCard(
        modifier = modifier,
        elevated = true,
        cornerRadius = 36.dp,
        shape = CircleShape,
        isCircle = false,
        contentPadding = 6.dp
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 2.dp)
        ) {
            IslandDestination.entries.forEach { dest ->
                val selected = if (dest == IslandDestination.CONTROLS) {
                    isControlCenterOpen
                } else {
                    !isControlCenterOpen && currentRoute == dest.route
                }
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()

                val fg by animateColorAsState(
                    targetValue = if (selected) Color.White else palette.contentSecondary,
                    animationSpec = FlowMotion.snappySpring(),
                    label = "island_fg"
                )
                val scale by animateFloatAsState(
                    targetValue = when {
                        isPressed && !tokens.reduceEffects -> tokens.pressScale
                        selected -> 1.02f
                        else -> 1f
                    },
                    animationSpec = FlowMotion.bouncySpring(),
                    label = "island_scale"
                )

                val pillBrush = if (selected) {
                    Brush.linearGradient(
                        listOf(tokens.accentColor, tokens.accentGradientEnd)
                    )
                } else {
                    Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                }

                Row(
                    modifier = Modifier
                        .testTag(dest.testTag)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .then(
                            if (selected && !tokens.reduceEffects) {
                                Modifier.layeredGlassShadow(
                                    cornerRadius = 24.dp,
                                    ambientColor = Color.Transparent,
                                    tightColor = palette.shadowTight,
                                    glowColor = tokens.accentColor.copy(alpha = 0.48f)
                                )
                            } else Modifier
                        )
                        .clip(CircleShape)
                        .background(pillBrush)
                        .then(
                            if (selected) {
                                Modifier.border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.10f))
                                    ),
                                    shape = CircleShape
                                )
                            } else Modifier
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(dest)
                        }
                        .height(48.dp)
                        .padding(horizontal = if (selected) 16.dp else 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = dest.icon,
                        contentDescription = dest.label,
                        tint = fg,
                        modifier = Modifier.size(20.dp)
                    )
                    if (selected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = fg
                        )
                    }
                }
            }
        }
    }
}
