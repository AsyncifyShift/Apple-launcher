package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Luminous Living Flow Accent Palette (open, original colors — no brand trademarks)
val FlowSky = Color(0xFF38BDF8)
val FlowAzure = Color(0xFF2563EB)
val FlowIris = Color(0xFF7C3AED)
val FlowAurora = Color(0xFF14B8A6)
val FlowRose = Color(0xFFF43F5E)
val FlowApricot = Color(0xFFF59E0B)
val FlowEmerald = Color(0xFF10B981)

// Dark Surfaces
val DeepObsidian = Color(0xFF040914)
val MidnightSlate = Color(0xFF0B1324)
val SmokedGlassDark = Color(0xFF121D33)
val TextLightPrimary = Color(0xFFF8FAFC)
val TextLightSecondary = Color(0x99F8FAFC) // Exact 60% alpha secondary text

// Light Surfaces
val MistWhite = Color(0xFFF2F6FD)
val FrostLight = Color(0xFFFFFFFF)
val SoftIceSlate = Color(0xFFE1EAF7)
val TextDarkPrimary = Color(0xFF0F172A)
val TextDarkSecondary = Color(0x990F172A) // Exact 60% alpha secondary text

// Status Colors
val SignalActiveBlue = Color(0xFF2F80ED)
val SignalActiveGreen = Color(0xFF22C55E)
val SignalActiveAmber = Color(0xFFF59E0B)
val SignalActiveCoral = Color(0xFFEF4444)

@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val surfaceFill: Color,
    val surfaceFillElevated: Color,
    val surfaceBorderTop: Color,
    val surfaceBorderBottom: Color,
    val specularGlow: Color,
    val innerLightGlow: Color,
    val contentPrimary: Color,
    val contentSecondary: Color,
    val scrimColor: Color,
    val sliderTrack: Color,
    val activeTileFill: Color,
    val inactiveTileFill: Color,
    val dockFill: Color
)

fun darkGlassPalette(accent: Color, transparency: Float = 0.55f): GlassPalette {
    val alpha = (1f - transparency.coerceIn(0.15f, 0.9f)).coerceIn(0.18f, 0.85f)
    return GlassPalette(
        isDark = true,
        surfaceFill = Color(0xFF0F1A30).copy(alpha = (alpha * 0.72f).coerceIn(0.24f, 0.82f)),
        surfaceFillElevated = Color(0xFF162544).copy(alpha = (alpha * 0.95f).coerceIn(0.36f, 0.92f)),
        surfaceBorderTop = Color(0x80FFFFFF),
        surfaceBorderBottom = Color(0x26FFFFFF),
        specularGlow = Color(0x38FFFFFF),
        innerLightGlow = accent.copy(alpha = 0.24f),
        contentPrimary = TextLightPrimary,
        contentSecondary = TextLightSecondary,
        scrimColor = Color(0x66040914),
        sliderTrack = Color(0x33FFFFFF),
        activeTileFill = accent,
        inactiveTileFill = Color(0x2EFFFFFF),
        dockFill = Color(0xFF111E38).copy(alpha = (alpha * 0.95f).coerceIn(0.38f, 0.9f))
    )
}

fun lightGlassPalette(accent: Color, transparency: Float = 0.55f): GlassPalette {
    val alpha = (1f - transparency.coerceIn(0.15f, 0.9f)).coerceIn(0.32f, 0.94f)
    return GlassPalette(
        isDark = false,
        surfaceFill = Color(0xFFF6F9FF).copy(alpha = (alpha * 0.88f).coerceIn(0.45f, 0.9f)),
        surfaceFillElevated = Color(0xFFFFFFFF).copy(alpha = (alpha * 1.05f).coerceIn(0.58f, 0.96f)),
        surfaceBorderTop = Color(0xE0FFFFFF),
        surfaceBorderBottom = Color(0x4794A3B8),
        specularGlow = Color(0x9EFFFFFF),
        innerLightGlow = accent.copy(alpha = 0.16f),
        contentPrimary = TextDarkPrimary,
        contentSecondary = TextDarkSecondary,
        scrimColor = Color(0x33DCE7F7),
        sliderTrack = Color(0x2E0F172A),
        activeTileFill = accent,
        inactiveTileFill = Color(0x4DFFFFFF),
        dockFill = Color(0xFFF4F8FF).copy(alpha = (alpha * 1.02f).coerceIn(0.52f, 0.92f))
    )
}
