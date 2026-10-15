package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
  @PrimaryKey val number: Int,
  val nameArabic: String,
  val nameEnglish: String,
  val englishTranslation: String,
  val revelationType: String, // مكية أو مدنية
  val totalVerses: Int, // عدد آيات السورة
  val startPage: Int, // رقم صفحة البداية
  val openingAyah: String = "" // الآيات الافتتاحية للمعاينة من الخارج
)

@Entity(
  tableName = "ayahs",
  primaryKeys = ["surahNumber", "ayahNumber"]
)
data class AyahEntity(
  val surahNumber: Int,
  val ayahNumber: Int,
  val textArabic: String,
  val textSimple: String,
  val page: Int,
  val juz: Int,
  val tafsirMuyassar: String,
  val tafsirIbnKathir: String,
  val tafsirMadhahib: String,
  val tajweedNote: String
)
