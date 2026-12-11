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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HomeItemEntity
import com.example.data.local.HomeItemType
import com.example.model.AppCategory
import com.example.model.InstalledApp
import com.example.ui.theme.LiquidAppTile
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LocalGlassPalette

@Composable
fun ExpandedCategoryFolderOverlay(
  category: AppCategory,
  apps: List<InstalledApp>,
  onLaunchApp: (InstalledApp) -> Unit,
  onAddToHome: (InstalledApp) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)
  val palette = LocalGlassPalette.current

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.48f))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        )
        .statusBarsPadding()
        .navigationBarsPadding(),
    contentAlignment = Alignment.Center,
  ) {
    LiquidGlassSurface(
      modifier =
        Modifier.widthIn(max = 520.dp)
          .fillMaxWidth()
          .height(480.dp)
          .padding(horizontal = 20.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          ),
      shape = RoundedCornerShape(34.dp),
      elevation = 22.dp,
      intensityMultiplier = 1.18f,
    ) {
      Column(modifier = Modifier.fillMaxSize().padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(category.titleRes),
            style = MaterialTheme.typography.titleLarge,
            color = palette.contentPrimary,
          )
          IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.action_close),
              tint = palette.contentPrimary,
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(
          columns = GridCells.Fixed(4),
          contentPadding = PaddingValues(vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(apps, key = { "${it.packageName}_${it.activityName}" }) { app ->
            LiquidAppTile(
              app = app,
              isEditMode = false,
              showLabel = true,
              iconSize = 56.dp,
              onLaunch = {
                onLaunchApp(app)
                onDismiss()
              },
              onLongPress = {
                onAddToHome(app)
                onDismiss()
              },
            )
          }
        }
      }
    }
  }
}

@Composable
fun HomeItemActionOverlay(
  item: HomeItemEntity,
  app: InstalledApp?,
  currentPage: Int,
  homePageCount: Int,
  dockIsFull: Boolean,
  onEnterEditMode: () -> Unit,
  onPinToDock: () -> Unit,
  onUnpinFromDock: () -> Unit,
  onMovePage: (Int) -> Unit,
  onOpenAppInfo: (String) -> Unit,
  onRemoveItem: () -> Unit,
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
        .navigationBarsPadding(),
    contentAlignment = Alignment.BottomCenter,
  ) {
    LiquidGlassSurface(
      modifier =
        Modifier.widthIn(max = 460.dp)
          .fillMaxWidth()
          .padding(16.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          ),
      shape = RoundedCornerShape(28.dp),
      elevation = 20.dp,
      intensityMultiplier = 1.18f,
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text =
            app?.label
              ?: item.builtInWidgetKind?.let { stringResource(it.titleRes) }
              ?: stringResource(R.string.widget_gallery_system),
          style = MaterialTheme.typography.titleMedium,
          color = palette.contentPrimary,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(2.dp))

        ActionRowItem(
          icon = Icons.Rounded.Edit,
          label = stringResource(R.string.edit_mode_customize),
          onClick = {
            onEnterEditMode()
            onDismiss()
          },
        )

        if (item.type == HomeItemType.APP) {
          if (item.isInDock) {
            ActionRowItem(
              icon = Icons.Rounded.PushPin,
              label = stringResource(R.string.menu_unpin_dock),
              onClick = onUnpinFromDock,
            )
          } else if (!dockIsFull) {
            ActionRowItem(
              icon = Icons.Rounded.PushPin,
              label = stringResource(R.string.menu_pin_dock),
              onClick = onPinToDock,
            )
          }
        }

        if (!item.isInDock) {
          if (currentPage > 0) {
            ActionRowItem(
              icon = Icons.AutoMirrored.Rounded.ArrowBack,
              label = stringResource(R.string.menu_move_prev_page),
              onClick = { onMovePage(currentPage - 1) },
            )
          }
          if (currentPage < homePageCount) {
            ActionRowItem(
              icon = Icons.AutoMirrored.Rounded.ArrowForward,
              label = stringResource(R.string.menu_move_next_page),
              onClick = { onMovePage(currentPage + 1) },
            )
          }
        }

        if (app != null) {
          ActionRowItem(
            icon = Icons.Rounded.Info,
            label = stringResource(R.string.menu_app_info),
            onClick = {
              onOpenAppInfo(app.packageName)
              onDismiss()
            },
          )
        }

        ActionRowItem(
          icon = Icons.Rounded.DeleteOutline,
          label = stringResource(R.string.menu_remove_from_home),
          tint = Color(0xFFF87171),
          onClick = onRemoveItem,
        )
      }
    }
  }
}

