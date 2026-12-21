package com.example.ui.theme

import android.os.Build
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
    const val PRESS_SCALE = 0.95f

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
    val tileCornerRadius: Dp,
    val sliderCornerRadius: Dp,
    val blurStrength: Float,
    val maxBlurDp: Dp,
    val transparency: Float,
    val borderWidth: Dp,
    val accentColor: Color,
    val accentGradientEnd: Color,
    val pressScale: Float,
    val supportsRealtimeBlur: Boolean,
    val reduceEffects: Boolean,
    val easyMode: Boolean
)

val LocalGlassTokens = staticCompositionLocalOf {
    GlassDesignTokens(
        palette = darkGlassPalette(FlowSky),
        cornerRadius = 30.dp,
        tileCornerRadius = 28.dp,
        sliderCornerRadius = 38.dp,
        blurStrength = 0.78f,
        maxBlurDp = 28.dp,
        transparency = 0.55f,
        borderWidth = 1.dp,
        accentColor = FlowSky,
        accentGradientEnd = accentGradientCompanion(FlowSky),
        pressScale = FlowMotion.PRESS_SCALE,
        supportsRealtimeBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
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

    val effectiveTransparency = if (reduceEffects) transparency.coerceAtMost(0.28f) else transparency.coerceIn(0.15f, 0.9f)
    val realtimeBlur = !reduceEffects && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val companionAccent = accentGradientCompanion(accentColor)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = Color(0xFF041322),
            secondary = companionAccent,
            onSecondary = Color.White,
            background = DeepObsidian,
            onBackground = TextLightPrimary,
            surface = MidnightSlate,
            onSurface = TextLightPrimary,
            surfaceVariant = SmokedGlassDark,
            onSurfaceVariant = TextLightSecondary,
            outline = Color.White.copy(alpha = 0.28f)
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            secondary = companionAccent,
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
    val tileRadius = cornerRadiusDp.coerceIn(28f, 36f).dp
    val shapes = Shapes(
        small = RoundedCornerShape((radius * 0.65f).coerceAtLeast(16.dp)),
        medium = RoundedCornerShape((radius * 0.9f).coerceAtLeast(24.dp)),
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
        tileCornerRadius = tileRadius,
        sliderCornerRadius = 40.dp,
        blurStrength = if (reduceEffects) 0f else blurStrength.coerceIn(0f, 1f),
        maxBlurDp = 28.dp,
        transparency = effectiveTransparency,
        borderWidth = 1.dp,
        accentColor = accentColor,
        accentGradientEnd = companionAccent,
        pressScale = FlowMotion.PRESS_SCALE,
        supportsRealtimeBlur = realtimeBlur,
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
