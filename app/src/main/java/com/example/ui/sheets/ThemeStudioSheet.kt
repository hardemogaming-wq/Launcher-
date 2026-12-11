package com.example.ui.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlassStyleMode
import com.example.model.GridDensity
import com.example.model.IconShapeStyle
import com.example.model.IconTintMode
import com.example.model.LauncherThemeConfig
import com.example.model.WallpaperPreset
import com.example.ui.theme.LiquidGlassPill
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LocalGlassPalette

@Composable
fun ThemeStudioSheet(
  config: LauncherThemeConfig,
  isDefaultHome: Boolean,
  isNotificationAccessGranted: Boolean,
  onSelectGlassMode: (GlassStyleMode) -> Unit,
  onChangeBlur: (Float) -> Unit,
  onToggleSpecular: (Boolean) -> Unit,
  onToggleHideSystemStatusBar: (Boolean) -> Unit,
  onSelectIconTint: (IconTintMode) -> Unit,
  onSelectIconShape: (IconShapeStyle) -> Unit,
  onSelectGridDensity: (GridDensity) -> Unit,
  onSelectWallpaperPreset: (WallpaperPreset) -> Unit,
  onPickCustomWallpaper: () -> Unit,
  onSetDefaultLauncher: () -> Unit,
  onOpenNotificationAccess: () -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)
  val palette = LocalGlassPalette.current

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.40f))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        )
        .statusBarsPadding()
        .navigationBarsPadding(),
    contentAlignment = Alignment.BottomCenter,
  ) {
    LiquidGlassSurface(
      modifier =
        Modifier.widthIn(max = 620.dp)
          .fillMaxWidth()
          .height(640.dp)
          .padding(horizontal = 12.dp, vertical = 10.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          ),
      shape = RoundedCornerShape(32.dp),
      elevation = 20.dp,
      intensityMultiplier = 1.15f,
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.theme_studio_title),
              style = MaterialTheme.typography.titleLarge,
              color = palette.contentPrimary,
            )
            Text(
              text = stringResource(R.string.theme_studio_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = palette.contentSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(48.dp).testTag("theme_studio_close"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.action_close),
              tint = palette.contentPrimary,
            )
          }
        }

        LazyColumn(
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(18.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          // Glass Atmosphere Mode
          item {
            StudioSection(title = stringResource(R.string.theme_section_glass_mode)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                GlassStyleMode.entries.forEach { mode ->
                  ChoiceChipPill(
                    label = stringResource(mode.labelRes),
                    selected = config.glassStyleMode == mode,
                    onClick = { onSelectGlassMode(mode) },
                    modifier = Modifier.weight(1f).testTag("glass_mode_${mode.name}"),
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(R.string.theme_blur_intensity),
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.contentPrimary,
                )
                Text(
                  text = "${(config.blurIntensity * 100).toInt()}%",
                  style = MaterialTheme.typography.labelMedium,
                  color = palette.accentColor,
                )
              }
              Slider(
                value = config.blurIntensity,
                onValueChange = onChangeBlur,
                valueRange = 0.25f..1f,
                colors =
                  SliderDefaults.colors(
                    thumbColor = palette.accentColor,
                    activeTrackColor = palette.accentColor,
                    inactiveTrackColor = palette.contentSecondary.copy(alpha = 0.25f),
                  ),
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(R.string.theme_specular_rim),
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.contentPrimary,
                )
                Switch(
                  checked = config.specularRimGlow,
                  onCheckedChange = onToggleSpecular,
                  colors =
                    SwitchDefaults.colors(
                      checkedThumbColor = Color.White,
                      checkedTrackColor = palette.accentColor,
                    ),
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(R.string.theme_hide_system_bar),
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.contentPrimary,
                )
                Switch(
                  checked = config.hideSystemStatusBar,
                  onCheckedChange = onToggleHideSystemStatusBar,
                  colors =
                    SwitchDefaults.colors(
                      checkedThumbColor = Color.White,
                      checkedTrackColor = palette.accentColor,
                    ),
                )
              }
            }
          }

          // Icon Styling & Shapes
          item {
            StudioSection(title = stringResource(R.string.theme_section_icons)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                IconTintMode.entries.forEach { mode ->
                  ChoiceChipPill(
                    label = stringResource(mode.labelRes),
                    selected = config.iconTintMode == mode,
                    onClick = { onSelectIconTint(mode) },
                    modifier = Modifier.weight(1f).testTag("icon_tint_${mode.name}"),
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                IconShapeStyle.entries.forEach { shape ->
                  ChoiceChipPill(
                    label = stringResource(shape.labelRes),
                    selected = config.iconShapeStyle == shape,
                    onClick = { onSelectIconShape(shape) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }

          // Grid Density
          item {
            StudioSection(title = stringResource(R.string.theme_section_grid)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                GridDensity.entries.forEach { density ->
                  ChoiceChipPill(
                    label = density.label,
                    selected = config.gridDensity == density,
                    onClick = { onSelectGridDensity(density) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }

          // Wallpapers
          item {
            StudioSection(title = stringResource(R.string.theme_section_wallpapers)) {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(WallpaperPreset.entries, key = { it.name }) { preset ->
                  val isSelected =
                    config.customWallpaperUri == null && config.wallpaperPreset == preset
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.clickable { onSelectWallpaperPreset(preset) },
                  ) {
                    Box(
                      modifier =
                        Modifier.width(84.dp)
                          .height(132.dp)
                          .clip(RoundedCornerShape(20.dp))
                          .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color =
                              if (isSelected) palette.accentColor
                              else Color.White.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(20.dp),
                          )
                    ) {
                      Image(
                        painter = painterResource(id = preset.drawableRes),
                        contentDescription = stringResource(preset.titleRes),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                      )
                      if (isSelected) {
                        Box(
                          modifier =
                            Modifier.align(Alignment.TopEnd)
                              .padding(6.dp)
                              .size(22.dp)
                              .clip(CircleShape)
                              .background(palette.accentColor),
                          contentAlignment = Alignment.Center,
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                          )
                        }
                      }
                    }
                    Text(
                      text = stringResource(preset.titleRes),
                      style = MaterialTheme.typography.labelSmall,
                      color = palette.contentPrimary,
                      maxLines = 1,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                LiquidGlassPill(
                  onClick = onPickCustomWallpaper,
                  modifier = Modifier.weight(1f).height(48.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.PhotoLibrary,
                      contentDescription = null,
                      tint = palette.accentColor,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = stringResource(R.string.wallpaper_pick_custom),
                      style = MaterialTheme.typography.labelMedium,
                      color = palette.contentPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }

                LiquidGlassPill(
                  onClick = onSetDefaultLauncher,
                  modifier = Modifier.weight(1f).height(48.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                  ) {
                    Icon(
                      imageVector = if (isDefaultHome) Icons.Rounded.Check else Icons.Rounded.Home,
                      contentDescription = null,
                      tint = palette.accentColor,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text =
                        stringResource(
                          if (isDefaultHome) R.string.default_home_active
                          else R.string.set_default_launcher
                        ),
                      style = MaterialTheme.typography.labelMedium,
                      color = palette.contentPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }

              if (!isNotificationAccessGranted) {
                Spacer(modifier = Modifier.height(8.dp))
                LiquidGlassPill(
                  onClick = onOpenNotificationAccess,
                  modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                  ) {
                    Text(
                      text = stringResource(R.string.notifications_enable_title),
                      style = MaterialTheme.typography.labelMedium,
                      color = palette.accentColor,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }

          item { Spacer(modifier = Modifier.height(14.dp)) }
        }
      }
    }
  }
}

@Composable
private fun StudioSection(title: String, content: @Composable () -> Unit) {
  val palette = LocalGlassPalette.current
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(palette.contentPrimary.copy(alpha = 0.06f))
        .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelMedium,
      color = palette.accentColor,
      fontWeight = FontWeight.SemiBold,
    )
    content()
  }
}

@Composable
private fun ChoiceChipPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalGlassPalette.current
  Box(
    modifier =
      modifier
        .height(44.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(
          if (selected) palette.accentColor.copy(alpha = 0.28f)
          else palette.contentPrimary.copy(alpha = 0.08f)
        )
        .border(
          width = 1.dp,
          color = if (selected) palette.accentColor else Color.White.copy(alpha = 0.16f),
          shape = RoundedCornerShape(16.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = palette.contentPrimary,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
