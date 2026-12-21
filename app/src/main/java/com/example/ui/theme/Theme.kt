package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.data.GlassThemeMode

@Immutable
data class GlassDesignTokens(
    val palette: GlassPalette,
    val cornerRadius: Dp,
    val blurStrength: Float,
    val accentColor: Color
)

val LocalGlassTokens = staticCompositionLocalOf {
    GlassDesignTokens(
        palette = darkGlassPalette(GlassCyan),
        cornerRadius = 26.dp,
        blurStrength = 0.72f,
        accentColor = GlassCyan
    )
}

@Composable
fun GlassUITheme(
    themeMode: GlassThemeMode = GlassThemeMode.DARK,
    accentColor: Color = GlassCyan,
    blurStrength: Float = 0.72f,
    cornerRadiusDp: Float = 26f,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        GlassThemeMode.SYSTEM -> isSystemInDarkTheme()
        GlassThemeMode.DARK -> true
        GlassThemeMode.LIGHT -> false
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = Color(0xFF041322),
            secondary = GlassViolet,
            onSecondary = Color(0xFF0D0920),
            background = DeepObsidian,
            onBackground = TextLightPrimary,
            surface = MidnightSlate,
            onSurface = TextLightPrimary,
            surfaceVariant = SmokedGlassDark,
            onSurfaceVariant = TextLightSecondary,
            outline = Color(0x44FFFFFF)
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            secondary = GlassIndigo,
            onSecondary = Color.White,
            background = MistWhite,
            onBackground = TextDarkPrimary,
            surface = FrostLight,
            onSurface = TextDarkPrimary,
            surfaceVariant = SoftIceSlate,
            onSurfaceVariant = TextDarkSecondary,
            outline = Color(0x330F172A)
        )
    }

    val radius = cornerRadiusDp.coerceIn(12f, 36f).dp
    val shapes = Shapes(
        small = RoundedCornerShape((radius * 0.55f).coerceAtLeast(8.dp)),
        medium = RoundedCornerShape((radius * 0.8f).coerceAtLeast(12.dp)),
        large = RoundedCornerShape(radius),
        extraLarge = RoundedCornerShape((radius * 1.25f).coerceAtMost(42.dp))
    )

    val palette = if (isDark) darkGlassPalette(accentColor) else lightGlassPalette(accentColor)
    val tokens = GlassDesignTokens(
        palette = palette,
        cornerRadius = radius,
        blurStrength = blurStrength.coerceIn(0f, 1f),
        accentColor = accentColor
    )

    CompositionLocalProvider(LocalGlassTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GlassTypography,
            shapes = shapes,
            content = content
        )
    }
}
