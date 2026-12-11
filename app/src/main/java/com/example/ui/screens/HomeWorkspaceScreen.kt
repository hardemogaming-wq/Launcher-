package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.data.local.HomeItemEntity
import com.example.data.local.HomeItemType
import com.example.model.AppCategory
import com.example.model.InstalledApp
import com.example.ui.LauncherUiState
import com.example.ui.system.GlassStatusBarAndIsland
import com.example.ui.theme.LiquidAppTile
import com.example.ui.theme.LiquidGlassPill
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.widgets.BuiltInGlassWidgetCard
import com.example.ui.widgets.SystemAppWidgetFrame
import com.example.widget.LauncherAppWidgetHost
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeWorkspaceScreen(
  state: LauncherUiState,
  pagerState: PagerState,
  appWidgetHost: LauncherAppWidgetHost,
  onLaunchApp: (String, String?) -> Unit,
  onToggleEditMode: (Boolean) -> Unit,
  onSelectItemAction: (HomeItemEntity) -> Unit,
  onRemoveItem: (HomeItemEntity) -> Unit,
  onOpenSearch: () -> Unit,
  onOpenWidgetGallery: () -> Unit,
  onOpenThemeStudio: () -> Unit,
  onOpenCategoryFolder: (AppCategory) -> Unit,
  onOpenNoteEditor: (Long) -> Unit,
  onOpenAgendaAdd: () -> Unit,
  onToggleAgendaTask: (Long, Boolean) -> Unit,
  onPickPhotoForWidget: (HomeItemEntity) -> Unit,
  onMediaPrev: () -> Unit,
  onMediaPlayPause: () -> Unit,
  onMediaNext: () -> Unit,
  onVolumeUp: () -> Unit,
  onVolumeDown: () -> Unit,
  onOpenSystemSettings: (String) -> Unit,
  onToggleIslandExpand: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenControlCenter: () -> Unit,
  onDismissBanner: () -> Unit,
) {
  val coroutineScope = rememberCoroutineScope()
  val hasOverlayOpen =
    state.isSearchOpen ||
      state.isThemeStudioOpen ||
      state.isWidgetGalleryOpen ||
      state.isControlCenterOpen ||
      state.isNotificationLockOpen ||
      state.expandedCategory != null

  val blurRadius by
    animateDpAsState(
      targetValue = if (hasOverlayOpen) 22.dp else 0.dp,
      animationSpec = spring(stiffness = 380f),
      label = "backdropBlur",
    )

  val totalPages = state.homePageCount + 1
  val isOnAppLibrary = pagerState.currentPage == totalPages - 1

  Box(modifier = Modifier.fillMaxSize()) {
    // Parallax Wallpaper Backdrop
    val wallpaperPainter =
      if (!state.themeConfig.customWallpaperUri.isNullOrBlank()) {
        rememberAsyncImagePainter(model = state.themeConfig.customWallpaperUri)
      } else {
        painterResource(id = state.themeConfig.wallpaperPreset.drawableRes)
      }

    val pageProgress =
      (pagerState.currentPage + pagerState.currentPageOffsetFraction) /
        (totalPages - 1).coerceAtLeast(1).toFloat()

    Image(
      painter = wallpaperPainter,
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier =
        Modifier.fillMaxSize()
          .graphicsLayer {
            scaleX = 1.12f
            scaleY = 1.12f
            translationX = -(pageProgress - 0.5f) * 44f
          }
          .then(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.dp) {
              Modifier.blur(blurRadius)
            } else {
              Modifier
            }
          ),
    )

    // Subtle atmospheric contrast scrim for readability on any wallpaper
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.Black.copy(alpha = 0.22f),
                  Color.Transparent,
                  Color.Black.copy(alpha = 0.28f),
                )
            )
          )
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .then(if (!state.themeConfig.hideSystemStatusBar) Modifier.statusBarsPadding() else Modifier)
          .navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Custom iOS 26 Status Bar + Dynamic Island + Incoming Notification Banner
      GlassStatusBarAndIsland(
        telemetry = state.telemetry,
        hardware = state.hardwareStatus,
        nowPlaying = state.nowPlaying,
        latestBanner = state.latestBanner,
        notificationCount = state.notifications.count { !it.isOngoing },
        isExpanded = state.isDynamicIslandExpanded,
        onToggleIslandExpand = onToggleIslandExpand,
        onOpenNotifications = onOpenNotifications,
        onOpenControlCenter = onOpenControlCenter,
        onDismissBanner = onDismissBanner,
        onMediaPrev = onMediaPrev,
        onMediaPlayPause = onMediaPlayPause,
        onMediaNext = onMediaNext,
      )

      // Edit Mode Top Action Bar
      AnimatedVisibility(
        visible = state.isEditMode && !isOnAppLibrary,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
      ) {
        EditModeTopBar(
          onAddWidget = onOpenWidgetGallery,
          onCustomize = onOpenThemeStudio,
          onDone = { onToggleEditMode(false) },
          modifier =
            Modifier.widthIn(max = 620.dp)
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp),
        )
      }

      // Main Horizontal Pager (Home Pages + Smart App Library)
      HorizontalPager(
        state = pagerState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) { pageIndex ->
        if (pageIndex < state.homePageCount) {
          val pageItems = state.pages[pageIndex].orEmpty()
          HomePageGrid(
            items = pageItems,
            state = state,
            appWidgetHost = appWidgetHost,
            onLaunchApp = onLaunchApp,
            onEnterEditMode = { onToggleEditMode(true) },
            onTapEmptyBackground = { if (state.isEditMode) onToggleEditMode(false) },
            onItemLongPress = { item ->
              if (state.isEditMode) {
                onSelectItemAction(item)
              } else {
                onSelectItemAction(item)
              }
            },
            onRemoveItem = onRemoveItem,
            onOpenNoteEditor = onOpenNoteEditor,
            onOpenAgendaAdd = onOpenAgendaAdd,
            onToggleAgendaTask = onToggleAgendaTask,
            onPickPhotoForWidget = onPickPhotoForWidget,
            onMediaPrev = onMediaPrev,
            onMediaPlayPause = onMediaPlayPause,
            onMediaNext = onMediaNext,
            onVolumeUp = onVolumeUp,
            onVolumeDown = onVolumeDown,
            onOpenSystemSettings = onOpenSystemSettings,
          )
        } else {
          SmartAppLibraryPage(
            categorizedApps = state.categorizedApps,
            allApps = state.installedApps,
            onLaunchApp = onLaunchApp,
            onOpenCategoryFolder = onOpenCategoryFolder,
            onOpenSearch = onOpenSearch,
          )
        }
      }

      // Page Indicator + Bottom Glass Search Pill + Floating Glass Dock
      AnimatedVisibility(
        visible = !isOnAppLibrary,
        enter = slideInVertically { it / 2 } + fadeIn(),
        exit = slideOutVertically { it / 2 } + fadeOut(),
      ) {
        Column(
          modifier =
            Modifier.widthIn(max = 620.dp)
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
              .padding(bottom = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Page Indicator Dots + Search Pill Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            LiquidGlassPill(
              onClick = onOpenSearch,
              modifier = Modifier.height(44.dp).testTag("bottom_search_pill"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Search,
                  contentDescription = stringResource(R.string.search_pill_hint),
                  tint = LocalGlassPalette.current.contentPrimary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(R.string.search_pill_hint),
                  style = MaterialTheme.typography.labelMedium,
                  color = LocalGlassPalette.current.contentPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Page Dots Capsule
            LiquidGlassPill(modifier = Modifier.height(38.dp)) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                for (i in 0 until state.homePageCount) {
                  val selected = pagerState.currentPage == i
                  Box(
                    modifier =
                      Modifier.size(if (selected) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                          if (selected) Color.White else Color.White.copy(alpha = 0.38f)
                        )
                        .clickable {
                          coroutineScope.launch { pagerState.animateScrollToPage(i) }
                        }
                  )
                }
                Icon(
                  imageVector = Icons.Rounded.Apps,
                  contentDescription = stringResource(R.string.app_library_page_desc),
                  tint = Color.White.copy(alpha = 0.85f),
                  modifier =
                    Modifier.size(16.dp).clickable {
                      coroutineScope.launch {
                        pagerState.animateScrollToPage(state.homePageCount)
                      }
                    },
                )
              }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Quick Glass Studio Shortcut Pill
            LiquidGlassPill(
              onClick = onOpenThemeStudio,
              modifier = Modifier.size(44.dp).testTag("quick_studio_button"),
            ) {
              Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = stringResource(R.string.edit_mode_customize),
                  tint = LocalGlassPalette.current.accentColor,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }

          // Floating Liquid Glass Dock
          FloatingGlassDock(
            dockItems = state.dockItems,
            appsByPackage = state.appsByPackage,
            badgeCounts = state.badgeCounts,
            isEditMode = state.isEditMode,
            onLaunchApp = onLaunchApp,
            onItemLongPress = onSelectItemAction,
            onRemoveItem = onRemoveItem,
          )
        }
      }
    }
  }
}

