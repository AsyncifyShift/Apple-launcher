package com.example.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassTokens

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    cornerRadius: Dp = LocalGlassTokens.current.cornerRadius,
    shape: Shape = RoundedCornerShape(cornerRadius),
    tintColor: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val blurAlphaBoost = (tokens.blurStrength * 0.16f).coerceIn(0f, 0.16f)

    val baseFill = tintColor ?: if (elevated) palette.surfaceFillElevated else palette.surfaceFill
    val adjustedFill = baseFill.copy(alpha = (baseFill.alpha + blurAlphaBoost).coerceAtMost(0.92f))

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.65f),
        label = "glass_press_scale"
    )

    val borderBrush = remember(palette.surfaceBorderTop, palette.surfaceBorderBottom) {
        Brush.verticalGradient(
            colors = listOf(palette.surfaceBorderTop, palette.surfaceBorderBottom)
        )
    }
    val sheenBrush = remember(palette.specularGlow) {
        Brush.verticalGradient(
            0f to palette.specularGlow,
            0.35f to Color.Transparent,
            1f to Color.Transparent
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(adjustedFill)
            .background(sheenBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean = false,
    activeColor: Color = LocalGlassTokens.current.accentColor,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    tag: String? = null,
    onClick: () -> Unit
) {
    val palette = LocalGlassTokens.current.palette
    val haptics = LocalHapticFeedback.current
    val bgColor by animateColorAsState(
        targetValue = if (active) activeColor else palette.inactiveTileFill,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "circle_btn_bg"
    )
    val iconTint = if (active) {
        if (activeColor == Color.White) Color(0xFF0F172A) else Color.White
    } else {
        palette.contentPrimary
    }

    val touchSize = if (size < 48.dp) 48.dp else size

    Box(
        modifier = modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .size(touchSize)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(palette.surfaceBorderTop, palette.surfaceBorderBottom)
                ),
                shape = CircleShape
            )
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun GlassToggleTile(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    active: Boolean,
    activeColor: Color = LocalGlassTokens.current.accentColor,
    modifier: Modifier = Modifier,
    tag: String? = null,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val haptics = LocalHapticFeedback.current

    val tileColor by animateColorAsState(
        targetValue = if (active) activeColor.copy(alpha = 0.88f) else palette.inactiveTileFill,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tile_color"
    )
    val fgColor = if (active) Color.White else palette.contentPrimary
    val subColor = if (active) Color.White.copy(alpha = 0.82f) else palette.contentSecondary
    val shape = RoundedCornerShape((tokens.cornerRadius * 0.82f).coerceAtLeast(18.dp))

    Box(
        modifier = modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clip(shape)
            .background(tileColor)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(palette.surfaceBorderTop.copy(alpha = if (active) 0.55f else 0.45f), palette.surfaceBorderBottom)
                ),
                shape = shape
            )
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (active) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = fgColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = fgColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun GlassSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = LocalGlassTokens.current.palette.contentSecondary,
        modifier = modifier.padding(horizontal = 6.dp, vertical = 4.dp)
    )
}
