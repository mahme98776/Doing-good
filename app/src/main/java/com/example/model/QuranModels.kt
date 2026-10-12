package com.example.model

data class Surah(
  val number: Int,
  val nameArabic: String,
  val nameEnglish: String,
  val englishTranslation: String,
  val revelationType: String, // مكية أو مدنية
  val totalVerses: Int,
  val startPage: Int
)

data class Ayah(
  val surahNumber: Int,
  val ayahNumber: Int,
  val textArabic: String,
  val textSimple: String = "",
  val page: Int = 1,
  val juz: Int = 1,
  val tafsirMuyassar: String = "",
  val tafsirIbnKathir: String = "",
  val tafsirMadhahib: String = "",
  val tajweedNote: String = ""
)

data class Reciter(
  val id: String,
  val nameArabic: String,
  val nameEnglish: String,
  val serverFolder: String,
  val description: String = ""
)

data class Bookmark(
  val id: String = "",
  val surahNumber: Int,
  val ayahNumber: Int,
  val surahName: String,
  val ayahText: String,
  val dateAddedMillis: Long = System.currentTimeMillis()
)

data class HadithItem(
  val id: Int,
  val title: String,
  val narrator: String,
  val matn: String,
  val source: String,
  val explanation: String,
  val category: String
)

data class IslamicStory(
  val id: Int,
  val title: String,
  val category: String, // قصص الأنبياء أو قصص الصحابة
  val summary: String,
  val fullText: String,
  val lessons: List<String>
)

data class CityLocation(
  val nameArabic: String,
  val nameEnglish: String,
  val latitude: Double,
  val longitude: Double
)

enum class ReadingBackgroundTheme(val titleArabic: String) {
  WARM_PARCHMENT("ورق دافئ (مريح للعين)"),
  PURE_WHITE("أبيض ناصع"),
  DARK_NIGHT("ليلي إسلامي")
}

data class QiblaFavorite(
  val id: String,
  val name: String,
  val latitude: Double,
  val longitude: Double,
  val cityName: String
)
