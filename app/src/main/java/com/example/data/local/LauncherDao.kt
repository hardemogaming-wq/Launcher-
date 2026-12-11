package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LauncherDao {
  @Query("SELECT * FROM home_items ORDER BY isInDock ASC, pageIndex ASC, sortOrder ASC, id ASC")
  fun observeHomeItems(): Flow<List<HomeItemEntity>>

  @Query("SELECT COUNT(*) FROM home_items")
  suspend fun countHomeItems(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertItem(item: HomeItemEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertItems(items: List<HomeItemEntity>)

  @Update
  suspend fun updateItem(item: HomeItemEntity)

  @Query("DELETE FROM home_items WHERE id = :id")
  suspend fun deleteItemById(id: Long)

  @Query("SELECT * FROM quick_notes")
  fun observeQuickNotes(): Flow<List<QuickNoteEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertQuickNote(note: QuickNoteEntity)

  @Query("SELECT * FROM agenda_tasks ORDER BY isCompleted ASC, createdAt DESC")
  fun observeAgendaTasks(): Flow<List<AgendaTaskEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAgendaTask(task: AgendaTaskEntity): Long

  @Query("UPDATE agenda_tasks SET isCompleted = :completed WHERE id = :id")
  suspend fun updateAgendaTaskCompleted(id: Long, completed: Boolean)

  @Query("DELETE FROM agenda_tasks WHERE id = :id")
  suspend fun deleteAgendaTask(id: Long)
}
