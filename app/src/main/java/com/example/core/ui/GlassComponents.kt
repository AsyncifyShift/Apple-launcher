package com.example.core.ui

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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.ui.theme.accentGradientCompanion
import kotlin.random.Random

/**
 * Custom drawBehind layered shadow:
 * - Soft large ambient shadow (multi-pass feathered spread)
 * - Tight small contact shadow directly beneath the element
 * - Optional bright colored glow halo for active elements
 * Works identically on hardware/software Canvas and all Android API levels without clipping.
 */
fun Modifier.layeredGlassShadow(
    cornerRadius: Dp,
    ambientColor: Color,
    tightColor: Color,
    glowColor: Color? = null,
    isCircle: Boolean = false
): Modifier = this.drawBehind {
    fun drawLayeredRect(
        color: Color,
        offsetY: Float,
        spread: Float
    ) {
        if (color.alpha <= 0.002f) return
        val r = if (isCircle) {
            (size.minDimension / 2f) + spread
        } else {
            (cornerRadius.toPx() + spread).coerceAtLeast(0f)
        }
        drawRoundRect(
            color = color,
            topLeft = Offset(-spread, -spread + offsetY),
            size = Size(size.width + spread * 2f, size.height + spread * 2f),
            cornerRadius = CornerRadius(r, r)
        )
    }

    // Soft large ambient shadow (outer -> inner feathered passes)
    val ambientSteps = 5
    for (i in ambientSteps downTo 1) {
        val t = i / ambientSteps.toFloat()
        val spread = (t * 14.dp.toPx())
        val offsetY = (4.dp.toPx() + t * 9.dp.toPx())
        val passAlpha = ambientColor.alpha * (0.10f + (1f - t) * 0.14f)
        drawLayeredRect(ambientColor.copy(alpha = passAlpha), offsetY, spread)
    }

    // Tight small contact shadow directly under edge
    drawLayeredRect(tightColor.copy(alpha = tightColor.alpha * 0.30f), 3.dp.toPx(), 2.5.dp.toPx())
    drawLayeredRect(tightColor.copy(alpha = tightColor.alpha * 0.42f), 1.5.dp.toPx(), 0.8.dp.toPx())

    // Optional bright luminous accent glow bloom
    if (glowColor != null && glowColor.alpha > 0.01f) {
        for (i in 4 downTo 1) {
            val t = i / 4f
            val spread = t * 12.dp.toPx()
            val offsetY = t * 3.dp.toPx()
            drawLayeredRect(glowColor.copy(alpha = glowColor.alpha * (0.12f + (1f - t) * 0.16f)), offsetY, spread)
        }
    }
}

/**
 * Lightweight cached noise grain points for tactile frosted-glass texture.
 * Automatically disabled when reduceEffects is enabled.
 */
@Composable
fun GlassNoiseGrain(modifier: Modifier = Modifier) {
    val tokens = LocalGlassTokens.current
    if (tokens.reduceEffects) return

    val grainPoints = remember {
        val rng = Random(42)
        List(72) { Triple(rng.nextFloat(), rng.nextFloat(), rng.nextFloat()) }
    }
    val tint = if (tokens.palette.isDark) Color.White else Color.Black

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        grainPoints.forEach { (nx, ny, alphaFactor) ->
            drawCircle(
                color = tint.copy(alpha = 0.015f + alphaFactor * 0.018f),
                radius = 1.1f,
                center = Offset(nx * w, ny * h)
            )
        }
    }
}

