package com.example.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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

object FlowMotion {
    fun <T> bouncySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> pressSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMedium
    )
}

@Immutable
data class GlassDesignTokens(
    val palette: GlassPalette,
    val cornerRadius: Dp,
    val blurStrength: Float,
    val transparency: Float,
    val accentColor: Color,
    val reduceEffects: Boolean,
    val easyMode: Boolean
)

val LocalGlassTokens = staticCompositionLocalOf {
    GlassDesignTokens(
        palette = darkGlassPalette(FlowSky),
        cornerRadius = 30.dp,
        blurStrength = 0.78f,
        transparency = 0.55f,
        accentColor = FlowSky,
        reduceEffects = false,
        easyMode = false
    )
}

@Composable
fun GlassUITheme(
    themeMode: GlassThemeMode = GlassThemeMode.DARK,
    accentColor: Color = FlowSky,
    blurStrength: Float = 0.78f,
    transparency: Float = 0.55f,
    cornerRadiusDp: Float = 30f,
    reduceEffects: Boolean = false,
    easyMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        GlassThemeMode.SYSTEM -> isSystemInDarkTheme()
        GlassThemeMode.DARK -> true
        GlassThemeMode.LIGHT -> false
    }

    val effectiveTransparency = if (reduceEffects) transparency.coerceAtMost(0.28f) else transparency
    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = Color(0xFF041322),
            secondary = FlowIris,
            onSecondary = Color.White,
            background = DeepObsidian,
            onBackground = TextLightPrimary,
            surface = MidnightSlate,
            onSurface = TextLightPrimary,
            surfaceVariant = SmokedGlassDark,
            onSurfaceVariant = TextLightSecondary,
            outline = Color(0x4DFFFFFF)
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            secondary = FlowAzure,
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

    val radius = cornerRadiusDp.coerceIn(20f, 36f).dp
    val shapes = Shapes(
        small = RoundedCornerShape((radius * 0.6f).coerceAtLeast(14.dp)),
        medium = RoundedCornerShape((radius * 0.85f).coerceAtLeast(20.dp)),
        large = RoundedCornerShape(radius),
        extraLarge = RoundedCornerShape((radius * 1.2f).coerceAtMost(42.dp))
    )

    val palette = if (isDark) {
        darkGlassPalette(accentColor, effectiveTransparency)
    } else {
        lightGlassPalette(accentColor, effectiveTransparency)
    }
    val tokens = GlassDesignTokens(
        palette = palette,
        cornerRadius = radius,
        blurStrength = if (reduceEffects) 0f else blurStrength.coerceIn(0f, 1f),
        transparency = effectiveTransparency.coerceIn(0.15f, 0.9f),
        accentColor = accentColor,
        reduceEffects = reduceEffects,
        easyMode = easyMode
    )

    CompositionLocalProvider(LocalGlassTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildGlassTypography(easyMode = easyMode),
            shapes = shapes,
            content = content
        )
    }
}
