package com.example.ui.system

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.data.repository.SystemHardwareStatus
import com.example.model.DeviceTelemetry
import com.example.service.ActiveNotificationItem
import com.example.service.NowPlayingInfo
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LocalGlassPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun GlassStatusBarAndIsland(
  telemetry: DeviceTelemetry,
  hardware: SystemHardwareStatus,
  nowPlaying: NowPlayingInfo?,
  latestBanner: ActiveNotificationItem?,
  notificationCount: Int,
  isExpanded: Boolean,
  onToggleIslandExpand: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenControlCenter: () -> Unit,
  onDismissBanner: () -> Unit,
  onMediaPrev: () -> Unit,
  onMediaPlayPause: () -> Unit,
  onMediaNext: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalGlassPalette.current
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(15_000L)
    }
  }

  val timeStr =
    remember(nowMillis) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis)) }

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.displayCutout)
        .padding(top = 6.dp, start = 16.dp, end = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Top Status Bar Row (Left: Time + Notif -> Lock/Shade, Center: Dynamic Island, Right: Signal/Wifi/Battery -> Control Center)
    Row(
      modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth().height(38.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      // Left Status Zone (Swipe down or Tap for Notification Center)
      Row(
        modifier =
          Modifier.clip(CircleShape)
            .clickable(onClick = onOpenNotifications)
            .pointerInput(Unit) {
              detectVerticalDragGestures { _, dragAmount ->
                if (dragAmount > 18f) onOpenNotifications()
              }
            }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag("status_bar_notifications_trigger"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = timeStr,
          style = MaterialTheme.typography.labelMedium,
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color.White,
        )
        if (notificationCount > 0) {
          Box(
            modifier =
              Modifier.size(7.dp)
                .clip(CircleShape)
                .background(palette.accentColor)
          )
        }
      }

      // Center Dynamic Island Pill
      DynamicIslandPill(
        nowPlaying = nowPlaying,
        hasNotificationBanner = latestBanner != null,
        isExpanded = isExpanded,
        onClick = {
          if (nowPlaying != null) onToggleIslandExpand() else onOpenNotifications()
        },
      )

      // Right Status Zone (Swipe down or Tap for Control Center)
      Row(
        modifier =
          Modifier.clip(CircleShape)
            .clickable(onClick = onOpenControlCenter)
            .pointerInput(Unit) {
              detectVerticalDragGestures { _, dragAmount ->
                if (dragAmount > 18f) onOpenControlCenter()
              }
            }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag("status_bar_control_center_trigger"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.SignalCellularAlt,
          contentDescription = null,
          tint = Color.White.copy(alpha = if (hardware.isCellularConnected) 1f else 0.72f),
          modifier = Modifier.size(15.dp),
        )
        Icon(
          imageVector = if (hardware.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(15.dp),
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
          modifier =
            Modifier.clip(CircleShape)
              .background(Color.White.copy(alpha = 0.22f))
              .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
          Text(
            text = "${telemetry.batteryPercent}%",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          Icon(
            imageVector =
              if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull
              else Icons.Rounded.BatteryFull,
            contentDescription = null,
            tint = if (telemetry.isCharging) Color(0xFF4ADE80) else Color.White,
            modifier = Modifier.size(12.dp),
          )
        }
      }
    }

    // Expanded Dynamic Island Music Card
    AnimatedVisibility(
      visible = isExpanded && nowPlaying != null,
      enter = slideInVertically(spring(dampingRatio = 0.76f)) { -it / 2 } + fadeIn(),
      exit = slideOutVertically { -it / 2 } + fadeOut(),
    ) {
      nowPlaying?.let { np ->
        LiquidGlassSurface(
          modifier =
            Modifier.widthIn(max = 420.dp)
              .fillMaxWidth()
              .padding(top = 8.dp)
              .testTag("dynamic_island_music_expanded"),
          shape = RoundedCornerShape(30.dp),
          elevation = 18.dp,
          intensityMultiplier = 1.2f,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (np.albumArt != null) {
              Image(
                bitmap = np.albumArt.asImageBitmap(),
                contentDescription = np.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(54.dp).clip(RoundedCornerShape(16.dp)),
              )
            } else {
              Box(
                modifier =
                  Modifier.size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.accentColor.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.MusicNote,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(26.dp),
                )
              }
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = np.title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.contentPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = np.artist.ifBlank { np.appName },
                style = MaterialTheme.typography.bodyMedium,
                color = palette.contentSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = onMediaPrev, modifier = Modifier.size(40.dp)) {
                Icon(
                  imageVector = Icons.Rounded.SkipPrevious,
                  contentDescription = stringResource(R.string.media_prev),
                  tint = palette.contentPrimary,
                )
              }
              Box(
                modifier =
                  Modifier.size(42.dp)
                    .clip(CircleShape)
                    .background(palette.accentColor.copy(alpha = 0.34f))
                    .clickable(onClick = onMediaPlayPause),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (np.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                  contentDescription = stringResource(R.string.media_play_pause),
                  tint = Color.White,
                )
              }
              IconButton(onClick = onMediaNext, modifier = Modifier.size(40.dp)) {
                Icon(
                  imageVector = Icons.Rounded.SkipNext,
                  contentDescription = stringResource(R.string.media_next),
                  tint = palette.contentPrimary,
                )
              }
            }
          }
        }
      }
    }

    // Smooth Incoming Notification Glass Banner Drop
    AnimatedVisibility(
      visible = latestBanner != null,
      enter = slideInVertically(spring(dampingRatio = 0.72f, stiffness = 340f)) { -it } + fadeIn(),
      exit = slideOutVertically { -it } + fadeOut(),
    ) {
      latestBanner?.let { banner ->
        LiquidGlassSurface(
          modifier =
            Modifier.widthIn(max = 440.dp)
              .fillMaxWidth()
              .padding(top = 8.dp)
              .clickable {
                runCatching { banner.contentIntent?.send() }
                onDismissBanner()
              }
              .pointerInput(banner.key) {
                detectVerticalDragGestures { _, dragAmount ->
                  if (dragAmount < -14f) onDismissBanner()
                }
              }
              .testTag("incoming_notification_banner"),
          shape = RoundedCornerShape(28.dp),
          elevation = 20.dp,
          intensityMultiplier = 1.22f,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (banner.appIcon != null) {
              Image(
                painter = rememberAsyncImagePainter(model = banner.appIcon),
                contentDescription = banner.appName,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)),
              )
            } else {
              Box(
                modifier =
                  Modifier.size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.accentColor.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Notifications,
                  contentDescription = null,
                  tint = Color.White,
                )
              }
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = banner.title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.contentPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (banner.text.isNotBlank()) {
                Text(
                  text = banner.text,
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.contentSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DynamicIslandPill(
  nowPlaying: NowPlayingInfo?,
  hasNotificationBanner: Boolean,
  isExpanded: Boolean,
  onClick: () -> Unit,
) {
  val palette = LocalGlassPalette.current
  val targetWidth by
    animateDpAsState(
      targetValue =
        when {
          hasNotificationBanner -> 178.dp
          nowPlaying != null -> 166.dp
          isExpanded -> 150.dp
          else -> 104.dp
        },
      animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
      label = "islandWidth",
    )

  Box(
    modifier =
      Modifier.width(targetWidth)
        .height(30.dp)
        .clip(CircleShape)
        .background(
          Brush.horizontalGradient(
            colors =
              listOf(
                Color(0xE6080D1A),
                Color(0xF20F172A),
                Color(0xE6080D1A),
              )
          )
        )
        .border(
          width = 1.dp,
          brush =
            Brush.linearGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = 0.48f),
                  palette.accentColor.copy(alpha = 0.45f),
                )
            ),
          shape = CircleShape,
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp)
        .testTag("dynamic_island_pill"),
    contentAlignment = Alignment.Center,
  ) {
    AnimatedContent(
      targetState = nowPlaying,
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      label = "islandContent",
    ) { np ->
      if (np != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          if (np.albumArt != null) {
            Image(
              bitmap = np.albumArt.asImageBitmap(),
              contentDescription = np.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(18.dp).clip(CircleShape),
            )
          } else {
            Icon(
              imageVector = Icons.Rounded.MusicNote,
              contentDescription = null,
              tint = palette.accentColor,
              modifier = Modifier.size(14.dp),
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = np.title,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(6.dp))
          AudioWaveIndicator(isPlaying = np.isPlaying, accent = palette.accentColor)
        }
      } else {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier.size(7.dp)
                .clip(CircleShape)
                .background(palette.accentColor.copy(alpha = 0.85f))
          )
          Box(
            modifier =
              Modifier.width(24.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.25f))
          )
        }
      }
    }
  }
}

@Composable
private fun AudioWaveIndicator(isPlaying: Boolean, accent: Color) {
  val inf = rememberInfiniteTransition(label = "audioWaves")
  val b1 by
    inf.animateFloat(
      initialValue = 0.35f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(340, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "b1",
    )
  val b2 by
    inf.animateFloat(
      initialValue = 0.85f,
      targetValue = 0.30f,
      animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "b2",
    )
  val b3 by
    inf.animateFloat(
      initialValue = 0.45f,
      targetValue = 0.95f,
      animationSpec = infiniteRepeatable(tween(290, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "b3",
    )

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
    modifier = Modifier.height(14.dp),
  ) {
    val factors = if (isPlaying) listOf(b1, b2, b3) else listOf(0.35f, 0.35f, 0.35f)
    factors.forEach { f ->
      Box(
        modifier =
          Modifier.width(2.5.dp)
            .height((12f * f).dp)
            .clip(CircleShape)
            .background(accent)
      )
    }
  }
}
