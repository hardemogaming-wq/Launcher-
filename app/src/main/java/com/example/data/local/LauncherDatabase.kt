package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.model.BuiltInWidgetKind

class LauncherTypeConverters {
  @TypeConverter
  fun fromHomeItemType(value: HomeItemType): String = value.name

  @TypeConverter
  fun toHomeItemType(value: String): HomeItemType = HomeItemType.valueOf(value)

  @TypeConverter
  fun fromBuiltInWidgetKind(value: BuiltInWidgetKind?): String? = value?.name

  @TypeConverter
  fun toBuiltInWidgetKind(value: String?): BuiltInWidgetKind? =
    value?.let { BuiltInWidgetKind.valueOf(it) }
}

@Database(
  entities = [HomeItemEntity::class, QuickNoteEntity::class, AgendaTaskEntity::class],
  version = 1,
  exportSchema = false,
)
@TypeConverters(LauncherTypeConverters::class)
abstract class LauncherDatabase : RoomDatabase() {
  abstract fun launcherDao(): LauncherDao

  companion object {
    @Volatile private var instance: LauncherDatabase? = null

    fun getInstance(context: Context): LauncherDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                LauncherDatabase::class.java,
                "lumina_glass_launcher.db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
