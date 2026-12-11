package com.example.ui.widgets

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.local.HomeItemEntity
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LocalGlassPalette
import com.example.widget.LauncherAppWidgetHost

@Composable
fun SystemAppWidgetFrame(
  item: HomeItemEntity,
  appWidgetHost: LauncherAppWidgetHost,
  isEditMode: Boolean,
  onRemoveClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalGlassPalette.current
  val appWidgetId = item.appWidgetId
  val hostView =
    remember(appWidgetId) {
      if (appWidgetId != null) appWidgetHost.createHostView(appWidgetId) else null
    }

  val jiggleTransition = rememberInfiniteTransition(label = "sysWidgetJiggle")
  val jiggleAngle by
    jiggleTransition.animateFloat(
      initialValue = -0.8f,
      targetValue = 0.8f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 180, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "sysWidgetAngle",
    )

  Box(
    modifier =
      modifier.graphicsLayer { rotationZ = if (isEditMode) jiggleAngle else 0f }
  ) {
    LiquidGlassSurface(
      modifier = Modifier.fillMaxSize(),
      shape = RoundedCornerShape(28.dp),
      elevation = 14.dp,
    ) {
      if (hostView != null) {
        AndroidView(
          factory = { hostView },
          modifier = Modifier.fillMaxSize().padding(6.dp),
        )
      } else {
        Box(
          modifier = Modifier.fillMaxSize().padding(16.dp),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Widgets,
            contentDescription = stringResource(R.string.widget_gallery_system),
            tint = palette.accentColor,
            modifier = Modifier.size(28.dp),
          )
          Text(
            text = item.packageName ?: stringResource(R.string.widget_gallery_system),
            style = MaterialTheme.typography.labelMedium,
            color = palette.contentSecondary,
            modifier = Modifier.align(Alignment.BottomCenter),
          )
        }
      }
    }

    if (isEditMode) {
      Box(
        modifier =
          Modifier.align(Alignment.TopEnd)
            .offset(x = 6.dp, y = (-6).dp)
            .size(26.dp)
            .clip(CircleShape)
            .background(Color(0xEE1E293B))
            .border(1.2.dp, Color.White.copy(alpha = 0.75f), CircleShape)
            .clickable(onClick = onRemoveClick),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Remove,
          contentDescription = stringResource(R.string.menu_remove_from_home),
          tint = Color.White,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}
