package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GlassStyleMode
import com.example.model.GridDensity
import com.example.model.IconShapeStyle
import com.example.model.IconTintMode
import com.example.model.LauncherThemeConfig
import com.example.model.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "lumina_glass_theme_prefs")

class ThemePreferencesRepository(private val context: Context) {
  private object Keys {
    val GLASS_STYLE = stringPreferencesKey("glass_style_mode")
    val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
    val SPECULAR_RIM = booleanPreferencesKey("specular_rim_glow")
    val ICON_TINT = stringPreferencesKey("icon_tint_mode")
    val ICON_SHAPE = stringPreferencesKey("icon_shape_style")
    val GRID_DENSITY = stringPreferencesKey("grid_density")
    val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
    val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
    val HIDE_SYSTEM_STATUS_BAR = booleanPreferencesKey("hide_system_status_bar")
  }

  val themeConfig: Flow<LauncherThemeConfig> =
    context.themeDataStore.data.map { prefs ->
      LauncherThemeConfig(
        glassStyleMode =
          prefs[Keys.GLASS_STYLE]?.let { runCatching { GlassStyleMode.valueOf(it) }.getOrNull() }
            ?: GlassStyleMode.ADAPTIVE,
        blurIntensity = prefs[Keys.BLUR_INTENSITY] ?: 0.78f,
        specularRimGlow = prefs[Keys.SPECULAR_RIM] ?: true,
        iconTintMode =
          prefs[Keys.ICON_TINT]?.let { runCatching { IconTintMode.valueOf(it) }.getOrNull() }
            ?: IconTintMode.LIQUID_GLASS,
        iconShapeStyle =
          prefs[Keys.ICON_SHAPE]?.let { runCatching { IconShapeStyle.valueOf(it) }.getOrNull() }
            ?: IconShapeStyle.SQUIRCLE,
        gridDensity =
          prefs[Keys.GRID_DENSITY]?.let { runCatching { GridDensity.valueOf(it) }.getOrNull() }
            ?: GridDensity.BALANCED_4X6,
        wallpaperPreset =
          prefs[Keys.WALLPAPER_PRESET]?.let {
            runCatching { WallpaperPreset.valueOf(it) }.getOrNull()
          } ?: WallpaperPreset.AURORA,
        customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
        hideSystemStatusBar = prefs[Keys.HIDE_SYSTEM_STATUS_BAR] ?: true,
      )
    }

  suspend fun updateGlassStyleMode(mode: GlassStyleMode) {
    context.themeDataStore.edit { it[Keys.GLASS_STYLE] = mode.name }
  }

  suspend fun updateBlurIntensity(value: Float) {
    context.themeDataStore.edit { it[Keys.BLUR_INTENSITY] = value.coerceIn(0.2f, 1f) }
  }

  suspend fun updateSpecularRimGlow(enabled: Boolean) {
    context.themeDataStore.edit { it[Keys.SPECULAR_RIM] = enabled }
  }

  suspend fun updateIconTintMode(mode: IconTintMode) {
    context.themeDataStore.edit { it[Keys.ICON_TINT] = mode.name }
  }

  suspend fun updateIconShapeStyle(shape: IconShapeStyle) {
    context.themeDataStore.edit { it[Keys.ICON_SHAPE] = shape.name }
  }

  suspend fun updateGridDensity(density: GridDensity) {
    context.themeDataStore.edit { it[Keys.GRID_DENSITY] = density.name }
  }

  suspend fun selectWallpaperPreset(preset: WallpaperPreset) {
    context.themeDataStore.edit {
      it[Keys.WALLPAPER_PRESET] = preset.name
      it.remove(Keys.CUSTOM_WALLPAPER_URI)
    }
  }

  suspend fun selectCustomWallpaperUri(uri: String) {
    context.themeDataStore.edit { it[Keys.CUSTOM_WALLPAPER_URI] = uri }
  }

  suspend fun updateHideSystemStatusBar(hide: Boolean) {
    context.themeDataStore.edit { it[Keys.HIDE_SYSTEM_STATUS_BAR] = hide }
  }
}
