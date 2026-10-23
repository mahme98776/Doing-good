package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quran_surahs")
data class QuranSurahEntity(
  @PrimaryKey val surahNumber: Int,
  val nameArabic: String,
  val nameEnglish: String,
  val numberOfAyahs: Int,
  val revelationType: String, // مكية / مدنية
  val juzNumber: Int, // 1..30
  val hizbNumber: Int, // 1..60
  val startPage: Int,
  val juzName: String,
  val hizbName: String
)

@Entity(tableName = "quran_ayahs")
data class QuranAyahEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val surahNumber: Int,
  val ayahNumber: Int,
  val text: String,
  val juzNumber: Int,
  val hizbNumber: Int
)

@Entity(tableName = "favorite_ayahs")
data class FavoriteAyahEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val surahNumber: Int,
  val ayahNumber: Int,
  val surahNameArabic: String,
  val ayahText: String,
  val timestamp: Long = System.currentTimeMillis()
)

data class JuzSummary(
  val juzNumber: Int,
  val juzName: String,
  val surahsCount: Int,
  val startSurahName: String
)

data class HizbSummary(
  val hizbNumber: Int,
  val hizbName: String,
  val juzNumber: Int,
  val startSurahName: String
)
