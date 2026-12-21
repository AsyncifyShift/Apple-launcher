package com.example.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FlowMotion
import com.example.ui.theme.LocalGlassTokens
import kotlin.random.Random

/**
 * Lightweight cached noise grain points for tactile frosted-glass depth.
 * Automatically disabled when reduceEffects is enabled.
 */
@Composable
fun GlassNoiseGrain(modifier: Modifier = Modifier) {
    val tokens = LocalGlassTokens.current
    if (tokens.reduceEffects) return

    val grainPoints = remember {
        val rng = Random(42)
        List(90) { Triple(rng.nextFloat(), rng.nextFloat(), rng.nextFloat()) }
    }
    val tint = if (tokens.palette.isDark) Color.White else Color.Black

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        grainPoints.forEach { (nx, ny, alphaFactor) ->
            drawCircle(
                color = tint.copy(alpha = 0.018f + alphaFactor * 0.022f),
                radius = 1.2f,
                center = Offset(nx * w, ny * h)
            )
        }
    }
}

/**
 * Luminous frosted-glass card with:
 * - Adjustable blur tint & transparency
 * - Diagonal specular rim highlight
 * - Optional noise grain
 * - Elastic squash (0.94x) + spring overshoot on press
 * - Finger-following luminous light spot via pointerInput
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    cornerRadius: Dp = LocalGlassTokens.current.cornerRadius,
    shape: Shape = RoundedCornerShape(cornerRadius),
    tintColor: Color? = null,
    activeGlow: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val blurAlphaBoost = (tokens.blurStrength * 0.14f).coerceIn(0f, 0.14f)

    val baseFill = tintColor ?: if (elevated) palette.surfaceFillElevated else palette.surfaceFill
    val adjustedFill = baseFill.copy(alpha = (baseFill.alpha + blurAlphaBoost).coerceAtMost(0.95f))

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null && !tokens.reduceEffects) 0.94f else 1f,
        animationSpec = FlowMotion.pressSpring(),
        label = "flow_press_scale"
    )

    var touchSpot by remember { mutableStateOf<Offset?>(null) }

    val borderBrush = remember(palette.surfaceBorderTop, palette.surfaceBorderBottom) {
        Brush.linearGradient(
            colors = listOf(
                palette.surfaceBorderTop,
                palette.surfaceBorderBottom,
                palette.surfaceBorderTop.copy(alpha = 0.35f)
            )
        )
    }
    val sheenBrush = remember(palette.specularGlow) {
        Brush.verticalGradient(
            0f to palette.specularGlow,
            0.38f to Color.Transparent,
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
            .then(
                if (activeGlow && !tokens.reduceEffects) {
                    Modifier.drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(palette.innerLightGlow, Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.2f),
                                radius = size.maxDimension * 0.9f
                            )
                        )
                    }
                } else Modifier
            )
            .then(
                if (onClick != null && !tokens.reduceEffects) {
                    Modifier.pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            touchSpot = down.position
                            waitForUpOrCancellation()
                            touchSpot = null
                        }
                    }
                } else Modifier
            )
            .drawBehind {
                touchSpot?.let { spot ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                            center = spot,
                            radius = size.maxDimension * 0.65f
                        )
                    )
                }
            }
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = Color.White.copy(alpha = 0.32f)),
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        if (!tokens.reduceEffects) {
            GlassNoiseGrain(modifier = Modifier.matchParentSize())
        }
        Box(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    activeColor: Color = LocalGlassTokens.current.accentColor,
    size: Dp = 54.dp,
    tag: String? = null,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var touchSpot by remember { mutableStateOf<Offset?>(null) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !tokens.reduceEffects) 0.91f else 1f,
        animationSpec = FlowMotion.pressSpring(),
        label = "circle_elastic_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (active) activeColor else palette.inactiveTileFill,
        animationSpec = FlowMotion.snappySpring(),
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
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(touchSize)
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (active && !tokens.reduceEffects) {
                    Modifier.drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                                radius = this.size.maxDimension * 0.72f
                            )
                        )
                    }
                } else Modifier
            )
            .then(
                if (!tokens.reduceEffects) {
                    Modifier.pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            touchSpot = down.position
                            waitForUpOrCancellation()
                            touchSpot = null
                        }
                    }
                } else Modifier
            )
            .drawBehind {
                touchSpot?.let { spot ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                            center = spot,
                            radius = this.size.maxDimension * 0.75f
                        )
                    )
                }
            }
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(palette.surfaceBorderTop, palette.surfaceBorderBottom)
                ),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f))
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(if (tokens.easyMode) 26.dp else 22.dp)
        )
    }
}

@Composable
fun GlassToggleTile(
    title: String,
    icon: ImageVector,
    active: Boolean,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    activeColor: Color = LocalGlassTokens.current.accentColor,
    tag: String? = null,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var touchSpot by remember { mutableStateOf<Offset?>(null) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !tokens.reduceEffects) 0.94f else 1f,
        animationSpec = FlowMotion.pressSpring(),
        label = "tile_elastic_scale"
    )
    val tileColor by animateColorAsState(
        targetValue = if (active) activeColor.copy(alpha = 0.9f) else palette.inactiveTileFill,
        animationSpec = FlowMotion.snappySpring(),
        label = "tile_color"
    )
    val fgColor = if (active) Color.White else palette.contentPrimary
    val subColor = if (active) Color.White.copy(alpha = 0.8f) else palette.contentSecondary
    val shape = RoundedCornerShape((tokens.cornerRadius * 0.92f).coerceAtLeast(22.dp))

    Box(
        modifier = modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(tileColor)
            .then(
                if (!tokens.reduceEffects) {
                    Modifier.pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            touchSpot = down.position
                            waitForUpOrCancellation()
                            touchSpot = null
                        }
                    }
                } else Modifier
            )
            .drawBehind {
                touchSpot?.let { spot ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                            center = spot,
                            radius = size.maxDimension * 0.7f
                        )
                    )
                }
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(palette.surfaceBorderTop.copy(alpha = if (active) 0.65f else 0.5f), palette.surfaceBorderBottom)
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.3f))
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (active) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = fgColor,
                    modifier = Modifier.size(21.dp)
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
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
}
