package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.example.model.AdaptiveGlassPalette
import com.example.model.LauncherThemeConfig
import java.util.Locale

val LocalGlassPalette = staticCompositionLocalOf { AdaptiveGlassPalette() }
val LocalGlassConfig = staticCompositionLocalOf { LauncherThemeConfig() }

private val LuminaDarkColors =
  darkColorScheme(
    primary = LuminaCyan,
    secondary = LuminaIndigo,
    tertiary = LuminaSky,
    background = DarkBg,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
  )

private val LuminaLightColors =
  lightColorScheme(
    primary = LuminaIndigo,
    secondary = LuminaSky,
    tertiary = LuminaEmerald,
    background = LightBg,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
  )

@Composable
fun LuminaGlassTheme(
  themeConfig: LauncherThemeConfig = LauncherThemeConfig(),
  glassPalette: AdaptiveGlassPalette = AdaptiveGlassPalette(),
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val isArabic = Locale.getDefault().language.equals("ar", ignoreCase = true)

  val colorScheme =
    when {
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val dynamic =
          if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dynamic.copy(primary = glassPalette.accentColor)
      }
      darkTheme -> LuminaDarkColors.copy(primary = glassPalette.accentColor)
      else -> LuminaLightColors.copy(primary = glassPalette.accentColor)
    }

  val animSpec = tween<androidx.compose.ui.graphics.Color>(durationMillis = 420)
  val animatedPalette =
    AdaptiveGlassPalette(
      isLightSurface = glassPalette.isLightSurface,
      dominantTint = animateColorAsState(glassPalette.dominantTint, animSpec, label = "dom").value,
      secondaryTint = animateColorAsState(glassPalette.secondaryTint, animSpec, label = "sec").value,
      glassFillTop = animateColorAsState(glassPalette.glassFillTop, animSpec, label = "top").value,
      glassFillBottom = animateColorAsState(glassPalette.glassFillBottom, animSpec, label = "bot").value,
      glassOverlayTint = animateColorAsState(glassPalette.glassOverlayTint, animSpec, label = "ovr").value,
      specularRimStart = animateColorAsState(glassPalette.specularRimStart, animSpec, label = "rimS").value,
      specularRimMid = animateColorAsState(glassPalette.specularRimMid, animSpec, label = "rimM").value,
      specularRimEnd = animateColorAsState(glassPalette.specularRimEnd, animSpec, label = "rimE").value,
      contentPrimary = animateColorAsState(glassPalette.contentPrimary, animSpec, label = "cPri").value,
      contentSecondary = animateColorAsState(glassPalette.contentSecondary, animSpec, label = "cSec").value,
      accentColor = animateColorAsState(glassPalette.accentColor, animSpec, label = "acc").value,
    )

  CompositionLocalProvider(
    LocalGlassPalette provides animatedPalette,
    LocalGlassConfig provides themeConfig,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = createLuminaTypography(isArabic),
      content = content,
    )
  }
}