@Composable
private fun ActionRowItem(
  icon: ImageVector,
  label: String,
  tint: Color? = null,
  onClick: () -> Unit,
) {
  val palette = LocalGlassPalette.current
  val effectiveTint = tint ?: palette.contentPrimary
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(palette.contentPrimary.copy(alpha = 0.06f))
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = effectiveTint, modifier = Modifier.size(20.dp))
    Text(text = label, style = MaterialTheme.typography.bodyLarge, color = effectiveTint)
  }
}

@Composable
fun QuickNoteEditorDialog(
  initialText: String,
  onSave: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)
  val palette = LocalGlassPalette.current
  var text by remember(initialText) { mutableStateOf(initialText) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.45f))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        ),
    contentAlignment = Alignment.Center,
  ) {
    LiquidGlassSurface(
      modifier =
        Modifier.widthIn(max = 420.dp)
          .fillMaxWidth()
          .padding(20.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          ),
      shape = RoundedCornerShape(28.dp),
      elevation = 20.dp,
      intensityMultiplier = 1.2f,
    ) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = stringResource(R.string.widget_note_dialog_title),
          style = MaterialTheme.typography.titleMedium,
          color = palette.contentPrimary,
        )
        OutlinedTextField(
          value = text,
          onValueChange = { text = it },
          placeholder = { Text(stringResource(R.string.widget_note_placeholder)) },
          minLines = 3,
          maxLines = 5,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedTextColor = palette.contentPrimary,
              unfocusedTextColor = palette.contentPrimary,
              focusedBorderColor = palette.accentColor,
              unfocusedBorderColor = palette.contentSecondary.copy(alpha = 0.4f),
            ),
          modifier = Modifier.fillMaxWidth(),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
          TextButton(onClick = onDismiss) {
            Text(stringResource(R.string.action_cancel), color = palette.contentSecondary)
          }
          Button(
            onClick = { onSave(text) },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentColor),
          ) {
            Text(stringResource(R.string.action_save), color = Color.White)
          }
        }
      }
    }
  }
}

@Composable
fun AgendaAddTaskDialog(
  onAddTask: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)
  val palette = LocalGlassPalette.current
  var title by remember { mutableStateOf("") }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.45f))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        ),
    contentAlignment = Alignment.Center,
  ) {
    LiquidGlassSurface(
      modifier =
        Modifier.widthIn(max = 400.dp)
          .fillMaxWidth()
          .padding(20.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          ),
      shape = RoundedCornerShape(28.dp),
      elevation = 20.dp,
      intensityMultiplier = 1.2f,
    ) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = stringResource(R.string.widget_calendar_name),
          style = MaterialTheme.typography.titleMedium,
          color = palette.contentPrimary,
        )
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          singleLine = true,
          placeholder = { Text(stringResource(R.string.add_task_placeholder)) },
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedTextColor = palette.contentPrimary,
              unfocusedTextColor = palette.contentPrimary,
              focusedBorderColor = palette.accentColor,
              unfocusedBorderColor = palette.contentSecondary.copy(alpha = 0.4f),
            ),
          modifier = Modifier.fillMaxWidth(),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
          TextButton(onClick = onDismiss) {
            Text(stringResource(R.string.action_cancel), color = palette.contentSecondary)
          }
          Button(
            onClick = { if (title.isNotBlank()) onAddTask(title) },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentColor),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Text(stringResource(R.string.action_add), color = Color.White)
          }
        }
      }
    }
  }
}
