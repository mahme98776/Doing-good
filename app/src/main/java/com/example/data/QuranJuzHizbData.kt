package com.example.data

/**
 * البيانات الموثقة الدقيقة للأجزاء (٣٠ جزءاً) والأحزاب (٦٠ حزباً) في القرآن الكريم
 * بحسب مصحف المدينة النبوية (رواية حفص عن عاصم)
 * متضمنة السورة والآية والصفحة بدقة لتوجيه القارئ مباشرة إلى الموضع المطلوب.
 */

data class SurahInJuzRange(
  val surahNumber: Int,
  val surahName: String,
  val startAyah: Int,
  val endAyah: Int,
  val startPage: Int
)

data class JuzDefinition(
  val number: Int,
  val name: String,
  val openingPhrase: String,
  val startSurahNumber: Int,
  val startSurahName: String,
  val startAyahNumber: Int,
  val startPageNumber: Int,
  val firstAyahSnippet: String,
  val firstHizbNumber: Int,
  val secondHizbNumber: Int,
  val surahs: List<SurahInJuzRange>
)

data class HizbDefinition(
  val number: Int,
  val juzNumber: Int,
  val isSecondHalf: Boolean,
  val startSurahNumber: Int,
  val startSurahName: String,
  val startAyahNumber: Int,
  val startPageNumber: Int,
  val firstAyahSnippet: String
)

object QuranJuzHizbData {

