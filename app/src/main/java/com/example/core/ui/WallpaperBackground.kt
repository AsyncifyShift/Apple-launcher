package com.example.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.example.R
import com.example.core.data.WallpaperPreset
import com.example.ui.theme.LocalGlassTokens

/**
 * Rich multi-orb colorful mesh gradient used underneath/blended with wallpapers
 * so frosted glass cards and RenderEffect blur always have vibrant colors to refract.
 */
@Composable
fun LuminousMeshGradient(
    presetId: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    alpha: Float = 1f
) {
    val (base, orb1, orb2, orb3, orb4) = when (presetId) {
        WallpaperPreset.PRISM.id -> if (isDark) {
            listOf(Color(0xFF0E1B3D), Color(0xFF2563EB), Color(0xFF8B5CF6), Color(0xFF06B6D4), Color(0xFFF472B6))
        } else {
            listOf(Color(0xFFE0ECFF), Color(0xFF60A5FA), Color(0xFFC4B5FD), Color(0xFF67E8F9), Color(0xFFFBCFE8))
        }
        WallpaperPreset.MIDNIGHT.id -> if (isDark) {
            listOf(Color(0xFF081A26), Color(0xFF0D9488), Color(0xFF1D4ED8), Color(0xFF10B981), Color(0xFF6366F1))
        } else {
            listOf(Color(0xFFD9F3F0), Color(0xFF2DD4BF), Color(0xFF60A5FA), Color(0xFF6EE7B7), Color(0xFFA5B4FC))
        }
        WallpaperPreset.SUNRISE.id -> if (isDark) {
            listOf(Color(0xFF230E24), Color(0xFFF43F5E), Color(0xFFF59E0B), Color(0xFF9333EA), Color(0xFFEC4899))
        } else {
            listOf(Color(0xFFFFECEA), Color(0xFFFB7185), Color(0xFFFBBF24), Color(0xFFC084FC), Color(0xFFF9A8D4))
        }
        else -> if (isDark) {
            listOf(Color(0xFF0B1433), Color(0xFF0EA5E9), Color(0xFF7C3AED), Color(0xFF14B8A6), Color(0xFFEC4899))
        } else {
            listOf(Color(0xFFE2EEFF), Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFF2DD4BF), Color(0xFFF472B6))
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = base.copy(alpha = alpha))

        val maxDim = size.maxDimension
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb1.copy(alpha = (if (isDark) 0.52f else 0.55f) * alpha), Color.Transparent),
                center = Offset(size.width * 0.16f, size.height * 0.18f),
                radius = maxDim * 0.62f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb2.copy(alpha = (if (isDark) 0.48f else 0.48f) * alpha), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.28f),
                radius = maxDim * 0.58f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb3.copy(alpha = (if (isDark) 0.42f else 0.45f) * alpha), Color.Transparent),
                center = Offset(size.width * 0.22f, size.height * 0.78f),
                radius = maxDim * 0.56f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb4.copy(alpha = (if (isDark) 0.34f else 0.40f) * alpha), Color.Transparent),
                center = Offset(size.width * 0.82f, size.height * 0.82f),
                radius = maxDim * 0.52f
            )
        )
    }
}

@Composable
fun WallpaperBackground(
    presetId: String,
    customUri: String?,
    blurStrength: Float = 0f,
    scrimAlpha: Float = 0.18f,
    meshOverlayAlpha: Float = 0.24f,
    modifier: Modifier = Modifier
) {
    val preset = WallpaperPreset.fromId(presetId)
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette
    val blurModifier = Modifier
        .fillMaxSize()
        .adaptiveBackdropBlur(strength = blurStrength, maxBlurDp = tokens.maxBlurDp)

    Box(modifier = modifier.fillMaxSize()) {
        // Base vibrant mesh gradient underneath wallpaper (guarantees rich color, never plain black/gray)
        LuminousMeshGradient(
            presetId = presetId,
            isDark = palette.isDark,
            alpha = 1f
        )

        if (!customUri.isNullOrBlank()) {
            AsyncImage(
                model = customUri,
                contentDescription = stringResource(R.string.cd_wallpaper_preview),
                contentScale = ContentScale.Crop,
                modifier = blurModifier
            )
        } else {
            Image(
                painter = painterResource(id = preset.drawableRes),
                contentDescription = stringResource(R.string.cd_wallpaper_preview),
                contentScale = ContentScale.Crop,
                modifier = blurModifier
            )
        }

        // Subtle luminous mesh wash blended on top so glass surfaces always catch rich color gradients
        if (meshOverlayAlpha > 0.01f && !tokens.reduceEffects) {
            LuminousMeshGradient(
                presetId = presetId,
                isDark = palette.isDark,
                alpha = meshOverlayAlpha
            )
        }

        // Very gentle scrim to preserve crisp legibility without flattening the wallpaper into solid gray/black
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.scrimColor.copy(alpha = scrimAlpha.coerceIn(0f, 0.72f)))
        )
    }
}
