package com.example.data.local

import android.content.Context
import com.example.data.QuranRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader

object QuranDataInitializer {

  suspend fun initializeDatabase(context: Context, database: QuranRoomDatabase) = withContext(Dispatchers.IO) {
    val dao = database.quranDao()

    // 1. Initialize Surahs with Juz and Hizb
    if (dao.getCount() == 0) {
      val surahEntities = QuranRepository.surahsList.map { surah ->
        val juz = QuranRoomRepository.getJuzForSurah(surah.number)
        val hizb = QuranRoomRepository.getHizbForSurah(surah.number)
        QuranSurahEntity(
          surahNumber = surah.number,
          nameArabic = surah.nameArabic,
          nameEnglish = surah.nameEnglish,
          numberOfAyahs = surah.numberOfAyahs,
          revelationType = surah.revelationType,
          juzNumber = juz,
          hizbNumber = hizb,
          startPage = surah.pageNumber,
          juzName = QuranRoomRepository.getJuzTitle(juz),
          hizbName = "الحزب $hizb"
        )
      }
      dao.insertAll(surahEntities)
    }

    // 2. Initialize full Quran Ayahs from assets if not already populated
    if (dao.getAyahsCount() == 0) {
      try {
        val inputStream = context.assets.open("quran_uthmani.json")
        val jsonString = BufferedReader(InputStreamReader(inputStream)).use { it.readText() }
        val jsonArray = JSONArray(jsonString)

        val allAyahs = mutableListOf<QuranAyahEntity>()
        for (i in 0 until jsonArray.length()) {
          val sObj = jsonArray.getJSONObject(i)
          val sNumber = sObj.getInt("number")
          val ayahsArray = sObj.getJSONArray("ayahs")
          val juz = QuranRoomRepository.getJuzForSurah(sNumber)
          val hizb = QuranRoomRepository.getHizbForSurah(sNumber)

          for (j in 0 until ayahsArray.length()) {
            val aObj = ayahsArray.getJSONObject(j)
            val num = aObj.getInt("number")
            val text = aObj.getString("text")

            allAyahs.add(
              QuranAyahEntity(
                surahNumber = sNumber,
                ayahNumber = num,
                text = text,
                juzNumber = juz,
                hizbNumber = hizb
              )
            )
          }
        }

        // Insert in batches of 500 for fast SQLite performance
        allAyahs.chunked(500).forEach { batch ->
          dao.insertAyahs(batch)
        }
      } catch (_: Exception) {
        // Fallback gracefully
      }
    }

    // 3. Initialize Prophetic Hadiths in Room (تجديد وزيادة الأحاديث النبوية)
    if (dao.getHadithsCount() < com.example.data.IslamicContentRepository.hadithsList.size) {
      val hadithEntities = com.example.data.IslamicContentRepository.hadithsList.map { h ->
        HadithEntity(
          id = h.id,
          text = h.text,
          narrator = h.narrator,
          source = h.source,
          category = h.category,
          benefit = h.benefit,
          isFavorite = false
        )
      }
      dao.insertHadiths(hadithEntities)
    }

    // 4. Initialize Daily Sunan in Room (تجديد وزيادة السنن النبوية)
    if (dao.getSunanCount() < com.example.data.IslamicContentRepository.sunanList.size) {
      val sunanEntities = com.example.data.IslamicContentRepository.sunanList.map { s ->
        SunnahEntity(
          id = s.id,
          title = s.title,
          description = s.description,
          hadithProof = s.hadithProof,
          category = s.category,
          isCompletedToday = false,
          isFavorite = false
        )
      }
      dao.insertSunan(sunanEntities)
    }

    // 5. Initialize Fresh Authentic Azkar Vault in Room (تغذية خزانة الأذكار المتجددة كلياً)
    FreshAzkarEngine.ensureAzkarSeeded(dao)
  }
}

