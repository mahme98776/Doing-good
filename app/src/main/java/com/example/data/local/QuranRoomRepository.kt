package com.example.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class QuranRoomRepository(private val context: Context) {

  private val database = QuranRoomDatabase.getDatabase(context)
  private val dao = database.quranDao()

  suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
    QuranDataInitializer.initializeDatabase(context, database)
  }

  fun getAllSurahs(): Flow<List<QuranSurahEntity>> = dao.getAllSurahs()

  fun getSurahsByJuz(juz: Int): Flow<List<QuranSurahEntity>> = dao.getSurahsByJuz(juz)

  fun getSurahsByHizb(hizb: Int): Flow<List<QuranSurahEntity>> = dao.getSurahsByHizb(hizb)

  fun searchSurahs(query: String): Flow<List<QuranSurahEntity>> = dao.searchSurahs(query)

  suspend fun getSurahByNumber(num: Int): QuranSurahEntity? = withContext(Dispatchers.IO) {
    dao.getSurahByNumber(num)
  }

  // Favorite Ayahs (جدول الآيات المفضلة)
  fun getAllFavorites(): Flow<List<FavoriteAyahEntity>> = dao.getAllFavorites()

  fun isFavorite(surahNumber: Int, ayahNumber: Int): Flow<Boolean> = dao.isFavoriteFlow(surahNumber, ayahNumber)

  suspend fun addFavorite(surahNumber: Int, ayahNumber: Int, surahNameArabic: String, ayahText: String) = withContext(Dispatchers.IO) {
    dao.insertFavorite(
      FavoriteAyahEntity(
        surahNumber = surahNumber,
        ayahNumber = ayahNumber,
        surahNameArabic = surahNameArabic,
        ayahText = ayahText
      )
    )
  }

  suspend fun removeFavorite(surahNumber: Int, ayahNumber: Int) = withContext(Dispatchers.IO) {
    dao.deleteFavorite(surahNumber, ayahNumber)
  }

  // Hadiths & Daily Sunan Room methods
  fun getAllHadiths(): Flow<List<HadithEntity>> = dao.getAllHadiths()

  suspend fun toggleHadithFavorite(id: Int, isFav: Boolean) = withContext(Dispatchers.IO) {
    dao.setHadithFavorite(id, isFav)
  }

  fun getAllSunan(): Flow<List<SunnahEntity>> = dao.getAllSunan()

  suspend fun toggleSunnahCompleted(id: Int, isCompleted: Boolean) = withContext(Dispatchers.IO) {
    dao.setSunnahCompleted(id, isCompleted)
  }

  suspend fun toggleSunnahFavorite(id: Int, isFav: Boolean) = withContext(Dispatchers.IO) {
    dao.setSunnahFavorite(id, isFav)
  }

  // Azkar Room Persistence & Non-Repeating Novelty Engine
  fun getSeenAzkarCount(): Flow<Int> = dao.getSeenAzkarCountFlow()

  fun getAllSeenZikrs(): Flow<List<ZikrEntity>> = dao.getAllSeenZikrs()

  suspend fun getLatestSeenZikr(): ZikrEntity? = withContext(Dispatchers.IO) {
    dao.getLatestSeenZikr()
  }

  suspend fun getNextBrandNewZikr(): ZikrEntity = withContext(Dispatchers.IO) {
    FreshAzkarEngine.getOrFetchBrandNewZikr(dao)
  }

  suspend fun updateZikrCount(id: Int, count: Int) = withContext(Dispatchers.IO) {
    dao.updateZikrCount(id, count)
  }

  suspend fun setZikrFavorite(id: Int, isFav: Boolean) = withContext(Dispatchers.IO) {
    dao.setZikrFavorite(id, isFav)
  }

  companion object {
    val JUZ_NAMES = listOf(
      "الجزء الأول: الم",
      "الجزء الثاني: سَيَقُولُ",
      "الجزء الثالث: تِلْكَ الرُّسُلُ",
      "الجزء الرابع: لَنْ تَنَالُوا",
      "الجزء الخامس: وَالْمُحْصَنَاتُ",
      "الجزء السادس: لَا يُحِبُّ اللَّهُ",
      "الجزء السابع: وَإِذَا سَمِعُوا",
      "الجزء الثامن: وَلَوْ أَنَّنَا",
      "الجزء التاسع: قَالَ الْمَلَأُ",
      "الجزء العاشر: وَاعْلَمُوا",
      "الجزء الحادي عشر: يَعْتَذِرُونَ",
      "الجزء الثاني عشر: وَمَا مِنْ دَابَّةٍ",
      "الجزء الثالث عشر: وَمَا أُبَرِّئُ",
      "الجزء الرابع عشر: رُبَمَا",
      "الجزء الخامس عشر: سُبْحَانَ الَّذِي",
      "الجزء السادس عشر: قَالَ أَلَمْ",
      "الجزء السابع عشر: اقْتَرَبَ",
      "الجزء الثامن عشر: قَدْ أَفْلَحَ",
      "الجزء التاسع عشر: وَقَالَ الَّذِينَ",
      "الجزء العشرون: أَمَّنْ خَلَقَ",
      "الجزء الحادي والعشرون: اتْلُ مَا أُوحِيَ",
      "الجزء الثاني والعشرون: وَمَنْ يَقْنُتْ",
      "الجزء الثالث والعشرون: وَمَا أَنْزَلْنَا",
      "الجزء الرابع والعشرون: فَمَنْ أَظْلَمُ",
      "الجزء الخامس والعشرون: إِلَيْهِ يُرَدُّ",
      "الجزء السادس والعشرون: حم • الأحقاف",
      "الجزء السابع والعشرون: قَالَ فَمَا خَطْبُكُمْ",
      "الجزء الثامن والعشرون: قَدْ سَمِعَ اللَّهُ",
      "الجزء التاسع والعشرون: تَبَارَكَ الَّذِي",
      "الجزء الثلاثون: عَمَّ يَتَسَاءَلُونَ"
    )

    fun getJuzTitle(juzNumber: Int): String {
      return if (juzNumber in 1..30) JUZ_NAMES[juzNumber - 1] else "الجزء $juzNumber"
    }

    fun getJuzForSurah(surahNumber: Int): Int {
      return when (surahNumber) {
        1, 2 -> 1
        3 -> 3
        4 -> 4
        5 -> 6
        6 -> 7
        7 -> 8
        8, 9 -> 10
        10, 11 -> 11
        12, 13, 14 -> 13
        15, 16 -> 14
        17, 18 -> 15
        19, 20 -> 16
        21, 22 -> 17
        23, 24, 25 -> 18
        26, 27 -> 19
        28, 29 -> 20
        30, 31, 32, 33 -> 21
        34, 35, 36 -> 22
        37, 38, 39 -> 23
        40, 41 -> 24
        42, 43, 44, 45 -> 25
        46, 47, 48, 49, 50, 51 -> 26
        52, 53, 54, 55, 56, 57 -> 27
        in 58..66 -> 28
        in 67..77 -> 29
        else -> 30
      }
    }

    fun getHizbForSurah(surahNumber: Int): Int {
      val juz = getJuzForSurah(surahNumber)
      return ((juz - 1) * 2) + 1
    }
  }
}
