package com.example.ui.sheets

import android.appwidget.AppWidgetProviderInfo
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.model.BuiltInWidgetKind
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LocalGlassPalette

@Composable
fun WidgetGallerySheet(
  systemProviders: List<AppWidgetProviderInfo>,
  onAddBuiltInWidget: (BuiltInWidgetKind) -> Unit,
  onSelectSystemWidget: (AppWidgetProviderInfo) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)
  val palette = LocalGlassPalette.current
  val context = LocalContext.current

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.44f))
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
          .height(620.dp)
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
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.widget_gallery_title),
            style = MaterialTheme.typography.titleLarge,
            color = palette.contentPrimary,
          )
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(48.dp).testTag("widget_gallery_close"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.action_close),
              tint = palette.contentPrimary,
            )
          }
        }

        LazyColumn(
          contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          item {
            Text(
              text = stringResource(R.string.widget_gallery_builtin),
              style = MaterialTheme.typography.labelMedium,
              color = palette.accentColor,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(bottom = 4.dp),
            )
          }

          items(BuiltInWidgetKind.entries, key = { it.name }) { kind ->
            val icon =
              when (kind) {
                BuiltInWidgetKind.CLOCK -> Icons.Rounded.AccessTime
                BuiltInWidgetKind.BATTERY -> Icons.Rounded.BatteryChargingFull
                BuiltInWidgetKind.CALENDAR -> Icons.Rounded.CalendarMonth
                BuiltInWidgetKind.NOTE -> Icons.Rounded.EditNote
                BuiltInWidgetKind.MEDIA -> Icons.Rounded.MusicNote
                BuiltInWidgetKind.PHOTO -> Icons.Rounded.PhotoLibrary
              }
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(22.dp))
                  .background(palette.contentPrimary.copy(alpha = 0.08f))
                  .clickable { onAddBuiltInWidget(kind) }
                  .padding(14.dp)
                  .testTag("add_builtin_widget_${kind.name}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.accentColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  tint = palette.contentPrimary,
                  modifier = Modifier.size(24.dp),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(kind.titleRes),
                  style = MaterialTheme.typography.titleMedium,
                  color = palette.contentPrimary,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = stringResource(kind.descRes),
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.contentSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Box(
                modifier =
                  Modifier.clip(CircleShape)
                    .background(palette.accentColor.copy(alpha = 0.24f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
              ) {
                Text(
                  text = "${kind.defaultSpanX}×${kind.defaultSpanY}",
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.contentPrimary,
                )
              }
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.action_add),
                tint = palette.accentColor,
              )
            }
          }

          item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = stringResource(R.string.widget_gallery_system),
              style = MaterialTheme.typography.labelMedium,
              color = palette.accentColor,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = stringResource(R.string.widget_gallery_system_hint),
              style = MaterialTheme.typography.bodyMedium,
              color = palette.contentSecondary,
            )
          }

          if (systemProviders.isEmpty()) {
            item {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.contentPrimary.copy(alpha = 0.06f))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Widgets,
                  contentDescription = null,
                  tint = palette.contentSecondary,
                )
                Text(
                  text = stringResource(R.string.widget_gallery_no_system),
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.contentSecondary,
                )
              }
            }
          } else {
            items(systemProviders, key = { it.provider.flattenToString() }) { info ->
              val pm = context.packageManager
              val label = remember(info) { info.loadLabel(pm) ?: info.provider.packageName }
              val previewDrawable =
                remember(info) {
                  runCatching { info.loadIcon(context, context.resources.displayMetrics.densityDpi) }
                    .getOrNull()
                }
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.contentPrimary.copy(alpha = 0.08f))
                    .clickable { onSelectSystemWidget(info) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                if (previewDrawable != null) {
                  Image(
                    painter = rememberAsyncImagePainter(model = previewDrawable),
                    contentDescription = label,
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)),
                  )
                } else {
                  Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = label,
                    tint = palette.accentColor,
                    modifier = Modifier.size(40.dp),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.contentPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = info.provider.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.contentSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Icon(
                  imageVector = Icons.Rounded.Add,
                  contentDescription = stringResource(R.string.action_add),
                  tint = palette.accentColor,
                )
              }
            }
          }

          item { Spacer(modifier = Modifier.height(14.dp)) }
        }
      }
    }
  }
}
