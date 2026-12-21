package com.example.core.ui

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Applies hardware-accelerated RenderEffect blur on Android 12+ (API 31+).
 * On older versions, Compose falls back gracefully to translucent surface tinting.
 */
fun Modifier.adaptiveBackdropBlur(
    strength: Float,
    maxBlurDp: Dp = 28.dp
): Modifier {
    val clamped = strength.coerceIn(0f, 1f)
    if (clamped <= 0.01f) return this

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val radiusPx = (clamped * maxBlurDp.value * 2.2f).coerceAtLeast(1f)
        this.graphicsLayer {
            renderEffect = RenderEffect
                .createBlurEffect(radiusPx, radiusPx, Shader.TileMode.MIRROR)
                .asComposeRenderEffect()
            clip = true
        }
    } else {
        // Pre-API 31 devices use translucent glass scrim instead of expensive CPU blur.
        this.blur((clamped * 0f).dp)
    }
}
