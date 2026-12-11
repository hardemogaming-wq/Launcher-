package com.example.ui

import android.app.Application
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AgendaTaskEntity
import com.example.data.local.HomeItemEntity
import com.example.data.local.HomeItemType
import com.example.data.local.LauncherDatabase
import com.example.data.repository.DeviceTelemetryRepository
import com.example.data.repository.InstalledAppsRepository
import com.example.data.repository.LauncherRepository
import com.example.data.repository.SystemControlRepository
import com.example.data.repository.SystemHardwareStatus
import com.example.data.repository.ThemePreferencesRepository
import com.example.data.repository.WallpaperPaletteExtractor
import com.example.model.AdaptiveGlassPalette
import com.example.model.AppCategory
import com.example.model.BuiltInWidgetKind
import com.example.model.DeviceTelemetry
import com.example.model.GlassStyleMode
import com.example.model.GridDensity
import com.example.model.IconShapeStyle
import com.example.model.IconTintMode
import com.example.model.InstalledApp
import com.example.model.LauncherThemeConfig
import com.example.model.WallpaperPreset
import com.example.service.ActiveNotificationItem
import com.example.service.NotificationCenterBridge
import com.example.service.NowPlayingInfo
import com.example.widget.LauncherAppWidgetHost
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LauncherUiState(
  val installedApps: List<InstalledApp> = emptyList(),
  val appsByPackage: Map<String, InstalledApp> = emptyMap(),
  val categorizedApps: Map<AppCategory, List<InstalledApp>> = emptyMap(),
  val dockItems: List<HomeItemEntity> = emptyList(),
  val pages: Map<Int, List<HomeItemEntity>> = emptyMap(),
  val homePageCount: Int = 2,
  val currentPage: Int = 0,
  val themeConfig: LauncherThemeConfig = LauncherThemeConfig(),
  val glassPalette: AdaptiveGlassPalette = AdaptiveGlassPalette(),
  val telemetry: DeviceTelemetry = DeviceTelemetry(),
  val quickNotes: Map<Long, String> = emptyMap(),
  val agendaTasks: List<AgendaTaskEntity> = emptyList(),
  val systemWidgetProviders: List<AppWidgetProviderInfo> = emptyList(),
  val hardwareStatus: SystemHardwareStatus = SystemHardwareStatus(),
  val notifications: List<ActiveNotificationItem> = emptyList(),
  val badgeCounts: Map<String, Int> = emptyMap(),
  val latestBanner: ActiveNotificationItem? = null,
  val nowPlaying: NowPlayingInfo? = null,
  val brightnessFraction: Float = 0.72f,
  val isVolumeHudVisible: Boolean = false,
  val isControlCenterOpen: Boolean = false,
  val isNotificationLockOpen: Boolean = false,
  val isDynamicIslandExpanded: Boolean = false,
  val isEditMode: Boolean = false,
  val isSearchOpen: Boolean = false,
  val searchQuery: String = "",
  val isWidgetGalleryOpen: Boolean = false,
  val isThemeStudioOpen: Boolean = false,
  val expandedCategory: AppCategory? = null,
  val editingNoteWidgetId: Long? = null,
  val selectedItemForAction: HomeItemEntity? = null,
  val isAgendaAddDialogOpen: Boolean = false,
  val isLoading: Boolean = true,
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
  private val database = LauncherDatabase.getInstance(application)
  private val launcherRepository = LauncherRepository(database.launcherDao())
  private val themeRepository = ThemePreferencesRepository(application)
  private val appsRepository = InstalledAppsRepository(application)
  private val paletteExtractor = WallpaperPaletteExtractor(application)
  private val telemetryRepository = DeviceTelemetryRepository(application)
  private val systemControlRepository = SystemControlRepository(application)
  val appWidgetHost = LauncherAppWidgetHost(application)

  private val _uiState = MutableStateFlow(LauncherUiState())
  val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

  private var lastSystemDark: Boolean = false
  private var volumeHudJob: Job? = null
  private var bannerJob: Job? = null

  init {
    refreshInstalledAppsAndWidgets()
    observeDataStreams()
    observeSystemStreams()
  }

  fun refreshInstalledAppsAndWidgets() {
    viewModelScope.launch {
      val apps = appsRepository.loadInstalledApps()
      launcherRepository.seedInitialLayoutIfEmpty(apps)
      val grouped = apps.groupBy { it.category }
      val providers = appWidgetHost.getInstalledProviders()
      val hardware = systemControlRepository.readSnapshot()
      _uiState.update { state ->
        state.copy(
          installedApps = apps,
          appsByPackage = apps.associateBy { it.packageName },
          categorizedApps = grouped,
          systemWidgetProviders = providers,
          hardwareStatus = hardware,
          isLoading = false,
        )
      }
    }
  }

  private fun observeDataStreams() {
    viewModelScope.launch {
      combine(
          launcherRepository.homeItems,
          themeRepository.themeConfig,
          telemetryRepository.observeTelemetry(),
          launcherRepository.quickNotes,
          launcherRepository.agendaTasks,
        ) { items, config, telemetry, notes, tasks ->
          val dock = items.filter { it.isInDock }.sortedBy { it.sortOrder }.take(4)
          val pageItems = items.filter { !it.isInDock }
          val maxPage = (pageItems.maxOfOrNull { it.pageIndex } ?: 0).coerceAtLeast(1)
          val pageMap =
            (0..maxPage).associateWith { pageIdx ->
              pageItems.filter { it.pageIndex == pageIdx }.sortedBy { it.sortOrder }
            }
          DataSnapshot(dock, pageMap, maxPage + 1, config, telemetry, notes, tasks)
        }
        .collect { snap ->
          val palette = paletteExtractor.buildPalette(snap.config, lastSystemDark)
          _uiState.update { state ->
            state.copy(
              dockItems = snap.dock,
              pages = snap.pageMap,
              homePageCount = snap.pageCount,
              themeConfig = snap.config,
              glassPalette = palette,
              telemetry = snap.telemetry,
              quickNotes = snap.notes.associate { it.widgetItemId to it.text },
              agendaTasks = snap.tasks,
            )
          }
        }
    }
  }

  private fun observeSystemStreams() {
    viewModelScope.launch {
      systemControlRepository.observeTorchChanges().collect { torchOn ->
        _uiState.update { it.copy(hardwareStatus = it.hardwareStatus.copy(isTorchOn = torchOn)) }
      }
    }
    viewModelScope.launch {
      NotificationCenterBridge.notifications.collect { list ->
        _uiState.update { it.copy(notifications = list) }
      }
    }
    viewModelScope.launch {
      NotificationCenterBridge.badgeCounts.collect { counts ->
        _uiState.update { it.copy(badgeCounts = counts) }
      }
    }
    viewModelScope.launch {
      NotificationCenterBridge.latestBanner.collect { banner ->
        _uiState.update { it.copy(latestBanner = banner) }
        bannerJob?.cancel()
        if (banner != null) {
          bannerJob =
            viewModelScope.launch {
              delay(4200L)
              NotificationCenterBridge.dismissIncomingBanner()
            }
        }
      }
    }
    viewModelScope.launch {
      NotificationCenterBridge.nowPlaying.collect { np ->
        _uiState.update { it.copy(nowPlaying = np) }
      }
    }
  }

  private data class DataSnapshot(
    val dock: List<HomeItemEntity>,
    val pageMap: Map<Int, List<HomeItemEntity>>,
    val pageCount: Int,
    val config: LauncherThemeConfig,
    val telemetry: DeviceTelemetry,
    val notes: List<com.example.data.local.QuickNoteEntity>,
    val tasks: List<AgendaTaskEntity>,
  )

  fun onSystemDarkChanged(isDark: Boolean) {
    if (lastSystemDark == isDark) return
    lastSystemDark = isDark
    viewModelScope.launch {
      val palette = paletteExtractor.buildPalette(_uiState.value.themeConfig, isDark)
      _uiState.update { it.copy(glassPalette = palette) }
    }
  }

  fun setCurrentPage(page: Int) {
    _uiState.update { it.copy(currentPage = page) }
  }

  fun launchApp(packageName: String, activityName: String? = null) {
    appsRepository.launchApp(packageName, activityName)
  }

  fun openAppInfo(packageName: String) {
    appsRepository.openAppInfo(packageName)
  }

  fun createDefaultHomeIntent(): Intent = systemControlRepository.createRequestDefaultHomeIntent()

  fun openSystemSettings(action: String) {
    appsRepository.openSystemSettings(action)
  }

  fun openNotificationAccessSettings() {
    systemControlRepository.openNotificationListenerSettings()
  }

  fun launchCamera() {
    systemControlRepository.launchCamera()
  }

  // Volume HUD & Hardware controls
  fun onHardwareVolumeKey(raise: Boolean) {
    val updated = systemControlRepository.stepVolume(raise)
    showVolumeHud(updated)
  }

  fun setVolumeFraction(fraction: Float) {
    val updated = systemControlRepository.setVolumeFraction(fraction)
    showVolumeHud(updated)
  }

  private fun showVolumeHud(updatedFraction: Float) {
    _uiState.update {
      it.copy(
        hardwareStatus = it.hardwareStatus.copy(volumeFraction = updatedFraction),
        isVolumeHudVisible = true,
      )
    }
    volumeHudJob?.cancel()
    volumeHudJob =
      viewModelScope.launch {
        delay(2200L)
        _uiState.update { it.copy(isVolumeHudVisible = false) }
      }
  }

  fun setBrightnessFraction(fraction: Float) {
    _uiState.update { it.copy(brightnessFraction = fraction.coerceIn(0.08f, 1f)) }
  }

  fun toggleFlashlight() {
    val on = systemControlRepository.toggleFlashlight()
    _uiState.update { it.copy(hardwareStatus = it.hardwareStatus.copy(isTorchOn = on)) }
  }

  fun toggleSilentMode() {
    val silent = systemControlRepository.toggleSilentMode()
    _uiState.update { it.copy(hardwareStatus = it.hardwareStatus.copy(isSilent = silent)) }
  }

  fun openControlCenter() {
    val snap = systemControlRepository.readSnapshot()
    _uiState.update {
      it.copy(
        hardwareStatus = snap,
        isControlCenterOpen = true,
        isNotificationLockOpen = false,
        isDynamicIslandExpanded = false,
      )
    }
  }

  fun closeControlCenter() {
    _uiState.update { it.copy(isControlCenterOpen = false) }
  }

  fun openNotificationLock() {
    val snap = systemControlRepository.readSnapshot()
    _uiState.update {
      it.copy(
        hardwareStatus = snap,
        isNotificationLockOpen = true,
        isControlCenterOpen = false,
        isDynamicIslandExpanded = false,
      )
    }
  }

  fun closeNotificationLock() {
    _uiState.update { it.copy(isNotificationLockOpen = false) }
  }

  fun toggleDynamicIslandExpanded() {
    _uiState.update { it.copy(isDynamicIslandExpanded = !it.isDynamicIslandExpanded) }
  }

  fun collapseDynamicIsland() {
    _uiState.update { it.copy(isDynamicIslandExpanded = false) }
  }

  fun dismissNotificationBanner() {
    NotificationCenterBridge.dismissIncomingBanner()
  }

  fun dismissNotification(key: String) {
    NotificationCenterBridge.cancelNotificationByKey(key)
  }

  fun clearAllNotifications() {
    NotificationCenterBridge.cancelAll()
  }

  fun mediaPlayPause() {
    if (!NotificationCenterBridge.togglePlayPause()) {
      telemetryRepository.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    }
  }

  fun mediaNext() {
    if (!NotificationCenterBridge.skipNext()) {
      telemetryRepository.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    }
  }

  fun mediaPrev() {
    if (!NotificationCenterBridge.skipPrevious()) {
      telemetryRepository.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    }
  }

  fun adjustVolume(raise: Boolean) = onHardwareVolumeKey(raise)

  fun setEditMode(enabled: Boolean) {
    _uiState.update {
      it.copy(
        isEditMode = enabled,
        selectedItemForAction = if (!enabled) null else it.selectedItemForAction,
      )
    }
  }

  fun selectItemForAction(item: HomeItemEntity?) {
    _uiState.update { it.copy(selectedItemForAction = item) }
  }

  fun openSearch() {
    _uiState.update { it.copy(isSearchOpen = true, isEditMode = false) }
  }

  fun closeSearch() {
    _uiState.update { it.copy(isSearchOpen = false, searchQuery = "") }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun openWidgetGallery() {
    _uiState.update {
      it.copy(
        isWidgetGalleryOpen = true,
        systemWidgetProviders = appWidgetHost.getInstalledProviders(),
      )
    }
  }

  fun closeWidgetGallery() {
    _uiState.update { it.copy(isWidgetGalleryOpen = false) }
  }

  fun openThemeStudio() {
    val snap = systemControlRepository.readSnapshot()
    _uiState.update { it.copy(isThemeStudioOpen = true, hardwareStatus = snap) }
  }

  fun closeThemeStudio() {
    _uiState.update { it.copy(isThemeStudioOpen = false) }
  }

  fun openCategoryFolder(category: AppCategory) {
    _uiState.update { it.copy(expandedCategory = category) }
  }

  fun closeCategoryFolder() {
    _uiState.update { it.copy(expandedCategory = null) }
  }

  fun openNoteEditor(widgetItemId: Long) {
    _uiState.update { it.copy(editingNoteWidgetId = widgetItemId) }
  }

  fun closeNoteEditor() {
    _uiState.update { it.copy(editingNoteWidgetId = null) }
  }

  fun setAgendaAddDialogOpen(open: Boolean) {
    _uiState.update { it.copy(isAgendaAddDialogOpen = open) }
  }

  fun saveQuickNote(widgetItemId: Long, text: String) {
    viewModelScope.launch {
      launcherRepository.upsertQuickNote(widgetItemId, text)
      _uiState.update { it.copy(editingNoteWidgetId = null) }
    }
  }

  fun addAgendaTask(title: String) {
    viewModelScope.launch {
      launcherRepository.addAgendaTask(title)
      _uiState.update { it.copy(isAgendaAddDialogOpen = false) }
    }
  }

  fun toggleAgendaTask(id: Long, completed: Boolean) {
    viewModelScope.launch { launcherRepository.toggleAgendaTask(id, completed) }
  }

  fun deleteAgendaTask(id: Long) {
    viewModelScope.launch { launcherRepository.deleteAgendaTask(id) }
  }

  fun updatePhotoWidgetUri(item: HomeItemEntity, uri: String) {
    viewModelScope.launch { launcherRepository.updateItem(item.copy(photoUri = uri)) }
  }

  fun addAppToHome(app: InstalledApp, targetPage: Int? = null) {
    viewModelScope.launch {
      val page =
        (targetPage ?: _uiState.value.currentPage)
          .coerceAtMost(_uiState.value.homePageCount - 1)
          .coerceAtLeast(0)
      val nextOrder = (_uiState.value.pages[page]?.maxOfOrNull { it.sortOrder } ?: 0) + 1
      launcherRepository.insertItem(
        HomeItemEntity(
          type = HomeItemType.APP,
          pageIndex = page,
          sortOrder = nextOrder,
          packageName = app.packageName,
          activityName = app.activityName,
        )
      )
    }
  }

  fun addBuiltInWidget(kind: BuiltInWidgetKind, targetPage: Int? = null) {
    viewModelScope.launch {
      val page =
        (targetPage ?: _uiState.value.currentPage)
          .coerceAtMost(_uiState.value.homePageCount - 1)
          .coerceAtLeast(0)
      val nextOrder = (_uiState.value.pages[page]?.maxOfOrNull { it.sortOrder } ?: 0) + 1
      launcherRepository.insertItem(
        HomeItemEntity(
          type = HomeItemType.BUILT_IN_WIDGET,
          pageIndex = page,
          sortOrder = nextOrder,
          spanX = kind.defaultSpanX,
          spanY = kind.defaultSpanY,
          builtInWidgetKind = kind,
        )
      )
      _uiState.update { it.copy(isWidgetGalleryOpen = false) }
    }
  }

  fun addSystemWidget(appWidgetId: Int, info: AppWidgetProviderInfo, targetPage: Int? = null) {
    viewModelScope.launch {
      val page =
        (targetPage ?: _uiState.value.currentPage)
          .coerceAtMost(_uiState.value.homePageCount - 1)
          .coerceAtLeast(0)
      val nextOrder = (_uiState.value.pages[page]?.maxOfOrNull { it.sortOrder } ?: 0) + 1
      val spanX = if (info.minWidth > 190) 4 else 2
      val spanY = if (info.minHeight > 180) 3 else 2
      launcherRepository.insertItem(
        HomeItemEntity(
          type = HomeItemType.SYSTEM_WIDGET,
          pageIndex = page,
          sortOrder = nextOrder,
          spanX = spanX,
          spanY = spanY,
          packageName = info.provider.packageName,
          appWidgetId = appWidgetId,
        )
      )
      _uiState.update { it.copy(isWidgetGalleryOpen = false) }
    }
  }

  fun removeHomeItem(item: HomeItemEntity) {
    viewModelScope.launch {
      if (item.type == HomeItemType.SYSTEM_WIDGET && item.appWidgetId != null) {
        runCatching { appWidgetHost.deleteAppWidgetId(item.appWidgetId) }
      }
      launcherRepository.deleteItemById(item.id)
      _uiState.update { it.copy(selectedItemForAction = null) }
    }
  }

  fun pinToDock(item: HomeItemEntity) {
    viewModelScope.launch {
      if (_uiState.value.dockItems.size >= 4) return@launch
      val nextDockOrder = (_uiState.value.dockItems.maxOfOrNull { it.sortOrder } ?: -1) + 1
      launcherRepository.updateItem(item.copy(isInDock = true, sortOrder = nextDockOrder))
      _uiState.update { it.copy(selectedItemForAction = null) }
    }
  }

  fun unpinFromDock(item: HomeItemEntity) {
    viewModelScope.launch {
      val targetPage = _uiState.value.currentPage.coerceIn(0, _uiState.value.homePageCount - 1)
      val nextOrder = (_uiState.value.pages[targetPage]?.maxOfOrNull { it.sortOrder } ?: 0) + 1
      launcherRepository.updateItem(
        item.copy(isInDock = false, pageIndex = targetPage, sortOrder = nextOrder)
      )
      _uiState.update { it.copy(selectedItemForAction = null) }
    }
  }

  fun moveItemToPage(item: HomeItemEntity, targetPage: Int) {
    viewModelScope.launch {
      val clamped = targetPage.coerceIn(0, _uiState.value.homePageCount)
      val nextOrder = (_uiState.value.pages[clamped]?.maxOfOrNull { it.sortOrder } ?: 0) + 1
      launcherRepository.updateItem(
        item.copy(isInDock = false, pageIndex = clamped, sortOrder = nextOrder)
      )
      _uiState.update { it.copy(selectedItemForAction = null) }
    }
  }

  // Theme customization controls
  fun setGlassStyleMode(mode: GlassStyleMode) {
    viewModelScope.launch { themeRepository.updateGlassStyleMode(mode) }
  }

  fun setBlurIntensity(intensity: Float) {
    viewModelScope.launch { themeRepository.updateBlurIntensity(intensity) }
  }

  fun setSpecularRimGlow(enabled: Boolean) {
    viewModelScope.launch { themeRepository.updateSpecularRimGlow(enabled) }
  }

  fun setIconTintMode(mode: IconTintMode) {
    viewModelScope.launch { themeRepository.updateIconTintMode(mode) }
  }

  fun setIconShapeStyle(shape: IconShapeStyle) {
    viewModelScope.launch { themeRepository.updateIconShapeStyle(shape) }
  }

  fun setGridDensity(density: GridDensity) {
    viewModelScope.launch { themeRepository.updateGridDensity(density) }
  }

  fun selectWallpaperPreset(preset: WallpaperPreset) {
    viewModelScope.launch { themeRepository.selectWallpaperPreset(preset) }
  }

  fun selectCustomWallpaperUri(uri: String) {
    viewModelScope.launch { themeRepository.selectCustomWallpaperUri(uri) }
  }

  fun setHideSystemStatusBar(hide: Boolean) {
    viewModelScope.launch { themeRepository.updateHideSystemStatusBar(hide) }
  }
}
