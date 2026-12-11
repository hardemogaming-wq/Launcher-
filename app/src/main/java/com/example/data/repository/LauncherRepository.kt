package com.example.data.repository

import com.example.data.local.AgendaTaskEntity
import com.example.data.local.HomeItemEntity
import com.example.data.local.HomeItemType
import com.example.data.local.LauncherDao
import com.example.data.local.QuickNoteEntity
import com.example.model.BuiltInWidgetKind
import com.example.model.InstalledApp
import kotlinx.coroutines.flow.Flow

class LauncherRepository(private val dao: LauncherDao) {
  val homeItems: Flow<List<HomeItemEntity>> = dao.observeHomeItems()
  val quickNotes: Flow<List<QuickNoteEntity>> = dao.observeQuickNotes()
  val agendaTasks: Flow<List<AgendaTaskEntity>> = dao.observeAgendaTasks()

  suspend fun seedInitialLayoutIfEmpty(installedApps: List<InstalledApp>) {
    if (dao.countHomeItems() > 0) return

    val seedItems = mutableListOf<HomeItemEntity>()

    // Page 0: Two signature Liquid Glass widgets at top + curated apps below
    seedItems +=
      HomeItemEntity(
        type = HomeItemType.BUILT_IN_WIDGET,
        pageIndex = 0,
        sortOrder = 0,
        spanX = 2,
        spanY = 2,
        builtInWidgetKind = BuiltInWidgetKind.CLOCK,
      )
    seedItems +=
      HomeItemEntity(
        type = HomeItemType.BUILT_IN_WIDGET,
        pageIndex = 0,
        sortOrder = 1,
        spanX = 2,
        spanY = 2,
        builtInWidgetKind = BuiltInWidgetKind.BATTERY,
      )

    // Dock: prioritize core communication/browser/camera/music apps if present
    val preferredDockKeywords = listOf("dialer", "phone", "message", "sms", "chrome", "browser", "camera", "music", "settings")
    val dockCandidates = mutableListOf<InstalledApp>()
    for (keyword in preferredDockKeywords) {
      if (dockCandidates.size >= 4) break
      val match =
        installedApps.firstOrNull { app ->
          app !in dockCandidates &&
            (app.packageName.contains(keyword, ignoreCase = true) ||
              app.label.contains(keyword, ignoreCase = true))
        }
      if (match != null) dockCandidates += match
    }
    for (app in installedApps) {
      if (dockCandidates.size >= 4) break
      if (app !in dockCandidates) dockCandidates += app
    }

    dockCandidates.forEachIndexed { idx, app ->
      seedItems +=
        HomeItemEntity(
          type = HomeItemType.APP,
          pageIndex = 0,
          sortOrder = idx,
          packageName = app.packageName,
          activityName = app.activityName,
          isInDock = true,
        )
    }

    val remainingApps = installedApps.filter { it !in dockCandidates }
    // Up to 8 apps on page 0 below widgets
    remainingApps.take(8).forEachIndexed { idx, app ->
      seedItems +=
        HomeItemEntity(
          type = HomeItemType.APP,
          pageIndex = 0,
          sortOrder = 10 + idx,
          packageName = app.packageName,
          activityName = app.activityName,
        )
    }

    // Page 1: Agenda widget + Quick Note + remaining apps (up to 12)
    seedItems +=
      HomeItemEntity(
        type = HomeItemType.BUILT_IN_WIDGET,
        pageIndex = 1,
        sortOrder = 0,
        spanX = 4,
        spanY = 2,
        builtInWidgetKind = BuiltInWidgetKind.CALENDAR,
      )
    seedItems +=
      HomeItemEntity(
        type = HomeItemType.BUILT_IN_WIDGET,
        pageIndex = 1,
        sortOrder = 1,
        spanX = 2,
        spanY = 2,
        builtInWidgetKind = BuiltInWidgetKind.NOTE,
      )
    seedItems +=
      HomeItemEntity(
        type = HomeItemType.BUILT_IN_WIDGET,
        pageIndex = 1,
        sortOrder = 2,
        spanX = 2,
        spanY = 2,
        builtInWidgetKind = BuiltInWidgetKind.PHOTO,
      )

    remainingApps.drop(8).take(12).forEachIndexed { idx, app ->
      seedItems +=
        HomeItemEntity(
          type = HomeItemType.APP,
          pageIndex = 1,
          sortOrder = 10 + idx,
          packageName = app.packageName,
          activityName = app.activityName,
        )
    }

    dao.insertItems(seedItems)
  }

  suspend fun insertItem(item: HomeItemEntity): Long = dao.insertItem(item)

  suspend fun updateItem(item: HomeItemEntity) = dao.updateItem(item)

  suspend fun deleteItemById(id: Long) = dao.deleteItemById(id)

  suspend fun upsertQuickNote(widgetItemId: Long, text: String) {
    dao.upsertQuickNote(QuickNoteEntity(widgetItemId = widgetItemId, text = text))
  }

  suspend fun addAgendaTask(title: String) {
    val trimmed = title.trim()
    if (trimmed.isNotEmpty()) {
      dao.insertAgendaTask(AgendaTaskEntity(title = trimmed))
    }
  }

  suspend fun toggleAgendaTask(id: Long, completed: Boolean) {
    dao.updateAgendaTaskCompleted(id, completed)
  }

  suspend fun deleteAgendaTask(id: Long) {
    dao.deleteAgendaTask(id)
  }
}
