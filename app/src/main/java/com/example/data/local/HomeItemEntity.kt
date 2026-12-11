package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.BuiltInWidgetKind

enum class HomeItemType {
  APP,
  BUILT_IN_WIDGET,
  SYSTEM_WIDGET,
}

@Entity(tableName = "home_items")
data class HomeItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val type: HomeItemType,
  val pageIndex: Int = 0,
  val sortOrder: Int = 0,
  val spanX: Int = 1,
  val spanY: Int = 1,
  val packageName: String? = null,
  val activityName: String? = null,
  val builtInWidgetKind: BuiltInWidgetKind? = null,
  val appWidgetId: Int? = null,
  val photoUri: String? = null,
  val isInDock: Boolean = false,
)

@Entity(tableName = "quick_notes")
data class QuickNoteEntity(
  @PrimaryKey val widgetItemId: Long,
  val text: String,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "agenda_tasks")
data class AgendaTaskEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val isCompleted: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)
