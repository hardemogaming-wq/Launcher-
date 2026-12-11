package com.example.ui.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.InstalledApp
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidIconBadge
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.iconShapeForStyle

@Composable
fun SpotlightSearchOverlay(
  query: String,
  installedApps: List<InstalledApp>,
  onQueryChange: (String) -> Unit,
  onLaunchApp: (InstalledApp) -> Unit,
  onAddAppToHome: (InstalledApp) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)

  val palette = LocalGlassPalette.current
  val config = LocalGlassConfig.current
  val shape = iconShapeForStyle(config.iconShapeStyle)
  val focusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

  val filteredApps =
    remember(query, installedApps) {
      val q = query.trim()
      if (q.isEmpty()) {
        installedApps
      } else {
        installedApps.filter {
          it.label.contains(q, ignoreCase = true) ||
            it.packageName.contains(q, ignoreCase = true)
        }
      }
    }

  val bgInteraction = remember { MutableInteractionSource() }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.42f))
        .clickable(interactionSource = bgInteraction, indication = null, onClick = onDismiss)
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 620.dp)
          .fillMaxSize()
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          ),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Search Input Glass Bar
      LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = CircleShape,
        elevation = 16.dp,
        intensityMultiplier = 1.15f,
      ) {
        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = palette.accentColor,
            modifier = Modifier.size(22.dp),
          )
          Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
              Text(
                text = stringResource(R.string.search_input_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.contentSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            BasicTextField(
              value = query,
              onValueChange = onQueryChange,
              singleLine = true,
              textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.contentPrimary),
              cursorBrush = SolidColor(palette.accentColor),
              modifier =
                Modifier.fillMaxWidth()
                  .focusRequester(focusRequester)
                  .testTag("spotlight_search_input"),
            )
          }
          IconButton(
            onClick = {
              if (query.isNotEmpty()) onQueryChange("") else onDismiss()
            },
            modifier = Modifier.size(48.dp).testTag("spotlight_close_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.action_close),
              tint = palette.contentPrimary,
            )
          }
        }
      }

      // Quick Suggestions strip when query is empty
      if (query.isBlank() && installedApps.isNotEmpty()) {
        LiquidGlassSurface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(26.dp),
          elevation = 12.dp,
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = stringResource(R.string.search_suggestions_title),
              style = MaterialTheme.typography.labelMedium,
              color = palette.contentSecondary,
              fontWeight = FontWeight.SemiBold,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
              items(installedApps.take(8), key = { "sug_${it.packageName}" }) { app ->
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier =
                    Modifier.widthIn(max = 68.dp)
                      .clickable {
                        onLaunchApp(app)
                        onDismiss()
                      },
                ) {
                  LiquidIconBadge(
                    drawable = app.icon,
                    contentDescription = app.label,
                    shape = shape,
                    size = 52.dp,
                    tintMode = config.iconTintMode,
                    accentColor = palette.accentColor,
                    isLightSurface = palette.isLightSurface,
                    specularGlow = config.specularRimGlow,
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.contentPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      // Filtered Results List
      LiquidGlassSurface(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        elevation = 14.dp,
      ) {
        if (filteredApps.isEmpty()) {
          Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = null,
              tint = palette.accentColor,
              modifier = Modifier.size(40.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = stringResource(R.string.search_empty_title),
              style = MaterialTheme.typography.titleMedium,
              color = palette.contentPrimary,
            )
            Text(
              text = stringResource(R.string.search_empty_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = palette.contentSecondary,
            )
          }
        } else {
          LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            item {
              Text(
                text = stringResource(R.string.search_results_title),
                style = MaterialTheme.typography.labelMedium,
                color = palette.contentSecondary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
              )
            }
            items(filteredApps, key = { "res_${it.packageName}_${it.activityName}" }) { app ->
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.contentPrimary.copy(alpha = 0.06f))
                    .clickable {
                      onLaunchApp(app)
                      onDismiss()
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                LiquidIconBadge(
                  drawable = app.icon,
                  contentDescription = app.label,
                  shape = shape,
                  size = 44.dp,
                  tintMode = config.iconTintMode,
                  accentColor = palette.accentColor,
                  isLightSurface = palette.isLightSurface,
                  specularGlow = config.specularRimGlow,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.contentPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = stringResource(app.category.titleRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.contentSecondary,
                    maxLines = 1,
                  )
                }
                IconButton(
                  onClick = { onAddAppToHome(app) },
                  modifier = Modifier.size(48.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.menu_add_to_home),
                    tint = palette.accentColor,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
