package com.example.ui.system

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.data.repository.SystemHardwareStatus
import com.example.service.ActiveNotificationItem
import com.example.service.NowPlayingInfo
import com.example.ui.theme.LiquidGlassPill
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LocalGlassPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun NotificationLockOverlay(
  notifications: List<ActiveNotificationItem>,
  nowPlaying: NowPlayingInfo?,
  hardware: SystemHardwareStatus,
  onGrantNotificationAccess: () -> Unit,
  onDismissNotification: (String) -> Unit,
  onClearAllNotifications: () -> Unit,
  onToggleTorch: () -> Unit,
  onLaunchCamera: () -> Unit,
  onMediaPrev: () -> Unit,
  onMediaPlayPause: () -> Unit,
  onMediaNext: () -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)
  val palette = LocalGlassPalette.current
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  var dragOffsetY by remember { mutableFloatStateOf(0f) }

  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(1000L)
    }
  }

  val locale = Locale.getDefault()
  val timeStr = remember(nowMillis, locale) { SimpleDateFormat("HH:mm", locale).format(Date(nowMillis)) }
  val dateStr = remember(nowMillis, locale) { SimpleDateFormat("EEE d MMM", locale).format(Date(nowMillis)) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.28f))
        .graphicsLayer {
          translationY = dragOffsetY.coerceAtMost(0f)
        }
        .pointerInput(Unit) {
          detectVerticalDragGestures(
            onDragEnd = {
              if (dragOffsetY < -140f) {
                onDismiss()
              }
              dragOffsetY = 0f
            },
            onDragCancel = { dragOffsetY = 0f },
          ) { _, dragAmount ->
            dragOffsetY = (dragOffsetY + dragAmount).coerceAtMost(0f)
          }
        }
        .statusBarsPadding()
        .navigationBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 560.dp)
          .fillMaxSize()
          .padding(horizontal = 20.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Spacer(modifier = Modifier.height(14.dp))

      // Giant Refractive iOS 26 Liquid Glass Clock (Screenshots 2 & 3 style)
      Text(
        text = dateStr,
        style = MaterialTheme.typography.titleMedium,
        color = Color.White.copy(alpha = 0.90f),
        fontWeight = FontWeight.Medium,
      )
      Text(
        text = timeStr,
        style =
          TextStyle(
            fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
            fontSize = 86.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-2).sp,
            brush =
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color.White.copy(alpha = 0.45f),
                    palette.accentColor.copy(alpha = 0.55f),
                  )
              ),
          ),
        maxLines = 1,
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Live Now Playing Lock Screen Glass Card
      if (nowPlaying != null) {
        LiquidGlassSurface(
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
          shape = RoundedCornerShape(28.dp),
          elevation = 16.dp,
          intensityMultiplier = 1.15f,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (nowPlaying.albumArt != null) {
              Image(
                bitmap = nowPlaying.albumArt.asImageBitmap(),
                contentDescription = nowPlaying.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(54.dp).clip(RoundedCornerShape(16.dp)),
              )
            } else {
              Box(
                modifier =
                  Modifier.size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.accentColor.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.MusicNote,
                  contentDescription = null,
                  tint = Color.White,
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = nowPlaying.title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.contentPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = nowPlaying.artist.ifBlank { nowPlaying.appName },
                style = MaterialTheme.typography.bodyMedium,
                color = palette.contentSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(onClick = onMediaPrev, modifier = Modifier.size(40.dp)) {
              Icon(Icons.Rounded.SkipPrevious, contentDescription = null, tint = palette.contentPrimary)
            }
            IconButton(onClick = onMediaPlayPause, modifier = Modifier.size(44.dp)) {
              Icon(
                imageVector =
                  if (nowPlaying.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
              )
            }
            IconButton(onClick = onMediaNext, modifier = Modifier.size(40.dp)) {
              Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = palette.contentPrimary)
            }
          }
        }
      }

      // Notification Header + Clear All
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.notifications_title),
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
        )
        if (notifications.isNotEmpty()) {
          LiquidGlassPill(onClick = onClearAllNotifications, modifier = Modifier.height(32.dp)) {
            Text(
              text = stringResource(R.string.notifications_clear_all),
              style = MaterialTheme.typography.labelSmall,
              color = palette.contentPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
      }

      // Notification Stack or Permission Prompt
      LazyColumn(
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) {
        if (!hardware.isNotificationAccessGranted) {
          item {
            LiquidGlassSurface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(26.dp),
              elevation = 14.dp,
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = palette.accentColor,
                  )
                  Text(
                    text = stringResource(R.string.notifications_enable_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.contentPrimary,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
                Text(
                  text = stringResource(R.string.notifications_enable_desc),
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.contentSecondary,
                )
                Button(
                  onClick = onGrantNotificationAccess,
                  colors = ButtonDefaults.buttonColors(containerColor = palette.accentColor),
                  modifier = Modifier.testTag("grant_notification_access_button"),
                ) {
                  Text(stringResource(R.string.notifications_enable_btn), color = Color.White)
                }
              }
            }
          }
        } else if (notifications.isEmpty()) {
          item {
            LiquidGlassSurface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(24.dp),
              elevation = 8.dp,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Notifications,
                  contentDescription = null,
                  tint = palette.contentSecondary,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                  text = stringResource(R.string.notifications_empty),
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.contentSecondary,
                )
              }
            }
          }
        } else {
          items(notifications, key = { it.key }) { item ->
            val timeLabel =
              remember(item.postTime) {
                SimpleDateFormat("HH:mm", locale).format(Date(item.postTime))
              }
            LiquidGlassSurface(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable {
                    runCatching { item.contentIntent?.send() }
                    onDismiss()
                  },
              shape = RoundedCornerShape(24.dp),
              elevation = 12.dp,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                if (item.appIcon != null) {
                  Image(
                    painter = rememberAsyncImagePainter(model = item.appIcon),
                    contentDescription = item.appName,
                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)),
                  )
                } else {
                  Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = null,
                    tint = palette.accentColor,
                    modifier = Modifier.size(32.dp),
                  )
                }

                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = item.title,
                      style = MaterialTheme.typography.titleMedium,
                      color = palette.contentPrimary,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f),
                    )
                    Text(
                      text = timeLabel,
                      style = MaterialTheme.typography.labelSmall,
                      color = palette.contentSecondary,
                    )
                  }
                  if (item.text.isNotBlank()) {
                    Text(
                      text = item.text,
                      style = MaterialTheme.typography.bodyMedium,
                      color = palette.contentSecondary,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }

                IconButton(
                  onClick = { onDismissNotification(item.key) },
                  modifier = Modifier.size(36.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_close),
                    tint = palette.contentSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Bottom Lock Screen Flashlight + Swipe Up Pill + Camera (Screenshot 2 style)
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(54.dp)
              .clip(CircleShape)
              .background(
                if (hardware.isTorchOn) Color(0xFFFBBF24).copy(alpha = 0.85f)
                else Color.White.copy(alpha = 0.20f)
              )
              .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
              .clickable(onClick = onToggleTorch),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.FlashlightOn,
            contentDescription = stringResource(R.string.control_flashlight),
            tint = Color.White,
            modifier = Modifier.size(24.dp),
          )
        }

        LiquidGlassPill(
          onClick = onDismiss,
          modifier = Modifier.height(42.dp).testTag("lock_unlock_pill"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowUp,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.lock_swipe_unlock),
              style = MaterialTheme.typography.labelMedium,
              color = Color.White,
            )
          }
        }

        Box(
          modifier =
            Modifier.size(54.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.20f))
              .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
              .clickable(onClick = onLaunchCamera),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.CameraAlt,
            contentDescription = stringResource(R.string.camera_launch),
            tint = Color.White,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }
  }
}
