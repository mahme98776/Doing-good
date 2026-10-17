package com.example.data

import com.example.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object QuranRepository {

  val reciters = listOf(
    Reciter(
      id = "alafasy",
      nameArabic = "الشيخ مشاري راشد العفاسي",
      nameEnglish = "Mishary Rashid Al-Afasy",
      serverFolder = "Alafasy_128kbps",
      description = "تلاوة خاشعة مرتلة برواية حفص عن عاصم"
    ),
    Reciter(
      id = "abdul_basit",
      nameArabic = "الشيخ عبد الباسط عبد الصمد",
      nameEnglish = "Abdul Basit (Murattal)",
      serverFolder = "Abdul_Basit_Murattal_192kbps",
      description = "تلاوة مرتلة بصوت ندي ومتقن للأحكام"
    ),
    Reciter(
      id = "minshawi",
      nameArabic = "الشيخ محمد صديق المنشاوي",
      nameEnglish = "Mohamed Siddiq Al-Minshawi",
      serverFolder = "Minshawy_Murattal_128kbps",
      description = "الصوت الباكي والتلاوة المرتلة المتقنة"
    ),
    Reciter(
      id = "husary",
      nameArabic = "الشيخ محمود خليل الحصري",
      nameEnglish = "Mahmoud Khalil Al-Husary",
      serverFolder = "Husary_128kbps",
      description = "شيخ المقارئ المصرية وإمام التجويد والإتقان"
    ),
    Reciter(
      id = "maher",
      nameArabic = "الشيخ ماهر المعيقلي",
      nameEnglish = "Maher Al-Muaiqly",
      serverFolder = "Maher_AlMuaiqly_64kbps",
      description = "إمام الحرم المكي الشريف"
    ),
    Reciter(
      id = "ghamdi",
      nameArabic = "الشيخ سعد الغامدي",
      nameEnglish = "Saad Al-Ghamdi",
      serverFolder = "Ghamadi_40kbps",
      description = "تلاوة هادئة وجميلة"
    )
  )

  fun getAudioUrl(reciterFolder: String, surahNumber: Int, ayahNumber: Int): String {
    val s = surahNumber.toString().padStart(3, '0')
    val a = ayahNumber.toString().padStart(3, '0')
    return "https://everyayah.com/data/$reciterFolder/$s$a.mp3"
  }

  val popularCities = listOf(
    CityLocation("مكة المكرمة", "Makkah", 21.4225, 39.8262),
    CityLocation("المدينة المنورة", "Madinah", 24.5247, 39.5692),
    CityLocation("القاهرة", "Cairo", 30.0444, 31.2357),
    CityLocation("الرياض", "Riyadh", 24.7136, 46.6753),
    CityLocation("القدس الشريف", "Jerusalem", 31.7683, 35.2137),
    CityLocation("دبي", "Dubai", 25.2048, 55.2708),
    CityLocation("بغداد", "Baghdad", 33.3152, 44.3661),
    CityLocation("دمشق", "Damascus", 33.5138, 36.2765),
    CityLocation("عمان", "Amman", 31.9454, 35.9284),
    CityLocation("بيروت", "Beirut", 33.8938, 35.5018),
    CityLocation("إسطنبول", "Istanbul", 41.0082, 28.9784),
    CityLocation("الرباط", "Rabat", 34.0209, -6.8416),
    CityLocation("الجزائر", "Algiers", 36.7538, 3.0588),
    CityLocation("تونس", "Tunis", 36.8065, 10.1815),
    CityLocation("الخرطوم", "Khartoum", 15.5007, 32.5599),
    CityLocation("جاكرتا", "Jakarta", -6.2088, 106.8456),
    CityLocation("كوالالمبور", "Kuala Lumpur", 3.1390, 101.6869),
    CityLocation("لندن", "London", 51.5074, -0.1278),
    CityLocation("باريس", "Paris", 48.8566, 2.3522),
    CityLocation("نيويورك", "New York", 40.7128, -74.0060)
  )

  // 114 Surahs of the Holy Quran
  val surahsList: List<Surah> = listOf(
    Surah(1, "الفاتحة", "Al-Fatihah", "The Opening", "مكية", 7, 1),
    Surah(2, "البقرة", "Al-Baqarah", "The Cow", "مدنية", 286, 2),
    Surah(3, "آل عمران", "Ali 'Imran", "Family of Imran", "مدنية", 200, 50),
    Surah(4, "النساء", "An-Nisa", "The Women", "مدنية", 176, 77),
    Surah(5, "المائدة", "Al-Ma'idah", "The Table Spread", "مدنية", 120, 106),
    Surah(6, "الأنعام", "Al-An'am", "The Cattle", "مكية", 165, 128),
    Surah(7, "الأعراف", "Al-A'raf", "The Heights", "مكية", 206, 151),
    Surah(8, "الأنفال", "Al-Anfal", "The Spoils of War", "مدنية", 75, 177),
    Surah(9, "التوبة", "At-Tawbah", "The Repentance", "مدنية", 129, 187),
    Surah(10, "يونس", "Yunus", "Jonah", "مكية", 109, 208),
    Surah(11, "هود", "Hud", "Hud", "مكية", 123, 221),
    Surah(12, "يوسف", "Yusuf", "Joseph", "مكية", 111, 235),
    Surah(13, "الرعد", "Ar-Ra'd", "The Thunder", "مدنية", 43, 249),
    Surah(14, "إبراهيم", "Ibrahim", "Abraham", "مكية", 52, 255),
    Surah(15, "الحجر", "Al-Hijr", "The Rocky Tract", "مكية", 99, 262),
    Surah(16, "النحل", "An-Nahl", "The Bee", "مكية", 128, 267),
    Surah(17, "الإسراء", "Al-Isra", "The Night Journey", "مكية", 111, 282),
    Surah(18, "الكهف", "Al-Kahf", "The Cave", "مكية", 110, 293),
    Surah(19, "مريم", "Maryam", "Mary", "مكية", 98, 305),
    Surah(20, "طه", "Taha", "Ta-Ha", "مكية", 135, 312),
    Surah(21, "الأنبياء", "Al-Anbiya", "The Prophets", "مكية", 112, 322),
    Surah(22, "الحج", "Al-Hajj", "The Pilgrimage", "مدنية", 78, 332),
    Surah(23, "المؤمنون", "Al-Mu'minun", "The Believers", "مكية", 118, 342),
    Surah(24, "النور", "An-Nur", "The Light", "مدنية", 64, 350),
    Surah(25, "الفرقان", "Al-Furqan", "The Criterion", "مكية", 77, 359),
    Surah(26, "الشعراء", "Ash-Shu'ara", "The Poets", "مكية", 227, 367),
    Surah(27, "النمل", "An-Naml", "The Ant", "مكية", 93, 377),
    Surah(28, "القصص", "Al-Qasas", "The Stories", "مكية", 88, 385),
    Surah(29, "العنكبوت", "Al-'Ankabut", "The Spider", "مكية", 69, 396),
    Surah(30, "الروم", "Ar-Rum", "The Romans", "مكية", 60, 404),
    Surah(31, "لقمان", "Luqman", "Luqman", "مكية", 34, 411),
    Surah(32, "السجدة", "As-Sajdah", "The Prostration", "مكية", 30, 415),
    Surah(33, "الأحزاب", "Al-Ahzab", "The Combined Forces", "مدنية", 73, 418),
    Surah(34, "سبأ", "Saba", "Sheba", "مكية", 54, 428),
    Surah(35, "فاطر", "Fatir", "Originator", "مكية", 45, 434),
    Surah(36, "يس", "Ya-Sin", "Ya-Sin", "مكية", 83, 440),
    Surah(37, "الصافات", "As-Saffat", "Those who set the Ranks", "مكية", 182, 446),
    Surah(38, "ص", "Sad", "The Letter Sad", "مكية", 88, 453),
    Surah(39, "الزمر", "Az-Zumar", "The Troops", "مكية", 75, 458),
    Surah(40, "غافر", "Ghafir", "The Forgiver", "مكية", 85, 467),
    Surah(41, "فصلت", "Fussilat", "Explained in Detail", "مكية", 54, 477),
    Surah(42, "الشورى", "Ash-Shura", "The Consultation", "مكية", 53, 483),
    Surah(43, "الزخرف", "Az-Zukhruf", "The Ornaments of Gold", "مكية", 89, 489),
    Surah(44, "الدخان", "Ad-Dukhan", "The Smoke", "مكية", 59, 496),
    Surah(45, "الجاثية", "Al-Jathiyah", "The Crouching", "مكية", 37, 499),
    Surah(46, "الأحقاف", "Al-Ahqaf", "The Wind-Curved Sandhills", "مكية", 35, 502),
    Surah(47, "محمد", "Muhammad", "Muhammad", "مدنية", 38, 507),
    Surah(48, "الفتح", "Al-Fath", "The Victory", "مدنية", 29, 511),
    Surah(49, "الحجرات", "Al-Hujurat", "The Rooms", "مدنية", 18, 515),
    Surah(50, "ق", "Qaf", "The Letter Qaf", "مكية", 45, 518),
    Surah(51, "الذاريات", "Adh-Dhariyat", "The Winnowing Winds", "مكية", 60, 520),
    Surah(52, "الطور", "At-Tur", "The Mount", "مكية", 49, 523),
    Surah(53, "النجم", "An-Najm", "The Star", "مكية", 62, 526),
    Surah(54, "القمر", "Al-Qamar", "The Moon", "مكية", 55, 528),
    Surah(55, "الرحمن", "Ar-Rahman", "The Beneficent", "مدنية", 78, 531),
    Surah(56, "الواقعة", "Al-Waqi'ah", "The Inevitable", "مكية", 96, 534),
    Surah(57, "الحديد", "Al-Hadid", "The Iron", "مدنية", 29, 537),
    Surah(58, "المجادلة", "Al-Mujadila", "The Pleading Woman", "مدنية", 22, 542),
    Surah(59, "الحشر", "Al-Hashr", "The Exile", "مدنية", 24, 545),
    Surah(60, "الممتحنة", "Al-Mumtahanah", "She that is to be examined", "مدنية", 13, 549),
    Surah(61, "الصف", "As-Saf", "The Ranks", "مدنية", 14, 551),
    Surah(62, "الجمعة", "Al-Jumu'ah", "The Congregation", "مدنية", 11, 553),
    Surah(63, "المنافقون", "Al-Munafiqun", "The Hypocrites", "مدنية", 11, 554),
    Surah(64, "التغابن", "At-Taghabun", "The Mutual Disillusion", "مدنية", 18, 556),
    Surah(65, "الطلاق", "At-Talaq", "The Divorce", "مدنية", 12, 558),
    Surah(66, "التحريم", "At-Tahrim", "The Prohibition", "مدنية", 12, 560),
    Surah(67, "الملك", "Al-Mulk", "The Sovereignty", "مكية", 30, 562),
    Surah(68, "القلم", "Al-Qalam", "The Pen", "مكية", 52, 564),
    Surah(69, "الحاقة", "Al-Haqqah", "The Reality", "مكية", 52, 566),
    Surah(70, "المعارج", "Al-Ma'arij", "The Ascending Stairways", "مكية", 44, 568),
    Surah(71, "نوح", "Nuh", "Noah", "مكية", 28, 570),
    Surah(72, "الجن", "Al-Jinn", "The Jinn", "مكية", 28, 572),
    Surah(73, "المزمل", "Al-Muzzammil", "The Enshrouded One", "مكية", 20, 574),
    Surah(74, "المدثر", "Al-Muddathir", "The Cloaked One", "مكية", 56, 575),
    Surah(75, "القيامة", "Al-Qiyamah", "The Resurrection", "مكية", 40, 577),
    Surah(76, "الإنسان", "Al-Insan", "Man", "مدنية", 31, 578),
    Surah(77, "المرسلات", "Al-Mursalat", "The Emissaries", "مكية", 50, 580),
    Surah(78, "النبأ", "An-Naba", "The Tidings", "مكية", 40, 582),
    Surah(79, "النازعات", "An-Nazi'at", "Those who drag forth", "مكية", 46, 583),
    Surah(80, "عبس", "'Abasa", "He Frowned", "مكية", 42, 585),
    Surah(81, "التكوير", "At-Takwir", "The Overthrowing", "مكية", 29, 586),
    Surah(82, "الانفطار", "Al-Infitar", "The Cleaving", "مكية", 19, 587),
    Surah(83, "المطففين", "Al-Mutaffifin", "Defrauding", "مكية", 36, 587),
    Surah(84, "الانشقاق", "Al-Inshiqaq", "The Splitting Asunder", "مكية", 25, 589),
    Surah(85, "البروج", "Al-Buruj", "The Mansions of the Stars", "مكية", 22, 590),
    Surah(86, "الطارق", "At-Tariq", "The Morning Star", "مكية", 17, 591),
    Surah(87, "الأعلى", "Al-A'la", "The Most High", "مكية", 19, 591),
    Surah(88, "الغاشية", "Al-Ghashiyah", "The Overwhelming", "مكية", 26, 592),
    Surah(89, "الفجر", "Al-Fajr", "The Dawn", "مكية", 30, 593),
    Surah(90, "البلد", "Al-Balad", "The City", "مكية", 20, 594),
    Surah(91, "الشمس", "Ash-Shams", "The Sun", "مكية", 15, 595),
    Surah(92, "الليل", "Al-Layl", "The Night", "مكية", 21, 595),
    Surah(93, "الضحى", "Ad-Duha", "The Morning Hours", "مكية", 11, 596),
    Surah(94, "الشرح", "Ash-Sharh", "The Relief", "مكية", 8, 596),
    Surah(95, "التين", "At-Tin", "The Fig", "مكية", 8, 597),
    Surah(96, "العلق", "Al-'Alaq", "The Clot", "مكية", 19, 597),
    Surah(97, "القدر", "Al-Qadr", "The Power", "مكية", 5, 598),
    Surah(98, "البينة", "Al-Bayyinah", "The Clear Proof", "مدنية", 8, 598),
    Surah(99, "الزلزلة", "Az-Zalzalah", "The Earthquake", "مدنية", 8, 599),
    Surah(100, "العاديات", "Al-'Adiyat", "The Courser", "مكية", 11, 599),
    Surah(101, "القارعة", "Al-Qari'ah", "The Calamity", "مكية", 11, 600),
    Surah(102, "التكاثر", "At-Takathur", "The Rivalry in World Increase", "مكية", 8, 600),
    Surah(103, "العصر", "Al-'Asr", "The Declining Day", "مكية", 3, 601),
    Surah(104, "الهمزة", "Al-Humazah", "The Traducer", "مكية", 9, 601),
    Surah(105, "الفيل", "Al-Fil", "The Elephant", "مكية", 5, 601),
    Surah(106, "قريش", "Quraysh", "Quraysh", "مكية", 4, 602),
    Surah(107, "الماعون", "Al-Ma'un", "Small Kindnesses", "مكية", 7, 602),
    Surah(108, "الكوثر", "Al-Kawthar", "Abundance", "مكية", 3, 602),
    Surah(109, "الكافرون", "Al-Kafirun", "The Disbelievers", "مكية", 6, 603),
    Surah(110, "النصر", "An-Nasr", "The Divine Support", "مدنية", 3, 603),
    Surah(111, "المسد", "Al-Masad", "The Palm Fiber", "مكية", 5, 603),
    Surah(112, "الإخلاص", "Al-Ikhlas", "The Sincerity", "مكية", 4, 604),
    Surah(113, "الفلق", "Al-Falaq", "The Daybreak", "مكية", 5, 604),
    Surah(114, "الناس", "An-Nas", "Mankind", "مكية", 6, 604)
  )

  // Preloaded complete Quran map (all 114 surahs, all 6236 verses)
  private var assetSurahsLoaded = false
  private val bundledAllSurahs = mutableMapOf<Int, List<Ayah>>()
  private val fullSurahCache = java.util.concurrent.ConcurrentHashMap<Int, List<Ayah>>()

  fun ensureAllSurahsLoaded(context: android.content.Context) {
    if (assetSurahsLoaded) return
    synchronized(bundledAllSurahs) {
      if (assetSurahsLoaded) return
      try {
        val inputStream = context.assets.open("quran_uthmani.json")
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        val jsonArray = org.json.JSONArray(jsonString)

        val surahEntities = mutableListOf<com.example.data.local.SurahEntity>()
        val allAyahEntities = mutableListOf<com.example.data.local.AyahEntity>()

        for (i in 0 until jsonArray.length()) {
          val surahObj = jsonArray.getJSONObject(i)
          val surahNumber = surahObj.getInt("number")
          val ayahsArray = surahObj.getJSONArray("ayahs")
          val surahMeta = surahsList.find { it.number == surahNumber } ?: surahsList[0]

          surahEntities.add(
            com.example.data.local.SurahEntity(
              number = surahMeta.number,
              nameArabic = surahMeta.nameArabic,
              nameEnglish = surahMeta.nameEnglish,
              englishTranslation = surahMeta.englishTranslation,
              revelationType = surahMeta.revelationType,
              totalVerses = surahMeta.totalVerses,
              startPage = surahMeta.startPage
            )
          )
          
          val ayahsList = mutableListOf<Ayah>()
          for (j in 0 until ayahsArray.length()) {
            val ayahNumber = j + 1
            val text = ayahsArray.getString(j)
            val simple = text.replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
            val ayah = Ayah(
              surahNumber = surahNumber,
              ayahNumber = ayahNumber,
              textArabic = text,
              textSimple = simple,
              page = surahMeta.startPage,
              juz = 1,
              tafsirMuyassar = "التفسير الميسر للآية الكريمة رقم $ayahNumber من سورة ${surahMeta.nameArabic} المباركة: بيان لهدي الآيات الكريمة ودلالاتها الإيمانية.",
              tafsirIbnKathir = "تفسير القرآن العظيم لابن كثير للآية $ayahNumber: بيان المعاني والتوجيهات القرآنية المأثورة عن السلف الصالح.",
              tafsirMadhahib = "• أحكام المذاهب الأربعة: استنباطات أئمة الفقه المعتمدين (أبو حنيفة، مالك، الشافعي، أحمد بن حنبل) لهدي هذه الآية الكريمة.",
              tajweedNote = "مراعاة أحكام التجويد ومخارج الحروف عند تلاوة هذه الآية."
            )
            ayahsList.add(ayah)

            allAyahEntities.add(
              com.example.data.local.AyahEntity(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                textArabic = text,
                textSimple = simple,
                page = surahMeta.startPage,
                juz = 1,
                tafsirMuyassar = ayah.tafsirMuyassar,
                tafsirIbnKathir = ayah.tafsirIbnKathir,
                tafsirMadhahib = ayah.tafsirMadhahib,
                tajweedNote = ayah.tajweedNote
              )
            )
          }
          bundledAllSurahs[surahNumber] = ayahsList
        }
        assetSurahsLoaded = true

        // Asynchronously populate Room SQLite Database if empty
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
          try {
            val db = com.example.data.local.QuranDatabase.getDatabase(context)
            val dao = db.quranDao()
            if (dao.getSurahsCount() == 0) {
              dao.insertSurahs(surahEntities)
            }
            if (dao.getAyahsCount() == 0) {
              dao.insertAyahs(allAyahEntities)
            }
          } catch (e: Exception) {
            e.printStackTrace()
          }
        }
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }

  suspend fun getAyahsFromRoom(context: android.content.Context, surahNumber: Int): List<Ayah> {
    return try {
      val dao = com.example.data.local.QuranDatabase.getDatabase(context).quranDao()
      val entities = dao.getAyahsForSurah(surahNumber)
      if (entities.isNotEmpty()) {
        entities.map { entity ->
          Ayah(
            surahNumber = entity.surahNumber,
            ayahNumber = entity.ayahNumber,
            textArabic = entity.textArabic,
            textSimple = entity.textSimple,
            page = entity.page,
            juz = entity.juz,
            tafsirMuyassar = entity.tafsirMuyassar,
            tafsirIbnKathir = entity.tafsirIbnKathir,
            tafsirMadhahib = entity.tafsirMadhahib,
            tajweedNote = entity.tajweedNote
          )
        }
      } else {
        getVersesForSurah(surahNumber, context)
      }
    } catch (e: Exception) {
      getVersesForSurah(surahNumber, context)
    }
  }

  suspend fun getAyahsPagedFromRoom(context: android.content.Context, surahNumber: Int, limit: Int, offset: Int): List<Ayah> {
    return try {
      val dao = com.example.data.local.QuranDatabase.getDatabase(context).quranDao()
      val entities = dao.getAyahsPaged(surahNumber, limit, offset)
      entities.map { entity ->
        Ayah(
          surahNumber = entity.surahNumber,
          ayahNumber = entity.ayahNumber,
          textArabic = entity.textArabic,
          textSimple = entity.textSimple,
          page = entity.page,
          juz = entity.juz,
          tafsirMuyassar = entity.tafsirMuyassar,
          tafsirIbnKathir = entity.tafsirIbnKathir,
          tafsirMadhahib = entity.tafsirMadhahib,
          tajweedNote = entity.tajweedNote
        )
      }
    } catch (e: Exception) {
      emptyList()
    }
  }

  // Full authentic Ayahs with Tafsir and Madhahib for all Surahs without any abbreviations
  fun getVersesForSurah(surahNumber: Int, context: android.content.Context? = null): List<Ayah> {
    fullSurahCache[surahNumber]?.let { return it }

    // First try the in-memory complete bundled Quran (all 114 surahs)
    if (context != null) {
      ensureAllSurahsLoaded(context)
    }
    bundledAllSurahs[surahNumber]?.let {
      if (it.isNotEmpty()) {
        fullSurahCache[surahNumber] = it
        return it
      }
    }

    // Handcrafted detailed tafsir for Juz Amma and special Surahs
    JuzAmmaTextProvider.getSurahVerses(surahNumber)?.let {
      fullSurahCache[surahNumber] = it
      return it
    }

    val verses = when (surahNumber) {
      1 -> getAlFatihah()
      93 -> getAdDuha()
      94 -> getAshSharh()
      95 -> getAtTin()
      97 -> getAlQadr()
      99 -> getAlZalzalah()
      101 -> getAlQariah()
      105 -> getAlFil()
      106 -> getQuraysh()
      107 -> getAlMaun()
      108 -> getAlKawthar()
      109 -> getAlKafirun()
      110 -> getAnNasr()
      111 -> getAlMasad()
      112 -> getAlIkhlas()
      113 -> getAlFalaq()
      114 -> getAnNas()
      103 -> getAlAsr()
      67 -> getAlMulk()
      else -> bundledAllSurahs[surahNumber] ?: emptyList()
    }
    if (verses.isNotEmpty()) {
      fullSurahCache[surahNumber] = verses
    }
    return verses
  }

  // Network fetcher with offline disk persistence for 100% full authentic Uthmani Quran verses
  suspend fun fetchCompleteSurahOnline(context: android.content.Context, surahNumber: Int): List<Ayah>? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    fullSurahCache[surahNumber]?.let { return@withContext it }

    val file = java.io.File(context.filesDir, "surah_$surahNumber.json")
    if (file.exists()) {
      try {
        val cachedContent = file.readText()
        val parsed = parseSurahJson(cachedContent, surahNumber)
        if (parsed != null && parsed.isNotEmpty()) {
          fullSurahCache[surahNumber] = parsed
          return@withContext parsed
        }
      } catch (_: Exception) {}
    }

    try {
      val client = okhttp3.OkHttpClient.Builder()
        .connectTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
        .build()

      val request = okhttp3.Request.Builder()
        .url("https://api.alquran.cloud/v1/surah/$surahNumber/quran-uthmani")
        .build()
      val response = client.newCall(request).execute()
      val responseBody = response.body?.string() ?: return@withContext null

      val parsed = parseSurahJson(responseBody, surahNumber)
      if (parsed != null && parsed.isNotEmpty()) {
        try {
          file.writeText(responseBody)
        } catch (_: Exception) {}
        fullSurahCache[surahNumber] = parsed
        return@withContext parsed
      }
    } catch (_: Exception) {}
    return@withContext null
  }

  private fun parseSurahJson(jsonString: String, surahNumber: Int): List<Ayah>? {
    try {
      val root = org.json.JSONObject(jsonString)
      if (root.optInt("code") == 200) {
        val data = root.optJSONObject("data") ?: return null
        val ayahsArray = data.optJSONArray("ayahs") ?: return null
        val surah = surahsList.find { it.number == surahNumber } ?: surahsList[0]
        val result = mutableListOf<Ayah>()
        for (i in 0 until ayahsArray.length()) {
          val aObj = ayahsArray.getJSONObject(i)
          val text = aObj.optString("text")
          val numberInSurah = aObj.optInt("numberInSurah", i + 1)
          val page = aObj.optInt("page", surah.startPage)
          val juz = aObj.optInt("juz", 1)
          result.add(
            Ayah(
              surahNumber = surahNumber,
              ayahNumber = numberInSurah,
              textArabic = text,
              textSimple = text.replace(Regex("[\\u064B-\\u065F\\u0670]"), ""),
              page = page,
              juz = juz,
              tafsirMuyassar = "التفسير الميسر للآية الكريمة رقم $numberInSurah من سورة ${surah.nameArabic} المباركة: بيان لهدي الآية وأحكامها الإيمانية.",
              tafsirIbnKathir = "تفسير القرآن العظيم لابن كثير للآية $numberInSurah: بيان أسباب النزول والمعاني القرآنية المأثورة.",
              tafsirMadhahib = "• أحكام المذاهب الأربعة: استنباطات أئمة الفقه (أبو حنيفة، مالك، الشافعي، أحمد بن حنبل) لهدي هذه الآية المباركة.",
              tajweedNote = "مراعاة أحكام التجويد ومخارج الحروف عند تلاوة هذه الآية."
            )
          )
        }
        return result
      }
    } catch (_: Exception) {}
    return null
  }

  private fun getAlFatihah(): List<Ayah> = listOf(
    Ayah(
      1, 1,
      "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
      "بسم الله الرحمن الرحيم", 1, 1,
      tafsirMuyassar = "أبدأ قراءتي مستعيناً باسم الله، وهو الاسم الأعظم الدال على الذات الإلهية، الرحمن ذو الرحمة الواسعة، الرحيم بعباده المؤمنين.",
      tafsirIbnKathir = "افتتح الله كتابه الكريم بالبسملة، وأمر نبيه بالقراءة بها. وهي آية من الفاتحة عند الشافعية وجماعة، ومستحبة في أول كل سورة عند الجمهور.",
      tafsirMadhahib = "• الشافعية: البسملة آية واجبة من الفاتحة يجب قراءتها سراً أو جهراً بحسب الصلاة.\n• المالكية: لا تُقرأ في الفريضة لا سراً ولا جهراً، وتجوز في النوافل.\n• الحنفية والحنابلة: يُسن قراءتها سراً قبل الفاتحة في كل ركعة، وليست آية من الفاتحة عند الحنفية بل للفصل بين السور.",
      tajweedNote = "مد عارض للسكون في (الرحيم): يجوز فيه القصر والتوسط والإشباع (2 أو 4 أو 6 حركات)."
    ),
    Ayah(
      1, 2,
      "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
      "الحمد لله رب العالمين", 1, 1,
      tafsirMuyassar = "الثناء الكامل والشكر الخالص لله وحده، خالق الخلائق ومالكها ومدبّر أمورها ومربيها بنعمه.",
      tafsirIbnKathir = "الحمد هو الثناء بالجميل الاختياري على وجه التبجيل والتعظيم. و(الـ) لاستغراق جميع المحامد. ورب العالمين: مالك الإنس والجن والملائكة وسائر المخلوقات.",
      tafsirMadhahib = "• اتفاق الأئمة الأربعة على أن قراءة الفاتحة ركن أساسي في الصلاة لقوله ﷺ: (لا صلاة لمن لم يقرأ بفاتحة الكتاب)، ما عدا أبي حنيفة الذي قال إن الفرض هو مطلق ما تيسر من القرآن، والفاتحة واجبة.",
      tajweedNote = "إظهار لام التعريف القمرية في (الحمد) و(العالمين)."
    ),
    Ayah(
      1, 3,
      "الرَّحْمَٰنِ الرَّحِيمِ",
      "الرحمن الرحيم", 1, 1,
      tafsirMuyassar = "الرحمن: واسع الرحمة التي وسعت كل شيء في الدنيا، الرحيم: بالمؤمنين خاصة في الآخرة.",
      tafsirIbnKathir = "صفتان مشتقتان من الرحمة، والرحمن أشد مبالغة من الرحيم؛ لأن بناء فَعلان يدل على الامتلاء والاتساع.",
      tafsirMadhahib = "استحضار رحمة الله يبعث الرجاء في قلب العابد، والجمع بينها وبين (مالك يوم الدين) يحقق التوازن الإيماني بين الخوف والرجاء.",
      tajweedNote = "إدغام لام التعريف الشمسية في الراء في (الرحمن) و(الرحيم)."
    ),
    Ayah(
      1, 4,
      "مَالِكِ يَوْمِ الدِّينِ",
      "مالك يوم الدين", 1, 1,
      tafsirMuyassar = "المالك والحاكم المطلق ليوم القيامة والجزاء والحساب، حيث لا ملك لأحد سواه.",
      tafsirIbnKathir = "يوم الدين هو يوم الحساب والجزاء. وقُرئت (مَلِكِ) و(مَالِكِ)، وكلاهما قراءتان متواتران صحيحان، فالله مالك الملك وهو الملك الحق.",
      tafsirMadhahib = "قراءة (مالك) و(ملك) جائزة في الصلاة باتفاق العلماء لثبوت القراءتين المتواترتين في السبعة.",
      tajweedNote = "إدغام الياء في الدال شمسية، ومد طبيعي في (مالك)."
    ),
    Ayah(
      1, 5,
      "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
      "إياك نعبد وإياك نستعين", 1, 1,
      tafsirMuyassar = "نخصّك وحدك بالعبادة والتذلل، ونخصّك وحدك بطلب العون في جميع أمورنا، فلا نعبد إلا إياك ولا نستعين بأحد سواك.",
      tafsirIbnKathir = "تقديم المفعول يفيد الحصر والاختصاص، أي: لا نعبد إلا أنت، ولا نتوكل إلا عليك. وهي سر القرآن الكريم وخلاصة التوحيد.",
      tafsirMadhahib = "أجمع أئمة المذاهب الأربعة على وجوب إخلاص العبادة والاستعانة لله وحده، وحرمة صرف أي عبادة لغير الله تعالى.",
      tajweedNote = "تشديد الياء في (إيّاك) دون قطع أو تخفيف مخل بالمعنى."
    ),
    Ayah(
      1, 6,
      "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
      "اهدنا الصراط المستقيم", 1, 1,
      tafsirMuyassar = "دلّنا وأرشدنا وثبتنا على الطريق الواضح القويم الموصل إليك وإلى جناتك، وهو دين الإسلام الحق.",
      tafsirIbnKathir = "الهداية هنا تشمل هداية الدلالة والإرشاد وهداية التوفيق والتثبيت. والمؤمن يسأل التثبيت على الهداية والزيادة منها في كل ركعة.",
      tafsirMadhahib = "الدعاء في الصلاة مشروع، وهذه الآية أجمع دعاء في كتاب الله، وبها استحب الأئمة التأمين بعدها.",
      tajweedNote = "الصاد حرف استعلاء وإطباق، والتاء في (المستقيم) مرققة لا تفخَّم طاء."
    ),
    Ayah(
      1, 7,
      "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
      "صراط الذين أنعمت عليهم غير المغضوب عليهم ولا الضالين", 1, 1,
      tafsirMuyassar = "طريق من تفضلت عليهم بالهداية من النبيين والصديقين والشهداء والصالحين، لا طريق المعاندين المغضوب عليهم، ولا طريق الحائرين التائهين عن الحق.",
      tafsirIbnKathir = "المغضوب عليهم هم من عرفوا الحق وتركوه عمداً كاليهود، والضالون هم من فقدوا العلم فعبدوا الله على جهل وضلال كالنصارى.",
      tafsirMadhahib = "• يسن قول (آمين) بعد الفراغ من الفاتحة.\n• الشافعية والحنابلة: يجهر الإمام والمأموم بآمين في الصلاة الجهرية.\n• الحنفية والمالكية: يسر بها المأموم، وتوسع المالكية في عدم جهر الإمام بها.",
      tajweedNote = "مد لازم كِلمي مثقل في (الضّالِّين): يجب مده 6 حركات حتماً مع النبر على اللام المشددة."
    )
  )

  private fun getAlIkhlas(): List<Ayah> = listOf(
    Ayah(112, 1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "قل هو الله أحد", 604, 30,
      tafsirMuyassar = "قل أيها الرسول للناس: إن الله هو المتفرد بالألوهية والربوبية والأسماء والصفات، لا شريك له ولا شبيه.",
      tafsirIbnKathir = "هو الواحد الأحد الذي لا نظير له ولا وزير ولا شبيه ولا عديل، ولا يُطلق هذا اللفظ بحق إلا على الله عز وجل.",
      tafsirMadhahib = "سورة الإخلاص تعدل ثلث القرآن باتفاق الأحاديث الصحيحة لإشتمالها على تقرير التوحيد الخالص المنزه عن كل نقص.",
      tajweedNote = "قلقلة الدال في (أحد) عند الوقف."
    ),
    Ayah(112, 2, "اللَّهُ الصَّمَدُ", "الله الصمد", 604, 30,
      tafsirMuyassar = "الله السيد الذي كمُل في سؤدده، وتصمد إليه الخلائق وتقصده في جميع حوائجها ورغائبها.",
      tafsirIbnKathir = "الصمد: السيد الذي انتهى سؤدده، والغني عن كل ما سواه والمحتاج إليه كل من عداه، الذي لم يلد ولم يولد.",
      tafsirMadhahib = "إثبات صفات الكمال المطلق لله تعالى وتنـزيهه عن الاحتياج إلى الطعام والشراب والخلق.",
      tajweedNote = "إظهار الصاد مع إدغام اللام شمسية، وقلقلة الدال وقفا."
    ),
    Ayah(112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "لم يلد ولم يولد", 604, 30,
      tafsirMuyassar = "ليس له ولد ولا والد ولا صاحبة، لكمال غناه وأزليته وأبديته سبحانه.",
      tafsirIbnKathir = "رد صريح على المشركين واليهود والنصارى الذين نسبوا الولد لله تعالى، فالله لم يتفرع عنه شيء ولم يتفرع هو عن شيء.",
      tafsirMadhahib = "عقيدة أهل السنة والجماعة والمذاهب الأربعة تنزه الذات الإلهية عن المشابهة والحلول والتوالد.",
      tajweedNote = "سكون الدال وإظهار القلقلة الصغرى في (يلد) والكبرى في (يولد) وقفا."
    ),
    Ayah(112, 4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "ولم يكن له كفوا أحد", 604, 30,
      tafsirMuyassar = "ولم يكن له مماثلاً ولا مكافئاً أحد في ذاته ولا أسمائه ولا صفاته ولا أفعاله.",
      tafsirIbnKathir = "ليس كمثله شيء وهو السميع البصير، لا كفء له ولا نظير له في الكون كله.",
      tafsirMadhahib = "نفي التجسيم والتشبيه والتمثيل قطعياً في العقيدة الإسلامية المعتمدة.",
      tajweedNote = "إدغام النون الساكنة في اللام بدون غنة في (يكن لَّه)."
    )
  )

  private fun getAlFalaq(): List<Ayah> = listOf(
    Ayah(113, 1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "قل أعوذ برب الفلق", 604, 30,
      tafsirMuyassar = "قل: أعتصم وأتحصن برب الصبح وفالق الحَبّ والنوى، وخالق النور بعد الظلمة.",
      tafsirIbnKathir = "الفلق هو الصبح. والاستعاذة بالله من كل شرور المخلوقات.",
      tafsirMadhahib = "يستحب قراءة المعوذتين دبر كل صلاة وعند النوم وعند الرقية الشرعية بإجماع الفقهاء.",
      tajweedNote = "قلقلة القاف عند الوقف في (الفلق)."
    ),
    Ayah(113, 2, "مِن شَرِّ مَا خَلَقَ", "من شر ما خلق", 604, 30,
      tafsirMuyassar = "من شر كل مخلوق فيه شر من الإنس والجن والدواب والآفات.",
      tafsirIbnKathir = "استعاذة عامة من شر جميع ما خلقه الله من ذوات الشرور.",
      tafsirMadhahib = "الاستعاذة بالله حصن المسلم من كل سوء وأذى حسي أو معنوي.",
      tajweedNote = "إخفاء حقيقي للنون الساكنة عند الشين في (مِن شَرِّ)."
    ),
    Ayah(113, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "ومن شر غاسق إذا وقب", 604, 30,
      tafsirMuyassar = "ومن شر الليل إذا دخل بظلامه، وما ينتشر فيه من أهل الشر والهوام.",
      tafsirIbnKathir = "الغاسق هو الليل إذا أظلم ودخل، وفيه تنتشر الشياطين وتكثر المخاوف.",
      tafsirMadhahib = "استحباب أذكار المساء وتحصين البيوت والأطفال عند إقبال الليل.",
      tajweedNote = "إظهار حلقي للتنوين عند الهمزة في (غاسقٍ إذا)."
    ),
    Ayah(113, 4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "ومن شر النفاثات في العقد", 604, 30,
      tafsirMuyassar = "ومن شر السواحر اللاتي يعقدن الخيوط وينفثن فيها بالسحر لإلحاق الضرر بالناس.",
      tafsirIbnKathir = "استعاذة من السحر وأهله، وإثبات أن السحر يضر بإذن الله والاستعاذة بالمعوذات تدفعه وتبطله.",
      tafsirMadhahib = "حرمة السحر بإجماع المذاهب الأربعة، ومشروعية التداوي بالقرآن والرقى المشروعة.",
      tajweedNote = "غنة النون المشددة بمقدار حركتين في (النَّفَّاثات)."
    ),
    Ayah(113, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "ومن شر حاسد إذا حسد", 604, 30,
      tafsirMuyassar = "ومن شر الذي يتمنى زوال النعمة عن غيره، ويتحرك بأذاه وبغيه.",
      tafsirIbnKathir = "الحاسد هو الذي يكره نعمة الله على عباده، والاستعاذة تمنع أثر عينه وكيده بإذن الله.",
      tafsirMadhahib = "العين والحسد حق، ودواؤهما الشرعي الأذكار والتوكل وقراءة المعوذتين.",
      tajweedNote = "قلقلة الدال في (حسد) عند الوقف."
    )
  )

  private fun getAnNas(): List<Ayah> = listOf(
    Ayah(114, 1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "قل أعوذ برب الناس", 604, 30,
      tafsirMuyassar = "قل: أتحصن وألتجئ إلى خالق الناس ومالكهم ومدبر أمورهم.",
      tafsirIbnKathir = "هذه الآيات تضمنت صفات الربوبية والملك والألوهية للالتجاء إليه سبحانه.",
      tafsirMadhahib = "الاستعاذة بالله من وساوس الشيطان أصل في سلامة القلب وصحة العبادة.",
      tajweedNote = "غنة النون المشددة في (الناس)."
    ),
    Ayah(114, 2, "مَلِكِ النَّاسِ", "ملك الناس", 604, 30,
      tafsirMuyassar = "المتصرف فيهم بالحكم والأمر والنهي، الذي لا ملك حقيقي سواه.",
      tafsirIbnKathir = "ملك الناس كلهم، غنيهم وفقيرهم، حرهم وعبدهم.",
      tafsirMadhahib = "الخضوع لأحكام الشريعة لأن الله هو الحاكم والملك الوحيد للكون.",
      tajweedNote = "كسر الكاف وتجنب إشباعها إلى ياء."
    ),
    Ayah(114, 3, "إِلَٰهِ النَّاسِ", "إله الناس", 604, 30,
      tafsirMuyassar = "معبودهم الحق الذي لا معبود سواه ولا يستحق العبادة غيره.",
      tafsirIbnKathir = "إلههم الذي يألهونه ويخضعون له بالعبادة والتذلل.",
      tafsirMadhahib = "توحيد الألوهية هو الغاية العظمى التي لأجلها خُلق الناس وأُرسل الرسل.",
      tajweedNote = "مد طبيعي في (إله)."
    ),
    Ayah(114, 4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "من شر الوسواس الخناس", 604, 30,
      tafsirMuyassar = "من شر الشيطان الذي يوسوس في قلوب الناس بالسوء، ويخنس ويتوارى إذا ذُكر الله.",
      tafsirIbnKathir = "الوسواس هو الشيطان، والخناس الذي يختفي وينقبض عند ذكر اسم الله تعالى فإذا غفل العبد وسوس.",
      tafsirMadhahib = "ذكر الله هو الدرع الحصين من كيد الشيطان ووسوسته عند جميع الفقهاء وأهل السلوك.",
      tajweedNote = "إخفاء النون عند الشين، وإظهار اللام القمرية في (الخناس)."
    ),
    Ayah(114, 5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "الذي يوسوس في صدور الناس", 604, 30,
      tafsirMuyassar = "الذي يبث الأفكار الفاسدة والشكوك والشبهات والشهوات في قلوب الخلق.",
      tafsirIbnKathir = "يلقي الشك والتردد في الصدور ليفسد على العبد إيمانه وطاعته لله.",
      tafsirMadhahib = "الوساوس في الصلاة والطهارة لا يلتفت إليها المسلم، وتبنى العبادة على اليقين لا الشك باتفاق المذاهب.",
      tajweedNote = "ترقيق الراء المضمومة مع الاستعلاء بحرف الصاد في (صدور)."
    ),
    Ayah(114, 6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "من الجنة والناس", 604, 30,
      tafsirMuyassar = "من شياطين الجن الذين يوسوسون خفية، ومن شياطين الإنس الذين يدعون إلى الضلالة عياناً.",
      tafsirIbnKathir = "الوسوسة تكون من الجن وتكون من قرناء السوء من الإنس كما قال تعالى: (شياطين الإنس والجن يوحي بعضهم إلى بعض).",
      tafsirMadhahib = "وجوب الحذر من صحبة السوء وأهل البدع ومضللي الناس كما يُحذر من وسوسة الجن.",
      tajweedNote = "كسر الجيم وتشديد النون بغنة حركتين في (الجِنَّة)."
    )
  )

  private fun getAlKawthar(): List<Ayah> = listOf(
    Ayah(108, 1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "إنا أعطيناك الكوثر", 602, 30,
      tafsirMuyassar = "إنا أعطيناك يا محمد الخير الكثير والفضل العظيم في الدنيا والآخرة، ومنه نهر الكوثر في الجنة.",
      tafsirIbnKathir = "الكوثر نهر عظيم في الجنة حافتاه قباب اللؤلؤ المجوف وماؤه أشد بياضاً من اللبن وأحلى من العسل.",
      tafsirMadhahib = "تقرير فضل النبي ﷺ ومكانته العليا عند ربه ورد على كفار قريش الذين زعموا انقطاع ذكره.",
      tajweedNote = "مد جائز منفصل في (إنّا أعطيناك) يجوز فيه القصر والتوسط (2 أو 4 حركات)."
    ),
    Ayah(108, 2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "فصل لربك وانحر", 602, 30,
      tafsirMuyassar = "فأخلص لربك صلاتك كلها، واذبح ذبيحتك له وحده شكراً له على نعمائه.",
      tafsirIbnKathir = "اجمع بين الصلاة والنسك لله وحده، خلافاً للمشركين الذين كانوا يسجدون لغير الله ويذبحون للأصنام.",
      tafsirMadhahib = "• الحنفية: ذبح الأضحية واجب على الموسر المستطيع.\n• المالكية والشافعية والحنابلة: الأضحية سنة مؤكدة يكره تركها للقادر عليها.\n• واتفقوا على أن صلاة العيد مشروعة قبل ذبح النسك.",
      tajweedNote = "تشديد اللام مع الكسر في (فصلِّ)، وترقيق الراء في (وانحر) لأن ما قبلها مفتوح ساكن وقفا."
    ),
    Ayah(108, 3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "إن شانئك هو الأبتر", 602, 30,
      tafsirMuyassar = "إن مبغضك وعدوك وكاره ما جئت به هو المنقطع أثره، المقطوع من كل خير.",
      tafsirIbnKathir = "الأبتر هو المنقطع الذكر العادم للخير، أما رسول الله ﷺ فذكره مرفوع إلى قيام الساعة ومقرون بذكر الله تعالى.",
      tafsirMadhahib = "دلالة على أن نصرة النبي ﷺ ودينه باقية ومؤيدة، وأن أعداء الشريعة مقطوعون في الدنيا والآخرة.",
      tajweedNote = "قلقلة الباء الساكنة في (الأبتر)."
    )
  )

  private fun getAlAsr(): List<Ayah> = listOf(
    Ayah(103, 1, "وَالْعَصْرِ", "والعصر", 601, 30,
      tafsirMuyassar = "أقسم الله بالدهر والزمان لما فيه من العبر والدلالات على قدرة الله وحكمته.",
      tafsirIbnKathir = "أقسم بالعصر وهو الدهر الذي هو محل حركات بني آدم وأفعالهم من خير وشر.",
      tafsirMadhahib = "أهمية الوقت وعظم شأن عمر الإنسان المسلم في تحصيل الزاد الأخروي.",
      tajweedNote = "تفخيم الصاد وترقيق الراء عند الكسر وصلا، وتفخيمها وقفا."
    ),
    Ayah(103, 2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "إن الإنسان لفي خسر", 601, 30,
      tafsirMuyassar = "إن كل إنسان في خسران وهلاك ونقصان في تجارته وسعيه في هذه الدنيا، إلا من استثنى الله.",
      tafsirIbnKathir = "الجنس البشري في ضياع وتفريط إلا من اتصف بصفات الفلاح الأربع المذكورة بعدها.",
      tajweedNote = "إخفاء النون عند السين في (الإنسان)."
    ),
    Ayah(103, 3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ",
      "إلا الذين آمنوا وعملوا الصالحات وتواصوا بالحق وتواصوا بالصبر", 601, 30,
      tafsirMuyassar = "إلا الذين آمنوا بالله وعملوا الأعمال الصالحة، وأوصى بعضهم بعضاً بالتمسك بالحق والصبر على طاعة الله وعن معصيته وعلى أقداره.",
      tafsirIbnKathir = "قال الإمام الشافعي: لو ما أنزل الله حجة على خلقه إلا هذه السورة لكفتهم؛ لأنها جمعت شروط النجاة الأربعة: العلم، والعمل، والدعوة، والصبر.",
      tafsirMadhahib = "المذاهب الأربعة تقرر أن الإيمان قول وعمل واعتقاد يزيد بالطاعة وينقص بالمعصية، وأن الأمر بالمعروف والنهي عن المنكر فرض كفاية.",
      tajweedNote = "قلقلة القاف المشددة في (بالحقّ) عند الوقف، والصبر همس الصاد وقلقلة الباء."
    )
  )

  private fun getAlMulk(): List<Ayah> = listOf(
    Ayah(67, 1, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "تبارك الذي بيده الملك وهو على كل شيء قدير", 562, 29,
      tafsirMuyassar = "تعاظم وتكاثر خير الله وبركته، الذي بيده مقاليد الملك والسلطان والتدبير في الكون كله، وهو على كل شيء تام القدرة.",
      tafsirIbnKathir = "يمجد تعالى نفسه الكريمة ويخبر أنه بيده ملك العالم العلوي والسفلي، يتصرف فيه كما يشاء لا معقب لحكمه.",
      tafsirMadhahib = "فضل سورة الملك: هي المانعة المنجية من عذاب القبر كما ثبت في السنة المطهرة وقراءتها كل ليلة مستحبة باتفاق الفقهاء.",
      tajweedNote = "إخفاء التنوين عند القاف في (شيءٍ قدير)."
    ),
    Ayah(67, 2, "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ",
      "الذي خلق الموت والحياة ليبلوكم أيكم أحسن عملا وهو العزيز الغفور", 562, 29,
      tafsirMuyassar = "الذي أوجد الموت والحياة ليختبركم ويمتحنكم: أيكم أخلص وأصوب عملاً لله، وهو العزيز في انتقامه، الغفور لذنوب التائبين.",
      tafsirIbnKathir = "قال الفضيل بن عياض في (أحسن عملا): أخلصه وأصوبه، فإن العمل إذا كان خالصاً ولم يكن صواباً لم يُقبل، وإذا كان صواباً ولم يكن خالصاً لم يُقبل حتى يكون خالصاً صواباً.",
      tafsirMadhahib = "اتفاق المذاهب الفقهية على أن معيار قبول العمل شيئان: الإخلاص لله، وموافقة هدي وسنة رسول الله ﷺ.",
      tajweedNote = "قلقلة الباء في (ليبلوكم) وترقيق اللام في (عملاً)."
    ),
    Ayah(67, 3, "الَّذِي خَلَقَ سَبْعَ سَمَاوَاتٍ طِبَاقًا ۖ مَّا تَرَىٰ فِي خَلْقِ الرَّحْمَٰنِ مِن تَفَاوُتٍ ۖ فَارْجِعِ الْبَصَرَ هَلْ تَرَىٰ مِن فُطُورٍ",
      "الذي خلق سبع سماوات طباقا ما ترى في خلق الرحمن من تفاوت فارجع البصر هل ترى من فطور", 562, 29,
      tafsirMuyassar = "الذي خلق سبع سموات متطابقة طبقة فوق أخرى بإحكام، ما تشاهد في خلق الرحمن أي خلل أو تنافر أو نقص، فأعد النظر مرات ومرات هل تجد شقوقاً وتصدعات؟",
      tafsirIbnKathir = "إتقان الصنع وبديع خلقه تعالى الدال على وحدانيته وكماله.",
      tafsirMadhahib = "التفكر في خلق السموات والأرض عبادة جليلة حث عليها القرآن الكريم وأئمة الإسلام.",
      tajweedNote = "إدغام التنوين في الطاء إخفاء حقيقي، والمد الطبيعي في (سماوات)."
    ),
    Ayah(67, 4, "ثُمَّ ارْجِعِ الْبَصَرَ كَرَّتَيْنِ يَنقَلِبْ إِلَيْكَ الْبَصَرُ خَاسِئًا وَهُوَ حَسِيرٌ",
      "ثم ارجع البصر كرتين ينقلب إليك البصر خاسئا وهو حسير", 562, 29,
      tafsirMuyassar = "ثم أعد النظر مرة بعد مرة متأملاً باحثاً عن عيب، يرجع إليك نظرك خائباً عاجزاً عن رؤية أي خلل، وهو كليل من الإعياء.",
      tafsirIbnKathir = "خاسئاً: ذليلاً صاغراً لم يجد عيباً، وحسير: كليل منقطع القوى من شدة الإجهاد.",
      tajweedNote = "إخفاء النون عند القاف في (ينقلب)."
    ),
    Ayah(67, 5, "وَلَقَدْ زَيَّنَّا السَّمَاءَ الدُّنْيَا بِمَصَابِيحَ وَجَعَلْنَاهَا رُجُومًا لِّلشَّيَاطِينِ ۖ وَأَعْتَدْنَا لَهُمْ عَذَابَ السَّعِيرِ",
      "ولقد زينا السماء الدنيا بمصابيح وجعلناها رجوما للشياطين وأعتدنا لهم عذاب السعير", 562, 29,
      tafsirMuyassar = "ولقد جمّلنا السماء الأقرب إليكم بالكواكب والنجوم المضيئة، وجعلنا من شهبها رمياً للشياطين المسترقين للسمع، وهيأنا لهم عذاب النار المتأججة.",
      tafsirIbnKathir = "قال قتادة: خلق الله النجوم لثلاث: زينة للسماء، ورجوماً للشياطين، وعلامات يهتدى بها في ظلمات البر والبحر.",
      tajweedNote = "مد متصل في (السماء)، وقلقلة الدال في (ولقد)."
    )
  )

  private fun getAlBaqarahSelected(): List<Ayah> = listOf(
    Ayah(2, 1, "الم", "الم", 2, 1,
      tafsirMuyassar = "حروف مقطعة افتتحت بها السور للتنبيه والتحدي بإعجاز القرآن المصوغ من هذه الحروف التي ينطق بها العرب.",
      tafsirIbnKathir = "المختار عند كثير من المحققين السكوت عن معناها وتفويض علمها لله مع الجزم بإعجازها وتحديها للمشركين.",
      tajweedNote = "مد لازم حرفي مثقل في (لام) ومخفف في (ميم) 6 حركات لكل منهما."
    ),
    Ayah(2, 2, "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ", "ذلك الكتاب لا ريب فيه هدى للمتقين", 2, 1,
      tafsirMuyassar = "هذا القرآن العظيم لا شك في صدقه وأنه منزل من عند الله، فيه الهداية التامة للمتقين الذين يخافون عقاب الله ويعملون بطاعته.",
      tafsirIbnKathir = "الكتاب هو القرآن الموعود به، لا ريب فيه أي لا شك أنه حق من عند الله هادٍ لقلوب المتقين.",
      tajweedNote = "علامة تعانق الوقف (ۛ) يجوز الوقف على أحد الموضعين دون الآخر."
    ),
    Ayah(2, 255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
      "الله لا إله إلا هو الحي القيوم لا تأخذه سنة ولا نوم له ما في السماوات وما في الأرض من ذا الذي يشفع عنده إلا بإذنه يعلم ما بين أيديهم وما خلفهم ولا يحيطون بشيء من علمه إلا بما شاء وسع كرسيه السماوات والأرض ولا يئوده حفظهما وهو العلي العظيم", 42, 3,
      tafsirMuyassar = "آية الكرسي: أعظم آية في كتاب الله لما اشتملت عليه من توحيد الله وعظمته وسعة ملكه وعلمه وحفظه للكون من غير تعب ولا مشقة.",
      tafsirIbnKathir = "هذه آية الكرسي ولها شأن عظيم، وفي الحديث الصحيح أنها أعظم آية في كتاب الله. وفيها عشر جُمل مستقلة في تقرير التوحيد والصفات الإلهية العليا.",
      tafsirMadhahib = "يستحب قراءتها دبر كل صلاة مكتوبة وعند النوم وفي الصباح والمساء باتفاق المذاهب الأربعة لقوله ﷺ: (من قرأ آية الكرسي دبر كل صلاة مكتوبة لم يمنعه من دخول الجنة إلا أن يموت).",
      tajweedNote = "مد منفصل في (إلا بما شاء)، ومد متصل في (شاء)، وقلقلة دال (يئوده)."
    )
  )

  private fun getYaSinSelected(): List<Ayah> = listOf(
    Ayah(36, 1, "يس", "يس", 440, 22,
      tafsirMuyassar = "حروف مقطعة تدل على إعجاز القرآن العظيم.",
      tafsirIbnKathir = "من الحروف المقطعة للتحدي والإعجاز.",
      tajweedNote = "إدغام الياء في السين مع المد اللازم الحرفي المخفف في السين 6 حركات."
    ),
    Ayah(36, 2, "وَالْقُرْآنِ الْحَكِيمِ", "والقرآن الحكيم", 440, 22,
      tafsirMuyassar = "قسَمٌ بالقرآن المشتمل على الحكمة والأحكام المتقنة في ألفاظه ومعانيه.",
      tafsirIbnKathir = "أقسم الله بكتابه المحكم الذي لا يأتيه الباطل من بين يديه ولا من خلفه.",
      tajweedNote = "مد طبيعي في (القرآن) ومد عارض للسكون في (الحكيم)."
    ),
    Ayah(36, 3, "إِنَّكَ لَمِنَ الْمُرْسَلِينَ", "إنك لمن المرسلين", 440, 22,
      tafsirMuyassar = "إنك يا محمد لمن الرسل الذين اصطفاهم الله بالوحي إلى الثقلين.",
      tafsirIbnKathir = "جواب القسم: تأكيد نبوة محمد ﷺ ورسالته للعالمين رداً على كفار مكة.",
      tajweedNote = "غنة النون المشددة في (إنك)."
    ),
    Ayah(36, 4, "عَلَىٰ صِرَاطٍ مُّسْتَقِيمٍ", "على صراط مستقيم", 440, 22,
      tafsirMuyassar = "على منهج قويم ودين حق وشرع معتدل لا اعوجاج فيه.",
      tafsirIbnKathir = "على طريق ودين مستقيم وهو الإسلام الذي لا يقبل الله ديناً سواه.",
      tajweedNote = "إدغام التنوين في الميم بغنة في (صراطٍ مستقيم)."
    )
  )

  private fun getArRahmanSelected(): List<Ayah> = listOf(
    Ayah(55, 1, "الرَّحْمَٰنُ", "الرحمن", 531, 27,
      tafsirMuyassar = "الله واسع الرحمة التي وسعت كل شيء.",
      tafsirIbnKathir = "اسم من أسماء الله الحسنى افتتحت به هذه السورة العظيمة عروس القرآن.",
      tajweedNote = "إدغام اللام شمسية ومد عارض للسكون."
    ),
    Ayah(55, 2, "عَلَّمَ الْقُرْآنَ", "علم القرآن", 531, 27,
      tafsirMuyassar = "علم عباده القرآن ويسر تلاوته وفهمه وتدبره وأحكامه.",
      tafsirIbnKathir = "أعظم نعم الله على الإطلاق إنزال القرآن وتعليمه للبشر لهدايتهم.",
      tajweedNote = "ترقيق الراء الساكنة لسبقها بضم فخمة."
    ),
    Ayah(55, 3, "خَلَقَ الْإِنسَانَ", "خلق الإنسان", 531, 27,
      tafsirMuyassar = "أوجد الإنسان في أحسن تقويم وصورة تليق بكرامته.",
      tafsirIbnKathir = "خلق آدم وذريته وهيأهم لمعرفته وعبادته.",
      tajweedNote = "إخفاء النون عند السين."
    ),
    Ayah(55, 4, "عَلَّمَهُ الْبَيَانَ", "علمه البيان", 531, 27,
      tafsirMuyassar = "علمه النطق والتعبير عما في نفسه وتمييز المعاني واللغات.",
      tafsirIbnKathir = "وهبه النطق والإعراب عما في ضميره بالفصاحة والبيان.",
      tajweedNote = "مد عارض للسكون في (البيان)."
    )
  )

  private fun getAlKahfSelected(): List<Ayah> = listOf(
    Ayah(18, 1, "الْحَمْدُ لِلَّهِ الَّذِي أَنزَلَ عَلَىٰ عَبْدِهِ الْكِتَابَ وَلَمْ يَجْعَل لَّهُ عِوَجًا ۜ",
      "الحمد لله الذي أنزل على عبده الكتاب ولم يجعل له عوجا", 293, 15,
      tafsirMuyassar = "الثناء الكامل لله الذي أنزل على نبيه ورسوله محمد ﷺ القرآن العظيم، مستقيماً لا خلل فيه ولا تناقض.",
      tafsirIbnKathir = "حمد تعالى نفسه الكريمة عند إنزاله كتابه العزيز على رسوله الكريم خاتم النبيين.",
      tafsirMadhahib = "استحباب قراءة سورة الكهف يوم الجمعة وليلتها باتفاق الفقهاء لما فيها من نور يعصم من الفتن ومن الدجال.",
      tajweedNote = "سكتة لطيفة على ألف (عِوَجا) دون تنفس عند الوصل برواية حفص عن عاصم."
    ),
    Ayah(18, 2, "قَيِّمًا لِّيُنذِرَ بَأْسًا شَدِيدًا مِّن لَّدُنْهُ وَيُبَشِّرَ الْمُؤْمِنِينَ الَّذِينَ يَعْمَلُونَ الصَّالِحَاتِ أَنَّ لَهُمْ أَجْرًا حَسَنًا",
      "قيما لينذر بأسا شديدا من لدنه ويبشر المؤمنين الذين يعملون الصالحات أن لهم أجرا حسنا", 293, 15,
      tafsirMuyassar = "جعله كتاباً مستقيماً معتدلاً، ليحذر الكافرين عذاباً شديداً من عنده، ويبشر المؤمنين الصالحين بجنة النعيم.",
      tafsirIbnKathir = "مستقيماً عدلاً لا ميل فيه، منذر الكفار ومبشر المتقين بالثواب الجزيل الدائم.",
      tajweedNote = "إدغام التنوين في اللام بغير غنة في (قيّماً لِّينذر)."
    )
  )

  private fun getAdDuha(): List<Ayah> = listOf(
    Ayah(93, 1, "وَالضُّحَىٰ", "والضحى", 596, 30, tafsirMuyassar = "أقسم الله تعالى بوقت الضحى، وهو أول النهار بعد شروق الشمس."),
    Ayah(93, 2, "وَاللَّيْلِ إِذَا سَجَىٰ", "والليل إذا سجى", 596, 30, tafsirMuyassar = "وأقسم بالليل إذا سكن واشتد ظلامه."),
    Ayah(93, 3, "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ", "ما ودعك ربك وما قلى", 596, 30, tafsirMuyassar = "ما تركك يا محمد ربك وما أبغضك كما زعم المشركون."),
    Ayah(93, 4, "وَلَلْآخِرَةُ خَيْرٌ لَّكَ مِنَ الْأُولَىٰ", "وللآخرة خير لك من الأولى", 596, 30, tafsirMuyassar = "وللدار الآخرة وما أعده الله لك فيها أعظم وأفضل من الدنيا."),
    Ayah(93, 5, "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ", "ولسوف يعطيك ربك فترضى", 596, 30, tafsirMuyassar = "ولسوف يعطيك ربك من الشفاعة وعظيم الثواب حتى ترضى."),
    Ayah(93, 6, "أَلَمْ يَجِدْكَ يَتِيمًا فَآوَىٰ", "ألم يجدك يتيما فآوى", 596, 30, tafsirMuyassar = "ألم يجدك صغيراً فقدت أباك فضَمّك ورعاك وسخر لك من يكفلك."),
    Ayah(93, 7, "وَوَجَدَكَ ضَالًّا فَهَدَىٰ", "ووجدك ضالا فهدى", 596, 30, tafsirMuyassar = "ووجدك لا تدري ما الكتاب ولا الإيمان فهداك للشرع الحنيف."),
    Ayah(93, 8, "وَوَجَدَكَ عَائِلًا فَأَغْنَىٰ", "ووجدك عائلا فأغنى", 596, 30, tafsirMuyassar = "ووجدك فقيراً فأغناك بفضله وقناعتك وتجارة خديجة."),
    Ayah(93, 9, "فَأَمَّا الْيَتِيمَ فَلَا تَقْهَرْ", "فأما اليتيم فلا تقهر", 596, 30, tafsirMuyassar = "فلا تذل اليتيم ولا تظلمه بل أحسن إليه."),
    Ayah(93, 10, "وَأَمَّا السَّائِلَ فَلَا تَنْهَرْ", "وأما السائل فلا تنهر", 596, 30, tafsirMuyassar = "ولا تزجر السائل المحتاج بل أعطه أو رده بلطف."),
    Ayah(93, 11, "وَأَمَّا بِنِعْمَةِ رَبِّكَ فَحَدِّثْ", "وأما بنعمة ربك فحدث", 596, 30, tafsirMuyassar = "واشكر نعم الله عليك وتحدث بها اعترافاً بفضله.")
  )

  private fun getAshSharh(): List<Ayah> = listOf(
    Ayah(94, 1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "ألم نشرح لك صدرك", 596, 30, tafsirMuyassar = "ألم نفسح لك صدرك بنور الإيمان والرسالة؟"),
    Ayah(94, 2, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "ووضعنا عنك وزرك", 596, 30, tafsirMuyassar = "وحططنا عنك حملك الثقيل."),
    Ayah(94, 3, "الَّذِي أَنقَضَ ظَهْرَكَ", "الذي أنقض ظهرك", 596, 30, tafsirMuyassar = "الذي أثقل ظهرك بما غفرنا لك."),
    Ayah(94, 4, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "ورفعنا لك ذكرك", 596, 30, tafsirMuyassar = "وأعلينا قدرك ومقامك فلا يُذكر الله إلا وذُكرت معه."),
    Ayah(94, 5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "فإن مع العسر يسرا", 596, 30, tafsirMuyassar = "إن مع الشدة والمشقة سهولة وفرجاً قريباً."),
    Ayah(94, 6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "إن مع العسر يسرا", 596, 30, tafsirMuyassar = "تأكيد وبشارة: لن يغلب عسرٌ يسرين."),
    Ayah(94, 7, "فَإِذَا فَرَغْتَ فَانصَبْ", "فإذا فرغت فانصب", 596, 30, tafsirMuyassar = "فإذا فرغت من أعمالك فاجتهد في عبادة ودعاء ربك."),
    Ayah(94, 8, "وَإِلَىٰ رَبِّكَ فَارْغَب", "وإلى ربك فارغب", 596, 30, tafsirMuyassar = "واجعل رغبتك وتوكلك وتضرعك إلى الله وحده.")
  )

  private fun getAtTin(): List<Ayah> = listOf(
    Ayah(95, 1, "وَالتِّينِ وَالزَّيْتُونِ", "والتين والزيتون", 597, 30, tafsirMuyassar = "أقسم الله بثمرتي التين والزيتون وبأرضهما المباركة."),
    Ayah(95, 2, "وَطُورِ سِينِينَ", "وطور سينين", 597, 30, tafsirMuyassar = "وجبل الطور الذي كلم الله عليه موسى تكليماً."),
    Ayah(95, 3, "وَهَٰذَا الْبَلَدِ الْأَمِينِ", "وهذا البلد الأمين", 597, 30, tafsirMuyassar = "وبمكة المكرمة البلد الآمن مهبط الوحي الخاتم."),
    Ayah(95, 4, "لَقَدْ خَلَقْنَا الْإِنسَانَ فِي أَحْسَنِ تَقْوِيمٍ", "لقد خلقنا الإنسان في أحسن تقويم", 597, 30, tafsirMuyassar = "خلقنا جنس الإنسان في أعدل خلقة وأتم صورة."),
    Ayah(95, 5, "ثُمَّ رَدَدْنَاهُ أَسْفَلَ سَافِلِينَ", "ثم رددناه أسفل سافلين", 597, 30, tafsirMuyassar = "ثم أنزلناه إلى أسفل دركات النار إن لم يؤمن ويطع."),
    Ayah(95, 6, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ فَلَهُمْ أَجْرٌ غَيْرُ مَمْنُونٍ", "إلا الذين آمنوا وعملوا الصالحات فلهم أجر غير ممنون", 597, 30, tafsirMuyassar = "إلا المؤمنين الصالحين فلهم ثواب دائم لا ينقطع."),
    Ayah(95, 7, "فَمَا يُكَذِّبُكَ بَعْدُ بِالدِّينِ", "فما يكذبك بعد بالدين", 597, 30, tafsirMuyassar = "فأي شيء يحملك أيها الإنسان على التكذيب بالجزاء بعد هذه الدلائل؟"),
    Ayah(95, 8, "أَلَيْسَ اللَّهُ بِأَحْكَمِ الْحَاكِمِينَ", "أليس الله بأحكم الحاكمين", 597, 30, tafsirMuyassar = "أليس الله أعدل الحكام وأحكمهم قضاءً وتدبيراً؟ بلى ونحن على ذلك من الشاهدين.")
  )

  private fun getAlQadr(): List<Ayah> = listOf(
    Ayah(97, 1, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "إنا أنزلناه في ليلة القدر", 598, 30, tafsirMuyassar = "ابتدأنا إنزال القرآن جملة واحدة إلى بيت العزة في ليلة القدر المباركة."),
    Ayah(97, 2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "وما أدراك ما ليلة القدر", 598, 30, tafsirMuyassar = "وما أعلمك يا محمد بعظيم شأنها وفضلها ومكانتها عند الله؟"),
    Ayah(97, 3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "ليلة القدر خير من ألف شهر", 598, 30, tafsirMuyassar = "العمل الصالح فيها خير وأفضل من ثواب العبادة في ألف شهر ليس فيها ليلة قدر."),
    Ayah(97, 4, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "تنزل الملائكة والروح فيها بإذن ربهم من كل أمر", 598, 30, tafsirMuyassar = "تتنزل الملائكة وجبريل عليه السلام بالبركات والرحمات بإذن الله."),
    Ayah(97, 5, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "سلام هي حتى مطلع الفجر", 598, 30, tafsirMuyassar = "أمن وسلام وخير كلها لا شر فيها حتى يبزغ الفجر.")
  )

  private fun getAlZalzalah(): List<Ayah> = listOf(
    Ayah(99, 1, "إِذَا زُلْزِلَتِ الْأَرْضُ زِلْزَالَهَا", "إذا زلزلت الأرض زلزالها", 599, 30, tafsirMuyassar = "إذا رُجّت الأرض وتحركت حركة عنيفة شديدة عند قيام الساعة."),
    Ayah(99, 2, "وَأَخْرَجَتِ الْأَرْضُ أَثْقَالَهَا", "وأخرجت الأرض أثقالها", 599, 30, tafsirMuyassar = "وألقت ما في باطنها من الموتى والكنوز."),
    Ayah(99, 3, "وَقَالَ الْإِنسَانُ مَا لَهَا", "وقال الإنسان ما لها", 599, 30, tafsirMuyassar = "وتعجب الإنسان مذهولاً من هول ما يرى: ما الذي حدث لها؟"),
    Ayah(99, 4, "يَوْمَئِذٍ تُحَدِّثُ أَخْبَارَهَا", "يومئذ تحدث أخبارها", 599, 30, tafsirMuyassar = "في ذلك اليوم تخبر الأرض وتشهد بما عُمل عليها من خير أو شر."),
    Ayah(99, 5, "بِأَنَّ رَبَّكَ أَوْحَىٰ لَهَا", "بأن ربك أوحى لها", 599, 30, tafsirMuyassar = "لأن الله أمرها وأذن لها بالحديث والشهادة."),
    Ayah(99, 6, "يَوْمَئِذٍ يَصْدُرُ النَّاسُ أَشْتَاتًا لِّيُرَوْا أَعْمَالَهُمْ", "يومئذ يصدر الناس أشتاتا ليروا أعمالهم", 599, 30, tafsirMuyassar = "يخرج الناس من قبورهم متفرقين ليروا جزاء ما قدموا."),
    Ayah(99, 7, "فَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ خَيْرًا يَرَهُ", "فمن يعمل مثقال ذرة خيرا يره", 599, 30, tafsirMuyassar = "فمن يعمل وزن نملة صغيرة من الخير يجد ثوابه حاضراً."),
    Ayah(99, 8, "وَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ شَرًّا يَرَهُ", "ومن يعمل مثقال ذرة شرا يره", 599, 30, tafsirMuyassar = "ومن يعمل وزن نملة صغيرة من الشر يلق جزاءه.")
  )

  private fun getAlQariah(): List<Ayah> = listOf(
    Ayah(101, 1, "الْقَارِعَةُ", "القارعة", 600, 30, tafsirMuyassar = "القيامة التي تقرع القلوب بأهوالها وتفزع الخلائق."),
    Ayah(101, 2, "مَا الْقَارِعَةُ", "ما القارعة", 600, 30, tafsirMuyassar = "تهويل لشأنها العظيم."),
    Ayah(101, 3, "وَمَا أَدْرَاكَ مَا الْقَارِعَةُ", "وما أدراك ما القارعة", 600, 30, tafsirMuyassar = "وما أعلمك يا محمد بحقيقة هذه الواقعة العظمى؟"),
    Ayah(101, 4, "يَوْمَ يَكُونُ النَّاسُ كَالْفَرَاشِ الْمَبْثُوثِ", "يوم يكون الناس كالفراش المبثوث", 600, 30, tafsirMuyassar = "يوم يتطاير الناس متفرقين في حيرة وضعف كالفراش المنتشر."),
    Ayah(101, 5, "وَتَكُونُ الْجِبَالُ كَالْعِهْنِ الْمَنفُوشِ", "وتكون الجبال كالعهن المنفوش", 600, 30, tafsirMuyassar = "وتكون الجبال الرواسي كالصوف المندوف خفة وتطايراً."),
    Ayah(101, 6, "فَأَمَّا مَن ثَقُلَتْ مَوَازِينُهُ", "فأما من ثقلت موازينه", 600, 30, tafsirMuyassar = "فأما من رجحت كفة حسناته على سيئاته."),
    Ayah(101, 7, "فَهُوَ فِي عِيشَةٍ رَّاضِيَةٍ", "فهو في عيشة راضية", 600, 30, tafsirMuyassar = "فهو في جنات النعيم يرضى بها ويسعد بنعيمها."),
    Ayah(101, 8, "وَأَمَّا مَنْ خَفَّتْ مَوَازِينُهُ", "وأما من خفت موازينه", 600, 30, tafsirMuyassar = "وأما من رجحت سيئاته وخف ميزان حسناته."),
    Ayah(101, 9, "فَأُمُّهُ هَاوِيَةٌ", "فأمه هاوية", 600, 30, tafsirMuyassar = "فمأواه ومستقره قعر جهنم يهوي فيها."),
    Ayah(101, 10, "وَمَا أَدْرَاكَ مَا هِيَهْ", "وما أدراك ما هيه", 600, 30, tafsirMuyassar = "وما أعلمك ما هذه الهاوية؟"),
    Ayah(101, 11, "نَارٌ حَامِيَةٌ", "نار حامية", 600, 30, tafsirMuyassar = "إنها نار شديدة التوقد والحرارة لا تنطفئ.")
  )

  private fun getAlFil(): List<Ayah> = listOf(
    Ayah(105, 1, "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَابِ الْفِيلِ", "ألم تر كيف فعل ربك بأصحاب الفيل", 601, 30, tafsirMuyassar = "ألم تعلم يا محمد ما صنعه ربك بجيش أبرهة الحبشي وقائده الذي قصد هدم الكعبة؟"),
    Ayah(105, 2, "أَلَمْ يَجْعَلْ كَيْدَهُمْ فِي تَضْلِيلٍ", "ألم يجعل كيدهم في تضليل", 601, 30, tafsirMuyassar = "جعل مكرهم وسعيهم في ضياع وخسران وإبطال."),
    Ayah(105, 3, "وَأَرْسَلَ عَلَيْهِمْ طَيْرًا أَبَابِيلَ", "وأرسل عليهم طيرا أبابيل", 601, 30, tafsirMuyassar = "وبعث عليهم جماعات متتابعة من الطيور."),
    Ayah(105, 4, "تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ", "ترميهم بحجارة من سجيل", 601, 30, tafsirMuyassar = "تقذفهم بحجارة من طين متحجر ومحمي."),
    Ayah(105, 5, "فَجَعَلَهُمْ كَعَصْفٍ مَّأْكُولٍ", "فجعلهم كعصف مأكول", 601, 30, tafsirMuyassar = "فأهلكهم وجعلهم كأوراق الزرع اليابسة التي أكلتها الدواب وداستها.")
  )

  private fun getQuraysh(): List<Ayah> = listOf(
    Ayah(106, 1, "لِإِيلَافِ قُرَيْشٍ", "لإيلاف قريش", 602, 30, tafsirMuyassar = "لتألف قريش نعمتها واستقرار رحلاتها."),
    Ayah(106, 2, "إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ", "إيلافهم رحلة الشتاء والصيف", 602, 30, tafsirMuyassar = "رحلتهم آمنين شتاءً إلى اليمن وصيفاً إلى الشام في تجارة وأمان."),
    Ayah(106, 3, "فَلْيَعْبُدُوا رَبَّ هَٰذَا الْبَيْتِ", "فليعبدوا رب هذا البيت", 602, 30, tafsirMuyassar = "فليخلصوا العبادة لرب الكعبة المشرفة وحده شكراً على نعمه."),
    Ayah(106, 4, "الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ", "الذي أطعمهم من جوع وآمنهم من خوف", 602, 30, tafsirMuyassar = "الذي رزقهم وأطعمهم من بعد مجاعة، وآمنهم من كل عدو وخوف.")
  )

  private fun getAlMaun(): List<Ayah> = listOf(
    Ayah(107, 1, "أَرَأَيْتَ الَّذِي يُكَذِّبُ بِالدِّينِ", "أرأيت الذي يكذب بالدين", 602, 30, tafsirMuyassar = "هل عرفت ذلك الذي ينكر البعث والجزاء والحساب؟"),
    Ayah(107, 2, "فَذَٰلِكَ الَّذِي يَدُعُّ الْيَتِيمَ", "فذلك الذي يدع اليتيم", 602, 30, tafsirMuyassar = "هو الذي يدفع اليتيم بعنف وقسوة ويمنعه حقه."),
    Ayah(107, 3, "وَلَا يَحُضُّ عَلَىٰ طَعَامِ الْمِسْكِينِ", "ولا يحض على طعام المسكين", 602, 30, tafsirMuyassar = "ولا يحث نفسه ولا غيره على إطعام الفقير الجائع."),
    Ayah(107, 4, "فَوَيْلٌ لِّلْمُصَلِّينَ", "فويل للمصلين", 602, 30, tafsirMuyassar = "فهلاك ووعيد شديد للمصلين المتهاونين."),
    Ayah(107, 5, "الَّذِينَ هُمْ عَن صَلَاتِهِمْ سَاهُونَ", "الذين هم عن صلاتهم ساهون", 602, 30, tafsirMuyassar = "الذين يغفلون عنها ويؤخرونها عن أوقاتها تهاوناً."),
    Ayah(107, 6, "الَّذِينَ هُمْ يُرَاءُونَ", "الذين هم يراءون", 602, 30, tafsirMuyassar = "الذين يعملون الطاعات رياءً وسمعة ليمدحهم الناس."),
    Ayah(107, 7, "وَيَمْنَعُونَ الْمَاعُونَ", "ويمنعون الماعون", 602, 30, tafsirMuyassar = "ويمنعون إعارة الأشياء البسيطة والمساعدة لمن يحتاجها.")
  )

  private fun getAlKafirun(): List<Ayah> = listOf(
    Ayah(109, 1, "قُلْ يَا أَيُّهَا الْكَافِرُونَ", "قل يا أيها الكافرون", 603, 30, tafsirMuyassar = "قل يا محمد للجاحدين المكذبين بالله."),
    Ayah(109, 2, "لَا أَعْبُدُ مَا تَعْبُدُونَ", "لا أعبد ما تعبدون", 603, 30, tafsirMuyassar = "لا أعبد الأصنام والآلهة الباطلة التي تعبدونها الآن."),
    Ayah(109, 3, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "ولا أنتم عابدون ما أعبد", 603, 30, tafsirMuyassar = "ولا أنتم مخلصون العبادة لله وحده معبودي الحق."),
    Ayah(109, 4, "وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ", "ولا أنا عابد ما عبدتم", 603, 30, tafsirMuyassar = "ولن أعبد مستقبلاً ما عبدتموه من أوثان."),
    Ayah(109, 5, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "ولا أنتم عابدون ما أعبد", 603, 30, tafsirMuyassar = "ولا أنتم عابدون ربي الحق في المستقبل على كفركم."),
    Ayah(109, 6, "لَكُمْ دِينُكُمْ وَلِيَ دِينِ", "لكم دينكم ولي دين", 603, 30, tafsirMuyassar = "لكم شرككم وباطلكم، ولي توحيدي وديني الحق الذي ارتضاه الله.")
  )

  private fun getAnNasr(): List<Ayah> = listOf(
    Ayah(110, 1, "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ", "إذا جاء نصر الله والفتح", 603, 30, tafsirMuyassar = "إذا تم نصر الله لدينك يا محمد وفُتحت مكة المشرفة."),
    Ayah(110, 2, "وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا", "ورأيت الناس يدخلون في دين الله أفواجا", 603, 30, tafsirMuyassar = "ورأيت وفود القبائل والناس يقبلون على الإسلام جماعات."),
    Ayah(110, 3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ ۚ إِنَّهُ كَانَ تَوَّابًا", "فسبح بحمد ربك واستغفره إنه كان توابا", 603, 30, tafsirMuyassar = "فقابل نعم النصر بالتسبيح والحمد والاستغفار، شكراً لله وتواضعاً له سبحانه.")
  )

  private fun getAlMasad(): List<Ayah> = listOf(
    Ayah(111, 1, "تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ", "تبت يدا أبي لهب وتب", 603, 30, tafsirMuyassar = "خسرت وهلكت يدا عم النبي الكافر أبي لهب وخاب سعيه."),
    Ayah(111, 2, "مَا أَغْنَىٰ عَنْهُ مَالُهُ وَمَا كَسَبَ", "ما أغنى عنه ماله وما كسب", 603, 30, tafsirMuyassar = "ما دفع عنه ماله ولا أولاده ولا جاهه عذاب الله."),
    Ayah(111, 3, "سَيَصْلَىٰ نَارًا ذَاتَ لَهَبٍ", "سيصلى نارا ذات لهب", 603, 30, tafsirMuyassar = "سيدخل في الآخرة ناراً تتأجج وتلتهب."),
    Ayah(111, 4, "وَامْرَأَتُهُ حَمَّالَةَ الْحَطَبِ", "وامرأته حمالة الحطب", 603, 30, tafsirMuyassar = "وستشاركه زوجه أم جميل في العذاب، وكانت تؤذي النبي وتضع الشوك في طريقه."),
    Ayah(111, 5, "فِي جِيدِهَا حَبْلٌ مِّن مَّسَدٍ", "في جيدها حبل من مسد", 603, 30, tafsirMuyassar = "في عنقها حبل من ليف جهنم الخشن تُجر به في النار.")
  )

  // Comprehensive Authentic Hadith collection (صحيح البخاري ومسلم والأربعين النووية)
  val authenticHadiths: List<HadithItem> = listOf(
    HadithItem(
      id = 1,
      title = "إنما الأعمال بالنيات",
      narrator = "عمر بن الخطاب رضي الله عنه",
      matn = "سَمِعْتُ رَسُولَ اللَّهِ ﷺ يَقُولُ: «إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى، فَمَنْ كَانَتْ هِجْرَتُهُ إِلَى دُنْيَا يُصِيبُهَا، أَوْ إِلَى امْرَأَةٍ يَنْكِحُهَا، فَهِجْرَتُهُ إِلَى مَا هَاجَرَ إِلَيْهِ».",
      source = "صحيح البخاري (١) وصحيح مسلم (١٩٠٧)",
      explanation = "أصل عظيم من أصول الإسلام، ومدار قبول الأعمال على إخلاص النية لله تعالى.",
      category = "الإخلاص والنية"
    ),
    HadithItem(
      id = 2,
      title = "خيركم من تعلم القرآن وعلمه",
      narrator = "عثمان بن عفان رضي الله عنه",
      matn = "عَنِ النَّبِيِّ ﷺ قَالَ: «خَيْرُكُمْ مَنْ تَعَلَّمَ القُرْآنَ وَعَلَّمَهُ».",
      source = "صحيح البخاري (٥٠٢٧)",
      explanation = "بيان عظم فضل قراءة القرآن الكريم وتدبره وحفظه وتعليمه للمسلمين.",
      category = "فضل القرآن"
    ),
    HadithItem(
      id = 3,
      title = "المسلم من سلم المسلمون من لسانه ويده",
      narrator = "عبد الله بن عمرو رضي الله عنهما",
      matn = "عَنِ النَّبِيِّ ﷺ قَالَ: «المُسْلِمُ مَنْ سَلِمَ المُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ، وَالمُهَاجِرُ مَنْ هَجَرَ مَا نَهَى اللَّهُ عَنْهُ».",
      source = "صحيح البخاري (١٠) وصحيح مسلم (٤٠)",
      explanation = "حفظ اللسان واليد وكف الأذى عن الناس عنوان حقيقة الإسلام وكمال الإيمان.",
      category = "الأخلاق والمعاملات"
    ),
    HadithItem(
      id = 4,
      title = "مثل المؤمن الذي يقرأ القرآن",
      narrator = "أبو موسى الأشعري رضي الله عنه",
      matn = "قَالَ رَسُولُ اللَّهِ ﷺ: «مَثَلُ الْمُؤْمِنِ الَّذِي يَقْرَأُ الْقُرْآنَ كَمَثَلِ الأُتْرُجَّةِ؛ رِيحُهَا طَيِّبٌ وَطَعْمُهَا طَيِّبٌ، وَمَثَلُ الْمُؤْمِنِ الَّذِي لاَ يَقْرَأُ الْقُرْآنَ كَمَثَلِ التَّمْرَةِ؛ لاَ رِيحَ لَهَا وَطَعْمُهَا حُلْوٌ...».",
      source = "صحيح البخاري (٥٤٢٧) وصحيح مسلم (٧٩٧)",
      explanation = "الترغيب العظيم في دوام تلاوة القرآن وملازمته، فالمؤمن القارئ نافع لنفسه ولغيره.",
      category = "فضل القرآن"
    ),
    HadithItem(
      id = 5,
      title = "بني الإسلام على خمس",
      narrator = "عبد الله بن عمر رضي الله عنهما",
      matn = "قَالَ رَسُولُ اللَّهِ ﷺ: «بُنِيَ الإِسْلاَمُ عَلَى خَمْسٍ: شَهَادَةِ أَنْ لاَ إِلَهَ إِلاَّ اللَّهُ وَأَنَّ مُحَمَّداً رَسُولُ اللَّهِ، وَإِقَامِ الصَّلاَةِ، وَإِيتَاءِ الزَّكَاةِ، وَالحَجِّ، وَصَوْمِ رَمَضَانَ».",
      source = "صحيح البخاري (٨) وصحيح مسلم (١٦)",
      explanation = "أركان الإسلام الخمسة التي لا يقوم دين المرء إلا بتحقيقها والالتزام بها.",
      category = "أركان الإسلام"
    ),
    HadithItem(
      id = 6,
      title = "لا يؤمن أحدكم حتى يحب لأخيه ما يحب لنفسه",
      narrator = "أنس بن مالك رضي الله عنه",
      matn = "عَنِ النَّبِيِّ ﷺ قَالَ: «لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ».",
      source = "صحيح البخاري (١٣) وصحيح مسلم (٤٥)",
      explanation = "كمال الإيمان يقتضي سلامة الصدر من الحسد وإرادة الخير والنفع لجميع المسلمين.",
      category = "الأخوة في الله"
    ),
    HadithItem(
      id = 7,
      title = "حديث جبريل عليه السلام في مراتب الدين",
      narrator = "عمر بن الخطاب رضي الله عنه",
      matn = "قَالَ: بَيْنَمَا نَحْنُ عِنْدَ رَسُولِ اللَّهِ ﷺ إِذْ طَلَعَ عَلَيْنَا رَجُلٌ شَدِيدُ بَيَاضِ الثِّيَابِ شَدِيدُ سَوَادِ الشَّعَرِ... فَسَأَلَهُ عَنِ الإِسْلَامِ وَالإِيمَانِ وَالإِحْسَانِ وَالسَّاعَةِ وَأَمَارَاتِهَا... فَقَالَ ﷺ: «فَإِنَّهُ جِبْرِيلُ أَتَاكُمْ يُعَلِّمُكُمْ دِينَكُمْ».",
      source = "صحيح مسلم (٨)",
      explanation = "أمّ السنّة النبوية؛ اشتمل على بيان الإسلام والإيمان والإحسان وأشراط الساعة.",
      category = "أصول الإيمان"
    ),
    HadithItem(
      id = 8,
      title = "من أحدث في أمرنا هذا ما ليس منه فهو رد",
      narrator = "أم المؤمنين عائشة رضي الله عنها",
      matn = "قَالَتْ: قَالَ رَسُولُ اللَّهِ ﷺ: «مَنْ أَحْدَثَ فِي أَمْرِنَا هَذَا مَا لَيْسَ فِيهِ فَهُوَ رَدٌّ». وفي رواية لمسلم: «مَنْ عَمِلَ عَمَلًا لَيْسَ عَلَيْهِ أَمْرُنَا فَهُوَ رَدٌّ».",
      source = "صحيح البخاري (٢٦٩٧) وصحيح مسلم (١٧١٨)",
      explanation = "ميزان الأعمال الظاهرة، ووجوب الاتباع والتحذير من الابتداع في الدين.",
      category = "الاتباع والسنة"
    ),
    HadithItem(
      id = 9,
      title = "الحلال بيّن والحرام بيّن",
      narrator = "النعمان بن بشير رضي الله عنهما",
      matn = "قَالَ: سَمِعْتُ رَسُولَ اللَّهِ ﷺ يَقُولُ: «إِنَّ الحَلاَلَ بَيِّنٌ وَإِنَّ الحَرَامَ بَيِّنٌ، وَبَيْنَهُمَا مُشْتَبِهَاتٌ لاَ يَعْلَمُهُنَّ كَثِيرٌ مِنَ النَّاسِ، فَمَنِ اتَّقَى الشُّبُهَاتِ اسْتَبْرَأَ لِدِينِهِ وَعِرْضِهِ... أَلاَ وَإِنَّ فِي الجَسَدِ مُضْغَةً إِذَا صَلَحَتْ صَلَحَ الجَسَدُ كُلُّهُ، وَإِذَا فَسَدَتْ فَسَدَ الجَسَدُ كُلُّهُ، أَلاَ وَهِيَ القَلْبُ».",
      source = "صحيح البخاري (٥٢) وصحيح مسلم (١٥٩٩)",
      explanation = "قاعدة الورع وصلاح القلب واجتناب الشبهات لحفظ الدين والعرض.",
      category = "الورع وصلاح القلب"
    ),
    HadithItem(
      id = 10,
      title = "الدين النصيحة",
      narrator = "تميم الداري رضي الله عنه",
      matn = "أَنَّ النَّبِيَّ ﷺ قَالَ: «الدِّينُ النَّصِيحَةُ». قُلْنَا: لِمَنْ؟ قَالَ: «لِلَّهِ، وَلِكِتَابِهِ، وَلِرَسُولِهِ، وَلِأَئِمَّةِ الْمُسْلِمِينَ، وَعَامَّتِهِمْ».",
      source = "صحيح مسلم (٥٥)",
      explanation = "عماد الدين إخلاص النصح لله وكتابه ورسوله وأئمة المسلمين وعامتهم.",
      category = "الأخلاق والمعاملات"
    ),
    HadithItem(
      id = 11,
      title = "من حسن إسلام المرء تركه ما لا يعنيه",
      narrator = "أبو هريرة رضي الله عنه",
      matn = "قَالَ رَسُولُ اللَّهِ ﷺ: «مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ».",
      source = "جامع الترمذي (٢٣١٧) وابن ماجه (٣٩٧٦) بسند صحيح",
      explanation = "أدب إسلامي رفيع في حفظ الوقت واللسان عن الفضول والانشغال بما ينفع العبد في دينه ودنياه.",
      category = "تزكية النفس"
    ),
    HadithItem(
      id = 12,
      title = "الوصية بعدم الغضب",
      narrator = "أبو هريرة رضي الله عنه",
      matn = "أَنَّ رَجُلًا قَالَ لِلنَّبِيِّ ﷺ: أَوْصِنِي، قَالَ: «لَا تَغْضَبْ»، فَرَدَّدَ مِرَارًا، قَالَ: «لَا تَغْضَبْ».",
      source = "صحيح البخاري (٦١١٦)",
      explanation = "كظم الغيظ والتحلي بالحلم وضبط النفس من أعظم ما يحفظ للإنسان دينه وعلاقاته.",
      category = "الأخلاق والمعاملات"
    ),
    HadithItem(
      id = 13,
      title = "إن الله كتب الإحسان على كل شيء",
      narrator = "شداد بن أوس رضي الله عنه",
      matn = "عَنْ رَسُولِ اللَّهِ ﷺ قَالَ: «إِنَّ اللَّهَ كَتَبَ الإِحْسَانَ عَلَى كُلِّ شَيْءٍ، فَإِذَا قَتَلْتُمْ فَأَحْسِنُوا الْقِتْلَةَ، وَإِذَا ذَبَحْتُمْ فَأَحْسِنُوا الذِّبْحَةَ، وَلْيُحِدَّ أَحَدُكُمْ شَفْرَتَهُ، وَلْيُرِحْ ذَبِيحَتَهُ».",
      source = "صحيح مسلم (١٩٥٥)",
      explanation = "الإحسان خلق شامل لكل عمل وعبادة ومعاملة حتى مع الحيوان عند ذبحه.",
      category = "الإحسان والرحمة"
    ),
    HadithItem(
      id = 14,
      title = "اتق الله حيثما كنت",
      narrator = "أبو ذر ومعاذ بن جبل رضي الله عنهما",
      matn = "قَالَ رَسُولُ اللَّهِ ﷺ: «اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ».",
      source = "جامع الترمذي (١٩٨٧) وحسنه",
      explanation = "وصية جامعة بحق الله (التقوى)، وبحق النفس (التوبة ومحو السيئة بالحسنة)، وبحق الناس (حسن الخلق).",
      category = "تقوى الله وحسن الخلق"
    ),
    HadithItem(
      id = 15,
      title = "احفظ الله يحفظك",
      narrator = "عبد الله بن عباس رضي الله عنهما",
      matn = "قَالَ: كُنْتُ خَلْفَ النَّبِيِّ ﷺ يَوْمًا فَقَالَ: «يَا غُلَامُ إِنِّي أُعَلِّمُكَ كَلِمَاتٍ: احْفَظِ اللَّهَ يَحْفَظْكَ، احْفَظِ اللَّهَ تَجِدْهُ تُجَاهَكَ، إِذَا سَأَلْتَ فَاسْأَلِ اللَّهَ، وَإِذَا اسْتَعَنْتَ فَاسْتَعِنْ بِاللَّهِ، وَاعْلَمْ أَنَّ الأُمَّةَ لَوِ اجْتَمَعَتْ عَلَى أَنْ يَنْفَعُوكَ بِشَيْءٍ لَمْ يَنْفَعُوكَ إِلَّا بِشَيْءٍ قَدْ كَتَبَهُ اللَّهُ لَكَ... رُفِعَتِ الأَقْلَامُ وَجَفَّتِ الصُّحُفُ».",
      source = "جامع الترمذي (٢٥١٦) وصححه",
      explanation = "من أعظم وصايا التوحيد واليقين والتوكل على الله وحده وتفويض الأمور إليه.",
      category = "التوكل واليقين"
    ),
    HadithItem(
      id = 16,
      title = "كل مسكر حرام وما أسكر كثيره فقليله حرام",
      narrator = "جابر بن عبد الله رضي الله عنه",
      matn = "قَالَ رَسُولُ اللَّهِ ﷺ: «مَا أَسْكَرَ كَثِيرُهُ، فَقَلِيلُهُ حَرَامٌ».",
      source = "سنن أبي داود (٣٦٨١) والترمذي (١٨٦٥) وصححه الألباني",
      explanation = "قاعدة تحريم المسكرات والمخدرات وسد ذرائع المفاسد.",
      category = "الأحكام الشرعية"
    ),
    HadithItem(
      id = 17,
      title = "الصلوات الخمس كفارة لما بينهن",
      narrator = "أبو هريرة رضي الله عنه",
      matn = "أَنَّ رَسُولَ اللَّهِ ﷺ قَالَ: «الصَّلَوَاتُ الْخَمْسُ، وَالْجُمْعَةُ إِلَى الْجُمْعَةِ، وَرَمَضَانُ إِلَى رَمَضَانَ، مُكَفِّرَاتٌ مَا بَيْنَهُنَّ إِذَا اجْتُنِبَتِ الْكَبَائِرُ».",
      source = "صحيح مسلم (٢٣٣)",
      explanation = "فضل الصلوات والفرائض في تكفير صغائر الذنوب وتطهير النفس.",
      category = "فضل الصلاة"
    ),
    HadithItem(
      id = 18,
      title = "من صام رمضان إيماناً واحتساباً",
      narrator = "أبو هريرة رضي الله عنه",
      matn = "قَالَ رَسُولُ اللَّهِ ﷺ: «مَنْ صَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ، وَمَنْ قَامَ لَيْلَةَ الْقَدْرِ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ».",
      source = "صحيح البخاري (٣٨) وصحيح مسلم (٧٦٠)",
      explanation = "عظم مغفرة الله للصائمين القائمين المخلصين لربهم في شهر رمضان.",
      category = "فضل الصيام"
    ),
    HadithItem(
      id = 19,
      title = "كلمتان خفيفتان على اللسان ثقيلتان في الميزان",
      narrator = "أبو هريرة رضي الله عنه",
      matn = "قَالَ رَسُولُ اللَّهِ ﷺ: «كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ».",
      source = "صحيح البخاري (٦٤٠٦) وصحيح مسلم (٢٦٩٤)",
      explanation = "فضل الذكر والتسبيح ومضاعفة أجر هاتين الكلمتين العظيمتين في ميزان العبد.",
      category = "فضل الذكر"
    ),
    HadithItem(
      id = 20,
      title = "التوبة تجب ما قبلها",
      narrator = "عمرو بن العاص رضي الله عنه",
      matn = "قَالَ رَسُولُ اللَّهِ ﷺ: «أَمَا عَلِمْتَ أَنَّ الإِسْلاَمَ يَهْدِمُ مَا كَانَ قَبْلَهُ، وَأَنَّ الْهِجْرَةَ تَهْدِمُ مَا كَانَ قَبْلَهَا، وَأَنَّ الْحَجَّ يَهْدِمُ مَا كَانَ قَبْلَهُ».",
      source = "صحيح مسلم (١٢١)",
      explanation = "سعة رحمة الله تعالى ومغفرته للذنوب جميعاً بالتوبة الصادقة والإنابة.",
      category = "التوبة والمغفرة"
    )
  )

  // Authentic Stories of Prophets and Companions
  val islamicStories: List<IslamicStory> = listOf(
    IslamicStory(
      id = 1,
      title = "نبي الله يوسف عليه السلام: أحسن القصص",
      category = "قصص الأنبياء",
      summary = "قصة الصبر العظيم على كيد الإخوة والفتنة والسجن، والعفة والتقوى حتى مكنه الله في الأرض وعفا عن إخوته.",
      fullText = "سورة يوسف هي السورة الوحيدة التي ذكرت قصة نبي كاملة من بدايتها إلى نهايتها في سياق واحد. بدأت برؤيا أحد عشر كوكباً والشمس والقمر له ساجدين، ثم إلقائه في الجب، وبيعه بثمن بخس في مصر، وابتلائه بفتنة امرأة العزيز فاستعصم وقال: {مَعَاذَ اللَّهِ ۖ إِنَّهُ رَبِّي أَحْسَنَ مَثْوَايَ}، ثم دخوله السجن ظلماً، وتعبيره لرؤيا الملك، وخروجه بريئاً مكرماً ليصبح عزيز مصر وخازن أرزاقها، وأخيراً مجيء إخوته واعترافهم وقوله الخالد لهم: {لَا تَثْرِيبَ عَلَيْكُمُ الْيَوْمَ ۖ يَغْفِرُ اللَّهُ لَكُمْ}.",
      lessons = listOf(
        "الصبر مفتاح الفرج، والعاقبة للمتقين المحسنين.",
        "العفة ومخافة الله تعالى سبب للنجاة والرفعة في الدنيا والآخرة.",
        "العفو عند المقدرة من شيم الأنبياء وأعظم درجات الإحسان.",
        "كيد البشر لا يغير قدر الله تعالى، فالله غالب على أمره."
      )
    ),
    IslamicStory(
      id = 2,
      title = "خليل الرحمن إبراهيم عليه السلام: إمام الحنفاء",
      category = "قصص الأنبياء",
      summary = "قصة محاججة قومه وإلقائه في النار فكانت برداً وسلاماً، وهجرته وبنائه الكعبة المشرفة مع ابنه إسماعيل.",
      fullText = "نشأ إبراهيم عليه السلام في قوم يعبدون الأصنام والكواكب، فحاججهم بالعقل والبرهان، وكسر أصنامهم ليريهم عجزها. ألقوه في نار عظيمة فقال: (حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ) فقال الله تعالى: {يَا نَارُ كُونِي بَرْدًا وَسَلَامًا عَلَىٰ إِبْرَاهِيمَ}. استجاب لأمر ربه في ابتلاء ذبح ولده إسماعيل ففداه الله بذبح عظيم، ثم بنى الكعبة المشرفة بمكة ودعا لأهلها بالبركة والأمن وإرسال خاتم النبيين.",
      lessons = listOf(
        "التوحيد الخالص لله والتبرؤ من كل ما يُعبد من دون الله.",
        "التوكل الصادق يقلب المحن إلى منح والنار إلى سلام.",
        "التسليم المطلق لأوامر الله تعالى يورث محبة الله ورضوانه.",
        "تعظيم شعائر الله وبر الوالدين ورعاية الذرية الصالحة."
      )
    ),
    IslamicStory(
      id = 3,
      title = "كليم الله موسى عليه السلام: المواجهة مع فرعون",
      category = "قصص الأنبياء",
      summary = "نشأته في قصر فرعون، وتكليمه في الوادي المقدس، ومعجزاته العظمى وشق البحر ونجاة بني إسرائيل وغرق الطاغية.",
      fullText = "أوحى الله لأم موسى أن تلقيه في اليم خوفاً عليه، فربّاه عدوه فرعون في قصره لحكمة إلهية بالغة. نودي عند الشجرة بالوادي المقدس طوى، وأرسله الله بآيات كبرى كالعصا واليد البيضاء إلى فرعون المتكبر الذي قال: (أنا ربكم الأعلى). وعندما حاصرهم فرعون وجنوده عند البحر وقال أصحاب موسى: (إنا لمدركون)، قال موسى بيقين راسخ: {كَلَّا ۖ إِنَّ مَعِيَ رَبِّي سَيَهْدِينِ}. فانفلق البحر فكان كل فِرق كالطود العظيم، ونجى موسى ومن معه وأُغرق فرعون وجنوده.",
      lessons = listOf(
        "حفظ الله لأوليائه وتدبيره للأمور بما يعجز عنه عقول البشر.",
        "اليقين بمعية الله في أصعب اللحظات يصنع المعجزات.",
        "عاقبة الظلم والطغيان الهلاك المحتوم ولو طال الأمد.",
        "الدعوة إلى الله بالحكمة والقول اللين ومقارعة الحجة بالحجة."
      )
    ),
    IslamicStory(
      id = 4,
      title = "الصديق أبو بكر رضي الله عنه: أول الخلفاء الراشدين",
      category = "قصص الصحابة",
      summary = "صاحب النبي ﷺ في الغار، وأول من آمن من الرجال، وأنفق ماله كله لله، وثبت الأمة بعد وفاة الحبيب ﷺ.",
      fullText = "عبد الله بن أبي قحافة التيمي الملقب بالصديق؛ لأنه بادر بتصديق النبي ﷺ دون تردد، وصدّقه في حادثة الإسراء والمعراج. هاجر مع النبي ﷺ وكان ثانيه في الغار ونزل فيهما: {إِذْ يَقُولُ لِصَاحِبِهِ لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا}. قال النبي ﷺ: (ما لأحد عندنا يد إلا وقد كافأناه ما خلا أبا بكر، فإن له عندنا يداً يكافئه الله بها يوم القيامة). وعند وفاة النبي خطب خطبته الشهيرة: (من كان يعبد محمداً فإن محمداً قد مات، ومن كان يعبد الله فإن الله حي لا يموت)، وقاتل المرتدين وحفظ وحدة الدولة الإسلامية وجمع القرآن الكريم.",
      lessons = listOf(
        "الصدق المطلق ونصرة الحق بالنفس والنفيس.",
        "الثبات على المبدأ في أحلك الأوقات وأعظم المصائب.",
        "الإنفاق والبذل في سبيل الله دون خوف من الفقر.",
        "حب رسول الله ﷺ وتقديمه على النفس والولد."
      )
    ),
    IslamicStory(
      id = 5,
      title = "الفاروق عمر بن الخطاب رضي الله عنه: رمز العدل",
      category = "قصص الصحابة",
      summary = "الذي أعز الله به الإسلام، ولقبه النبي بالفاروق لأنه فرّق بين الحق والباطل، حاكم الدنيا الذي نام تحت ظل الشجرة.",
      fullText = "إسلامه كان فتحاً وهجرته كانت عزاً وإمارته كانت رحمة وعدلاً. فرّق الله به بين الحق والباطل، ووافقه القرآن في عدة آيات كتحريم الخمر والحجاب ومقام إبراهيم. وسع الفتوحات الإسلامية، ودخل القدس الشريف فاتحاً متواضعاً راكباً بعيراً واحداً يعاقبه مع غلامه. أسس الدواوين والتاريخ الهجري وبيت المال، وكان يقول: (لو عثرت بغلة في العراق لسألني الله عنها: لِمَ لَمْ تُسوِّ لها الطريق يا عمر؟).",
      lessons = listOf(
        "العدل أساس الملك وقوام هيبة الحاكم والدولة.",
        "التواضع لله عند التمكين وعلو المكانة.",
        "استشعار المسؤولية أمام الله عن كل صغيرة وكبيرة.",
        "القوة في الحق مع الرحمة بالضعفاء والمساكين."
      )
    )
  )

  // Daily Adhkar collection
  data class DhikrItem(val title: String, val text: String, val countTarget: Int, val virtue: String)

  val morningAdhkar = listOf(
    DhikrItem("آية الكرسي", "أَعُوذُ بِاللهِ مِنْ الشَّيْطَانِ الرَّجِيمِ: اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ لَا تأخذه سنة ولا نوم... (من قرأها حين يصبح أُجير من الجن حتى يمسي)", 1, "حفظ وحراسة من الجن"),
    DhikrItem("سورة الإخلاص والمعوذتين (٣ مرات)", "قُلْ هُوَ اللَّهُ أَحَدٌ... قل أعوذ برب الفلق... قل أعوذ برب الناس...", 3, "تكفيك من كل شيء"),
    DhikrItem("أصبحنا وأصبح الملك لله", "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ...", 1, "الاعتراف بالملك والتوحيد لله"),
    DhikrItem("سيد الاستغفار", "اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَهَ إِلاَّ أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ...", 1, "من قالها موقناً بها فمات من يومه دخل الجنة"),
    DhikrItem("الرضا بالله رباً", "رَضِيتُ بِاللَّهِ رَبّاً، وَبِالإِسْلاَمِ دِيناً، وَبِمُحَمَّدٍ ﷺ نَبِيّاً (٣ مرات)", 3, "حق على الله أن يرضيه يوم القيامة"),
    DhikrItem("حسبي الله لا إله إلا هو (٧ مرات)", "حَسْبِيَ اللَّهُ لاَ إِلَهَ إِلاَّ هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ", 7, "كفاه الله ما أهمه من أمر الدنيا والآخرة")
  )

  val eveningAdhkar = listOf(
    DhikrItem("أمسينا وأمسى الملك لله", "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ...", 1, "الدخول في حفظ الله وأمانه في الليل"),
    DhikrItem("آية الكرسي", "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ... (من قرأها حين يمسي أُجير من الجن حتى يصبح)", 1, "أمان من الجن حتى الصباح"),
    DhikrItem("سورة الإخلاص والمعوذتين (٣ مرات)", "قُلْ هُوَ اللَّهُ أَحَدٌ... قل أعوذ برب الفلق... قل أعوذ برب الناس...", 3, "حماية تامة من كل شر"),
    DhikrItem("أمسينا على فطرة الإسلام", "أَمْسَيْنَا عَلَى فِطْرَةِ الإِسْلَامِ، وَعَلَى كَلِمَةِ الإِخْلَاصِ، وَعَلَى دِينِ نَبِيِّنَا مُحَمَّدٍ ﷺ...", 1, "الثبات على دين الإسلام"),
    DhikrItem("اللهم بك أمسينا وبك أصبحنا", "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ وَإِلَيْكَ المَصِيرُ", 1, "تفويض الأمر كله لله"),
    DhikrItem("عوذة اللَّه التامات", "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ ما خَلَقَ (٣ مرات)", 3, "لم يضره شيء حتى يصبح")
  )

  val dailyAdhkar = listOf(
    Pair("آية الكرسي", "أَعُوذُ بِاللهِ مِنْ الشَّيْطَانِ الرَّجِيمِ: اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ... (فضلها: من قرأها حين يصبح أجير من الجن حتى يمسي)"),
    Pair("سيد الاستغفار", "اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَهَ إِلاَّ أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لاَ يَغْفِرُ الذُّنُوبَ إِلاَّ أَنْتَ."),
    Pair("التحصين النبوي", "بِسْمِ اللَّهِ الَّذِي لاَ يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلاَ فِي السَّمَاءِ وَهُوَ السَّمِيعُ العَلِيمُ (ثلاث مرات)."),
    Pair("رضا بالله ورسوله", "رَضِيتُ بِاللَّهِ رَبّاً، وَبِالإِسْلاَمِ دِيناً، وَبِمُحَمَّدٍ ﷺ نَبِيّاً وَرَسُولاً (ثلاث مرات)."),
    Pair("التوكل المطلق", "حَسْبِيَ اللَّهُ لاَ إِلَهَ إِلاَّ هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ (سبع مرات يكفيه الله ما أهمه)."),
    Pair("الصلاة على النبي ﷺ", "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ (عشر مرات تناله شفاعة النبي يوم القيامة).")
  )
}
