package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Luminous Accent Palette (open, original colors — no brand trademarks)
val FlowSky = Color(0xFF38BDF8)
val FlowAzure = Color(0xFF2563EB)
val FlowIris = Color(0xFF7C3AED)
val FlowAurora = Color(0xFF14B8A6)
val FlowRose = Color(0xFFF43F5E)
val FlowApricot = Color(0xFFF59E0B)
val FlowEmerald = Color(0xFF10B981)

// Rich Atmospheric Backdrop Bases (never plain flat black or gray)
val DeepObsidian = Color(0xFF0A1024)
val MidnightSlate = Color(0xFF121C3A)
val SmokedGlassDark = Color(0xFF1A284C)
val TextLightPrimary = Color(0xFFF8FAFC)
val TextLightSecondary = Color(0x99F8FAFC) // Exact 60% alpha secondary text

// Light Backdrop Bases
val MistWhite = Color(0xFFE8F0FF)
val FrostLight = Color(0xFFFFFFFF)
val SoftIceSlate = Color(0xFFD8E5FA)
val TextDarkPrimary = Color(0xFF0F172A)
val TextDarkSecondary = Color(0x990F172A) // Exact 60% alpha secondary text

// Status Colors
val SignalActiveBlue = Color(0xFF3B82F6)
val SignalActiveGreen = Color(0xFF10B981)
val SignalActiveAmber = Color(0xFFF59E0B)
val SignalActiveCoral = Color(0xFFF43F5E)

/**
 * Computes a bright harmonized companion color for accent gradients & glows.
 */
fun accentGradientCompanion(accent: Color): Color {
    // Shift gently toward bright cyan, violet, or warm rose depending on dominant channel
    return when {
        accent.red > accent.blue && accent.red > accent.green -> lerp(accent, Color(0xFFFB7185), 0.35f)
        accent.green > accent.red && accent.green > accent.blue -> lerp(accent, Color(0xFF38BDF8), 0.38f)
        else -> lerp(accent, Color(0xFFA855F7), 0.38f)
    }
}

@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val surfaceFill: Color,
    val surfaceFillBottom: Color,
    val surfaceFillElevated: Color,
    val surfaceFillElevatedBottom: Color,
    val surfaceBorderTop: Color,
    val surfaceBorderBottom: Color,
    val specularGlow: Color,
    val innerTopLine: Color,
    val innerLightGlow: Color,
    val shadowAmbient: Color,
    val shadowTight: Color,
    val contentPrimary: Color,
    val contentSecondary: Color,
    val scrimColor: Color,
    val sliderTrack: Color,
    val activeTileFill: Color,
    val activeTileGradientEnd: Color,
    val inactiveTileFill: Color,
    val dockFill: Color,
    val fallbackFill: Color,
    val fallbackElevatedFill: Color
)

/**
 * Dark luminous glass palette:
 * - Real frosted fill on API 31+: white 12–20% alpha (scaled by user transparency)
 * - 1dp diagonal gradient border: white 40% alpha -> 5% alpha
 * - Soft inner top highlight + layered shadows
 * - Pre-API 31 / reduceEffects fallback: richer tinted translucent fill
 */
