package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    QuranSurahEntity::class,
    QuranAyahEntity::class,
    FavoriteAyahEntity::class,
    HadithEntity::class,
    SunnahEntity::class,
    YouTubeVideoEntity::class,
    ZikrEntity::class
  ],
  version = 5,
  exportSchema = false
)
abstract class QuranRoomDatabase : RoomDatabase() {

  abstract fun quranDao(): QuranDao

  companion object {
    @Volatile
    private var INSTANCE: QuranRoomDatabase? = null

    fun getDatabase(context: Context): QuranRoomDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          QuranRoomDatabase::class.java,
          "quran_database.db"
        )
          .fallbackToDestructiveMigration()
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
