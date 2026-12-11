package com.example.ui.widgets

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.data.local.AgendaTaskEntity
import com.example.data.local.HomeItemEntity
import com.example.model.BuiltInWidgetKind
import com.example.model.DeviceTelemetry
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LocalGlassPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun BuiltInGlassWidgetCard(
  item: HomeItemEntity,
  telemetry: DeviceTelemetry,
  noteText: String,
  agendaTasks: List<AgendaTaskEntity>,
  isEditMode: Boolean,
  onLongPress: () -> Unit,
  onRemoveClick: () -> Unit,
  onOpenNoteEditor: () -> Unit,
  onOpenAgendaAdd: () -> Unit,
  onToggleTask: (Long, Boolean) -> Unit,
  onPickPhotoForWidget: () -> Unit,
  onMediaPrev: () -> Unit,
  onMediaPlayPause: () -> Unit,
  onMediaNext: () -> Unit,
  onVolumeUp: () -> Unit,
  onVolumeDown: () -> Unit,
  onOpenSystemSettings: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val jiggleTransition = rememberInfiniteTransition(label = "widgetJiggle")
  val jiggleAngle by
    jiggleTransition.animateFloat(
      initialValue = -0.9f,
      targetValue = 0.9f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 175, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "widgetAngle",
    )

  Box(
    modifier =
      modifier
        .graphicsLayer { rotationZ = if (isEditMode) jiggleAngle else 0f }
        .combinedClickable(
          onClick = {
            if (!isEditMode) {
              when (item.builtInWidgetKind) {
                BuiltInWidgetKind.NOTE -> onOpenNoteEditor()
                BuiltInWidgetKind.PHOTO -> onPickPhotoForWidget()
                else -> {}
              }
            }
          },
          onLongClick = onLongPress,
        )
  ) {
    LiquidGlassSurface(
      modifier = Modifier.fillMaxSize(),
      shape = RoundedCornerShape(28.dp),
      elevation = 14.dp,
    ) {
      when (item.builtInWidgetKind ?: BuiltInWidgetKind.CLOCK) {
        BuiltInWidgetKind.CLOCK -> ClockGlassWidgetContent()
        BuiltInWidgetKind.BATTERY -> BatteryGlassWidgetContent(telemetry = telemetry)
        BuiltInWidgetKind.CALENDAR ->
          CalendarAgendaWidgetContent(
            tasks = agendaTasks,
            onAddClick = onOpenAgendaAdd,
            onToggleTask = onToggleTask,
          )
        BuiltInWidgetKind.NOTE ->
          NoteGlassWidgetContent(
            noteText = noteText,
            onClick = onOpenNoteEditor,
          )
        BuiltInWidgetKind.MEDIA ->
          MediaControlsWidgetContent(
            onPrev = onMediaPrev,
            onPlayPause = onMediaPlayPause,
            onNext = onMediaNext,
            onVolumeUp = onVolumeUp,
            onVolumeDown = onVolumeDown,
            onOpenSettings = onOpenSystemSettings,
          )
        BuiltInWidgetKind.PHOTO ->
          PhotoGlassWidgetContent(
            photoUri = item.photoUri,
            onPickPhoto = onPickPhotoForWidget,
          )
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
            .clickable(onClick = onRemoveClick)
            .testTag("remove_widget_${item.id}"),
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

@Composable
private fun ClockGlassWidgetContent() {
  val palette = LocalGlassPalette.current
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(1000L)
    }
  }

  val locale = Locale.getDefault()
  val timeStr = remember(nowMillis, locale) { SimpleDateFormat("HH:mm", locale).format(Date(nowMillis)) }
  val secStr = remember(nowMillis, locale) { SimpleDateFormat("ss", locale).format(Date(nowMillis)) }
  val dayStr = remember(nowMillis, locale) { SimpleDateFormat("EEEE", locale).format(Date(nowMillis)) }
  val dateStr = remember(nowMillis, locale) { SimpleDateFormat("d MMMM", locale).format(Date(nowMillis)) }

  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = dayStr,
        style = MaterialTheme.typography.labelMedium,
        color = palette.accentColor,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(palette.accentColor.copy(alpha = 0.18f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
      ) {
        Text(
          text = secStr,
          style = MaterialTheme.typography.labelSmall,
          color = palette.contentPrimary,
        )
      }
    }

    Text(
      text = timeStr,
      style = MaterialTheme.typography.displayLarge,
      color = palette.contentPrimary,
      maxLines = 1,
    )

    Text(
      text = dateStr,
      style = MaterialTheme.typography.bodyMedium,
      color = palette.contentSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun BatteryGlassWidgetContent(telemetry: DeviceTelemetry) {
  val palette = LocalGlassPalette.current
  val animatedSweep by
    animateFloatAsState(
      targetValue = (telemetry.batteryPercent / 100f) * 360f,
      animationSpec = tween(durationMillis = 700),
      label = "batterySweep",
    )

  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
          drawArc(
            color = palette.contentSecondary.copy(alpha = 0.20f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = stroke,
          )
          drawArc(
            color = if (telemetry.isCharging) Color(0xFF10B981) else palette.accentColor,
            startAngle = -90f,
            sweepAngle = animatedSweep,
            useCenter = false,
            style = stroke,
          )
        }
        Icon(
          imageVector =
            if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull
            else Icons.Rounded.BatteryStd,
          contentDescription = stringResource(R.string.widget_battery_name),
          tint = palette.contentPrimary,
          modifier = Modifier.size(22.dp),
        )
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "${telemetry.batteryPercent}%",
          style = MaterialTheme.typography.headlineMedium,
          color = palette.contentPrimary,
        )
        Text(
          text =
            stringResource(
              if (telemetry.isCharging) R.string.widget_battery_charging
              else R.string.widget_battery_on_battery
            ),
          style = MaterialTheme.typography.labelSmall,
          color = palette.contentSecondary,
          maxLines = 1,
        )
      }
    }

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(palette.contentPrimary.copy(alpha = 0.08f))
          .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Storage,
        contentDescription = null,
        tint = palette.accentColor,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = stringResource(R.string.widget_storage_free, telemetry.freeStorageGb),
        style = MaterialTheme.typography.labelMedium,
        color = palette.contentPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun CalendarAgendaWidgetContent(
  tasks: List<AgendaTaskEntity>,
  onAddClick: () -> Unit,
  onToggleTask: (Long, Boolean) -> Unit,
) {
  val palette = LocalGlassPalette.current
  val locale = Locale.getDefault()
  val dayNum = remember(locale) { SimpleDateFormat("d", locale).format(Date()) }
  val monthName = remember(locale) { SimpleDateFormat("MMMM", locale).format(Date()) }

  Row(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
      modifier =
        Modifier.width(86.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(palette.accentColor.copy(alpha = 0.16f))
          .padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Text(
        text = monthName.uppercase(locale),
        style = MaterialTheme.typography.labelSmall,
        color = palette.accentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = dayNum,
        style = MaterialTheme.typography.displaySmall,
        color = palette.contentPrimary,
      )
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.widget_calendar_name),
          style = MaterialTheme.typography.titleMedium,
          color = palette.contentPrimary,
          fontWeight = FontWeight.SemiBold,
        )
        Box(
          modifier =
            Modifier.size(30.dp)
              .clip(CircleShape)
              .background(palette.accentColor.copy(alpha = 0.22f))
              .clickable(onClick = onAddClick)
              .testTag("agenda_add_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.add_task_placeholder),
            tint = palette.contentPrimary,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      if (tasks.isEmpty()) {
        Text(
          text = stringResource(R.string.add_task_placeholder),
          style = MaterialTheme.typography.bodyMedium,
          color = palette.contentSecondary,
          modifier = Modifier.clickable(onClick = onAddClick),
        )
      } else {
        tasks.take(3).forEach { task ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onToggleTask(task.id, !task.isCompleted) }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector =
                if (task.isCompleted) Icons.Rounded.CheckCircle
                else Icons.Rounded.RadioButtonUnchecked,
              contentDescription = null,
              tint = if (task.isCompleted) palette.accentColor else palette.contentSecondary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = task.title,
              style = MaterialTheme.typography.bodyMedium,
              color = if (task.isCompleted) palette.contentSecondary else palette.contentPrimary,
              textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun NoteGlassWidgetContent(noteText: String, onClick: () -> Unit) {
  val palette = LocalGlassPalette.current
  Column(
    modifier =
      Modifier.fillMaxSize()
        .clickable(onClick = onClick)
        .padding(16.dp)
        .testTag("glass_note_widget"),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.EditNote,
        contentDescription = null,
        tint = palette.accentColor,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = stringResource(R.string.widget_note_name),
        style = MaterialTheme.typography.labelMedium,
        color = palette.accentColor,
        fontWeight = FontWeight.SemiBold,
      )
    }

    Text(
      text = noteText.ifBlank { stringResource(R.string.widget_note_placeholder) },
      style = MaterialTheme.typography.bodyMedium,
      color = if (noteText.isBlank()) palette.contentSecondary else palette.contentPrimary,
      maxLines = 4,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun MediaControlsWidgetContent(
  onPrev: () -> Unit,
  onPlayPause: () -> Unit,
  onNext: () -> Unit,
  onVolumeUp: () -> Unit,
  onVolumeDown: () -> Unit,
  onOpenSettings: (String) -> Unit,
) {
  val palette = LocalGlassPalette.current
  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier =
            Modifier.size(34.dp)
              .clip(CircleShape)
              .background(palette.accentColor.copy(alpha = 0.24f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = palette.contentPrimary,
            modifier = Modifier.size(18.dp),
          )
        }
        Text(
          text = stringResource(R.string.widget_media_name),
          style = MaterialTheme.typography.titleMedium,
          color = palette.contentPrimary,
          fontWeight = FontWeight.SemiBold,
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        QuickTogglePill(
          icon = Icons.Rounded.Wifi,
          desc = stringResource(R.string.quick_wifi),
          onClick = { onOpenSettings(Settings.ACTION_WIFI_SETTINGS) },
        )
        QuickTogglePill(
          icon = Icons.Rounded.Bluetooth,
          desc = stringResource(R.string.quick_bluetooth),
          onClick = { onOpenSettings(Settings.ACTION_BLUETOOTH_SETTINGS) },
        )
        QuickTogglePill(
          icon = Icons.Rounded.Settings,
          desc = stringResource(R.string.quick_settings),
          onClick = { onOpenSettings(Settings.ACTION_SETTINGS) },
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        IconButton(onClick = onPrev, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Rounded.SkipPrevious,
            contentDescription = stringResource(R.string.media_prev),
            tint = palette.contentPrimary,
          )
        }
        Box(
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .background(palette.accentColor.copy(alpha = 0.30f))
              .clickable(onClick = onPlayPause),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = stringResource(R.string.media_play_pause),
            tint = palette.contentPrimary,
          )
        }
        IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Rounded.SkipNext,
            contentDescription = stringResource(R.string.media_next),
            tint = palette.contentPrimary,
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        IconButton(onClick = onVolumeDown, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
            contentDescription = "Volume down",
            tint = palette.contentSecondary,
          )
        }
        IconButton(onClick = onVolumeUp, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Volume up",
            tint = palette.contentSecondary,
          )
        }
      }
    }
  }
}

@Composable
private fun QuickTogglePill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  desc: String,
  onClick: () -> Unit,
) {
  val palette = LocalGlassPalette.current
  Box(
    modifier =
      Modifier.size(34.dp)
        .clip(CircleShape)
        .background(palette.contentPrimary.copy(alpha = 0.12f))
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = desc,
      tint = palette.contentPrimary,
      modifier = Modifier.size(17.dp),
    )
  }
}

@Composable
private fun PhotoGlassWidgetContent(photoUri: String?, onPickPhoto: () -> Unit) {
  val palette = LocalGlassPalette.current
  if (!photoUri.isNullOrBlank()) {
    Box(
      modifier = Modifier.fillMaxSize().clickable(onClick = onPickPhoto),
      contentAlignment = Alignment.BottomStart,
    ) {
      Image(
        painter = rememberAsyncImagePainter(model = photoUri),
        contentDescription = stringResource(R.string.widget_photo_name),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.padding(10.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.42f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
      ) {
        Text(
          text = stringResource(R.string.widget_photo_name),
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
        )
      }
    }
  } else {
    Column(
      modifier = Modifier.fillMaxSize().clickable(onClick = onPickPhoto).padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.PhotoLibrary,
        contentDescription = stringResource(R.string.widget_photo_pick),
        tint = palette.accentColor,
        modifier = Modifier.size(32.dp),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.widget_photo_pick),
        style = MaterialTheme.typography.labelMedium,
        color = palette.contentPrimary,
      )
    }
  }
}
