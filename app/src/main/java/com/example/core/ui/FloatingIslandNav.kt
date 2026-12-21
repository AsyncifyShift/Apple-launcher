package com.example.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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

@Composable
fun FloatingIslandNavBar(
    currentRoute: String,
    isControlCenterOpen: Boolean,
    onSelect: (IslandDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val pillShape = RoundedCornerShape(36.dp)

    Box(
        modifier = modifier
            .clip(pillShape)
            .background(palette.dockFill)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(palette.surfaceBorderTop, palette.surfaceBorderBottom)
                ),
                shape = pillShape
            )
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IslandDestination.entries.forEach { dest ->
                val selected = if (dest == IslandDestination.CONTROLS) {
                    isControlCenterOpen
                } else {
                    !isControlCenterOpen && currentRoute == dest.route
                }
                val bg by animateColorAsState(
                    targetValue = if (selected) tokens.accentColor.copy(alpha = 0.28f) else Color.Transparent,
                    animationSpec = FlowMotion.snappySpring(),
                    label = "island_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) palette.contentPrimary else palette.contentSecondary,
                    animationSpec = FlowMotion.snappySpring(),
                    label = "island_fg"
                )
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.03f else 1f,
                    animationSpec = FlowMotion.bouncySpring(),
                    label = "island_scale"
                )

                Row(
                    modifier = Modifier
                        .testTag(dest.testTag)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(CircleShape)
                        .background(bg)
                        .clickable { onSelect(dest) }
                        .height(48.dp)
                        .padding(horizontal = if (selected) 14.dp else 12.dp),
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
