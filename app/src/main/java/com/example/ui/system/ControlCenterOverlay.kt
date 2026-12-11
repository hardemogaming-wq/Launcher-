package com.example.ui.system

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.SystemHardwareStatus
import com.example.service.NowPlayingInfo
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LocalGlassPalette

@Composable
fun ControlCenterOverlay(
  hardware: SystemHardwareStatus,
  brightnessFraction: Float,
  nowPlaying: NowPlayingInfo?,
  onBrightnessChange: (Float) -> Unit,
  onVolumeChange: (Float) -> Unit,
  onToggleTorch: () -> Unit,
  onToggleSilent: () -> Unit,
  onOpenLockScreen: () -> Unit,
  onOpenGlassStudio: () -> Unit,
  onOpenSystemSettings: (String) -> Unit,
  onMediaPrev: () -> Unit,
  onMediaPlayPause: () -> Unit,
  onMediaNext: () -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)
  val palette = LocalGlassPalette.current

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.42f))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        )
        .pointerInput(Unit) {
          detectVerticalDragGestures { _, dragAmount ->
            if (dragAmount < -24f) onDismiss()
          }
        }
        .statusBarsPadding()
        .navigationBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.control_center_title),
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(44.dp).testTag("control_center_close"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.action_close),
            tint = Color.White,
          )
        }
      }

      // Row 1: Connectivity 2x2 Glass Pod + Now Playing Glass Card
      Row(
        modifier = Modifier.fillMaxWidth().height(176.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Connectivity Pod (Screenshot 6 style)
        LiquidGlassSurface(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          shape = RoundedCornerShape(30.dp),
          elevation = 16.dp,
          intensityMultiplier = 1.15f,
        ) {
          Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              ControlCircleButton(
                icon = Icons.Rounded.AirplanemodeActive,
                active = false,
                activeColor = Color(0xFFF59E0B),
                size = 58.dp,
                onClick = { onOpenSystemSettings(Settings.ACTION_AIRPLANE_MODE_SETTINGS) },
              )
              ControlCircleButton(
                icon = Icons.Rounded.WifiTethering,
                active = true,
                activeColor = Color(0xFF0EA5E9),
                size = 58.dp,
                onClick = { onOpenSystemSettings(Settings.ACTION_WIRELESS_SETTINGS) },
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              ControlCircleButton(
                icon = Icons.Rounded.Wifi,
                active = hardware.isWifiConnected,
                activeColor = Color(0xFF0EA5E9),
                size = 58.dp,
                onClick = { onOpenSystemSettings(Settings.ACTION_WIFI_SETTINGS) },
              )
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  ControlCircleButton(
                    icon = Icons.Rounded.SignalCellularAlt,
                    active = hardware.isCellularConnected,
                    activeColor = Color(0xFF22C55E),
                    size = 26.dp,
                    iconSize = 14.dp,
                    onClick = { onOpenSystemSettings(Settings.ACTION_NETWORK_OPERATOR_SETTINGS) },
                  )
                  ControlCircleButton(
                    icon = Icons.Rounded.Bluetooth,
                    active = true,
                    activeColor = Color(0xFF3B82F6),
                    size = 26.dp,
                    iconSize = 14.dp,
                    onClick = { onOpenSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS) },
                  )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  ControlCircleButton(
                    icon = Icons.Rounded.CellTower,
                    active = false,
                    activeColor = palette.accentColor,
                    size = 26.dp,
                    iconSize = 14.dp,
                    onClick = { onOpenSystemSettings(Settings.ACTION_WIRELESS_SETTINGS) },
                  )
                  ControlCircleButton(
                    icon = Icons.Rounded.Settings,
                    active = false,
                    activeColor = palette.accentColor,
                    size = 26.dp,
                    iconSize = 14.dp,
                    onClick = { onOpenSystemSettings(Settings.ACTION_SETTINGS) },
                  )
                }
              }
            }
          }
        }

        // Now Playing Glass Card (Screenshot 6 style)
        LiquidGlassSurface(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          shape = RoundedCornerShape(30.dp),
          elevation = 16.dp,
          intensityMultiplier = 1.15f,
        ) {
          Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              if (nowPlaying?.albumArt != null) {
                Image(
                  bitmap = nowPlaying.albumArt.asImageBitmap(),
                  contentDescription = nowPlaying.title,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)),
                )
              } else {
                Box(
                  modifier =
                    Modifier.size(54.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .background(Color.White.copy(alpha = 0.14f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                  )
                }
              }

              Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text(
                  text = nowPlaying?.title ?: stringResource(R.string.control_not_playing),
                  style = MaterialTheme.typography.labelMedium,
                  color = palette.contentPrimary,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                if (!nowPlaying?.artist.isNullOrBlank()) {
                  Text(
                    text = nowPlaying?.artist.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.contentSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(onClick = onMediaPrev, modifier = Modifier.size(40.dp)) {
                Icon(
                  imageVector = Icons.Rounded.SkipPrevious,
                  contentDescription = stringResource(R.string.media_prev),
                  tint = palette.contentPrimary,
                )
              }
              IconButton(onClick = onMediaPlayPause, modifier = Modifier.size(46.dp)) {
                Icon(
                  imageVector =
                    if (nowPlaying?.isPlaying == true) Icons.Rounded.Pause
                    else Icons.Rounded.PlayArrow,
                  contentDescription = stringResource(R.string.media_play_pause),
                  tint = Color.White,
                  modifier = Modifier.size(30.dp),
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

      // Row 2: Vertical Glass Brightness Slider + Vertical Glass Volume Slider
      Row(
        modifier = Modifier.fillMaxWidth().height(172.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        VerticalGlassSliderCard(
          value = brightnessFraction,
          icon = Icons.Rounded.BrightnessHigh,
          label = stringResource(R.string.control_brightness),
          onValueChange = onBrightnessChange,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        VerticalGlassSliderCard(
          value = hardware.volumeFraction,
          icon = Icons.AutoMirrored.Rounded.VolumeUp,
          label = stringResource(R.string.control_volume),
          onValueChange = onVolumeChange,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }

      // Row 3: 4 Circular Liquid Glass Action Pills (Lock Screen, Flashlight, Silent, Glass Studio)
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        ControlActionTile(
          icon = Icons.Rounded.Lock,
          label = stringResource(R.string.control_lock_screen),
          active = false,
          activeColor = palette.accentColor,
          onClick = onOpenLockScreen,
          testTag = "control_lock_screen",
        )
        ControlActionTile(
          icon = Icons.Rounded.FlashlightOn,
          label = stringResource(R.string.control_flashlight),
          active = hardware.isTorchOn,
          activeColor = Color(0xFFFBBF24),
          onClick = onToggleTorch,
          testTag = "control_flashlight",
        )
        ControlActionTile(
          icon =
            if (hardware.isSilent) Icons.Rounded.NotificationsOff
            else Icons.Rounded.NotificationsActive,
          label = stringResource(R.string.control_silent),
          active = hardware.isSilent,
          activeColor = Color(0xFFF43F5E),
          onClick = onToggleSilent,
          testTag = "control_silent",
        )
        ControlActionTile(
          icon = Icons.Rounded.AutoAwesome,
          label = stringResource(R.string.edit_mode_customize),
          active = false,
          activeColor = palette.accentColor,
          onClick = {
            onDismiss()
            onOpenGlassStudio()
          },
          testTag = "control_studio",
        )
      }
    }
  }
}

@Composable
private fun ControlCircleButton(
  icon: ImageVector,
  active: Boolean,
  activeColor: Color,
  size: androidx.compose.ui.unit.Dp,
  iconSize: androidx.compose.ui.unit.Dp = 24.dp,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier.size(size)
        .clip(CircleShape)
        .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(iconSize),
    )
  }
}

@Composable
private fun VerticalGlassSliderCard(
  value: Float,
  icon: ImageVector,
  label: String,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalGlassPalette.current
  val animatedVal by
    animateFloatAsState(
      targetValue = value.coerceIn(0.05f, 1f),
      animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f),
      label = "sliderVal",
    )

  LiquidGlassSurface(
    modifier =
      modifier.pointerInput(Unit) {
        detectVerticalDragGestures { change, dragAmount ->
          change.consume()
          val delta = -dragAmount / size.height.toFloat()
          onValueChange((value + delta).coerceIn(0.05f, 1f))
        }
      },
    shape = RoundedCornerShape(30.dp),
    elevation = 16.dp,
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth()
            .fillMaxHeight(animatedVal)
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = 0.88f),
                    palette.accentColor.copy(alpha = 0.42f),
                  )
              )
            )
      )
      Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = if (animatedVal > 0.85f) Color(0xFF0F172A) else palette.contentPrimary,
          fontWeight = FontWeight.Medium,
        )
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = if (animatedVal > 0.25f) Color(0xFF0F172A) else Color.White,
          modifier = Modifier.size(28.dp),
        )
      }
    }
  }
}

@Composable
private fun ControlActionTile(
  icon: ImageVector,
  label: String,
  active: Boolean,
  activeColor: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    LiquidGlassSurface(
      modifier = Modifier.size(66.dp).clickable(onClick = onClick).testTag(testTag),
      shape = CircleShape,
      elevation = 12.dp,
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(if (active) activeColor.copy(alpha = 0.72f) else Color.Transparent),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = Color.White,
          modifier = Modifier.size(28.dp),
        )
      }
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = Color.White.copy(alpha = 0.9f),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
