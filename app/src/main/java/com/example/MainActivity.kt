package com.example

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.HomeItemEntity
import com.example.ui.LauncherViewModel
import com.example.ui.screens.HomeWorkspaceScreen
import com.example.ui.sheets.AgendaAddTaskDialog
import com.example.ui.sheets.ExpandedCategoryFolderOverlay
import com.example.ui.sheets.HomeItemActionOverlay
import com.example.ui.sheets.QuickNoteEditorDialog
import com.example.ui.sheets.SpotlightSearchOverlay
import com.example.ui.sheets.ThemeStudioSheet
import com.example.ui.sheets.WidgetGallerySheet
import com.example.ui.system.ControlCenterOverlay
import com.example.ui.system.GlassVolumeHud
import com.example.ui.system.NotificationLockOverlay
import com.example.ui.theme.LuminaGlassTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private val viewModel: LauncherViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { LuminaLauncherRoot(viewModel = viewModel, hostActivity = this) }
  }

  override fun onStart() {
    super.onStart()
    viewModel.appWidgetHost.startListeningSafe()
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshInstalledAppsAndWidgets()
  }

  override fun onStop() {
    super.onStop()
    viewModel.appWidgetHost.stopListeningSafe()
  }

  override fun dispatchKeyEvent(event: KeyEvent): Boolean {
    if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
      if (event.action == KeyEvent.ACTION_DOWN) {
        viewModel.onHardwareVolumeKey(raise = event.keyCode == KeyEvent.KEYCODE_VOLUME_UP)
      }
      return true
    }
    return super.dispatchKeyEvent(event)
  }
}