fun darkGlassPalette(accent: Color, transparency: Float = 0.55f): GlassPalette {
    val t = transparency.coerceIn(0.15f, 0.9f)
    // Map transparency slider so default (0.55) lands right around 16% white alpha (within 12-20% range)
    val baseWhiteAlpha = (0.12f + (1f - t) * 0.16f).coerceIn(0.10f, 0.24f)
    val elevatedWhiteAlpha = (baseWhiteAlpha + 0.05f).coerceIn(0.14f, 0.28f)
    val fallbackAlpha = (0.64f + (1f - t) * 0.18f).coerceIn(0.58f, 0.86f)
    val companion = accentGradientCompanion(accent)

    return GlassPalette(
        isDark = true,
        surfaceFill = Color.White.copy(alpha = baseWhiteAlpha),
        surfaceFillBottom = Color.White.copy(alpha = (baseWhiteAlpha * 0.62f).coerceAtLeast(0.06f)),
        surfaceFillElevated = Color.White.copy(alpha = elevatedWhiteAlpha),
        surfaceFillElevatedBottom = Color.White.copy(alpha = (elevatedWhiteAlpha * 0.65f).coerceAtLeast(0.08f)),
        surfaceBorderTop = Color.White.copy(alpha = 0.40f),
        surfaceBorderBottom = Color.White.copy(alpha = 0.05f),
        specularGlow = Color.White.copy(alpha = 0.20f),
        innerTopLine = Color.White.copy(alpha = 0.36f),
        innerLightGlow = accent.copy(alpha = 0.28f),
        shadowAmbient = Color(0xFF020617).copy(alpha = 0.44f),
        shadowTight = Color(0xFF020617).copy(alpha = 0.36f),
        contentPrimary = TextLightPrimary,
        contentSecondary = TextLightSecondary,
        scrimColor = Color(0xFF070E21).copy(alpha = 0.28f),
        sliderTrack = Color.White.copy(alpha = 0.16f),
        activeTileFill = accent,
        activeTileGradientEnd = companion,
        inactiveTileFill = Color.White.copy(alpha = (baseWhiteAlpha + 0.01f).coerceIn(0.12f, 0.20f)),
        dockFill = Color.White.copy(alpha = (baseWhiteAlpha + 0.04f).coerceIn(0.14f, 0.24f)),
        fallbackFill = Color(0xFF1A2542).copy(alpha = fallbackAlpha),
        fallbackElevatedFill = Color(0xFF223055).copy(alpha = (fallbackAlpha + 0.08f).coerceAtMost(0.90f))
    )
}

/**
 * Light luminous glass palette:
 * - Real frosted fill on API 31+: white 40–60% alpha (scaled by user transparency)
 * - 1dp diagonal gradient border: white 40% alpha -> 5% alpha (elevated crispness on light)
 * - Pre-API 31 / reduceEffects fallback: richer opaque white-tinted fill
 */
fun lightGlassPalette(accent: Color, transparency: Float = 0.55f): GlassPalette {
    val t = transparency.coerceIn(0.15f, 0.9f)
    // Map transparency slider so default (0.55) lands right around 50% white alpha (within 40-60% range)
    val baseWhiteAlpha = (0.40f + (1f - t) * 0.28f).coerceIn(0.36f, 0.66f)
    val elevatedWhiteAlpha = (baseWhiteAlpha + 0.09f).coerceIn(0.46f, 0.74f)
    val fallbackAlpha = (0.78f + (1f - t) * 0.14f).coerceIn(0.72f, 0.94f)
    val companion = accentGradientCompanion(accent)

    return GlassPalette(
        isDark = false,
        surfaceFill = Color.White.copy(alpha = baseWhiteAlpha),
        surfaceFillBottom = Color.White.copy(alpha = (baseWhiteAlpha * 0.78f).coerceAtLeast(0.30f)),
        surfaceFillElevated = Color.White.copy(alpha = elevatedWhiteAlpha),
        surfaceFillElevatedBottom = Color.White.copy(alpha = (elevatedWhiteAlpha * 0.80f).coerceAtLeast(0.36f)),
        surfaceBorderTop = Color.White.copy(alpha = 0.65f),
        surfaceBorderBottom = Color.White.copy(alpha = 0.10f),
        specularGlow = Color.White.copy(alpha = 0.48f),
        innerTopLine = Color.White.copy(alpha = 0.75f),
        innerLightGlow = accent.copy(alpha = 0.22f),
        shadowAmbient = Color(0xFF1E3A8A).copy(alpha = 0.16f),
        shadowTight = Color(0xFF0F172A).copy(alpha = 0.12f),
        contentPrimary = TextDarkPrimary,
        contentSecondary = TextDarkSecondary,
        scrimColor = Color(0xFFDCE8FF).copy(alpha = 0.18f),
        sliderTrack = Color.White.copy(alpha = 0.34f),
        activeTileFill = accent,
        activeTileGradientEnd = companion,
        inactiveTileFill = Color.White.copy(alpha = baseWhiteAlpha.coerceIn(0.40f, 0.60f)),
        dockFill = Color.White.copy(alpha = (baseWhiteAlpha + 0.08f).coerceIn(0.46f, 0.68f)),
        fallbackFill = Color(0xFFF0F5FF).copy(alpha = fallbackAlpha),
        fallbackElevatedFill = Color(0xFFF7FAFF).copy(alpha = (fallbackAlpha + 0.05f).coerceAtMost(0.95f))
    )
}
