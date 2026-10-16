package com.example.data.local

data class SurahEntity(
  val number: Int,
  val nameArabic: String,
  val nameEnglish: String,
  val englishTranslation: String,
  val revelationType: String, // مكية أو مدنية
  val totalVerses: Int, // عدد آيات السورة
  val startPage: Int, // رقم صفحة البداية
  val openingAyah: String = "" // الآيات الافتتاحية للمعاينة من الخارج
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
