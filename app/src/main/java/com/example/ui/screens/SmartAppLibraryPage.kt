package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppCategory
import com.example.model.InstalledApp
import com.example.ui.theme.LiquidGlassPill
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidIconBadge
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.iconShapeForStyle

@Composable
fun SmartAppLibraryPage(
  categorizedApps: Map<AppCategory, List<InstalledApp>>,
  allApps: List<InstalledApp>,
  onLaunchApp: (String, String?) -> Unit,
  onOpenCategoryFolder: (AppCategory) -> Unit,
  onOpenSearch: () -> Unit,
) {
  val palette = LocalGlassPalette.current
  val nonEmptyCategories = AppCategory.entries.filter { !categorizedApps[it].isNullOrEmpty() }

  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 620.dp).fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = stringResource(R.string.app_library_title),
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
          )
          Text(
            text = stringResource(R.string.app_library_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.78f),
          )
        }

        LiquidGlassPill(
          onClick = onOpenSearch,
          modifier = Modifier.height(44.dp).testTag("library_search_pill"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = stringResource(R.string.search_pill_hint),
              tint = palette.contentPrimary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.all_apps_count, allApps.size),
              style = MaterialTheme.typography.labelMedium,
              color = palette.contentPrimary,
            )
          }
        }
      }

      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(nonEmptyCategories, key = { it.name }) { category ->
          val apps = categorizedApps[category].orEmpty()
          CategoryGlassPod(
            category = category,
            apps = apps,
            onLaunchApp = onLaunchApp,
            onExpandFolder = { onOpenCategoryFolder(category) },
          )
        }

        item(span = { GridItemSpan(2) }) {
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}

@Composable
private fun CategoryGlassPod(
  category: AppCategory,
  apps: List<InstalledApp>,
  onLaunchApp: (String, String?) -> Unit,
  onExpandFolder: () -> Unit,
) {
  val palette = LocalGlassPalette.current
  val config = LocalGlassConfig.current
  val iconShape = iconShapeForStyle(config.iconShapeStyle)

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    LiquidGlassSurface(
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(1f)
          .clickable(onClick = onExpandFolder)
          .testTag("category_pod_${category.name}"),
      shape = RoundedCornerShape(30.dp),
      elevation = 14.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Row 1: App 0 and App 1
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          PodAppSlot(
            app = apps.getOrNull(0),
            onLaunchApp = onLaunchApp,
            modifier = Modifier.weight(1f).fillMaxSize(),
          )
          PodAppSlot(
            app = apps.getOrNull(1),
            onLaunchApp = onLaunchApp,
            modifier = Modifier.weight(1f).fillMaxSize(),
          )
        }

        // Row 2: App 2 and Mini 2x2 Folder Cluster (for apps 3+)
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          PodAppSlot(
            app = apps.getOrNull(2),
            onLaunchApp = onLaunchApp,
            modifier = Modifier.weight(1f).fillMaxSize(),
          )

          Box(
            modifier =
              Modifier.weight(1f)
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.contentPrimary.copy(alpha = 0.08f))
                .clickable(onClick = onExpandFolder)
                .padding(5.dp),
            contentAlignment = Alignment.Center,
          ) {
            val miniApps = apps.drop(3).take(4)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                miniApps.getOrNull(0)?.let { mini ->
                  LiquidIconBadge(
                    drawable = mini.icon,
                    contentDescription = mini.label,
                    shape = iconShape,
                    size = 20.dp,
                    tintMode = config.iconTintMode,
                    accentColor = palette.accentColor,
                    isLightSurface = palette.isLightSurface,
                    specularGlow = false,
                  )
                }
                miniApps.getOrNull(1)?.let { mini ->
                  LiquidIconBadge(
                    drawable = mini.icon,
                    contentDescription = mini.label,
                    shape = iconShape,
                    size = 20.dp,
                    tintMode = config.iconTintMode,
                    accentColor = palette.accentColor,
                    isLightSurface = palette.isLightSurface,
                    specularGlow = false,
                  )
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                miniApps.getOrNull(2)?.let { mini ->
                  LiquidIconBadge(
                    drawable = mini.icon,
                    contentDescription = mini.label,
                    shape = iconShape,
                    size = 20.dp,
                    tintMode = config.iconTintMode,
                    accentColor = palette.accentColor,
                    isLightSurface = palette.isLightSurface,
                    specularGlow = false,
                  )
                }
                miniApps.getOrNull(3)?.let { mini ->
                  LiquidIconBadge(
                    drawable = mini.icon,
                    contentDescription = mini.label,
                    shape = iconShape,
                    size = 20.dp,
                    tintMode = config.iconTintMode,
                    accentColor = palette.accentColor,
                    isLightSurface = palette.isLightSurface,
                    specularGlow = false,
                  )
                }
              }
            }
          }
        }
      }
    }

    Text(
      text = stringResource(category.titleRes),
      style = MaterialTheme.typography.labelMedium,
      color = Color.White,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun PodAppSlot(
  app: InstalledApp?,
  onLaunchApp: (String, String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalGlassPalette.current
  val config = LocalGlassConfig.current
  val shape = iconShapeForStyle(config.iconShapeStyle)

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    if (app != null) {
      LiquidIconBadge(
        drawable = app.icon,
        contentDescription = app.label,
        shape = shape,
        size = 54.dp,
        tintMode = config.iconTintMode,
        accentColor = palette.accentColor,
        isLightSurface = palette.isLightSurface,
        specularGlow = config.specularRimGlow,
        modifier = Modifier.clickable { onLaunchApp(app.packageName, app.activityName) },
      )
    }
  }
}
