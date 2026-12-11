package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.core.graphics.ColorUtils
import com.example.model.AdaptiveGlassPalette
import com.example.model.GlassStyleMode
import com.example.model.LauncherThemeConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WallpaperPaletteExtractor(private val context: Context) {
  suspend fun buildPalette(
    config: LauncherThemeConfig,
    systemDark: Boolean,
  ): AdaptiveGlassPalette =
    withContext(Dispatchers.Default) {
      val sampled = sampleWallpaperColors(config)
      val baseLight =
        when (config.glassStyleMode) {
          GlassStyleMode.CRYSTAL_LIGHT -> true
          GlassStyleMode.SMOKED_DARK -> false
          GlassStyleMode.ADAPTIVE -> {
            // Blend wallpaper luminance with system dark mode preference
            if (systemDark && sampled.averageLuminance < 0.72f) {
              false
            } else {
              sampled.averageLuminance > 0.56f
            }
          }
        }

      val dominant = sampled.dominantColor
      val accent = sampled.accentColor
      val blurFactor = config.blurIntensity.coerceIn(0.2f, 1f)

      if (baseLight) {
        AdaptiveGlassPalette(
          isLightSurface = true,
          dominantTint = dominant,
          secondaryTint = accent,
          glassFillTop = Color.White.copy(alpha = 0.52f + 0.16f * blurFactor),
          glassFillBottom = Color(0xFFEFF6FF).copy(alpha = 0.34f + 0.12f * blurFactor),
          glassOverlayTint = accent.copy(alpha = 0.10f),
          specularRimStart = Color.White.copy(alpha = 0.92f),
          specularRimMid = Color.White.copy(alpha = 0.32f),
          specularRimEnd = accent.copy(alpha = 0.58f),
          contentPrimary = Color(0xFF0F172A),
          contentSecondary = Color(0xFF334155),
          accentColor = accent,
        )
      } else {
        AdaptiveGlassPalette(
          isLightSurface = false,
          dominantTint = dominant,
          secondaryTint = accent,
          glassFillTop = Color.White.copy(alpha = 0.20f + 0.10f * blurFactor),
          glassFillBottom = Color(0xFF0F172A).copy(alpha = 0.42f + 0.14f * blurFactor),
          glassOverlayTint = dominant.copy(alpha = 0.18f),
          specularRimStart = Color.White.copy(alpha = 0.62f),
          specularRimMid = Color.White.copy(alpha = 0.18f),
          specularRimEnd = accent.copy(alpha = 0.65f),
          contentPrimary = Color(0xFFF8FAFC),
          contentSecondary = Color(0xD9E2E8F0),
          accentColor = accent,
        )
      }
    }

  private data class SampledColors(
    val averageLuminance: Float,
    val dominantColor: Color,
    val accentColor: Color,
  )

  private fun sampleWallpaperColors(config: LauncherThemeConfig): SampledColors {
    val preset = config.wallpaperPreset
    val fallback =
      SampledColors(
        averageLuminance = if (preset.defaultIsLight) 0.72f else 0.22f,
        dominantColor = preset.defaultAccent,
        accentColor = preset.defaultSecondary,
      )

    val bitmap = loadScaledBitmap(config) ?: return fallback
    return try {
      var lumSum = 0f
      var rSum = 0L
      var gSum = 0L
      var bSum = 0L
      var count = 0
      var bestSatColor = android.graphics.Color.BLUE
      var bestScore = -1f
      val hsl = FloatArray(3)

      val stepX = (bitmap.width / 16).coerceAtLeast(1)
      val stepY = (bitmap.height / 24).coerceAtLeast(1)

      for (y in 0 until bitmap.height step stepY) {
        for (x in 0 until bitmap.width step stepX) {
          val pixel = bitmap.getPixel(x, y)
          val c = Color(pixel)
          lumSum += c.luminance()
          rSum += android.graphics.Color.red(pixel)
          gSum += android.graphics.Color.green(pixel)
          bSum += android.graphics.Color.blue(pixel)
          count++

          ColorUtils.colorToHSL(pixel, hsl)
          val saturation = hsl[1]
          val lightness = hsl[2]
          val vibrancyScore = saturation * (1f - kotlin.math.abs(lightness - 0.55f))
          if (vibrancyScore > bestScore && lightness in 0.25f..0.82f) {
            bestScore = vibrancyScore
            bestSatColor = pixel
          }
        }
      }

      if (count == 0) return fallback
      val avgLum = (lumSum / count).coerceIn(0f, 1f)
      val avgColor =
        Color(
          red = (rSum / count).toInt(),
          green = (gSum / count).toInt(),
          blue = (bSum / count).toInt(),
        )
      val vibrant = if (bestScore > 0.12f) Color(bestSatColor) else preset.defaultAccent
      SampledColors(
        averageLuminance = avgLum,
        dominantColor = avgColor,
        accentColor = vibrant,
      )
    } catch (_: Throwable) {
      fallback
    } finally {
      bitmap.recycle()
    }
  }

  private fun loadScaledBitmap(config: LauncherThemeConfig): Bitmap? {
    val opts = BitmapFactory.Options().apply { inSampleSize = 16 }
    val customUri = config.customWallpaperUri
    if (!customUri.isNullOrBlank()) {
      val parsed = runCatching { Uri.parse(customUri) }.getOrNull()
      if (parsed != null) {
        val stream = runCatching { context.contentResolver.openInputStream(parsed) }.getOrNull()
        if (stream != null) {
          return stream.use { BitmapFactory.decodeStream(it, null, opts) }
        }
      }
    }
    return runCatching {
        BitmapFactory.decodeResource(context.resources, config.wallpaperPreset.drawableRes, opts)
      }
      .getOrNull()
  }
}