  val HIZB_LIST: List<HizbDefinition> = listOf(
    HizbDefinition(1, 1, false, 1, "الفاتحة", 1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"),
    HizbDefinition(2, 1, true, 2, "البقرة", 75, 11, "أَفَتَطْمَعُونَ أَن يُؤْمِنُوا لَكُمْ"),
    HizbDefinition(3, 2, false, 2, "البقرة", 142, 22, "سَيَقُولُ السُّفَهَاءُ مِنَ النَّاسِ"),
    HizbDefinition(4, 2, true, 2, "البقرة", 203, 31, "وَاذْكُرُوا اللَّهَ فِي أَيَّامٍ مَّعْدُودَاتٍ"),
    HizbDefinition(5, 3, false, 2, "البقرة", 253, 42, "تِلْكَ الرُّسُلُ فَضَّلْنَا بَعْضَهُمْ عَلَىٰ بَعْضٍ"),
    HizbDefinition(6, 3, true, 3, "آل عمران", 15, 51, "قُلْ أَؤُنَبِّئُكُم بِخَيْرٍ مِّن ذَٰلِكُمْ"),
    HizbDefinition(7, 4, false, 3, "آل عمران", 92, 62, "لَن تَنَالُوا الْبِرَّ حَتَّىٰ تُنفِقُوا مِمَّا تُحِبُّونَ"),
    HizbDefinition(8, 4, true, 3, "آل عمران", 171, 72, "يَسْتَبْشِرُونَ بِنِعْمَةٍ مِّنَ اللَّهِ وَفَضْلٍ"),
    HizbDefinition(9, 5, false, 4, "النساء", 24, 82, "وَالْمُحْصَنَاتُ مِنَ النِّسَاءِ إِلَّا مَا مَلَكَتْ أَيْمَانُكُمْ"),
    HizbDefinition(10, 5, true, 4, "النساء", 88, 92, "فَمَا لَكُمْ فِي الْمُنَافِقِينَ فِئَتَيْنِ"),
    HizbDefinition(11, 6, false, 4, "النساء", 148, 102, "لَّا يُحِبُّ اللَّهُ الْجَهْرَ بِالسُّوءِ مِنَ الْقَوْلِ"),
    HizbDefinition(12, 6, true, 5, "المائدة", 27, 112, "وَاتْلُ عَلَيْهِمْ نَبَأَ ابْنَيْ آدَمَ بِالْحَقِّ"),
    HizbDefinition(13, 7, false, 5, "المائدة", 82, 121, "لَتَجِدَنَّ أَشَدَّ النَّاسِ عَدَاوَةً لِّلَّذِينَ آمَنُوا"),
    HizbDefinition(14, 7, true, 6, "الأنعام", 36, 131, "إِنَّمَا يَسْتَجِيبُ الَّذِينَ يَسْمَعُونَ"),
    HizbDefinition(15, 8, false, 6, "الأنعام", 111, 142, "وَلَوْ أَنَّنَا نَزَّلْنَا إِلَيْهِمُ الْمَلَائِكَةَ"),
    HizbDefinition(16, 8, true, 7, "الأعراف", 1, 151, "المص * كِتَابٌ أُنزِلَ إِلَيْكَ"),
    HizbDefinition(17, 9, false, 7, "الأعراف", 88, 161, "قَالَ الْمَلَأُ الَّذِينَ اسْتَكْبَرُوا مِن قَوْمِهِ"),
    HizbDefinition(18, 9, true, 7, "الأعراف", 171, 173, "وَإِذْ نَتَقْنَا الْجَبَلَ فَوْقَهُمْ كَأَنَّهُ ظُلَّةٌ"),
    HizbDefinition(19, 10, false, 8, "الأنفال", 41, 182, "وَاعْلَمُوا أَنَّمَا غَنِمْتُم مِّن شَيْءٍ"),
    HizbDefinition(20, 10, true, 9, "التوبة", 34, 192, "يَا أَيُّهَا الَّذِينَ آمَنُوا إِنَّ كَثِيرًا مِّنَ الْأَحْبَارِ"),
    HizbDefinition(21, 11, false, 9, "التوبة", 93, 201, "إِنَّمَا السَّبِيلُ عَلَى الَّذِينَ يَسْتَأْذِنُونَكَ"),
    HizbDefinition(22, 11, true, 10, "يونس", 26, 211, "لِّلَّذِينَ أَحْسَنُوا الْحُسْنَىٰ وَزِيَادَةٌ"),
    HizbDefinition(23, 12, false, 11, "هود", 6, 221, "وَمَا مِن دَابَّةٍ فِي الْأَرْضِ إِلَّا عَلَى اللَّهِ رِزْقُهَا"),
    HizbDefinition(24, 12, true, 11, "هود", 84, 231, "وَإِلَىٰ مَدْيَنَ أَخَاهُمْ شُعَيْبًا"),
    HizbDefinition(25, 13, false, 12, "يوسف", 53, 242, "وَمَا أُبَرِّئُ نَفْسِي إِنَّ النَّفْسَ لَأَمَّارَةٌ بِالسُّوءِ"),
    HizbDefinition(26, 13, true, 13, "الرعد", 19, 252, "أَفَمَن يَعْلَمُ أَنَّمَا أُنزِلَ إِلَيْكَ مِن رَّبِّكَ الْحَقُّ"),
    HizbDefinition(27, 14, false, 15, "الحجر", 1, 262, "الر تِلْكَ آيَاتُ الْكِتَابِ وَقُرْآنٍ مُّبِينٍ"),
    HizbDefinition(28, 14, true, 16, "النحل", 51, 272, "وَقَالَ اللَّهُ لَا تَتَّخِذُوا إِلَٰهَيْنِ اثْنَيْنِ"),
    HizbDefinition(29, 15, false, 17, "الإسراء", 1, 282, "سُبْحَانَ الَّذِي أَسْرَىٰ بِعَبْدِهِ لَيْلًا"),
    HizbDefinition(30, 15, true, 18, "الكهف", 17, 295, "وَتَرَى الشَّمْسَ إِذَا طَلَعَت تَّزَاوَرُ عَن كَهْفِهِمْ"),
    HizbDefinition(31, 16, false, 18, "الكهف", 75, 302, "قَالَ أَلَمْ أَقُل لَّكَ إِنَّكَ لَن تَسْتَطِيعَ مَعِيَ صَبْرًا"),
    HizbDefinition(32, 16, true, 20, "طه", 1, 312, "طه * مَا أَنزَلْنَا عَلَيْكَ الْقُرْآنَ لِتَشْقَىٰ"),
    HizbDefinition(33, 17, false, 21, "الأنبياء", 1, 322, "اقْتَرَبَ لِلنَّاسِ حِسَابُهُمْ وَهُمْ فِي غَفْلَةٍ"),
    HizbDefinition(34, 17, true, 22, "الحج", 19, 334, "هَٰذَانِ خَصْمَانِ اخْتَصَمُوا فِي رَبِّهِمْ"),
    HizbDefinition(35, 18, false, 23, "المؤمنون", 1, 342, "قَدْ أَفْلَحَ الْمُؤْمِنُونَ"),
    HizbDefinition(36, 18, true, 24, "النور", 21, 352, "يَا أَيُّهَا الَّذِينَ آمَنُوا لَا تَتَّبِعُوا خُطُوَاتِ الشَّيْطَانِ"),
    HizbDefinition(37, 19, false, 25, "الفرقان", 21, 362, "وَقَالَ الَّذِينَ لَا يَرْجُونَ لِقَاءَنَا"),
    HizbDefinition(38, 19, true, 26, "الشعراء", 111, 372, "قَالُوا أَنُؤْمِنُ لَكَ وَاتَّبَعَكَ الْأَرْذَلُونَ"),
    HizbDefinition(39, 20, false, 27, "النمل", 56, 382, "فَمَا كَانَ جَوَابَ قَوْمِهِ إِلَّا أَن قَالُوا"),
    HizbDefinition(40, 20, true, 28, "القصص", 51, 392, "وَلَقَدْ وَصَّلْنَا لَهُمُ الْقَوْلَ لَعَلَّهُمْ يَتَذَكَّرُونَ"),
    HizbDefinition(41, 21, false, 29, "العنكبوت", 46, 402, "وَلَا تُجَادِلُوا أَهْلَ الْكِتَابِ إِلَّا بِالَّتِي هِيَ أَحْسَنُ"),
    HizbDefinition(42, 21, true, 31, "لقمان", 22, 413, "وَمَن يُسْلِمْ وَجْهَهُ إِلَى اللَّهِ وَهُوَ مُحْسِنٌ"),
    HizbDefinition(43, 22, false, 33, "الأحزاب", 31, 422, "وَمَن يَقْنُتْ مِنكُنَّ لِلَّهِ وَرَسُولِهِ"),
    HizbDefinition(44, 22, true, 35, "فاطر", 15, 436, "يَا أَيُّهَا النَّاسُ أَنتُمُ الْفُقَرَاءُ إِلَى اللَّهِ"),
    HizbDefinition(45, 23, false, 36, "يس", 28, 442, "وَمَا أَنزَلْنَا عَلَىٰ قَوْمِهِ مِن بَعْدِهِ مِن جُندٍ"),
    HizbDefinition(46, 23, true, 38, "ص", 21, 454, "وَهَلْ أَتَاكَ نَبَأُ الْخَصْمِ إِذْ تَسَوَّرُوا الْمِحْرَابَ"),
    HizbDefinition(47, 24, false, 39, "الزمر", 32, 462, "فَمَنْ أَظْلَمُ مِمَّن كَذَبَ عَلَى اللَّهِ"),
    HizbDefinition(48, 24, true, 40, "غافر", 41, 472, "وَيَا قَوْمِ مَا لِي أَدْعُوكُمْ إِلَى النَّجَاةِ"),
    HizbDefinition(49, 25, false, 41, "فصلت", 47, 482, "إِلَيْهِ يُرَدُّ عِلْمُ السَّاعَةِ"),
    HizbDefinition(50, 25, true, 43, "الزخرف", 24, 491, "قَالَ أَوَلَوْ جِئْتُكُم بِأَهْدَىٰ مِمَّا وَجَدتُّمْ عَلَيْهِ"),
    HizbDefinition(51, 26, false, 46, "الأحقاف", 1, 502, "حم * تَنزِيلُ الْكِتَابِ مِنَ اللَّهِ الْعَزِيزِ الْحَكِيمِ"),
    HizbDefinition(52, 26, true, 48, "الفتح", 18, 513, "لَّقَدْ رَضِيَ اللَّهُ عَنِ الْمُؤْمِنِينَ إِذْ يُبَايِعُونَكَ"),
    HizbDefinition(53, 27, false, 51, "الذاريات", 31, 522, "قَالَ فَمَا خَطْبُكُمْ أَيُّهَا الْمُرْسَلُونَ"),
    HizbDefinition(54, 27, true, 54, "القمر", 9, 531, "كَذَّبَتْ قَبْلَهُمْ قَوْمُ نُوحٍ فَكَذَّبُوا عَبْدَنَا"),
    HizbDefinition(55, 28, false, 58, "المجادلة", 1, 542, "قَدْ سَمِعَ اللَّهُ قَوْلَ الَّتِي تُجَادِلُكَ فِي زَوْجِهَا"),
    HizbDefinition(56, 28, true, 61, "الصف", 1, 551, "سَبَّحَ لِلَّهِ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ"),
    HizbDefinition(57, 29, false, 67, "الملك", 1, 562, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ"),
    HizbDefinition(58, 29, true, 72, "الجن", 1, 572, "قُلْ أُوحِيَ إِلَيَّ أَنَّهُ اسْتَمَعَ نَفَرٌ مِّنَ الْجِنِّ"),
    HizbDefinition(59, 30, false, 78, "النبأ", 1, 582, "عَمَّ يَتَسَاءَلُونَ * عَنِ النَّبَإِ الْعَظِيمِ"),
    HizbDefinition(60, 30, true, 87, "الأعلى", 1, 591, "سَبِّحِ اسْمَ رَبِّكَ الْأَعْلَى")
  )

  val JUZ_LIST: List<JuzDefinition> = listOf(
    JuzDefinition(
      number = 1,
      name = "الجزء الأول",
      openingPhrase = "الم",
      startSurahNumber = 1,
      startSurahName = "الفاتحة",
      startAyahNumber = 1,
      startPageNumber = 1,
      firstAyahSnippet = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
      firstHizbNumber = 1,
      secondHizbNumber = 2,
      surahs = listOf(
        SurahInJuzRange(1, "الفاتحة", 1, 7, 1),
        SurahInJuzRange(2, "البقرة", 1, 141, 2)
      )
    ),
    JuzDefinition(
      number = 2,
      name = "الجزء الثاني",
      openingPhrase = "سَيَقُولُ",
      startSurahNumber = 2,
      startSurahName = "البقرة",
      startAyahNumber = 142,
      startPageNumber = 22,
      firstAyahSnippet = "سَيَقُولُ السُّفَهَاءُ مِنَ النَّاسِ مَا وَلَّاهُمْ عَن قِبْلَتِهِمُ",
      firstHizbNumber = 3,
      secondHizbNumber = 4,
      surahs = listOf(
        SurahInJuzRange(2, "البقرة", 142, 252, 22)
      )
    ),
    JuzDefinition(
      number = 3,
      name = "الجزء الثالث",
      openingPhrase = "تِلْكَ الرُّسُلُ",
      startSurahNumber = 2,
      startSurahName = "البقرة",
      startAyahNumber = 253,
      startPageNumber = 42,
      firstAyahSnippet = "تِلْكَ الرُّسُلُ فَضَّلْنَا بَعْضَهُمْ عَلَىٰ بَعْضٍ",
      firstHizbNumber = 5,
      secondHizbNumber = 6,
      surahs = listOf(
        SurahInJuzRange(2, "البقرة", 253, 286, 42),
        SurahInJuzRange(3, "آل عمران", 1, 91, 50)
      )
    ),
    JuzDefinition(
      number = 4,
      name = "الجزء الرابع",
      openingPhrase = "لَنْ تَنَالُوا",
      startSurahNumber = 3,
      startSurahName = "آل عمران",
      startAyahNumber = 92,
      startPageNumber = 62,
      firstAyahSnippet = "لَن تَنَالُوا الْبِرَّ حَتَّىٰ تُنفِقُوا مِمَّا تُحِبُّونَ",
      firstHizbNumber = 7,
      secondHizbNumber = 8,
      surahs = listOf(
        SurahInJuzRange(3, "آل عمران", 92, 200, 62),
        SurahInJuzRange(4, "النساء", 1, 23, 77)
      )
    ),
    JuzDefinition(
      number = 5,
      name = "الجزء الخامس",
      openingPhrase = "وَالْمُحْصَنَاتُ",
      startSurahNumber = 4,
      startSurahName = "النساء",
      startAyahNumber = 24,
      startPageNumber = 82,
      firstAyahSnippet = "وَالْمُحْصَنَاتُ مِنَ النِّسَاءِ إِلَّا مَا مَلَكَتْ أَيْمَانُكُمْ",
      firstHizbNumber = 9,
      secondHizbNumber = 10,
      surahs = listOf(
        SurahInJuzRange(4, "النساء", 24, 147, 82)
      )
    ),
    JuzDefinition(
      number = 6,
      name = "الجزء السادس",
      openingPhrase = "لَا يُحِبُّ اللَّهُ",
      startSurahNumber = 4,
      startSurahName = "النساء",
      startAyahNumber = 148,
      startPageNumber = 102,
      firstAyahSnippet = "لَّا يُحِبُّ اللَّهُ الْجَهْرَ بِالسُّوءِ مِنَ الْقَوْلِ",
      firstHizbNumber = 11,
      secondHizbNumber = 12,
      surahs = listOf(
        SurahInJuzRange(4, "النساء", 148, 176, 102),
        SurahInJuzRange(5, "المائدة", 1, 81, 106)
      )
    ),
    JuzDefinition(
      number = 7,
      name = "الجزء السابع",
      openingPhrase = "وَإِذَا سَمِعُوا",
      startSurahNumber = 5,
      startSurahName = "المائدة",
      startAyahNumber = 82,
      startPageNumber = 121,
      firstAyahSnippet = "لَتَجِدَنَّ أَشَدَّ النَّاسِ عَدَاوَةً لِّلَّذِينَ آمَنُوا الْيَهُودَ",
      firstHizbNumber = 13,
      secondHizbNumber = 14,
      surahs = listOf(
        SurahInJuzRange(5, "المائدة", 82, 120, 121),
        SurahInJuzRange(6, "الأنعام", 1, 110, 128)
      )
    ),
    JuzDefinition(
      number = 8,
      name = "الجزء الثامن",
      openingPhrase = "وَلَوْ أَنَّنَا",
      startSurahNumber = 6,
      startSurahName = "الأنعام",
      startAyahNumber = 111,
      startPageNumber = 142,
      firstAyahSnippet = "وَلَوْ أَنَّنَا نَزَّلْنَا إِلَيْهِمُ الْمَلَائِكَةَ وَكَلَّمَهُمُ الْمَوْتَىٰ",
      firstHizbNumber = 15,
      secondHizbNumber = 16,
      surahs = listOf(
        SurahInJuzRange(6, "الأنعام", 111, 165, 142),
        SurahInJuzRange(7, "الأعراف", 1, 87, 151)
      )
    ),
    JuzDefinition(
      number = 9,
      name = "الجزء التاسع",
      openingPhrase = "قَالَ الْمَلَأُ",
      startSurahNumber = 7,
      startSurahName = "الأعراف",
      startAyahNumber = 88,
      startPageNumber = 161,
      firstAyahSnippet = "قَالَ الْمَلَأُ الَّذِينَ اسْتَكْبَرُوا مِن قَوْمِهِ لَنُخْرِجَنَّكَ يَا شُعَيْبُ",
      firstHizbNumber = 17,
      secondHizbNumber = 18,
      surahs = listOf(
        SurahInJuzRange(7, "الأعراف", 88, 206, 161),
        SurahInJuzRange(8, "الأنفال", 1, 40, 177)
      )
    ),
    JuzDefinition(
      number = 10,
      name = "الجزء العاشر",
      openingPhrase = "وَاعْلَمُوا",
      startSurahNumber = 8,
      startSurahName = "الأنفال",
      startAyahNumber = 41,
      startPageNumber = 182,
      firstAyahSnippet = "وَاعْلَمُوا أَنَّمَا غَنِمْتُم مِّن شَيْءٍ فَأَنَّ لِلَّهِ خُمُسَهُ",
      firstHizbNumber = 19,
      secondHizbNumber = 20,
      surahs = listOf(
        SurahInJuzRange(8, "الأنفال", 41, 75, 182),
        SurahInJuzRange(9, "التوبة", 1, 92, 187)
      )
    ),
    JuzDefinition(
      number = 11,
      name = "الجزء الحادي عشر",
      openingPhrase = "يَعْتَذِرُونَ",
      startSurahNumber = 9,
      startSurahName = "التوبة",
      startAyahNumber = 93,
      startPageNumber = 201,
      firstAyahSnippet = "إِنَّمَا السَّبِيلُ عَلَى الَّذِينَ يَسْتَأْذِنُونَكَ وَهُمْ أَغْنِيَاءُ",
      firstHizbNumber = 21,
      secondHizbNumber = 22,
      surahs = listOf(
        SurahInJuzRange(9, "التوبة", 93, 129, 201),
        SurahInJuzRange(10, "يونس", 1, 109, 208),
        SurahInJuzRange(11, "هود", 1, 5, 221)
      )
    ),
    JuzDefinition(
      number = 12,
      name = "الجزء الثاني عشر",
      openingPhrase = "وَمَا مِنْ دَابَّةٍ",
      startSurahNumber = 11,
      startSurahName = "هود",
      startAyahNumber = 6,
      startPageNumber = 221,
      firstAyahSnippet = "وَمَا مِن دَابَّةٍ فِي الْأَرْضِ إِلَّا عَلَى اللَّهِ رِزْقُهَا",
      firstHizbNumber = 23,
      secondHizbNumber = 24,
      surahs = listOf(
        SurahInJuzRange(11, "هود", 6, 123, 221),
        SurahInJuzRange(12, "يوسف", 1, 52, 235)
      )
    ),
    JuzDefinition(
      number = 13,
      name = "الجزء الثالث عشر",
      openingPhrase = "وَمَا أُبَرِّئُ",
      startSurahNumber = 12,
      startSurahName = "يوسف",
      startAyahNumber = 53,
      startPageNumber = 242,
      firstAyahSnippet = "وَمَا أُبَرِّئُ نَفْسِي إِنَّ النَّفْسَ لَأَمَّارَةٌ بِالسُّوءِ",
      firstHizbNumber = 25,
      secondHizbNumber = 26,
      surahs = listOf(
        SurahInJuzRange(12, "يوسف", 53, 111, 242),
        SurahInJuzRange(13, "الرعد", 1, 43, 249),
        SurahInJuzRange(14, "إبراهيم", 1, 52, 255)
      )
    ),
    JuzDefinition(
      number = 14,
      name = "الجزء الرابع عشر",
      openingPhrase = "رُبَمَا",
      startSurahNumber = 15,
      startSurahName = "الحجر",
      startAyahNumber = 1,
      startPageNumber = 262,
      firstAyahSnippet = "الر تِلْكَ آيَاتُ الْكِتَابِ وَقُرْآنٍ مُّبِينٍ * رُّبَمَا يَوَدُّ الَّذِينَ كَفَرُوا",
      firstHizbNumber = 27,
      secondHizbNumber = 28,
      surahs = listOf(
        SurahInJuzRange(15, "الحجر", 1, 99, 262),
        SurahInJuzRange(16, "النحل", 1, 128, 267)
      )
    ),
    JuzDefinition(
      number = 15,
      name = "الجزء الخامس عشر",
      openingPhrase = "سُبْحَانَ الَّذِي",
      startSurahNumber = 17,
      startSurahName = "الإسراء",
      startAyahNumber = 1,
      startPageNumber = 282,
      firstAyahSnippet = "سُبْحَانَ الَّذِي أَسْرَىٰ بِعَبْدِهِ لَيْلًا مِّنَ الْمَسْجِدِ الْحَرَامِ",
      firstHizbNumber = 29,
      secondHizbNumber = 30,
      surahs = listOf(
        SurahInJuzRange(17, "الإسراء", 1, 111, 282),
        SurahInJuzRange(18, "الكهف", 1, 74, 293)
      )
    ),
    JuzDefinition(
      number = 16,
      name = "الجزء السادس عشر",
      openingPhrase = "قَالَ أَلَمْ",
      startSurahNumber = 18,
      startSurahName = "الكهف",
      startAyahNumber = 75,
      startPageNumber = 302,
      firstAyahSnippet = "قَالَ أَلَمْ أَقُل لَّكَ إِنَّكَ لَن تَسْتَطِيعَ مَعِيَ صَبْرًا",
      firstHizbNumber = 31,
      secondHizbNumber = 32,
      surahs = listOf(
        SurahInJuzRange(18, "الكهف", 75, 110, 302),
        SurahInJuzRange(19, "مريم", 1, 98, 305),
        SurahInJuzRange(20, "طه", 1, 135, 312)
      )
    ),
    JuzDefinition(
      number = 17,
      name = "الجزء السابع عشر",
      openingPhrase = "اقْتَرَبَ",
      startSurahNumber = 21,
      startSurahName = "الأنبياء",
      startAyahNumber = 1,
      startPageNumber = 322,
      firstAyahSnippet = "اقْتَرَبَ لِلنَّاسِ حِسَابُهُمْ وَهُمْ فِي غَفْلَةٍ مُّعْرِضُونَ",
      firstHizbNumber = 33,
      secondHizbNumber = 34,
      surahs = listOf(
        SurahInJuzRange(21, "الأنبياء", 1, 112, 322),
        SurahInJuzRange(22, "الحج", 1, 78, 332)
      )
    ),
    JuzDefinition(
      number = 18,
      name = "الجزء الثامن عشر",
      openingPhrase = "قَدْ أَفْلَحَ",
      startSurahNumber = 23,
      startSurahName = "المؤمنون",
      startAyahNumber = 1,
      startPageNumber = 342,
      firstAyahSnippet = "قَدْ أَفْلَحَ الْمُؤْمِنُونَ * الَّذِينَ هُمْ فِي صَلَاتِهِمْ خَاشِعُونَ",
      firstHizbNumber = 35,
      secondHizbNumber = 36,
      surahs = listOf(
        SurahInJuzRange(23, "المؤمنون", 1, 118, 342),
        SurahInJuzRange(24, "النور", 1, 64, 350),
        SurahInJuzRange(25, "الفرقان", 1, 20, 359)
      )
    ),
    JuzDefinition(
      number = 19,
      name = "الجزء التاسع عشر",
      openingPhrase = "وَقَالَ الَّذِينَ",
      startSurahNumber = 25,
      startSurahName = "الفرقان",
      startAyahNumber = 21,
      startPageNumber = 362,
      firstAyahSnippet = "وَقَالَ الَّذِينَ لَا يَرْجُونَ لِقَاءَنَا لَوْلَا أُنزِلَ عَلَيْنَا الْمَلَائِكَةُ",
      firstHizbNumber = 37,
      secondHizbNumber = 38,
      surahs = listOf(
        SurahInJuzRange(25, "الفرقان", 21, 77, 362),
        SurahInJuzRange(26, "الشعراء", 1, 227, 367),
        SurahInJuzRange(27, "النمل", 1, 55, 377)
      )
    ),
    JuzDefinition(
      number = 20,
      name = "الجزء العشرون",
      openingPhrase = "أَمَّنْ خَلَقَ",
      startSurahNumber = 27,
      startSurahName = "النمل",
      startAyahNumber = 56,
      startPageNumber = 382,
      firstAyahSnippet = "فَمَا كَانَ جَوَابَ قَوْمِهِ إِلَّا أَن قَالُوا أَخْرِجُوا آلَ لُوطٍ",
      firstHizbNumber = 39,
      secondHizbNumber = 40,
      surahs = listOf(
        SurahInJuzRange(27, "النمل", 56, 93, 382),
        SurahInJuzRange(28, "القصص", 1, 88, 385),
        SurahInJuzRange(29, "العنكبوت", 1, 45, 396)
      )
    ),
    JuzDefinition(
      number = 21,
      name = "الجزء الحادي والعشرون",
      openingPhrase = "اتْلُ مَا أُوحِيَ",
      startSurahNumber = 29,
      startSurahName = "العنكبوت",
      startAyahNumber = 46,
      startPageNumber = 402,
      firstAyahSnippet = "وَلَا تُجَادِلُوا أَهْلَ الْكِتَابِ إِلَّا بِالَّتِي هِيَ أَحْسَنُ",
      firstHizbNumber = 41,
      secondHizbNumber = 42,
      surahs = listOf(
        SurahInJuzRange(29, "العنكبوت", 46, 69, 402),
        SurahInJuzRange(30, "الروم", 1, 60, 404),
        SurahInJuzRange(31, "لقمان", 1, 34, 411),
        SurahInJuzRange(32, "السجدة", 1, 30, 415),
        SurahInJuzRange(33, "الأحزاب", 1, 30, 418)
      )
    ),
    JuzDefinition(
      number = 22,
      name = "الجزء الثاني والعشرون",
      openingPhrase = "وَمَنْ يَقْنُتْ",
      startSurahNumber = 33,
      startSurahName = "الأحزاب",
      startAyahNumber = 31,
      startPageNumber = 422,
      firstAyahSnippet = "وَمَن يَقْنُتْ مِنكُنَّ لِلَّهِ وَرَسُولِهِ وَتَعْمَلْ صَالِحًا",
      firstHizbNumber = 43,
      secondHizbNumber = 44,
      surahs = listOf(
        SurahInJuzRange(33, "الأحزاب", 31, 73, 422),
        SurahInJuzRange(34, "سبأ", 1, 54, 428),
        SurahInJuzRange(35, "فاطر", 1, 45, 434),
        SurahInJuzRange(36, "يس", 1, 27, 440)
      )
    ),
    JuzDefinition(
      number = 23,
      name = "الجزء الثالث والعشرون",
      openingPhrase = "وَمَا أَنْزَلْنَا",
      startSurahNumber = 36,
      startSurahName = "يس",
      startAyahNumber = 28,
      startPageNumber = 442,
      firstAyahSnippet = "وَمَا أَنزَلْنَا عَلَىٰ قَوْمِهِ مِن بَعْدِهِ مِن جُندٍ مِّنَ السَّمَاءِ",
      firstHizbNumber = 45,
      secondHizbNumber = 46,
      surahs = listOf(
        SurahInJuzRange(36, "يس", 28, 83, 442),
        SurahInJuzRange(37, "الصافات", 1, 182, 446),
        SurahInJuzRange(38, "ص", 1, 88, 453),
        SurahInJuzRange(39, "الزمر", 1, 31, 458)
      )
    ),
    JuzDefinition(
      number = 24,
      name = "الجزء الرابع والعشرون",
      openingPhrase = "فَمَنْ أَظْلَمُ",
      startSurahNumber = 39,
      startSurahName = "الزمر",
      startAyahNumber = 32,
      startPageNumber = 462,
      firstAyahSnippet = "فَمَنْ أَظْلَمُ مِمَّن كَذَبَ عَلَى اللَّهِ وَكَذَّبَ بِالصِّدْقِ",
      firstHizbNumber = 47,
      secondHizbNumber = 48,
      surahs = listOf(
        SurahInJuzRange(39, "الزمر", 32, 75, 462),
        SurahInJuzRange(40, "غافر", 1, 85, 467),
        SurahInJuzRange(41, "فصلت", 1, 46, 477)
      )
    ),
    JuzDefinition(
      number = 25,
      name = "الجزء الخامس والعشرون",
      openingPhrase = "إِلَيْهِ يُرَدُّ",
      startSurahNumber = 41,
      startSurahName = "فصلت",
      startAyahNumber = 47,
      startPageNumber = 482,
      firstAyahSnippet = "إِلَيْهِ يُرَدُّ عِلْمُ السَّاعَةِ وَمَا تَخْرُجُ مِن ثَمَرَاتٍ",
      firstHizbNumber = 49,
      secondHizbNumber = 50,
      surahs = listOf(
        SurahInJuzRange(41, "فصلت", 47, 54, 482),
        SurahInJuzRange(42, "الشورى", 1, 53, 483),
        SurahInJuzRange(43, "الزخرف", 1, 89, 489),
        SurahInJuzRange(44, "الدخان", 1, 59, 496),
        SurahInJuzRange(45, "الجاثية", 1, 37, 499)
      )
    ),
    JuzDefinition(
      number = 26,
      name = "الجزء السادس والعشرون",
      openingPhrase = "حم • الأحقاف",
      startSurahNumber = 46,
      startSurahName = "الأحقاف",
      startAyahNumber = 1,
      startPageNumber = 502,
      firstAyahSnippet = "حم * تَنزِيلُ الْكِتَابِ مِنَ اللَّهِ الْعَزِيزِ الْحَكِيمِ",
      firstHizbNumber = 51,
      secondHizbNumber = 52,
      surahs = listOf(
        SurahInJuzRange(46, "الأحقاف", 1, 35, 502),
        SurahInJuzRange(47, "محمد", 1, 38, 507),
        SurahInJuzRange(48, "الفتح", 1, 29, 511),
        SurahInJuzRange(49, "الحجرات", 1, 18, 515),
        SurahInJuzRange(50, "ق", 1, 45, 518),
        SurahInJuzRange(51, "الذاريات", 1, 30, 520)
      )
    ),
    JuzDefinition(
      number = 27,
      name = "الجزء السابع والعشرون",
      openingPhrase = "قَالَ فَمَا خَطْبُكُمْ",
      startSurahNumber = 51,
      startSurahName = "الذاريات",
      startAyahNumber = 31,
      startPageNumber = 522,
      firstAyahSnippet = "قَالَ فَمَا خَطْبُكُمْ أَيُّهَا الْمُرْسَلُونَ",
      firstHizbNumber = 53,
      secondHizbNumber = 54,
      surahs = listOf(
        SurahInJuzRange(51, "الذاريات", 31, 60, 522),
        SurahInJuzRange(52, "الطور", 1, 49, 523),
        SurahInJuzRange(53, "النجم", 1, 62, 526),
        SurahInJuzRange(54, "القمر", 1, 55, 528),
        SurahInJuzRange(55, "الرحمن", 1, 78, 531),
        SurahInJuzRange(56, "الواقعة", 1, 96, 534),
        SurahInJuzRange(57, "الحديد", 1, 29, 537)
      )
    ),
    JuzDefinition(
      number = 28,
      name = "الجزء الثامن والعشرون",
      openingPhrase = "قَدْ سَمِعَ اللَّهُ",
      startSurahNumber = 58,
      startSurahName = "المجادلة",
      startAyahNumber = 1,
      startPageNumber = 542,
      firstAyahSnippet = "قَدْ سَمِعَ اللَّهُ قَوْلَ الَّتِي تُجَادِلُكَ فِي زَوْجِهَا",
      firstHizbNumber = 55,
      secondHizbNumber = 56,
      surahs = listOf(
        SurahInJuzRange(58, "المجادلة", 1, 22, 542),
        SurahInJuzRange(59, "الحشر", 1, 24, 545),
        SurahInJuzRange(60, "الممتحنة", 1, 13, 549),
        SurahInJuzRange(61, "الصف", 1, 14, 551),
        SurahInJuzRange(62, "الجمعة", 1, 11, 553),
        SurahInJuzRange(63, "المنافقون", 1, 11, 554),
        SurahInJuzRange(64, "التغابن", 1, 18, 556),
        SurahInJuzRange(65, "الطلاق", 1, 12, 558),
        SurahInJuzRange(66, "التحريم", 1, 12, 560)
      )
    ),
    JuzDefinition(
      number = 29,
      name = "الجزء التاسع والعشرون",
      openingPhrase = "تَبَارَكَ الَّذِي",
      startSurahNumber = 67,
      startSurahName = "الملك",
      startAyahNumber = 1,
      startPageNumber = 562,
      firstAyahSnippet = "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
      firstHizbNumber = 57,
      secondHizbNumber = 58,
      surahs = listOf(
        SurahInJuzRange(67, "الملك", 1, 30, 562),
        SurahInJuzRange(68, "القلم", 1, 52, 564),
        SurahInJuzRange(69, "الحاقة", 1, 52, 566),
        SurahInJuzRange(70, "المعارج", 1, 44, 568),
        SurahInJuzRange(71, "نوح", 1, 28, 570),
        SurahInJuzRange(72, "الجن", 1, 28, 572),
        SurahInJuzRange(73, "المزمل", 1, 20, 574),
        SurahInJuzRange(74, "المدثر", 1, 56, 575),
        SurahInJuzRange(75, "القيامة", 1, 40, 577),
        SurahInJuzRange(76, "الإنسان", 1, 31, 578),
        SurahInJuzRange(77, "المرسلات", 1, 50, 580)
      )
    ),
    JuzDefinition(
      number = 30,
      name = "الجزء الثلاثون",
      openingPhrase = "عَمَّ يَتَسَاءَلُونَ",
      startSurahNumber = 78,
      startSurahName = "النبأ",
      startAyahNumber = 1,
      startPageNumber = 582,
      firstAyahSnippet = "عَمَّ يَتَسَاءَلُونَ * عَنِ النَّبَإِ الْعَظِيمِ",
      firstHizbNumber = 59,
      secondHizbNumber = 60,
      surahs = (78..114).map { num ->
        val s = QuranRepository.surahsList.firstOrNull { it.number == num }
        SurahInJuzRange(
          surahNumber = num,
          surahName = s?.nameArabic ?: "",
          startAyah = 1,
          endAyah = s?.numberOfAyahs ?: 1,
          startPage = s?.pageNumber ?: 582
        )
      }
    )
  )

  fun getJuz(number: Int): JuzDefinition? {
    return JUZ_LIST.find { it.number == number }
  }

  fun getHizb(number: Int): HizbDefinition? {
    return HIZB_LIST.find { it.number == number }
  }

  fun getHizbForAyah(surahNumber: Int, ayahNumber: Int): Int {
    for (i in HIZB_LIST.indices.reversed()) {
      val hizb = HIZB_LIST[i]
      if (surahNumber > hizb.startSurahNumber ||
        (surahNumber == hizb.startSurahNumber && ayahNumber >= hizb.startAyahNumber)) {
        return hizb.number
      }
    }
    return 1
  }

  fun getJuzForAyah(surahNumber: Int, ayahNumber: Int): Int {
    val hizb = getHizbForAyah(surahNumber, ayahNumber)
    return ((hizb - 1) / 2) + 1
  }
}
