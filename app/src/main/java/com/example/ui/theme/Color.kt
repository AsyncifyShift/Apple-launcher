package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Core Accent Palette (open, distinctive luminous tones)
val GlassCyan = Color(0xFF38BDF8)
val GlassCobalt = Color(0xFF3B82F6)
val GlassIndigo = Color(0xFF818CF8)
val GlassViolet = Color(0xFFA78BFA)
val GlassMint = Color(0xFF2DD4BF)
val GlassCoral = Color(0xFFFB7185)
val GlassAmber = Color(0xFFFBBF24)

// Dark Surfaces
val DeepObsidian = Color(0xFF050B18)
val MidnightSlate = Color(0xFF0B1426)
val SmokedGlassDark = Color(0xFF111C31)
val TextLightPrimary = Color(0xFFF8FAFC)
val TextLightSecondary = Color(0xFFB8C7DC)

// Light Surfaces
val MistWhite = Color(0xFFF0F5FC)
val FrostLight = Color(0xFFFFFFFF)
val SoftIceSlate = Color(0xFFDCE7F7)
val TextDarkPrimary = Color(0xFF0F172A)
val TextDarkSecondary = Color(0xFF475569)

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
    val contentPrimary: Color,
    val contentSecondary: Color,
    val scrimColor: Color,
    val sliderTrack: Color,
    val activeTileFill: Color,
    val inactiveTileFill: Color,
    val dockFill: Color
)

fun darkGlassPalette(accent: Color): GlassPalette = GlassPalette(
    isDark = true,
    surfaceFill = Color(0x52101A2E),
    surfaceFillElevated = Color(0x7A162440),
    surfaceBorderTop = Color(0x66FFFFFF),
    surfaceBorderBottom = Color(0x1FFFFFFF),
    specularGlow = Color(0x2EFFFFFF),
    contentPrimary = TextLightPrimary,
    contentSecondary = TextLightSecondary,
    scrimColor = Color(0x66040914),
    sliderTrack = Color(0x38FFFFFF),
    activeTileFill = accent,
    inactiveTileFill = Color(0x33FFFFFF),
    dockFill = Color(0x5E13203A)
)

fun lightGlassPalette(accent: Color): GlassPalette = GlassPalette(
    isDark = false,
    surfaceFill = Color(0x9EF5F9FF),
    surfaceFillElevated = Color(0xC7FFFFFF),
    surfaceBorderTop = Color(0xCCFFFFFF),
    surfaceBorderBottom = Color(0x4D94A3B8),
    specularGlow = Color(0x88FFFFFF),
    contentPrimary = TextDarkPrimary,
    contentSecondary = TextDarkSecondary,
    scrimColor = Color(0x38DCE7F7),
    sliderTrack = Color(0x380F172A),
    activeTileFill = accent,
    inactiveTileFill = Color(0x47FFFFFF),
    dockFill = Color(0x99F1F6FE)
)