/**
 * Single reusable GlassCard used across Launcher dock, widgets, Control Center,
 * Lock Screen, Settings, and Onboarding:
 * - Layered drawBehind shadow (soft large + tight small + optional accent glow)
 * - Semi-transparent white glass fill (12-20% dark, 40-60% light) on API 31+
 *   or richer tinted opaque fallback on Android < 12 / reduceEffects
 * - 1dp diagonal gradient border (white 40% to 5% alpha)
 * - Soft inner top-edge highlight + crisp specular hairline
 * - Subtle cached noise grain
 * - Finger-following luminous light spot via pointerInput
 * - Spring press animation scaling to 0.95f with haptics
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    cornerRadius: Dp = LocalGlassTokens.current.cornerRadius,
    shape: Shape = RoundedCornerShape(cornerRadius),
    isCircle: Boolean = false,
    tintColor: Color? = null,
    activeGlow: Boolean = false,
    glowColor: Color? = null,
    enableShadow: Boolean = true,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val haptics = LocalHapticFeedback.current
    val useOpaqueFallback = !tokens.supportsRealtimeBlur || tokens.reduceEffects

    val fillBrush = remember(tintColor, elevated, palette, useOpaqueFallback, tokens.accentColor) {
        when {
            tintColor != null -> Brush.verticalGradient(
                listOf(tintColor, tintColor.copy(alpha = (tintColor.alpha * 0.78f).coerceAtLeast(0.08f)))
            )
            useOpaqueFallback -> {
                val base = if (elevated) palette.fallbackElevatedFill else palette.fallbackFill
                Brush.verticalGradient(listOf(base, base.copy(alpha = (base.alpha * 0.92f))))
            }
            elevated -> Brush.verticalGradient(
                listOf(palette.surfaceFillElevated, palette.surfaceFillElevatedBottom)
            )
            else -> Brush.verticalGradient(
                listOf(palette.surfaceFill, palette.surfaceFillBottom)
            )
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null && !tokens.reduceEffects) tokens.pressScale else 1f,
        animationSpec = FlowMotion.pressSpring(),
        label = "flow_press_scale"
    )

    var touchSpot by remember { mutableStateOf<Offset?>(null) }

    val borderBrush = remember(palette.surfaceBorderTop, palette.surfaceBorderBottom) {
        Brush.linearGradient(
            colors = listOf(
                palette.surfaceBorderTop,
                palette.surfaceBorderTop.copy(alpha = palette.surfaceBorderTop.alpha * 0.42f),
                palette.surfaceBorderBottom
            )
        )
    }
    val topHighlightBrush = remember(palette.specularGlow) {
        Brush.verticalGradient(
            0f to palette.specularGlow,
            0.28f to Color.Transparent,
            1f to Color.Transparent
        )
    }
    val resolvedGlow = if (activeGlow && !tokens.reduceEffects) {
        (glowColor ?: tokens.accentColor).copy(alpha = if (palette.isDark) 0.42f else 0.30f)
    } else null

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (enableShadow && !tokens.reduceEffects) {
                    Modifier.layeredGlassShadow(
                        cornerRadius = cornerRadius,
                        ambientColor = palette.shadowAmbient,
                        tightColor = palette.shadowTight,
                        glowColor = resolvedGlow,
                        isCircle = isCircle
                    )
                } else Modifier
            )
            .clip(shape)
            .background(fillBrush)
            .background(topHighlightBrush)
            .then(
                if (activeGlow && !tokens.reduceEffects) {
                    Modifier.drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    (glowColor ?: tokens.accentColor).copy(alpha = 0.24f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, 0f),
                                radius = size.maxDimension * 0.95f
                            )
                        )
                    }
                } else Modifier
            )
            .drawBehind {
                // Soft inner highlight line right along the top edge
                val insetX = if (isCircle) size.width * 0.24f else cornerRadius.toPx().coerceAtMost(size.width * 0.35f) * 0.72f
                if (size.width > insetX * 2f + 8f) {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                palette.innerTopLine,
                                Color.Transparent
                            ),
                            startX = insetX,
                            endX = size.width - insetX
                        ),
                        start = Offset(insetX, 1.dp.toPx()),
                        end = Offset(size.width - insetX, 1.dp.toPx()),
                        strokeWidth = 1.25.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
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
                            colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                            center = spot,
                            radius = size.maxDimension * 0.7f
                        )
                    )
                }
            }
            .border(width = tokens.borderWidth, brush = borderBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = Color.White.copy(alpha = 0.32f))
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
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
        targetValue = if (isPressed && !tokens.reduceEffects) tokens.pressScale else 1f,
        animationSpec = FlowMotion.pressSpring(),
        label = "circle_elastic_scale"
    )
    val companion = remember(activeColor) { accentGradientCompanion(activeColor) }
    val useFallback = !tokens.supportsRealtimeBlur || tokens.reduceEffects
    val bgBrush = if (active) {
        if (activeColor == Color.White) {
            Brush.linearGradient(listOf(Color.White, Color(0xFFE2E8F0)))
        } else {
            Brush.linearGradient(listOf(activeColor, companion))
        }
    } else {
        val base = if (useFallback) palette.fallbackFill else palette.inactiveTileFill
        Brush.verticalGradient(listOf(base, base.copy(alpha = (base.alpha * 0.72f).coerceAtLeast(0.08f))))
    }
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
            .then(
                if (!tokens.reduceEffects) {
                    Modifier.layeredGlassShadow(
                        cornerRadius = touchSize / 2,
                        ambientColor = palette.shadowAmbient,
                        tightColor = palette.shadowTight,
                        glowColor = if (active) activeColor.copy(alpha = 0.55f) else null,
                        isCircle = true
                    )
                } else Modifier
            )
            .size(touchSize)
            .clip(CircleShape)
            .background(bgBrush)
            .background(
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = if (active) 0.34f else palette.specularGlow.alpha),
                    0.42f to Color.Transparent,
                    1f to Color.Transparent
                )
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
                            colors = listOf(Color.White.copy(alpha = 0.38f), Color.Transparent),
                            center = spot,
                            radius = this.size.maxDimension * 0.75f
                        )
                    )
                }
            }
            .border(
                width = tokens.borderWidth,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (active) 0.58f else palette.surfaceBorderTop.alpha),
                        palette.surfaceBorderBottom
                    )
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
    val companion = remember(activeColor) { accentGradientCompanion(activeColor) }
    val tileRadius = tokens.tileCornerRadius
    val shape = RoundedCornerShape(tileRadius)
    val fgColor = if (active) Color.White else palette.contentPrimary
    val subColor = if (active) Color.White.copy(alpha = 0.78f) else palette.contentSecondary
    val useFallback = !tokens.supportsRealtimeBlur || tokens.reduceEffects

    val tileBrush = if (active) {
        Brush.linearGradient(listOf(activeColor, companion))
    } else {
        val base = if (useFallback) palette.fallbackFill else palette.inactiveTileFill
        Brush.verticalGradient(listOf(base, base.copy(alpha = (base.alpha * 0.70f).coerceAtLeast(0.08f))))
    }

    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var touchSpot by remember { mutableStateOf<Offset?>(null) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !tokens.reduceEffects) tokens.pressScale else 1f,
        animationSpec = FlowMotion.pressSpring(),
        label = "tile_elastic_scale"
    )

    Box(
        modifier = modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (!tokens.reduceEffects) {
                    Modifier.layeredGlassShadow(
                        cornerRadius = tileRadius,
                        ambientColor = palette.shadowAmbient,
                        tightColor = palette.shadowTight,
                        glowColor = if (active) activeColor.copy(alpha = 0.50f) else null
                    )
                } else Modifier
            )
            .clip(shape)
            .background(tileBrush)
            .background(
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = if (active) 0.28f else palette.specularGlow.alpha),
                    0.35f to Color.Transparent,
                    1f to Color.Transparent
                )
            )
            .drawBehind {
                val insetX = tileRadius.toPx() * 0.6f
                if (size.width > insetX * 2f + 8f) {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = if (active) 0.65f else palette.innerTopLine.alpha), Color.Transparent),
                            startX = insetX,
                            endX = size.width - insetX
                        ),
                        start = Offset(insetX, 1.dp.toPx()),
                        end = Offset(size.width - insetX, 1.dp.toPx()),
                        strokeWidth = 1.25.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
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
                            colors = listOf(Color.White.copy(alpha = 0.30f), Color.Transparent),
                            center = spot,
                            radius = size.maxDimension * 0.72f
                        )
                    )
                }
            }
            .border(
                width = tokens.borderWidth,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (active) 0.55f else palette.surfaceBorderTop.alpha),
                        palette.surfaceBorderBottom
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.32f))
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        if (!tokens.reduceEffects) {
            GlassNoiseGrain(modifier = Modifier.matchParentSize())
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            if (active) listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.14f))
                            else listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.08f))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = if (active) 0.38f else 0.22f), CircleShape),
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
        modifier = modifier.padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
