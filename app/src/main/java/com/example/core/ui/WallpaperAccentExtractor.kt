package com.example.core.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lightweight pure-Kotlin dominant vibrant color sampler for dynamic wallpaper accents.
 * Avoids extra Palette dependency overhead while extracting rich luminous hues.
 */
object WallpaperAccentExtractor {

    suspend fun extractFromUri(context: Context, uri: Uri): Long? = withContext(Dispatchers.IO) {
        runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = 16 }
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return@runCatching null
            val accent = sampleVibrantColor(bitmap)
            bitmap.recycle()
            accent
        }.getOrNull()
    }

    private fun sampleVibrantColor(bitmap: Bitmap): Long {
        val hsv = FloatArray(3)
        var bestScore = -1f
        var bestColor = 0xFF38BDF8.toInt()
        val stepX = (bitmap.width / 12).coerceAtLeast(1)
        val stepY = (bitmap.height / 16).coerceAtLeast(1)

        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val pixel = bitmap.getPixel(x, y)
                Color.colorToHSV(pixel, hsv)
                val sat = hsv[1]
                val value = hsv[2]
                // Prefer luminous saturated mid-high tones that contrast well on dark & light glass
                val score = sat * 1.4f + (1f - kotlin.math.abs(value - 0.72f))
                if (score > bestScore && sat > 0.25f && value > 0.3f) {
                    bestScore = score
                    hsv[1] = sat.coerceIn(0.48f, 0.85f)
                    hsv[2] = value.coerceIn(0.68f, 0.96f)
                    bestColor = Color.HSVToColor(hsv)
                }
                x += stepX
            }
            y += stepY
        }
        return bestColor.toLong() and 0xFFFFFFFFL
    }
}