@Composable
private fun EditModeTopBar(
  onAddWidget: () -> Unit,
  onCustomize: () -> Unit,
  onDone: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalGlassPalette.current
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      LiquidGlassPill(
        onClick = onAddWidget,
        modifier = Modifier.height(48.dp).testTag("add_widget_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = palette.contentPrimary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = stringResource(R.string.edit_mode_add_widget),
            style = MaterialTheme.typography.labelMedium,
            color = palette.contentPrimary,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      LiquidGlassPill(
        onClick = onCustomize,
        modifier = Modifier.height(48.dp).testTag("open_studio_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = palette.accentColor,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = stringResource(R.string.edit_mode_customize),
            style = MaterialTheme.typography.labelMedium,
            color = palette.contentPrimary,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }

    LiquidGlassPill(
      onClick = onDone,
      modifier = Modifier.height(48.dp).testTag("edit_done_button"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Check,
          contentDescription = null,
          tint = palette.accentColor,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = stringResource(R.string.edit_mode_done),
          style = MaterialTheme.typography.labelMedium,
          color = palette.contentPrimary,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomePageGrid(
  items: List<HomeItemEntity>,
  state: LauncherUiState,
  appWidgetHost: LauncherAppWidgetHost,
  onLaunchApp: (String, String?) -> Unit,
  onEnterEditMode: () -> Unit,
  onTapEmptyBackground: () -> Unit,
  onItemLongPress: (HomeItemEntity) -> Unit,
  onRemoveItem: (HomeItemEntity) -> Unit,
  onOpenNoteEditor: (Long) -> Unit,
  onOpenAgendaAdd: () -> Unit,
  onToggleAgendaTask: (Long, Boolean) -> Unit,
  onPickPhotoForWidget: (HomeItemEntity) -> Unit,
  onMediaPrev: () -> Unit,
  onMediaPlayPause: () -> Unit,
  onMediaNext: () -> Unit,
  onVolumeUp: () -> Unit,
  onVolumeDown: () -> Unit,
  onOpenSystemSettings: (String) -> Unit,
) {
  val columns = state.themeConfig.gridDensity.columns
  val iconSize = if (columns >= 5) 50.dp else 58.dp
  val bgInteraction = remember { MutableInteractionSource() }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .combinedClickable(
          interactionSource = bgInteraction,
          indication = null,
          onClick = onTapEmptyBackground,
          onLongClick = onEnterEditMode,
        ),
    contentAlignment = Alignment.TopCenter,
  ) {
    if (items.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center,
      ) {
        LiquidGlassPill(onClick = onEnterEditMode) {
          Text(
            text = stringResource(R.string.home_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = LocalGlassPalette.current.contentPrimary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
          )
        }
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.widthIn(max = 620.dp).fillMaxSize(),
      ) {
        items(
          items = items,
          key = { it.id },
          span = { item ->
            val clampedSpan =
              when (item.type) {
                HomeItemType.APP -> 1
                HomeItemType.BUILT_IN_WIDGET,
                HomeItemType.SYSTEM_WIDGET -> item.spanX.coerceIn(1, columns)
              }
            GridItemSpan(clampedSpan)
          },
        ) { item ->
          when (item.type) {
            HomeItemType.APP -> {
              val app: InstalledApp? = item.packageName?.let { state.appsByPackage[it] }
              if (app != null) {
                LiquidAppTile(
                  app = app,
                  isEditMode = state.isEditMode,
                  showLabel = true,
                  badgeCount = state.badgeCounts[app.packageName] ?: 0,
                  iconSize = iconSize,
                  itemSeed = item.id,
                  onLaunch = { onLaunchApp(app.packageName, app.activityName) },
                  onLongPress = { onItemLongPress(item) },
                  onRemoveClick = { onRemoveItem(item) },
                )
              }
            }
            HomeItemType.BUILT_IN_WIDGET -> {
              val widgetHeight = if (item.spanY >= 3) 220.dp else 164.dp
              BuiltInGlassWidgetCard(
                item = item,
                telemetry = state.telemetry,
                noteText = state.quickNotes[item.id].orEmpty(),
                agendaTasks = state.agendaTasks,
                isEditMode = state.isEditMode,
                onLongPress = { onItemLongPress(item) },
                onRemoveClick = { onRemoveItem(item) },
                onOpenNoteEditor = { onOpenNoteEditor(item.id) },
                onOpenAgendaAdd = onOpenAgendaAdd,
                onToggleTask = onToggleAgendaTask,
                onPickPhotoForWidget = { onPickPhotoForWidget(item) },
                onMediaPrev = onMediaPrev,
                onMediaPlayPause = onMediaPlayPause,
                onMediaNext = onMediaNext,
                onVolumeUp = onVolumeUp,
                onVolumeDown = onVolumeDown,
                onOpenSystemSettings = onOpenSystemSettings,
                modifier = Modifier.fillMaxWidth().height(widgetHeight),
              )
            }
            HomeItemType.SYSTEM_WIDGET -> {
              val widgetHeight = if (item.spanY >= 3) 220.dp else 164.dp
              SystemAppWidgetFrame(
                item = item,
                appWidgetHost = appWidgetHost,
                isEditMode = state.isEditMode,
                onRemoveClick = { onRemoveItem(item) },
                modifier = Modifier.fillMaxWidth().height(widgetHeight),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FloatingGlassDock(
  dockItems: List<HomeItemEntity>,
  appsByPackage: Map<String, InstalledApp>,
  badgeCounts: Map<String, Int>,
  isEditMode: Boolean,
  onLaunchApp: (String, String?) -> Unit,
  onItemLongPress: (HomeItemEntity) -> Unit,
  onRemoveItem: (HomeItemEntity) -> Unit,
) {
  LiquidGlassSurface(
    modifier =
      Modifier.fillMaxWidth()
        .height(84.dp)
        .testTag("floating_dock"),
    shape = RoundedCornerShape(32.dp),
    elevation = 18.dp,
    intensityMultiplier = 1.1f,
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      dockItems.forEach { item ->
        val app = item.packageName?.let { appsByPackage[it] }
        if (app != null) {
          LiquidAppTile(
            app = app,
            isEditMode = isEditMode,
            showLabel = false,
            badgeCount = badgeCounts[app.packageName] ?: 0,
            iconSize = 56.dp,
            itemSeed = item.id,
            onLaunch = { onLaunchApp(app.packageName, app.activityName) },
            onLongPress = { onItemLongPress(item) },
            onRemoveClick = { onRemoveItem(item) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}
