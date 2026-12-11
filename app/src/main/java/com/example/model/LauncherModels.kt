package com.example.model

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class AppCategory(@StringRes val titleRes: Int) {
  SOCIAL(R.string.category_social),
  MEDIA(R.string.category_media),
  PRODUCTIVITY(R.string.category_productivity),
  TOOLS(R.string.category_tools),
  GAMES(R.string.category_games),
  SYSTEM(R.string.category_system),
}

data class InstalledApp(
  val packageName: String,
  val activityName: String,
  val label: String,
  val category: AppCategory,
  val icon: Drawable?,
  val isSystemApp: Boolean = false,
)

enum class BuiltInWidgetKind(
  @StringRes val titleRes: Int,
  @StringRes val descRes: Int,
  val defaultSpanX: Int,
  val defaultSpanY: Int,
) {
  CLOCK(R.string.widget_clock_name, R.string.widget_clock_desc, 2, 2),
  BATTERY(R.string.widget_battery_name, R.string.widget_battery_desc, 2, 2),
  CALENDAR(R.string.widget_calendar_name, R.string.widget_calendar_desc, 4, 2),
  NOTE(R.string.widget_note_name, R.string.widget_note_desc, 2, 2),
  MEDIA(R.string.widget_media_name, R.string.widget_media_desc, 4, 2),
  PHOTO(R.string.widget_photo_name, R.string.widget_photo_desc, 2, 2),
}

enum class GlassStyleMode(@StringRes val labelRes: Int) {
  ADAPTIVE(R.string.glass_mode_adaptive),
  CRYSTAL_LIGHT(R.string.glass_mode_crystal),
  SMOKED_DARK(R.string.glass_mode_smoked),
}

enum class IconTintMode(@StringRes val labelRes: Int) {
  ORIGINAL(R.string.icon_tint_original),
  LIQUID_GLASS(R.string.icon_tint_glass),
  TINTED(R.string.icon_tint_tinted),
}

enum class IconShapeStyle(@StringRes val labelRes: Int) {
  SQUIRCLE(R.string.icon_shape_squircle),
  CIRCLE(R.string.icon_shape_circle),
  ROUNDED(R.string.icon_shape_rounded),
}

enum class GridDensity(val columns: Int, val rows: Int, val label: String) {
  COMPACT_4X5(4, 5, "4 × 5"),
  BALANCED_4X6(4, 6, "4 × 6"),
  DENSE_5X6(5, 6, "5 × 6"),
}

enum class WallpaperPreset(
  @StringRes val titleRes: Int,
  @DrawableRes val drawableRes: Int,
  val defaultIsLight: Boolean,
  val defaultAccent: Color,
  val defaultSecondary: Color,
) {
  AURORA(
    titleRes = R.string.wallpaper_aurora,
    drawableRes = R.drawable.img_wallpaper_aurora_1797014582712,
    defaultIsLight = false,
    defaultAccent = Color(0xFF4CC9F0),
    defaultSecondary = Color(0xFF7B61FF),
  ),
  DAYLIGHT(
    titleRes = R.string.wallpaper_daylight,
    drawableRes = R.drawable.img_wallpaper_daylight_1797014583316,
    defaultIsLight = true,
    defaultAccent = Color(0xFF0EA5E9),
    defaultSecondary = Color(0xFF10B981),
  ),
  AMBER_SILK(
    titleRes = R.string.wallpaper_amber,
    drawableRes = R.drawable.img_wallpaper_amber_silk_1797014583219,
    defaultIsLight = false,
    defaultAccent = Color(0xFFF59E0B),
    defaultSecondary = Color(0xFFF43F5E),
  ),
  OBSIDIAN(
    titleRes = R.string.wallpaper_obsidian,
    drawableRes = R.drawable.img_wallpaper_obsidian_prism_1797014584058,
    defaultIsLight = false,
    defaultAccent = Color(0xFF10B981),
    defaultSecondary = Color(0xFF38BDF8),
  ),
}

data class LauncherThemeConfig(
  val glassStyleMode: GlassStyleMode = GlassStyleMode.ADAPTIVE,
  val blurIntensity: Float = 0.78f,
  val specularRimGlow: Boolean = true,
  val iconTintMode: IconTintMode = IconTintMode.LIQUID_GLASS,
  val iconShapeStyle: IconShapeStyle = IconShapeStyle.SQUIRCLE,
  val gridDensity: GridDensity = GridDensity.BALANCED_4X6,
  val wallpaperPreset: WallpaperPreset = WallpaperPreset.AURORA,
  val customWallpaperUri: String? = null,
  val hideSystemStatusBar: Boolean = true,
)

data class AdaptiveGlassPalette(
  val isLightSurface: Boolean = false,
  val dominantTint: Color = Color(0xFF4CC9F0),
  val secondaryTint: Color = Color(0xFF7B61FF),
  val glassFillTop: Color = Color(0x38FFFFFF),
  val glassFillBottom: Color = Color(0x16FFFFFF),
  val glassOverlayTint: Color = Color(0x220B132B),
  val specularRimStart: Color = Color(0xB8FFFFFF),
  val specularRimMid: Color = Color(0x33FFFFFF),
  val specularRimEnd: Color = Color(0x664CC9F0),
  val contentPrimary: Color = Color(0xFFF8FAFC),
  val contentSecondary: Color = Color(0xCCCBD5E1),
  val accentColor: Color = Color(0xFF4CC9F0),
)

data class DeviceTelemetry(
  val batteryPercent: Int = 85,
  val isCharging: Boolean = false,
  val freeStorageGb: Int = 42,
  val totalStorageGb: Int = 128,
)