@Composable
private fun LuminaLauncherRoot(viewModel: LauncherViewModel, hostActivity: Activity) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val systemDark = isSystemInDarkTheme()
  val context = LocalContext.current
  val view = LocalView.current
  val coroutineScope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(systemDark) { viewModel.onSystemDarkChanged(systemDark) }

  // Toggle system status bar visibility smoothly when Custom iOS 26 Status Bar is active
  LaunchedEffect(state.themeConfig.hideSystemStatusBar) {
    val window = hostActivity.window
    val controller = WindowCompat.getInsetsController(window, view)
    controller.systemBarsBehavior =
      WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    if (state.themeConfig.hideSystemStatusBar) {
      controller.hide(WindowInsetsCompat.Type.statusBars())
    } else {
      controller.show(WindowInsetsCompat.Type.statusBars())
    }
  }

  // Apply launcher window brightness from Control Center slider
  LaunchedEffect(state.brightnessFraction) {
    val lp = hostActivity.window.attributes
    lp.screenBrightness = state.brightnessFraction
    hostActivity.window.attributes = lp
  }

  val totalPages = state.homePageCount + 1
  val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })

  LaunchedEffect(pagerState.currentPage) { viewModel.setCurrentPage(pagerState.currentPage) }

  var pendingWidgetInfo by remember { mutableStateOf<AppWidgetProviderInfo?>(null) }
  var pendingWidgetId by remember { mutableStateOf<Int?>(null) }
  var pendingPhotoWidgetItem by remember { mutableStateOf<HomeItemEntity?>(null) }

  val defaultHomeLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      viewModel.refreshInstalledAppsAndWidgets()
    }

  val configureWidgetLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      val widgetId = pendingWidgetId
      val info = pendingWidgetInfo
      pendingWidgetId = null
      pendingWidgetInfo = null
      if (result.resultCode == Activity.RESULT_OK && widgetId != null && info != null) {
        viewModel.addSystemWidget(widgetId, info)
      } else if (widgetId != null) {
        runCatching { viewModel.appWidgetHost.deleteAppWidgetId(widgetId) }
      }
    }

  val bindWidgetLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      val widgetId = pendingWidgetId
      val info = pendingWidgetInfo
      if (result.resultCode == Activity.RESULT_OK && widgetId != null && info != null) {
        if (viewModel.appWidgetHost.hasConfigureActivity(info)) {
          val cfgIntent =
            Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
              component = info.configure
              putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            }
          runCatching { configureWidgetLauncher.launch(cfgIntent) }
            .onFailure {
              viewModel.addSystemWidget(widgetId, info)
              pendingWidgetId = null
              pendingWidgetInfo = null
            }
        } else {
          viewModel.addSystemWidget(widgetId, info)
          pendingWidgetId = null
          pendingWidgetInfo = null
        }
      } else {
        if (widgetId != null) {
          runCatching { viewModel.appWidgetHost.deleteAppWidgetId(widgetId) }
        }
        pendingWidgetId = null
        pendingWidgetInfo = null
        coroutineScope.launch {
          snackbarHostState.showSnackbar(context.getString(R.string.widget_bind_failed))
        }
      }
    }

  val wallpaperPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        runCatching {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
          )
        }
        viewModel.selectCustomWallpaperUri(uri.toString())
      }
    }

  val widgetPhotoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      val target = pendingPhotoWidgetItem
      pendingPhotoWidgetItem = null
      if (uri != null && target != null) {
        runCatching {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
          )
        }
        viewModel.updatePhotoWidgetUri(target, uri.toString())
      }
    }

  fun requestAddSystemWidget(info: AppWidgetProviderInfo) {
    val host = viewModel.appWidgetHost
    val newId = host.allocateAppWidgetId()
    val allowed =
      runCatching { host.appWidgetManager.bindAppWidgetIdIfAllowed(newId, info.provider) }
        .getOrDefault(false)

    if (allowed) {
      if (host.hasConfigureActivity(info)) {
        pendingWidgetId = newId
        pendingWidgetInfo = info
        val cfgIntent =
          Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
            component = info.configure
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, newId)
          }
        runCatching { configureWidgetLauncher.launch(cfgIntent) }
          .onFailure {
            viewModel.addSystemWidget(newId, info)
            pendingWidgetId = null
            pendingWidgetInfo = null
          }
      } else {
        viewModel.addSystemWidget(newId, info)
      }
    } else {
      pendingWidgetId = newId
      pendingWidgetInfo = info
      val bindIntent =
        Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
          putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, newId)
          putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
        }
      runCatching { bindWidgetLauncher.launch(bindIntent) }
        .onFailure {
          runCatching { host.deleteAppWidgetId(newId) }
          pendingWidgetId = null
          pendingWidgetInfo = null
          coroutineScope.launch {
            snackbarHostState.showSnackbar(context.getString(R.string.widget_bind_failed))
          }
        }
    }
  }

  BackHandler(enabled = state.isEditMode || state.isDynamicIslandExpanded || pagerState.currentPage != 0) {
    when {
      state.isDynamicIslandExpanded -> viewModel.collapseDynamicIsland()
      state.isEditMode -> viewModel.setEditMode(false)
      pagerState.currentPage != 0 -> {
        coroutineScope.launch { pagerState.animateScrollToPage(0) }
      }
    }
  }

  LuminaGlassTheme(
    themeConfig = state.themeConfig,
    glassPalette = state.glassPalette,
    darkTheme = systemDark,
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      HomeWorkspaceScreen(
        state = state,
        pagerState = pagerState,
        appWidgetHost = viewModel.appWidgetHost,
        onLaunchApp = viewModel::launchApp,
        onToggleEditMode = viewModel::setEditMode,
        onSelectItemAction = viewModel::selectItemForAction,
        onRemoveItem = viewModel::removeHomeItem,
        onOpenSearch = viewModel::openSearch,
        onOpenWidgetGallery = viewModel::openWidgetGallery,
        onOpenThemeStudio = viewModel::openThemeStudio,
        onOpenCategoryFolder = viewModel::openCategoryFolder,
        onOpenNoteEditor = viewModel::openNoteEditor,
        onOpenAgendaAdd = { viewModel.setAgendaAddDialogOpen(true) },
        onToggleAgendaTask = viewModel::toggleAgendaTask,
        onPickPhotoForWidget = { item ->
          pendingPhotoWidgetItem = item
          widgetPhotoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
          )
        },
        onMediaPrev = viewModel::mediaPrev,
        onMediaPlayPause = viewModel::mediaPlayPause,
        onMediaNext = viewModel::mediaNext,
        onVolumeUp = { viewModel.adjustVolume(true) },
        onVolumeDown = { viewModel.adjustVolume(false) },
        onOpenSystemSettings = viewModel::openSystemSettings,
        onToggleIslandExpand = viewModel::toggleDynamicIslandExpanded,
        onOpenNotifications = viewModel::openNotificationLock,
        onOpenControlCenter = viewModel::openControlCenter,
        onDismissBanner = viewModel::dismissNotificationBanner,
      )

      // Control Center Glass Overlay
      AnimatedVisibility(
        visible = state.isControlCenterOpen,
        enter = slideInVertically(spring(dampingRatio = 0.80f)) { -it / 3 } + fadeIn(),
        exit = slideOutVertically { -it / 3 } + fadeOut(),
      ) {
        ControlCenterOverlay(
          hardware = state.hardwareStatus,
          brightnessFraction = state.brightnessFraction,
          nowPlaying = state.nowPlaying,
          onBrightnessChange = viewModel::setBrightnessFraction,
          onVolumeChange = viewModel::setVolumeFraction,
          onToggleTorch = viewModel::toggleFlashlight,
          onToggleSilent = viewModel::toggleSilentMode,
          onOpenLockScreen = viewModel::openNotificationLock,
          onOpenGlassStudio = viewModel::openThemeStudio,
          onOpenSystemSettings = viewModel::openSystemSettings,
          onMediaPrev = viewModel::mediaPrev,
          onMediaPlayPause = viewModel::mediaPlayPause,
          onMediaNext = viewModel::mediaNext,
          onDismiss = viewModel::closeControlCenter,
        )
      }

      // Lock Screen & Notification Shade Glass Overlay
      AnimatedVisibility(
        visible = state.isNotificationLockOpen,
        enter = slideInVertically(spring(dampingRatio = 0.82f)) { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
      ) {
        NotificationLockOverlay(
          notifications = state.notifications,
          nowPlaying = state.nowPlaying,
          hardware = state.hardwareStatus,
          onGrantNotificationAccess = viewModel::openNotificationAccessSettings,
          onDismissNotification = viewModel::dismissNotification,
          onClearAllNotifications = viewModel::clearAllNotifications,
          onToggleTorch = viewModel::toggleFlashlight,
          onLaunchCamera = viewModel::launchCamera,
          onMediaPrev = viewModel::mediaPrev,
          onMediaPlayPause = viewModel::mediaPlayPause,
          onMediaNext = viewModel::mediaNext,
          onDismiss = viewModel::closeNotificationLock,
        )
      }

      // Spotlight Search Overlay
      AnimatedVisibility(
        visible = state.isSearchOpen,
        enter = fadeIn(spring(stiffness = 380f)) + scaleIn(initialScale = 0.96f),
        exit = fadeOut(spring(stiffness = 420f)) + scaleOut(targetScale = 0.96f),
      ) {
        SpotlightSearchOverlay(
          query = state.searchQuery,
          installedApps = state.installedApps,
          onQueryChange = viewModel::updateSearchQuery,
          onLaunchApp = { app -> viewModel.launchApp(app.packageName, app.activityName) },
          onAddAppToHome = { app ->
            viewModel.addAppToHome(app)
            viewModel.closeSearch()
          },
          onDismiss = viewModel::closeSearch,
        )
      }

      // Expanded Smart App Library Category Folder
      AnimatedVisibility(
        visible = state.expandedCategory != null,
        enter = fadeIn() + scaleIn(initialScale = 0.90f, animationSpec = spring(dampingRatio = 0.78f)),
        exit = fadeOut() + scaleOut(targetScale = 0.92f),
      ) {
        state.expandedCategory?.let { category ->
          ExpandedCategoryFolderOverlay(
            category = category,
            apps = state.categorizedApps[category].orEmpty(),
            onLaunchApp = { app -> viewModel.launchApp(app.packageName, app.activityName) },
            onAddToHome = { app -> viewModel.addAppToHome(app, targetPage = 0) },
            onDismiss = viewModel::closeCategoryFolder,
          )
        }
      }

      // Hybrid Widget Gallery Sheet
      AnimatedVisibility(
        visible = state.isWidgetGalleryOpen,
        enter = slideInVertically(spring(dampingRatio = 0.82f)) { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
      ) {
        WidgetGallerySheet(
          systemProviders = state.systemWidgetProviders,
          onAddBuiltInWidget = { kind -> viewModel.addBuiltInWidget(kind) },
          onSelectSystemWidget = { info -> requestAddSystemWidget(info) },
          onDismiss = viewModel::closeWidgetGallery,
        )
      }

      // Theme & Liquid Glass Studio Sheet
      AnimatedVisibility(
        visible = state.isThemeStudioOpen,
        enter = slideInVertically(spring(dampingRatio = 0.82f)) { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
      ) {
        ThemeStudioSheet(
          config = state.themeConfig,
          isDefaultHome = state.hardwareStatus.isDefaultHome,
          isNotificationAccessGranted = state.hardwareStatus.isNotificationAccessGranted,
          onSelectGlassMode = viewModel::setGlassStyleMode,
          onChangeBlur = viewModel::setBlurIntensity,
          onToggleSpecular = viewModel::setSpecularRimGlow,
          onToggleHideSystemStatusBar = viewModel::setHideSystemStatusBar,
          onSelectIconTint = viewModel::setIconTintMode,
          onSelectIconShape = viewModel::setIconShapeStyle,
          onSelectGridDensity = viewModel::setGridDensity,
          onSelectWallpaperPreset = viewModel::selectWallpaperPreset,
          onPickCustomWallpaper = {
            wallpaperPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          onSetDefaultLauncher = {
            runCatching { defaultHomeLauncher.launch(viewModel.createDefaultHomeIntent()) }
          },
          onOpenNotificationAccess = viewModel::openNotificationAccessSettings,
          onDismiss = viewModel::closeThemeStudio,
        )
      }

      // Item Long-Press Context Sheet
      AnimatedVisibility(
        visible = state.selectedItemForAction != null,
        enter = slideInVertically(spring(dampingRatio = 0.85f)) { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
      ) {
        state.selectedItemForAction?.let { item ->
          HomeItemActionOverlay(
            item = item,
            app = item.packageName?.let { state.appsByPackage[it] },
            currentPage = state.currentPage.coerceIn(0, state.homePageCount - 1),
            homePageCount = state.homePageCount,
            dockIsFull = state.dockItems.size >= 4,
            onEnterEditMode = { viewModel.setEditMode(true) },
            onPinToDock = { viewModel.pinToDock(item) },
            onUnpinFromDock = { viewModel.unpinFromDock(item) },
            onMovePage = { target -> viewModel.moveItemToPage(item, target) },
            onOpenAppInfo = viewModel::openAppInfo,
            onRemoveItem = { viewModel.removeHomeItem(item) },
            onDismiss = { viewModel.selectItemForAction(null) },
          )
        }
      }

      // Quick Glass Note Editor Dialog
      AnimatedVisibility(
        visible = state.editingNoteWidgetId != null,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut() + scaleOut(targetScale = 0.92f),
      ) {
        state.editingNoteWidgetId?.let { noteWidgetId ->
          QuickNoteEditorDialog(
            initialText = state.quickNotes[noteWidgetId].orEmpty(),
            onSave = { updated -> viewModel.saveQuickNote(noteWidgetId, updated) },
            onDismiss = viewModel::closeNoteEditor,
          )
        }
      }

      // Agenda Add Task Dialog
      AnimatedVisibility(
        visible = state.isAgendaAddDialogOpen,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut() + scaleOut(targetScale = 0.92f),
      ) {
        AgendaAddTaskDialog(
          onAddTask = viewModel::addAgendaTask,
          onDismiss = { viewModel.setAgendaAddDialogOpen(false) },
        )
      }

      // Floating Liquid Glass Volume HUD (triggered by hardware volume keys or sliders)
      GlassVolumeHud(
        visible = state.isVolumeHudVisible,
        volumeFraction = state.hardwareStatus.volumeFraction,
        onVolumeChange = viewModel::setVolumeFraction,
        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 14.dp),
      )

      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
      )
    }
  }
}
