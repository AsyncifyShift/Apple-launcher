package com.example.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.data.WallpaperPreset
import com.example.ui.theme.LocalGlassTokens

@Composable
fun WallpaperBackground(
    presetId: String,
    customUri: String?,
    blurStrength: Float = 0f,
    scrimAlpha: Float = 0.22f,
    modifier: Modifier = Modifier
) {
    val preset = WallpaperPreset.fromId(presetId)
    val palette = LocalGlassTokens.current.palette
    val blurModifier = Modifier
        .fillMaxSize()
        .adaptiveBackdropBlur(strength = blurStrength, maxBlurDp = 24.dp)

    Box(modifier = modifier.fillMaxSize()) {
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.scrimColor.copy(alpha = scrimAlpha.coerceIn(0f, 0.85f)))
        )
    }
}
