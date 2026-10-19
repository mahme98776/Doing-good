package com.example.data

import android.content.Context
import com.example.model.Ayah
import com.example.model.Surah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader

object QuranRepository {

  val surahsList: List<Surah> = listOf(
    Surah(1, "الفَاتِحَة", "Al-Fatihah", "مكية", 7, 1),
    Surah(2, "البَقَرَة", "Al-Baqarah", "مدنية", 286, 2),
    Surah(3, "آل عِمْرَان", "Ali 'Imran", "مدنية", 200, 50),
    Surah(4, "النِّسَاء", "An-Nisa", "مدنية", 176, 77),
    Surah(5, "المَائِدَة", "Al-Ma'idah", "مدنية", 120, 106),
    Surah(6, "الأَنْعَام", "Al-An'am", "مكية", 165, 128),
    Surah(7, "الأَعْرَاف", "Al-A'raf", "مكية", 206, 151),
    Surah(8, "الأَنْفَال", "Al-Anfal", "مدنية", 75, 177),
    Surah(9, "التَّوْبَة", "At-Tawbah", "مدنية", 129, 187),
    Surah(10, "يُونُس", "Yunus", "مكية", 109, 208),
    Surah(11, "هُود", "Hud", "مكية", 123, 221),
    Surah(12, "يُوسُف", "Yusuf", "مكية", 111, 235),
    Surah(13, "الرَّعْد", "Ar-Ra'd", "مدنية", 43, 249),
    Surah(14, "إِبْرَاهِيم", "Ibrahim", "مكية", 52, 255),
    Surah(15, "الحِجْر", "Al-Hijr", "مكية", 99, 262),
    Surah(16, "النَّحْل", "An-Nahl", "مكية", 128, 267),
    Surah(17, "الإِسْرَاء", "Al-Isra", "مكية", 111, 282),
    Surah(18, "الكَهْف", "Al-Kahf", "مكية", 110, 293),
    Surah(19, "مَرْيَم", "Maryam", "مكية", 98, 305),
    Surah(20, "طه", "Taha", "مكية", 135, 312),
    Surah(21, "الأَنْبِيَاء", "Al-Anbiya", "مكية", 112, 322),
    Surah(22, "الحَجّ", "Al-Hajj", "مدنية", 78, 332),
    Surah(23, "المُؤْمِنُون", "Al-Mu'minun", "مكية", 118, 342),
    Surah(24, "النُّور", "An-Nur", "مدنية", 64, 350),
    Surah(25, "الفُرْقَان", "Al-Furqan", "مكية", 77, 359),
    Surah(26, "الشُّعَرَاء", "Ash-Shu'ara", "مكية", 227, 367),
    Surah(27, "النَّمْل", "An-Naml", "مكية", 93, 377),
    Surah(28, "القَصَص", "Al-Qasas", "مكية", 88, 385),
    Surah(29, "العَنْكَبُوت", "Al-'Ankabut", "مكية", 69, 396),
    Surah(30, "الرُّوم", "Ar-Rum", "مكية", 60, 404),
    Surah(31, "لُقْمَان", "Luqman", "مكية", 34, 411),
    Surah(32, "السَّجْدَة", "As-Sajdah", "مكية", 30, 415),
    Surah(33, "الأَحْزَاب", "Al-Ahzab", "مدنية", 73, 418),
    Surah(34, "سَبَأ", "Saba", "مكية", 54, 428),
    Surah(35, "فَاطِر", "Fatir", "مكية", 45, 434),
    Surah(36, "يس", "Ya-Sin", "مكية", 83, 440),
    Surah(37, "الصَّافَّات", "As-Saffat", "مكية", 182, 446),
    Surah(38, "ص", "Sad", "مكية", 88, 453),
    Surah(39, "الزُّمَر", "Az-Zumar", "مكية", 75, 458),
    Surah(40, "غَافِر", "Ghafir", "مكية", 85, 467),
    Surah(41, "فُصِّلَت", "Fussilat", "مكية", 54, 477),
    Surah(42, "الشُّورَى", "Ash-Shura", "مكية", 53, 483),
    Surah(43, "الزُّخْرُف", "Az-Zukhruf", "مكية", 89, 489),
    Surah(44, "الدُّخَان", "Ad-Dukhan", "مكية", 59, 496),
    Surah(45, "الجَاثِيَة", "Al-Jathiyah", "مكية", 37, 499),
    Surah(46, "الأَحْقَاف", "Al-Ahqaf", "مكية", 35, 502),
    Surah(47, "مُحَمَّد", "Muhammad", "مدنية", 38, 507),
    Surah(48, "الفَتْح", "Al-Fath", "مدنية", 29, 511),
    Surah(49, "الحُجُرَات", "Al-Hujurat", "مدنية", 18, 515),
    Surah(50, "ق", "Qaf", "مكية", 45, 518),
    Surah(51, "الذَّارِيَات", "Adh-Dhariyat", "مكية", 60, 520),
    Surah(52, "الطُّور", "At-Tur", "مكية", 49, 523),
    Surah(53, "النَّجْم", "An-Najm", "مكية", 62, 526),
    Surah(54, "القَمَر", "Al-Qamar", "مكية", 55, 528),
    Surah(55, "الرَّحْمَٰن", "Ar-Rahman", "مدنية", 78, 531),
    Surah(56, "الوَاقِعَة", "Al-Waqi'ah", "مكية", 96, 534),
    Surah(57, "الحَدِيد", "Al-Hadid", "مدنية", 29, 537),
    Surah(58, "المُجَادِلَة", "Al-Mujadilah", "مدنية", 22, 542),
    Surah(59, "الحَشْر", "Al-Hashr", "مدنية", 24, 545),
    Surah(60, "المُمْتَحَنَة", "Al-Mumtahanah", "مدنية", 13, 549),
    Surah(61, "الصَّفّ", "As-Saff", "مدنية", 14, 551),
    Surah(62, "الجُمُعَة", "Al-Jumu'ah", "مدنية", 11, 553),
    Surah(63, "المُنَافِقُون", "Al-Munafiqun", "مدنية", 11, 554),
    Surah(64, "التَّغَابُن", "At-Taghabun", "مدنية", 18, 556),
    Surah(65, "الطَّلَاق", "At-Talaq", "مدنية", 12, 558),
    Surah(66, "التَّحْرِيم", "At-Tahrim", "مدنية", 12, 560),
    Surah(67, "المُلْك", "Al-Mulk", "مكية", 30, 562),
    Surah(68, "القَلَم", "Al-Qalam", "مكية", 52, 564),
    Surah(69, "الحَاقَّة", "Al-Haqqah", "مكية", 52, 566),
    Surah(70, "المَعَارِج", "Al-Ma'arij", "مكية", 44, 568),
    Surah(71, "نُوح", "Nuh", "مكية", 28, 570),
    Surah(72, "الجِنّ", "Al-Jinn", "مكية", 28, 572),
    Surah(73, "المُزَّمِّل", "Al-Muzzammil", "مكية", 20, 574),
    Surah(74, "المُدَّثِّر", "Al-Muddaththir", "مكية", 56, 575),
    Surah(75, "القِيَامَة", "Al-Qiyamah", "مكية", 40, 577),
    Surah(76, "الإِنْسَان", "Al-Insan", "مدنية", 31, 578),
    Surah(77, "المُرْسَلَات", "Al-Mursalat", "مكية", 50, 580),
    Surah(78, "النَّبَأ", "An-Naba", "مكية", 40, 582),
    Surah(79, "النَّازِعَات", "An-Nazi'at", "مكية", 46, 583),
    Surah(80, "عَبَسَ", "'Abasa", "مكية", 42, 585),
    Surah(81, "التَّكْوِير", "At-Takwir", "مكية", 29, 586),
    Surah(82, "الانْفِطَار", "Al-Infitar", "مكية", 19, 587),
    Surah(83, "المُطَفِّفِين", "Al-Mutaffifin", "مكية", 36, 587),
    Surah(84, "الانْشِقَاق", "Al-Inshiqaq", "مكية", 25, 589),
    Surah(85, "البُرُوج", "Al-Buruj", "مكية", 22, 590),
    Surah(86, "الطَّارِق", "At-Tariq", "مكية", 17, 591),
    Surah(87, "الأَعْلَى", "Al-A'la", "مكية", 19, 591),
    Surah(88, "الغَاشِيَة", "Al-Ghashiyah", "مكية", 26, 592),
    Surah(89, "الفَجْر", "Al-Fajr", "مكية", 30, 593),
    Surah(90, "البَلَد", "Al-Balad", "مكية", 20, 594),
    Surah(91, "الشَّمْس", "Ash-Shams", "مكية", 15, 595),
    Surah(92, "اللَّيْل", "Al-Layl", "مكية", 21, 595),
    Surah(93, "الضُّحَى", "Ad-Duha", "مكية", 11, 596),
    Surah(94, "الشَّرْح", "Ash-Sharh", "مكية", 8, 596),
    Surah(95, "التِّين", "At-Tin", "مكية", 8, 597),
    Surah(96, "العَلَق", "Al-'Alaq", "مكية", 19, 597),
    Surah(97, "القَدْر", "Al-Qadr", "مكية", 5, 598),
    Surah(98, "البَيِّنَة", "Al-Bayyinah", "مدنية", 8, 598),
    Surah(99, "الزَّلْزَلَة", "Az-Zalzalah", "مدنية", 8, 599),
    Surah(100, "العَادِيَات", "Al-'Adiyat", "مكية", 11, 599),
    Surah(101, "القَارِعَة", "Al-Qari'ah", "مكية", 11, 600),
    Surah(102, "التَّكَاثُر", "At-Takathur", "مكية", 8, 600),
    Surah(103, "العَصْر", "Al-'Asr", "مكية", 3, 601),
    Surah(104, "الهُمَزَة", "Al-Humazah", "مكية", 9, 601),
    Surah(105, "الفِيل", "Al-Fil", "مكية", 5, 601),
    Surah(106, "قُرَيْش", "Quraysh", "مكية", 4, 602),
    Surah(107, "المَاعُون", "Al-Ma'un", "مكية", 7, 602),
    Surah(108, "الكَوْثَر", "Al-Kawthar", "مكية", 3, 602),
    Surah(109, "الكَافِرُون", "Al-Kafirun", "مكية", 6, 603),
    Surah(110, "النَّصْر", "An-Nasr", "مدنية", 3, 603),
    Surah(111, "المَسَد", "Al-Masad", "مكية", 5, 603),
    Surah(112, "الإِخْلَاص", "Al-Ikhlas", "مكية", 4, 604),
    Surah(113, "الفَلَق", "Al-Falaq", "مكية", 5, 604),
    Surah(114, "النَّاس", "An-Nas", "مكية", 6, 604)
  )

  data class AyahSearchResult(
    val surahNumber: Int,
    val surahNameArabic: String,
    val ayahNumber: Int,
    val ayahText: String
  )

  private data class IndexedAyah(
    val surahNumber: Int,
    val surahNameArabic: String,
    val ayahNumber: Int,
    val ayahText: String,
    val normalizedText: String
  )

  private val surahVersesCache = mutableMapOf<Int, List<Ayah>>()
  private val indexedAyahsList = mutableListOf<IndexedAyah>()
  private var isFullDataLoaded = false

  fun normalizeArabic(text: String): String {
    var t = text.replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\uFE70-\\uFEFC\\uFEFF]"), "")
    t = t.replace(Regex("[أإآٱ]"), "ا")
    t = t.replace("ة", "ه")
    t = t.replace("ى", "ي")
    t = t.replace("ـ", "")
    return t.trim()
  }

  suspend fun ensureAllSurahsLoaded(context: Context) = withContext(Dispatchers.IO) {
    if (isFullDataLoaded) return@withContext
    try {
      val assetManager = context.assets
      val inputStream = assetManager.open("quran_uthmani.json")
      val jsonString = BufferedReader(InputStreamReader(inputStream)).use { it.readText() }
      val jsonArray = JSONArray(jsonString)

      for (i in 0 until jsonArray.length()) {
        val sObj = jsonArray.getJSONObject(i)
        val sNumber = sObj.getInt("number")
        val sName = surahsList.find { it.number == sNumber }?.nameArabic ?: "سورة $sNumber"
        val ayahsArray = sObj.getJSONArray("ayahs")
        val ayahs = mutableListOf<Ayah>()
        for (j in 0 until ayahsArray.length()) {
          val aObj = ayahsArray.getJSONObject(j)
          val num = aObj.getInt("number")
          val text = aObj.getString("text")
          val ayah = Ayah(numberInSurah = num, text = text, surahNumber = sNumber)
          ayahs.add(ayah)
          indexedAyahsList.add(
            IndexedAyah(
              surahNumber = sNumber,
              surahNameArabic = sName,
              ayahNumber = num,
              ayahText = text,
              normalizedText = normalizeArabic(text)
            )
          )
        }
        surahVersesCache[sNumber] = ayahs
      }
      isFullDataLoaded = true
    } catch (_: Exception) {
      // Fallback: cache Juz Amma samples
      for (num in listOf(1, 112, 113, 114)) {
        val samples = JuzAmmaTextProvider.getSampleAyahs(num)
        val sName = surahsList.find { it.number == num }?.nameArabic ?: "سورة $num"
        surahVersesCache[num] = samples
        for (a in samples) {
          indexedAyahsList.add(
            IndexedAyah(
              surahNumber = num,
              surahNameArabic = sName,
              ayahNumber = a.numberInSurah,
              ayahText = a.text,
              normalizedText = normalizeArabic(a.text)
            )
          )
        }
      }
    }
  }

  fun searchAyahs(query: String, maxResults: Int = 100): List<AyahSearchResult> {
    val cleanQuery = normalizeArabic(query)
    if (cleanQuery.isBlank() || cleanQuery.length < 2) return emptyList()

    val results = mutableListOf<AyahSearchResult>()
    for (item in indexedAyahsList) {
      if (item.normalizedText.contains(cleanQuery)) {
        results.add(
          AyahSearchResult(
            surahNumber = item.surahNumber,
            surahNameArabic = item.surahNameArabic,
            ayahNumber = item.ayahNumber,
            ayahText = item.ayahText
          )
        )
        if (results.size >= maxResults) break
      }
    }
    return results
  }

  suspend fun getVersesForSurah(context: Context, surahNumber: Int): List<Ayah> = withContext(Dispatchers.IO) {
    surahVersesCache[surahNumber]?.let { return@withContext it }
    ensureAllSurahsLoaded(context)
    surahVersesCache[surahNumber] ?: JuzAmmaTextProvider.getSampleAyahs(surahNumber)
  }

  fun getSurahByNumber(number: Int): Surah? {
    return surahsList.find { it.number == number }
  }
}
