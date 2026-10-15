package com.example.data.local

/**
 * بيانات متكاملة لجميع سور القرآن الكريم الـ 114
 * مخزنة بصيغة متوافقة مع Room Database
 * تشتمل على: رقم السورة، اسمها بالعربي والإنجليزي، مكان نزولها (مكية/مدنية)،
 * عدد آياتها، رقم صفحة المصحف، ومطلع الآيات الكامل بدون نقصان.
 */
object QuranSurahMetadata {

  val allSurahEntities: List<SurahEntity> = listOf(
    SurahEntity(
      number = 1,
      nameArabic = "الفاتحة",
      nameEnglish = "Al-Fatihah",
      englishTranslation = "The Opening",
      revelationType = "مكية",
      totalVerses = 7,
      startPage = 1,
      openingAyah = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۝ الرَّحْمَٰنِ الرَّحِيمِ ۝ مَالِكِ يَوْمِ الدِّينِ"
    ),
    SurahEntity(
      number = 2,
      nameArabic = "البقرة",
      nameEnglish = "Al-Baqarah",
      englishTranslation = "The Cow",
      revelationType = "مدنية",
      totalVerses = 286,
      startPage = 2,
      openingAyah = "الـم ۝ ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ ۝ الَّذِينَ يُؤْمِنُونَ بِالْغَيْبِ وَيُقِيمُونَ الصَّلَاةَ وَمِمَّا رَزَقْنَاهُمْ يُنفِقُونَ"
    ),
    SurahEntity(
      number = 3,
      nameArabic = "آل عمران",
      nameEnglish = "Ali 'Imran",
      englishTranslation = "Family of Imran",
      revelationType = "مدنية",
      totalVerses = 200,
      startPage = 50,
      openingAyah = "الـم ۝ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۝ نَزَّلَ عَلَيْكَ الْكِتَابَ بِالْحَقِّ مُصَدِّقًا لِّمَا بَيْنَ يَدَيْهِ"
    ),
    SurahEntity(
      number = 4,
      nameArabic = "النساء",
      nameEnglish = "An-Nisa",
      englishTranslation = "The Women",
      revelationType = "مدنية",
      totalVerses = 176,
      startPage = 77,
      openingAyah = "يَا أَيُّهَا النَّاسُ اتَّقُوا رَبَّكُمُ الَّذِي خَلَقَكُم مِّن نَّفْسٍ وَاحِدَةٍ وَخَلَقَ مِنْهَا زَوْجَهَا وَبَثَّ مِنْهُمَا رِجَالًا كَثِيرًا وَنِسَاءً"
    ),
    SurahEntity(
      number = 5,
      nameArabic = "المائدة",
      nameEnglish = "Al-Ma'idah",
      englishTranslation = "The Table Spread",
      revelationType = "مدنية",
      totalVerses = 120,
      startPage = 106,
      openingAyah = "يَا أَيُّهَا الَّذِينَ آمَنُوا أَوْفُوا بِالْعُقُودِ ۚ أُحِلَّتْ لَكُم بَهِيمَةُ الْأَنْعَامِ إِلَّا مَا يُتْلَىٰ عَلَيْكُمْ غَيْرَ مُحِلِّي الصَّيْدِ وَأَنتُمْ حُرُمٌ"
    ),
    SurahEntity(
      number = 6,
      nameArabic = "الأنعام",
      nameEnglish = "Al-An'am",
      englishTranslation = "The Cattle",
      revelationType = "مكية",
      totalVerses = 165,
      startPage = 128,
      openingAyah = "الْحَمْدُ لِلَّهِ الَّذِي خَلَقَ السَّمَاوَاتِ وَالْأَرْضَ وَجَعَلَ الظُّلُمَاتِ وَالنُّورَ ۖ ثُمَّ الَّذِينَ كَفَرُوا بِرَبِّهِمْ يَعْدِلُونَ"
    ),
    SurahEntity(
      number = 7,
      nameArabic = "الأعراف",
      nameEnglish = "Al-A'raf",
      englishTranslation = "The Heights",
      revelationType = "مكية",
      totalVerses = 206,
      startPage = 151,
      openingAyah = "المص ۝ كِتَابٌ أُنزِلَ إِلَيْكَ فَلَا يَكُن فِي صَدْرِكَ حَرَجٌ مِّنْهُ لِتُنذِرَ بِهِ وَذِكْرَىٰ لِلْمُؤْمِنِينَ ۝ اتَّبِعُوا مَا أُنزِلَ إِلَيْكُم مِّن رَّبِّكُمْ"
    ),
    SurahEntity(
      number = 8,
      nameArabic = "الأنفال",
      nameEnglish = "Al-Anfal",
      englishTranslation = "The Spoils of War",
      revelationType = "مدنية",
      totalVerses = 75,
      startPage = 177,
      openingAyah = "يَسْأَلُونَكَ عَنِ الْأَنفَالِ ۖ قُلِ الْأَنفَالُ لِلَّهِ وَالرَّسُولِ ۖ فَاتَّقُوا اللَّهَ وَأَصْلِحُوا ذَاتَ بَيْنِكُمْ ۖ وَأَطِيعُوا اللَّهَ وَرَسُولَهُ"
    ),
    SurahEntity(
      number = 9,
      nameArabic = "التوبة",
      nameEnglish = "At-Tawbah",
      englishTranslation = "The Repentance",
      revelationType = "مدنية",
      totalVerses = 129,
      startPage = 187,
      openingAyah = "بَرَاءَةٌ مِّنَ اللَّهِ وَرَسُولِهِ إِلَى الَّذِينَ عَاهَدتُّم مِّنَ الْمُشْرِكِينَ ۝ فَسِيحُوا فِي الْأَرْضِ أَرْبَعَةَ أَشْهُرٍ وَاعْلَمُوا أَنَّكُمْ غَيْرُ مُعْجِزِي اللَّهِ"
    ),
    SurahEntity(
      number = 10,
      nameArabic = "يونس",
      nameEnglish = "Yunus",
      englishTranslation = "Jonah",
      revelationType = "مكية",
      totalVerses = 109,
      startPage = 208,
      openingAyah = "الر ۚ تِلْكَ آيَاتُ الْكِتَابِ الْحَكِيمِ ۝ أَكَانَ لِلنَّاسِ عَجَبًا أَنْ أَوْحَيْنَا إِلَىٰ رَجُلٍ مِّنْهُمْ أَنْ أَنذِرِ النَّاسَ وَبَشِّرِ الَّذِينَ آمَنُوا"
    ),
    SurahEntity(
      number = 11,
      nameArabic = "هود",
      nameEnglish = "Hud",
      englishTranslation = "Hud",
      revelationType = "مكية",
      totalVerses = 123,
      startPage = 221,
      openingAyah = "الر ۚ كِتَابٌ أُحْكِمَتْ آيَاتُهُ ثُمَّ فُصِّلَتْ مِن لَّدُنْ حَكِيمٍ خَبِيرٍ ۝ أَلَّا تَعْبُدُوا إِلَّا اللَّهَ ۚ إِنَّنِي لَكُم مِّنْهُ نَذِيرٌ وَبَشِيرٌ"
    ),
    SurahEntity(
      number = 12,
      nameArabic = "يوسف",
      nameEnglish = "Yusuf",
      englishTranslation = "Joseph",
      revelationType = "مكية",
      totalVerses = 111,
      startPage = 235,
      openingAyah = "الر ۚ تِلْكَ آيَاتُ الْكِتَابِ الْمُبِينِ ۝ إِنَّا أَنزَلْنَاهُ قُرْآنًا عَرَبِيًّا لَّعَلَّكُمْ تَعْقِلُونَ ۝ نَحْنُ نَقُصُّ عَلَيْكَ أَحْسَنَ الْقَصَصِ"
    ),
    SurahEntity(
      number = 13,
      nameArabic = "الرعد",
      nameEnglish = "Ar-Ra'd",
      englishTranslation = "The Thunder",
      revelationType = "مدنية",
      totalVerses = 43,
      startPage = 249,
      openingAyah = "المر ۚ تِلْكَ آيَاتُ الْكِتَابِ ۗ وَالَّذِي أُنزِلَ إِلَيْكَ مِن رَّبِّكَ الْحَقُّ وَلَٰكِنَّ أَكْثَرَ النَّاسِ لَا يُؤْمِنُونَ ۝ اللَّهُ الَّذِي رَفَعَ السَّمَاوَاتِ"
    ),
    SurahEntity(
      number = 14,
      nameArabic = "إبراهيم",
      nameEnglish = "Ibrahim",
      englishTranslation = "Abraham",
      revelationType = "مكية",
      totalVerses = 52,
      startPage = 255,
      openingAyah = "الر ۚ كِتَابٌ أَنزَلْنَاهُ إِلَيْكَ لِتُخْرِجَ النَّاسَ مِنَ الظُّلُمَاتِ إِلَى النُّورِ بِإِذْنِ رَبِّهِمْ إِلَىٰ صِرَاطِ الْعَزِيزِ الْحَمِيدِ"
    ),
    SurahEntity(
      number = 15,
      nameArabic = "الحجر",
      nameEnglish = "Al-Hijr",
      englishTranslation = "The Rocky Tract",
      revelationType = "مكية",
      totalVerses = 99,
      startPage = 262,
      openingAyah = "الر ۚ تِلْكَ آيَاتُ الْكِتَابِ وَقُرْآنٍ مُّبِينٍ ۝ رُّبَمَا يَوَدُّ الَّذِينَ كَفَرُوا لَوْ كَانُوا مُسْلِمِينَ ۝ ذَرْهُمْ يَأْكُلُوا وَيَتَمَتَّعُوا"
    ),
    SurahEntity(
      number = 16,
      nameArabic = "النحل",
      nameEnglish = "An-Nahl",
      englishTranslation = "The Bee",
      revelationType = "مكية",
      totalVerses = 128,
      startPage = 267,
      openingAyah = "أَتَىٰ أَمْرُ اللَّهِ فَلَا تَسْتَعْجِلُوهُ ۚ سُبْحَانَهُ وَتَعَالَىٰ عَمَّا يُشْرِكُونَ ۝ يُنَزِّلُ الْمَلَائِكَةَ بِالرُّوحِ مِنْ أَمْرِهِ عَلَىٰ مَن يَشَاءُ"
    ),
    SurahEntity(
      number = 17,
      nameArabic = "الإسراء",
      nameEnglish = "Al-Isra",
      englishTranslation = "The Night Journey",
      revelationType = "مكية",
      totalVerses = 111,
      startPage = 282,
      openingAyah = "سُبْحَانَ الَّذِي أَسْرَىٰ بِعَبْدِهِ لَيْلًا مِّنَ الْمَسْجِدِ الْحَرَامِ إِلَى الْمَسْجِدِ الْأَقْصَى الَّذِي بَارَكْنَا حَوْلَهُ لِنُرِيَهُ مِنْ آيَاتِنَا"
    ),
    SurahEntity(
      number = 18,
      nameArabic = "الكهف",
      nameEnglish = "Al-Kahf",
      englishTranslation = "The Cave",
      revelationType = "مكية",
      totalVerses = 110,
      startPage = 293,
      openingAyah = "الْحَمْدُ لِلَّهِ الَّذِي أَنزَلَ عَلَىٰ عَبْدِهِ الْكِتَابَ وَلَمْ يَجْعَل لَّهُ عِوَجًا ۜ ۝ قَيِّمًا لِّيُنذِرَ بَأْسًا شَدِيدًا مِّن لَّدُنْهُ وَيُبَشِّرَ الْمُؤْمِنِينَ"
    ),
    SurahEntity(
      number = 19,
      nameArabic = "مريم",
      nameEnglish = "Maryam",
      englishTranslation = "Mary",
      revelationType = "مكية",
      totalVerses = 98,
      startPage = 305,
      openingAyah = "كهيعص ۝ ذِكْرُ رَحْمَتِ رَبِّكَ عَبْدَهُ زَكَرِيَّا ۝ إِذْ نَادَىٰ رَبَّهُ نِدَاءً خَفِيًّا ۝ قَالَ رَبِّ إِنِّي وَهَنَ الْعَظْمُ مِنِّي"
    ),
    SurahEntity(
      number = 20,
      nameArabic = "طه",
      nameEnglish = "Taha",
      englishTranslation = "Ta-Ha",
      revelationType = "مكية",
      totalVerses = 135,
      startPage = 312,
      openingAyah = "طه ۝ مَا أَنزَلْنَا عَلَيْكَ الْقُرْآنَ لِتَشْقَىٰ ۝ إِلَّا تَذْكِرَةً لِّمَن يَخْشَىٰ ۝ تَنزِيلًا مِّمَّنْ خَلَقَ الْأَرْضَ وَالسَّمَاوَاتِ الْعُلَى"
    ),
    SurahEntity(
      number = 21,
      nameArabic = "الأنبياء",
      nameEnglish = "Al-Anbiya",
      englishTranslation = "The Prophets",
      revelationType = "مكية",
      totalVerses = 112,
      startPage = 322,
      openingAyah = "اقْتَرَبَ لِلنَّاسِ حِسَابُهُمْ وَهُمْ فِي غَفْلَةٍ مُّعْرِضُونَ ۝ مَا يَأْتِيهِم مِّن ذِكْرٍ مِّن رَّبِّهِم مُّحْدَثٍ إِلَّا اسْتَمَعُوهُ وَهُمْ يَلْعَبُونَ"
    ),
    SurahEntity(
      number = 22,
      nameArabic = "الحج",
      nameEnglish = "Al-Hajj",
      englishTranslation = "The Pilgrimage",
      revelationType = "مدنية",
      totalVerses = 78,
      startPage = 332,
      openingAyah = "يَا أَيُّهَا النَّاسُ اتَّقُوا رَبَّكُمْ ۚ إِنَّ زَلْزَلَةَ السَّاعَةِ شَيْءٌ عَظِيمٌ ۝ يَوْمَ تَرَوْنَهَا تَذْهَلُ كُلُّ مُرْضِعَةٍ عَمَّا أَرْضَعَتْ"
    ),
    SurahEntity(
      number = 23,
      nameArabic = "المؤمنون",
      nameEnglish = "Al-Mu'minun",
      englishTranslation = "The Believers",
      revelationType = "مكية",
      totalVerses = 118,
      startPage = 342,
      openingAyah = "قَدْ أَفْلَحَ الْمُؤْمِنُونَ ۝ الَّذِينَ هُمْ فِي صَلَاتِهِمْ خَاشِعُونَ ۝ وَالَّذِينَ هُمْ عَنِ اللَّغْوِ مُعْرِضُونَ ۝ وَالَّذِينَ هُمْ لِلزَّكَاةِ فَاعِلُونَ"
    ),
    SurahEntity(
      number = 24,
      nameArabic = "النور",
      nameEnglish = "An-Nur",
      englishTranslation = "The Light",
      revelationType = "مدنية",
      totalVerses = 64,
      startPage = 350,
      openingAyah = "سُورَةٌ أَنزَلْنَاهَا وَفَرَضْنَاهَا وَأَنزَلْنَا فِيهَا آيَاتٍ بَيِّنَاتٍ لَّعَلَّكُمْ تَذَكَّرُونَ ۝ الزَّانِيَةُ وَالزَّانِي فَاجْلِدُوا كُلَّ وَاحِدٍ مِّنْهُمَا"
    ),
    SurahEntity(
      number = 25,
      nameArabic = "الفرقان",
      nameEnglish = "Al-Furqan",
      englishTranslation = "The Criterion",
      revelationType = "مكية",
      totalVerses = 77,
      startPage = 359,
      openingAyah = "تَبَارَكَ الَّذِي نَزَّلَ الْفُرْقَانَ عَلَىٰ عَبْدِهِ لِيَكُونَ لِلْعَالَمِينَ نَذِيرًا ۝ الَّذِي لَهُ مُلْكُ السَّمَاوَاتِ وَالْأَرْضِ وَلَمْ يَتَّخِذْ وَلَدًا"
    ),
    SurahEntity(
      number = 26,
      nameArabic = "الشعراء",
      nameEnglish = "Ash-Shu'ara",
      englishTranslation = "The Poets",
      revelationType = "مكية",
      totalVerses = 227,
      startPage = 367,
      openingAyah = "طسم ۝ تِلْكَ آيَاتُ الْكِتَابِ الْمُبِينِ ۝ لَعَلَّكَ بَاخِعٌ نَّفْسَكَ أَلَّا يَكُونُوا مُؤْمِنِينَ ۝ إِن نَّشَأْ نُنَزِّلْ عَلَيْهِم مِّنَ السَّمَاءِ آيَةً"
    ),
    SurahEntity(
      number = 27,
      nameArabic = "النمل",
      nameEnglish = "An-Naml",
      englishTranslation = "The Ant",
      revelationType = "مكية",
      totalVerses = 93,
      startPage = 377,
      openingAyah = "طس ۚ تِلْكَ آيَاتُ الْقُرْآنِ وَكِتَابٍ مُّبِينٍ ۝ هُدًى وَبُشْرَىٰ لِلْمُؤْمِنِينَ ۝ الَّذِينَ يُقِيمُونَ الصَّلَاةَ وَيُؤْتُونَ الزَّكَاةَ"
    ),
    SurahEntity(
      number = 28,
      nameArabic = "القصص",
      nameEnglish = "Al-Qasas",
      englishTranslation = "The Stories",
      revelationType = "مكية",
      totalVerses = 88,
      startPage = 385,
      openingAyah = "طسم ۝ تِلْكَ آيَاتُ الْكِتَابِ الْمُبِينِ ۝ نَتْلُو عَلَيْكَ مِن نَّبَإِ مُوسَىٰ وَفِرْعَوْنَ بِالْحَقِّ لِقَوْمٍ يُؤْمِنُونَ ۝ إِنَّ فِرْعَوْنَ عَلَا فِي الْأَرْضِ"
    ),
    SurahEntity(
      number = 29,
      nameArabic = "العنكبوت",
      nameEnglish = "Al-'Ankabut",
      englishTranslation = "The Spider",
      revelationType = "مكية",
      totalVerses = 69,
      startPage = 396,
      openingAyah = "الم ۝ أَحَسِبَ النَّاسُ أَن يُتْرَكُوا أَن يَقُولُوا آمَنَّا وَهُمْ لَا يُفْتَنُونَ ۝ وَلَقَدْ فَتَنَّا الَّذِينَ مِن قَبْلِهِمْ ۖ فَلَيَعْلَمَنَّ اللَّهُ الَّذِينَ صَدَقُوا"
    ),
    SurahEntity(
      number = 30,
      nameArabic = "الروم",
      nameEnglish = "Ar-Rum",
      englishTranslation = "The Romans",
      revelationType = "مكية",
      totalVerses = 60,
      startPage = 404,
      openingAyah = "الم ۝ غُلِبَتِ الرُّومُ ۝ فِي أَدْنَى الْأَرْضِ وَهُم مِّن بَعْدِ غَلَبِهِمْ سَيَغْلِبُونَ ۝ فِي بِضْعِ سِنِينَ ۗ لِلَّهِ الْأَمْرُ مِن قَبْلُ وَمِن بَعْدُ"
    ),
    SurahEntity(
      number = 31,
      nameArabic = "لقمان",
      nameEnglish = "Luqman",
      englishTranslation = "Luqman",
      revelationType = "مكية",
      totalVerses = 34,
      startPage = 411,
      openingAyah = "الم ۝ تِلْكَ آيَاتُ الْكِتَابِ الْحَكِيمِ ۝ هُدًى وَرَحْمَةً لِّلْمُحْسِنِينَ ۝ الَّذِينَ يُقِيمُونَ الصَّلَاةَ وَيُؤْتُونَ الزَّكَاةَ وَهُم بِالْآخِرَةِ هُمْ يُوقِنُونَ"
    ),
    SurahEntity(
      number = 32,
      nameArabic = "السجدة",
      nameEnglish = "As-Sajdah",
      englishTranslation = "The Prostration",
      revelationType = "مكية",
      totalVerses = 30,
      startPage = 415,
      openingAyah = "الم ۝ تَنزِيلُ الْكِتَابِ لَا رَيْبَ فِيهِ مِن رَّبِّ الْعَالَمِينَ ۝ أَمْ يَقُولُونَ افْتَرَاهُ ۚ بَلْ هُوَ الْحَقُّ مِن رَّبِّكَ لِتُنذِرَ قَوْمًا"
    ),
    SurahEntity(
      number = 33,
      nameArabic = "الأحزاب",
      nameEnglish = "Al-Ahzab",
      englishTranslation = "The Combined Forces",
      revelationType = "مدنية",
      totalVerses = 73,
      startPage = 418,
      openingAyah = "يَا أَيُّهَا النَّبِيُّ اتَّقِ اللَّهَ وَلَا تُطِعِ الْكَافِرِينَ وَالْمُنَافِقِينَ ۗ إِنَّ اللَّهَ كَانَ عَلِيمًا حَكِيمًا ۝ وَاتَّبِعْ مَا يُوحَىٰ إِلَيْكَ مِن رَّبِّكَ"
    ),
    SurahEntity(
      number = 34,
      nameArabic = "سبأ",
      nameEnglish = "Saba",
      englishTranslation = "Sheba",
      revelationType = "مكية",
      totalVerses = 54,
      startPage = 428,
      openingAyah = "الْحَمْدُ لِلَّهِ الَّذِي لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ وَلَهُ الْحَمْدُ فِي الْآخِرَةِ ۚ وَهُوَ الْحَكِيمُ الْخَبِيرُ ۝ يَعْلَمُ مَا يَلِجُ فِي الْأَرْضِ"
    ),
    SurahEntity(
      number = 35,
      nameArabic = "فاطر",
      nameEnglish = "Fatir",
      englishTranslation = "Originator",
      revelationType = "مكية",
      totalVerses = 45,
      startPage = 434,
      openingAyah = "الْحَمْدُ لِلَّهِ فَاطِرِ السَّمَاوَاتِ وَالْأَرْضِ جَاعِلِ الْمَلَائِكَةِ رُسُلًا أُولِي أَجْنِحَةٍ مَّثْنَىٰ وَثُلَاثَ وَرُبَاعَ ۚ يَزِيدُ فِي الْخَلْقِ مَا يَشَاءُ"
    ),
    SurahEntity(
      number = 36,
      nameArabic = "يس",
      nameEnglish = "Ya-Sin",
      englishTranslation = "Ya-Sin",
      revelationType = "مكية",
      totalVerses = 83,
      startPage = 440,
      openingAyah = "يس ۝ وَالْقُرْآنِ الْحَكِيمِ ۝ إِنَّكَ لَمِنَ الْمُرْسَلِينَ ۝ عَلَىٰ صِرَاطٍ مُّسْتَقِيمٍ ۝ تَنزِيلَ الْعَزِيزِ الرَّحِيمِ ۝ لِتُنذِرَ قَوْمًا مَّا أُنذِرَ آبَاؤُهُمْ"
    ),
    SurahEntity(
      number = 37,
      nameArabic = "الصافات",
      nameEnglish = "As-Saffat",
      englishTranslation = "Those who set the Ranks",
      revelationType = "مكية",
      totalVerses = 182,
      startPage = 446,
      openingAyah = "وَالصَّافَّاتِ صَفًّا ۝ فَالزَّاجِرَاتِ زَجْرًا ۝ فَالتَّالِيَاتِ ذِكْرًا ۝ إِنَّ إِلَٰهَكُمْ لَوَاحِدٌ ۝ رَّبُّ السَّمَاوَاتِ وَالْأَرْضِ وَمَا بَيْنَهُمَا"
    ),
    SurahEntity(
      number = 38,
      nameArabic = "ص",
      nameEnglish = "Sad",
      englishTranslation = "The Letter Sad",
      revelationType = "مكية",
      totalVerses = 88,
      startPage = 453,
      openingAyah = "ص ۚ وَالْقُرْآنِ ذِي الذِّكْرِ ۝ بَلِ الَّذِينَ كَفَرُوا فِي عِزَّةٍ وَشِقَاقٍ ۝ كَمْ أَهْلَكْنَا مِن قَبْلِهِم مِّن قَرْنٍ فَنَادَوا وَّلَاتَ حِينَ مَنَاصٍ"
    ),
    SurahEntity(
      number = 39,
      nameArabic = "الزمر",
      nameEnglish = "Az-Zumar",
      englishTranslation = "The Troops",
      revelationType = "مكية",
      totalVerses = 75,
      startPage = 458,
      openingAyah = "تَنزِيلُ الْكِتَابِ مِنَ اللَّهِ الْعَزِيزِ الْحَكِيمِ ۝ إِنَّا أَنزَلْنَا إِلَيْكَ الْكِتَابَ بِالْحَقِّ فَاعْبُدِ اللَّهَ مُخْلِصًا لَّهُ الدِّينَ ۝ أَلَا لِلَّهِ الدِّينُ الْخَالِصُ"
    ),
    SurahEntity(
      number = 40,
      nameArabic = "غافر",
      nameEnglish = "Ghafir",
      englishTranslation = "The Forgiver",
      revelationType = "مكية",
      totalVerses = 85,
      startPage = 467,
      openingAyah = "حم ۝ تَنزِيلُ الْكِتَابِ مِنَ اللَّهِ الْعَزِيزِ الْعَلِيمِ ۝ غَافِرِ الذَّنبِ وَقَابِلِ التَّوْبِ شَدِيدِ الْعِقَابِ ذِي الطَّوْلِ ۖ لَا إِلَٰهَ إِلَّا هُوَ"
    ),
    SurahEntity(
      number = 41,
      nameArabic = "فصلت",
      nameEnglish = "Fussilat",
      englishTranslation = "Explained in Detail",
      revelationType = "مكية",
      totalVerses = 54,
      startPage = 477,
      openingAyah = "حم ۝ تَنزِيلٌ مِّنَ الرَّحْمَٰنِ الرَّحِيمِ ۝ كِتَابٌ فُصِّلَتْ آيَاتُهُ قُرْآنًا عَرَبِيًّا لِّقَوْمٍ يَعْلَمُونَ ۝ بَشِيرًا وَنَذِيرًا فَأَعْرَضَ أَكْثَرُهُمْ"
    ),
    SurahEntity(
      number = 42,
      nameArabic = "الشورى",
      nameEnglish = "Ash-Shura",
      englishTranslation = "The Consultation",
      revelationType = "مكية",
      totalVerses = 53,
      startPage = 483,
      openingAyah = "حم ۝ عسق ۝ كَذَٰلِكَ يُوحِي إِلَيْكَ وَإِلَى الَّذِينَ مِن قَبْلِكَ اللَّهُ الْعَزِيزُ الْحَكِيمُ ۝ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ"
    ),
    SurahEntity(
      number = 43,
      nameArabic = "الزخرف",
      nameEnglish = "Az-Zukhruf",
      englishTranslation = "The Ornaments of Gold",
      revelationType = "مكية",
      totalVerses = 89,
      startPage = 489,
      openingAyah = "حم ۝ وَالْكِتَابِ الْمُبِينِ ۝ إِنَّا جَعَلْنَاهُ قُرْآنًا عَرَبِيًّا لَّعَلَّكُمْ تَعْقِلُونَ ۝ وَإِنَّهُ فِي أُمِّ الْكِتَابِ لَدَيْنَا لَعَلِيٌّ حَكِيمٌ"
    ),
    SurahEntity(
      number = 44,
      nameArabic = "الدخان",
      nameEnglish = "Ad-Dukhan",
      englishTranslation = "The Smoke",
      revelationType = "مكية",
      totalVerses = 59,
      startPage = 496,
      openingAyah = "حم ۝ وَالْكِتَابِ الْمُبِينِ ۝ إِنَّا أَنزَلْنَاهُ فِي لَيْلَةٍ مُّبَارَكَةٍ ۚ إِنَّا كُنَّا مُنذِرِينَ ۝ فِيهَا يُفْرَقُ كُلُّ أَمْرٍ حَكِيمٍ ۝ أَمْرًا مِّنْ عِندِنَا"
    ),
    SurahEntity(
      number = 45,
      nameArabic = "الجاثية",
      nameEnglish = "Al-Jathiyah",
      englishTranslation = "The Crouching",
      revelationType = "مكية",
      totalVerses = 37,
      startPage = 499,
      openingAyah = "حم ۝ تَنزِيلُ الْكِتَابِ مِنَ اللَّهِ الْعَزِيزِ الْحَكِيمِ ۝ إِنَّ فِي السَّمَاوَاتِ وَالْأَرْضِ لَآيَاتٍ لِّلْمُؤْمِنِينَ ۝ وَفِي خَلْقِكُمْ وَمَا يَبُثُّ مِن دَابَّةٍ"
    ),
    SurahEntity(
      number = 46,
      nameArabic = "الأحقاف",
      nameEnglish = "Al-Ahqaf",
      englishTranslation = "The Wind-Curved Sandhills",
      revelationType = "مكية",
      totalVerses = 35,
      startPage = 502,
      openingAyah = "حم ۝ تَنزِيلُ الْكِتَابِ مِنَ اللَّهِ الْعَزِيزِ الْحَكِيمِ ۝ مَا خَلَقْنَا السَّمَاوَاتِ وَالْأَرْضَ وَمَا بَيْنَهُمَا إِلَّا بِالْحَقِّ وَأَجَلٍ مُّسَمًّى"
    ),
    SurahEntity(
      number = 47,
      nameArabic = "محمد",
      nameEnglish = "Muhammad",
      englishTranslation = "Muhammad",
      revelationType = "مدنية",
      totalVerses = 38,
      startPage = 507,
      openingAyah = "الَّذِينَ كَفَرُوا وَصَدُّوا عَن سَبِيلِ اللَّهِ أَضَلَّ أَعْمَالَهُمْ ۝ وَالَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَآمَنُوا بِمَا نُزِّلَ عَلَىٰ مُحَمَّدٍ"
    ),
    SurahEntity(
      number = 48,
      nameArabic = "الفتح",
      nameEnglish = "Al-Fath",
      englishTranslation = "The Victory",
      revelationType = "مدنية",
      totalVerses = 29,
      startPage = 511,
      openingAyah = "إِنَّا فَتَحْنَا لَكَ فَتْحًا مُّبِينًا ۝ لِّيَغْفِرَ لَكَ اللَّهُ مَا تَقَدَّمَ مِن ذَنبِكَ وَمَا تَأَخَّرَ وَيُتِمَّ نِعْمَتَهُ عَلَيْكَ وَيَهْدِيَكَ صِرَاطًا مُّسْتَقِيمًا"
    ),
    SurahEntity(
      number = 49,
      nameArabic = "الحجرات",
      nameEnglish = "Al-Hujurat",
      englishTranslation = "The Rooms",
      revelationType = "مدنية",
      totalVerses = 18,
      startPage = 515,
      openingAyah = "يَا أَيُّهَا الَّذِينَ آمَنُوا لَا تُقَدِّمُوا بَيْنَ يَدَيِ اللَّهِ وَرَسُولِهِ ۖ وَاتَّقُوا اللَّهَ ۚ إِنَّ اللَّهَ سَمِيعٌ عَلِيمٌ ۝ يَا أَيُّهَا الَّذِينَ آمَنُوا لَا تَرْفَعُوا أَصْوَاتَكُمْ"
    ),
    SurahEntity(
      number = 50,
      nameArabic = "ق",
      nameEnglish = "Qaf",
      englishTranslation = "The Letter Qaf",
      revelationType = "مكية",
      totalVerses = 45,
      startPage = 518,
      openingAyah = "ق ۚ وَالْقُرْآنِ الْمَجِيدِ ۝ بَلْ عَجِبُوا أَن جَاءَهُم مُّنذِرٌ مِّنْهُمْ فَقَالَ الْكَافِرُونَ هَٰذَا شَيْءٌ عَجِيبٌ ۝ أَإِذَا مِتْنَا وَكُنَّا تُرَابًا"
    ),
    SurahEntity(
      number = 51,
      nameArabic = "الذاريات",
      nameEnglish = "Adh-Dhariyat",
      englishTranslation = "The Winnowing Winds",
      revelationType = "مكية",
      totalVerses = 60,
      startPage = 520,
      openingAyah = "وَالذَّارِيَاتِ ذَرْوًا ۝ فَالْحَامِلَاتِ وِقْرًا ۝ فَالْجَارِيَاتِ يُسْرًا ۝ فَالْمُقَسِّمَاتِ أَمْرًا ۝ إِنَّمَا تُوعَدُونَ لَصَادِقٌ ۝ وَإِنَّ الدِّينَ لَوَاقِعٌ"
    ),
    SurahEntity(
      number = 52,
      nameArabic = "الطور",
      nameEnglish = "At-Tur",
      englishTranslation = "The Mount",
      revelationType = "مكية",
      totalVerses = 49,
      startPage = 523,
      openingAyah = "وَالطُّورِ ۝ وَكِتَابٍ مَّسْطُورٍ ۝ فِي رَقٍّ مَّنشُورٍ ۝ وَالْبَيْتِ الْمَعْمُورِ ۝ وَالسَّقْفِ الْمَرْفُوعِ ۝ وَالْبَحْرِ الْمَسْجُورِ ۝ إِنَّ عَذَابَ رَبِّكَ لَوَاقِعٌ"
    ),
    SurahEntity(
      number = 53,
      nameArabic = "النجم",
      nameEnglish = "An-Najm",
      englishTranslation = "The Star",
      revelationType = "مكية",
      totalVerses = 62,
      startPage = 526,
      openingAyah = "وَالنَّجْمِ إِذَا هَوَىٰ ۝ مَا ضَلَّ صَاحِبُكُمْ وَمَا غَوَىٰ ۝ وَمَا يَنطِقُ عَنِ الْهَوَىٰ ۝ إِنْ هُوَ إِلَّا وَحْيٌ يُوحَىٰ ۝ عَلَّمَهُ شَدِيدُ الْقُوَىٰ"
    ),
    SurahEntity(
      number = 54,
      nameArabic = "القمر",
      nameEnglish = "Al-Qamar",
      englishTranslation = "The Moon",
      revelationType = "مكية",
      totalVerses = 55,
      startPage = 528,
      openingAyah = "اقْتَرَبَتِ السَّاعَةُ وَانشَقَّ الْقَمَرُ ۝ وَإِن يَرَوْا آيَةً يُعْرِضُوا وَيَقُولُوا سِحْرٌ مُّسْتَمِرٌّ ۝ وَكَذَّبُوا وَاتَّبَعُوا أَهْوَاءَهُمْ ۚ وَكُلُّ أَمْرٍ مُّسْتَقِرٌّ"
    ),
    SurahEntity(
      number = 55,
      nameArabic = "الرحمن",
      nameEnglish = "Ar-Rahman",
      englishTranslation = "The Beneficent",
      revelationType = "مدنية",
      totalVerses = 78,
      startPage = 531,
      openingAyah = "الرَّحْمَٰنُ ۝ عَلَّمَ الْقُرْآنَ ۝ خَلَقَ الْإِنسَانَ ۝ عَلَّمَهُ الْبَيَانَ ۝ الشَّمْسُ وَالْقَمَرُ بِحُسْبَانٍ ۝ وَالنَّجْمُ وَالشَّجَرُ يَسْجُدَانِ"
    ),
    SurahEntity(
      number = 56,
      nameArabic = "الواقعة",
      nameEnglish = "Al-Waqi'ah",
      englishTranslation = "The Inevitable",
      revelationType = "مكية",
      totalVerses = 96,
      startPage = 534,
      openingAyah = "إِذَا وَقَعَتِ الْوَاقِعَةُ ۝ لَيْسَ لِوَقْعَتِهَا كَاذِبَةٌ ۝ خَافِضَةٌ رَّافِعَةٌ ۝ إِذَا رُجَّتِ الْأَرْضُ رَجًّا ۝ وَبُسَّتِ الْجِبَالُ بَسًّا ۝ فَكَانَتْ هَبَاءً مُّنبَثًّا"
    ),
    SurahEntity(
      number = 57,
      nameArabic = "الحديد",
      nameEnglish = "Al-Hadid",
      englishTranslation = "The Iron",
      revelationType = "مدنية",
      totalVerses = 29,
      startPage = 537,
      openingAyah = "سَبَّحَ لِلَّهِ مَا فِي السَّمَاوَاتِ وَالْأَرْضِ ۖ وَهُوَ الْعَزِيزُ الْحَكِيمُ ۝ لَهُ مُلْكُ السَّمَاوَاتِ وَالْأَرْضِ ۖ يُحْيِي وَيُمِيتُ ۖ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ"
    ),
    SurahEntity(
      number = 58,
      nameArabic = "المجادلة",
      nameEnglish = "Al-Mujadila",
      englishTranslation = "The Pleading Woman",
      revelationType = "مدنية",
      totalVerses = 22,
      startPage = 542,
      openingAyah = "قَدْ سَمِعَ اللَّهُ قَوْلَ الَّتِي تُجَادِلُكَ فِي زَوْجِهَا وَتَشْتَكِي إِلَى اللَّهِ وَاللَّهُ يَسْمَعُ تَحَاوُرَكُمَا ۚ إِنَّ اللَّهَ سَمِيعٌ بَصِيرٌ"
    ),
    SurahEntity(
      number = 59,
      nameArabic = "الحشر",
      nameEnglish = "Al-Hashr",
      englishTranslation = "The Exile",
      revelationType = "مدنية",
      totalVerses = 24,
      startPage = 545,
      openingAyah = "سَبَّحَ لِلَّهِ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۖ وَهُوَ الْعَزِيزُ الْحَكِيمُ ۝ هُوَ الَّذِي أَخْرَجَ الَّذِينَ كَفَرُوا مِنْ أَهْلِ الْكِتَابِ مِن دِيَارِهِمْ"
    ),
    SurahEntity(
      number = 60,
      nameArabic = "الممتحنة",
      nameEnglish = "Al-Mumtahanah",
      englishTranslation = "She that is to be examined",
      revelationType = "مدنية",
      totalVerses = 13,
      startPage = 549,
      openingAyah = "يَا أَيُّهَا الَّذِينَ آمَنُوا لَا تَتَّخِذُوا عَدُوِّي وَعَدُوَّكُمْ أَوْلِيَاءَ تُلْقُونَ إِلَيْهِم بِالْمَوَدَّةِ وَقَدْ كَفَرُوا بِمَا جَاءَكُم مِّنَ الْحَقِّ"
    ),
    SurahEntity(
      number = 61,
      nameArabic = "الصف",
      nameEnglish = "As-Saf",
      englishTranslation = "The Ranks",
      revelationType = "مدنية",
      totalVerses = 14,
      startPage = 551,
      openingAyah = "سَبَّحَ لِلَّهِ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۖ وَهُوَ الْعَزِيزُ الْحَكِيمُ ۝ يَا أَيُّهَا الَّذِينَ آمَنُوا لِمَ تَقُولُونَ مَا لَا تَفْعَلُونَ"
    ),
    SurahEntity(
      number = 62,
      nameArabic = "الجمعة",
      nameEnglish = "Al-Jumu'ah",
      englishTranslation = "The Congregation",
      revelationType = "مدنية",
      totalVerses = 11,
      startPage = 553,
      openingAyah = "يُسَبِّحُ لِلَّهِ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ الْمَلِكِ الْقُدُّوسِ الْعَزِيزِ الْحَكِيمِ ۝ هُوَ الَّذِي بَعَثَ فِي الْأُمِّيِّينَ رَسُولًا مِّنْهُمْ"
    ),
    SurahEntity(
      number = 63,
      nameArabic = "المنافقون",
      nameEnglish = "Al-Munafiqun",
      englishTranslation = "The Hypocrites",
      revelationType = "مدنية",
      totalVerses = 11,
      startPage = 554,
      openingAyah = "إِذَا جَاءَكَ الْمُنَافِقُونَ قَالُوا نَشْهَدُ إِنَّكَ لَرَسُولُ اللَّهِ ۗ وَاللَّهُ يَعْلَمُ إِنَّكَ لَرَسُولُهُ وَاللَّهُ يَشْهَدُ إِنَّ الْمُنَافِقِينَ لَكَاذِبُونَ"
    ),
    SurahEntity(
      number = 64,
      nameArabic = "التغابن",
      nameEnglish = "At-Taghabun",
      englishTranslation = "The Mutual Disillusion",
      revelationType = "مدنية",
      totalVerses = 18,
      startPage = 556,
      openingAyah = "يُسَبِّحُ لِلَّهِ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۖ لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ ۖ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ ۝ هُوَ الَّذِي خَلَقَكُمْ"
    ),
    SurahEntity(
      number = 65,
      nameArabic = "الطلاق",
      nameEnglish = "At-Talaq",
      englishTranslation = "The Divorce",
      revelationType = "مدنية",
      totalVerses = 12,
      startPage = 558,
      openingAyah = "يَا أَيُّهَا النَّبِيُّ إِذَا طَلَّقْتُمُ النِّسَاءَ فَطَلِّقُوهُنَّ لِعِدَّتِهِنَّ وَأَحْصُوا الْعِدَّةَ ۖ وَاتَّقُوا اللَّهَ رَبَّكُمْ ۖ لَا تُخْرِجُوهُنَّ مِن بُيُوتِهِنَّ"
    ),
    SurahEntity(
      number = 66,
      nameArabic = "التحريم",
      nameEnglish = "At-Tahrim",
      englishTranslation = "The Prohibition",
      revelationType = "مدنية",
      totalVerses = 12,
      startPage = 560,
      openingAyah = "يَا أَيُّهَا النَّبِيُّ لِمَ تُحَرِّمُ مَا أَحَلَّ اللَّهُ لَكَ ۖ تَبْتَغِي مَرْضَاتَ أَزْوَاجِكَ ۚ وَاللَّهُ غَفُورٌ رَّحِيمٌ ۝ قَدْ فَرَضَ اللَّهُ لَكُمْ تَحِلَّةَ أَيْمَانِكُمْ"
    ),
    SurahEntity(
      number = 67,
      nameArabic = "الملك",
      nameEnglish = "Al-Mulk",
      englishTranslation = "The Sovereignty",
      revelationType = "مكية",
      totalVerses = 30,
      startPage = 562,
      openingAyah = "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ ۝ الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ"
    ),
    SurahEntity(
      number = 68,
      nameArabic = "القلم",
      nameEnglish = "Al-Qalam",
      englishTranslation = "The Pen",
      revelationType = "مكية",
      totalVerses = 52,
      startPage = 564,
      openingAyah = "ن ۚ وَالْقَلَمِ وَمَا يَسْطُرُونَ ۝ مَا أَنتَ بِنِعْمَةِ رَبِّكَ بِمَجْنُونٍ ۝ وَإِنَّ لَكَ لَأَجْرًا غَيْرَ مَمْنُونٍ ۝ وَإِنَّكَ لَعَلَىٰ خُلُقٍ عَظِيمٍ"
    ),
    SurahEntity(
      number = 69,
      nameArabic = "الحاقة",
      nameEnglish = "Al-Haqqah",
      englishTranslation = "The Reality",
      revelationType = "مكية",
      totalVerses = 52,
      startPage = 566,
      openingAyah = "الْحَاقَّةُ ۝ مَا الْحَاقَّةُ ۝ وَمَا أَدْرَاكَ مَا الْحَاقَّةُ ۝ كَذَّبَتْ ثَمُودُ وَعَادٌ بِالْقَارِعَةِ ۝ فَأَمَّا ثَمُودُ فَأُهْلِكُوا بِالطَّاغِيَةِ"
    ),
    SurahEntity(
      number = 70,
      nameArabic = "المعارج",
      nameEnglish = "Al-Ma'arij",
      englishTranslation = "The Ascending Stairways",
      revelationType = "مكية",
      totalVerses = 44,
      startPage = 568,
      openingAyah = "سَأَلَ سَائِلٌ بِعَذَابٍ وَاقِعٍ ۝ لِّلْكَافِرِينَ لَيْسَ لَهُ دَافِعٌ ۝ مِّنَ اللَّهِ ذِي الْمَعَارِجِ ۝ تَعْرُجُ الْمَلَائِكَةُ وَالرُّوحُ إِلَيْهِ فِي يَوْمٍ كَانَ مِقْدَارُهُ خَمْسِينَ أَلْفَ سَنَةٍ"
    ),
    SurahEntity(
      number = 71,
      nameArabic = "نوح",
      nameEnglish = "Nuh",
      englishTranslation = "Noah",
      revelationType = "مكية",
      totalVerses = 28,
      startPage = 570,
      openingAyah = "إِنَّا أَرْسَلْنَا نُوحًا إِلَىٰ قَوْمِهِ أَنْ أَنذِرْ قَوْمَكَ مِن قَبْلِ أَن يَأْتِيَهُمْ عَذَابٌ أَلِيمٌ ۝ قَالَ يَا قَوْمِ إِنِّي لَكُمْ نَذِيرٌ مُّبِينٌ"
    ),
    SurahEntity(
      number = 72,
      nameArabic = "الجن",
      nameEnglish = "Al-Jinn",
      englishTranslation = "The Jinn",
      revelationType = "مكية",
      totalVerses = 28,
      startPage = 572,
      openingAyah = "قُلْ أُوحِيَ إِلَيَّ أَنَّهُ اسْتَمَعَ نَفَرٌ مِّنَ الْجِنِّ فَقَالُوا إِنَّا سَمِعْنَا قُرْآنًا عَجَبًا ۝ يَهْدِي إِلَى الرُّشْدِ فَآمَنَّا بِهِ ۖ وَلَن نُّشْرِكَ بِرَبِّنَا أَحَدًا"
    ),
    SurahEntity(
      number = 73,
      nameArabic = "المزمل",
      nameEnglish = "Al-Muzzammil",
      englishTranslation = "The Enshrouded One",
      revelationType = "مكية",
      totalVerses = 20,
      startPage = 574,
      openingAyah = "يَا أَيُّهَا الْمُزَّمِّلُ ۝ قُمِ اللَّيْلَ إِلَّا قَلِيلًا ۝ نِّصْفَهُ أَوِ انقُصْ مِنْهُ قَلِيلًا ۝ أَوْ زِدْ عَلَيْهِ وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا"
    ),
    SurahEntity(
      number = 74,
      nameArabic = "المدثر",
      nameEnglish = "Al-Muddathir",
      englishTranslation = "The Cloaked One",
      revelationType = "مكية",
      totalVerses = 56,
      startPage = 575,
      openingAyah = "يَا أَيُّهَا الْمُدَّثِّرُ ۝ قُمْ فَأَنذِرْ ۝ وَرَبَّكَ فَكَبِّرْ ۝ وَثِيَابَكَ فَطَهِّرْ ۝ وَالرُّجْزَ فَاهْجُرْ ۝ وَلَا تَمْنُن تَسْتَكْثِرُ ۝ وَلِرَبِّكَ فَاصْبِرْ"
    ),
    SurahEntity(
      number = 75,
      nameArabic = "القيامة",
      nameEnglish = "Al-Qiyamah",
      englishTranslation = "The Resurrection",
      revelationType = "مكية",
      totalVerses = 40,
      startPage = 577,
      openingAyah = "لَا أُقْسِمُ بِيَوْمِ الْقِيَامَةِ ۝ وَلَا أُقْسِمُ بِالنَّفْسِ اللَّوَّامَةِ ۝ أَيَحْسَبُ الْإِنسَانُ أَلَّن نَّجْمَعَ عِظَامَهُ ۝ بَلَىٰ قَادِرِينَ عَلَىٰ أَن نُّسَوِّيَ بَنَانَهُ"
    ),
    SurahEntity(
      number = 76,
      nameArabic = "الإنسان",
      nameEnglish = "Al-Insan",
      englishTranslation = "Man",
      revelationType = "مدنية",
      totalVerses = 31,
      startPage = 578,
      openingAyah = "هَلْ أَتَىٰ عَلَى الْإِنسَانِ حِينٌ مِّنَ الدَّهْرِ لَمْ يَكُن شَيْئًا مَّذْكُورًا ۝ إِنَّا خَلَقْنَا الْإِنسَانَ مِن نُّطْفَةٍ أَمْشَاجٍ نَّبْتَلِيهِ فَجَعَلْنَاهُ سَمِيعًا بَصِيرًا"
    ),
    SurahEntity(
      number = 77,
      nameArabic = "المرسلات",
      nameEnglish = "Al-Mursalat",
      englishTranslation = "The Emissaries",
      revelationType = "مكية",
      totalVerses = 50,
      startPage = 580,
      openingAyah = "وَالْمُرْسَلَاتِ عُرْفًا ۝ فَالْعَاصِفَاتِ عَصْفًا ۝ وَالنَّاشِرَاتِ نَشْرًا ۝ فَالْفَارِقَاتِ فَرْقًا ۝ فَالْمُلْقِيَاتِ ذِكْرًا ۝ عُذْرًا أَوْ نُذْرًا ۝ إِنَّمَا تُوعَدُونَ لَوَاقِعٌ"
    ),
    SurahEntity(
      number = 78,
      nameArabic = "النبأ",
      nameEnglish = "An-Naba",
      englishTranslation = "The Tidings",
      revelationType = "مكية",
      totalVerses = 40,
      startPage = 582,
      openingAyah = "عَمَّ يَتَسَاءَلُونَ ۝ عَنِ النَّبَإِ الْعَظِيمِ ۝ الَّذِي هُمْ فِيهِ مُخْتَلِفُونَ ۝ كَلَّا سَيَعْلَمُونَ ۝ ثُمَّ كَلَّا سَيَعْلَمُونَ ۝ أَلَمْ نَجْعَلِ الْأَرْضَ مِهَادًا"
    ),
    SurahEntity(
      number = 79,
      nameArabic = "النازعات",
      nameEnglish = "An-Nazi'at",
      englishTranslation = "Those who drag forth",
      revelationType = "مكية",
      totalVerses = 46,
      startPage = 583,
      openingAyah = "وَالنَّازِعَاتِ غَرْقًا ۝ وَالنَّاشِطَاتِ نَشْطًا ۝ وَالسَّابِحَاتِ سَبْحًا ۝ فَالسَّابِقَاتِ سَبْقًا ۝ فَالْمُدَبِّرَاتِ أَمْرًا ۝ يَوْمَ تَرْجُفُ الرَّاجِفَةُ"
    ),
    SurahEntity(
      number = 80,
      nameArabic = "عبس",
      nameEnglish = "'Abasa",
      englishTranslation = "He Frowned",
      revelationType = "مكية",
      totalVerses = 42,
      startPage = 585,
      openingAyah = "عَبَسَ وَتَوَلَّىٰ ۝ أَن جَاءَهُ الْأَعْمَىٰ ۝ وَمَا يُدْرِيكَ لَعَلَّهُ يَزَّكَّىٰ ۝ أَوْ يَذَّكَّرُ فَتَنفَعَهُ الذِّكْرَىٰ ۝ أَمَّا مَنِ اسْتَغْنَىٰ ۝ فَأَنتَ لَهُ تَصَدَّىٰ"
    ),
    SurahEntity(
      number = 81,
      nameArabic = "التكوير",
      nameEnglish = "At-Takwir",
      englishTranslation = "The Overthrowing",
      revelationType = "مكية",
      totalVerses = 29,
      startPage = 586,
      openingAyah = "إِذَا الشَّمْسُ كُوِّرَتْ ۝ وَإِذَا النُّجُومُ انكَدَرَتْ ۝ وَإِذَا الْجِبَالُ سُيِّرَتْ ۝ وَإِذَا الْعِشَارُ عُطِّلَتْ ۝ وَإِذَا الْوُحُوشُ حُشِرَتْ"
    ),
    SurahEntity(
      number = 82,
      nameArabic = "الانفطار",
      nameEnglish = "Al-Infitar",
      englishTranslation = "The Cleaving",
      revelationType = "مكية",
      totalVerses = 19,
      startPage = 587,
      openingAyah = "إِذَا السَّمَاءُ انفَطَرَتْ ۝ وَإِذَا الْكَوَاكِبُ انتَثَرَتْ ۝ وَإِذَا الْبَحَارُ فُجِّرَتْ ۝ وَإِذَا الْقُبُورُ بُعْثِرَتْ ۝ عَلِمَتْ نَفْسٌ مَّا قَدَّمَتْ وَأَخَّرَتْ"
    ),
    SurahEntity(
      number = 83,
      nameArabic = "المطففين",
      nameEnglish = "Al-Mutaffifin",
      englishTranslation = "Defrauding",
      revelationType = "مكية",
      totalVerses = 36,
      startPage = 587,
      openingAyah = "وَيْلٌ لِّلْمُطَفِّفِينَ ۝ الَّذِينَ إِذَا اكْتَالُوا عَلَى النَّاسِ يَسْتَوْفُونَ ۝ وَإِذَا كَالُوهُمْ أَو وَّزَنُوهُمْ يُخْسِرُونَ ۝ أَلَا يَظُنُّ أُولَٰئِكَ أَنَّهُم مَّبْعُوثُونَ"
    ),
    SurahEntity(
      number = 84,
      nameArabic = "الانشقاق",
      nameEnglish = "Al-Inshiqaq",
      englishTranslation = "The Splitting Asunder",
      revelationType = "مكية",
      totalVerses = 25,
      startPage = 589,
      openingAyah = "إِذَا السَّمَاءُ انشَقَّتْ ۝ وَأَذِنَتْ لِرَبِّهَا وَحُقَّتْ ۝ وَإِذَا الْأَرْضُ مُدَّتْ ۝ وَأَلْقَتْ مَا فِيهَا وَتَخَلَّتْ ۝ وَأَذِنَتْ لِرَبِّهَا وَحُقَّتْ"
    ),
    SurahEntity(
      number = 85,
      nameArabic = "البروج",
      nameEnglish = "Al-Buruj",
      englishTranslation = "The Mansions of the Stars",
      revelationType = "مكية",
      totalVerses = 22,
      startPage = 590,
      openingAyah = "وَالسَّمَاءِ ذَاتِ الْبُرُوجِ ۝ وَالْيَوْمِ الْمَوْعُودِ ۝ وَشَاهِدٍ وَمَشْهُودٍ ۝ قُتِلَ أَصْحَابُ الْأُخْدُودِ ۝ النَّارِ ذَاتِ الْوَقُودِ"
    ),
    SurahEntity(
      number = 86,
      nameArabic = "الطارق",
      nameEnglish = "At-Tariq",
      englishTranslation = "The Morning Star",
      revelationType = "مكية",
      totalVerses = 17,
      startPage = 591,
      openingAyah = "وَالسَّمَاءِ وَالطَّارِقِ ۝ وَمَا أَدْرَاكَ مَا الطَّارِقُ ۝ النَّجْمُ الثَّاقِبُ ۝ إِن كُلُّ نَفْسٍ لَّمَّا عَلَيْهَا حَافِظٌ ۝ فَلْيَنظُرِ الْإِنسَانُ مِمَّ خُلِقَ"
    ),
    SurahEntity(
      number = 87,
      nameArabic = "الأعلى",
      nameEnglish = "Al-A'la",
      englishTranslation = "The Most High",
      revelationType = "مكية",
      totalVerses = 19,
      startPage = 591,
      openingAyah = "سَبِّحِ اسْمَ رَبِّكَ الْأَعْلَى ۝ الَّذِي خَلَقَ فَسَوَّىٰ ۝ وَالَّذِي قَدَّرَ فَهَدَىٰ ۝ وَالَّذِي أَخْرَجَ الْمَرْعَىٰ ۝ فَجَعَلَهُ غُثَاءً أَحْوَىٰ"
    ),
    SurahEntity(
      number = 88,
      nameArabic = "الغاشية",
      nameEnglish = "Al-Ghashiyah",
      englishTranslation = "The Overwhelming",
      revelationType = "مكية",
      totalVerses = 26,
      startPage = 592,
      openingAyah = "هَلْ أَتَاكَ حَدِيثُ الْغَاشِيَةِ ۝ وُجُوهٌ يَوْمَئِذٍ خَاشِعَةٌ ۝ عَامِلَةٌ نَّاصِبَةٌ ۝ تَصْلَىٰ نَارًا حَامِيَةً ۝ تُسْقَىٰ مِنْ عَيْنٍ آنِيَةٍ"
    ),
    SurahEntity(
      number = 89,
      nameArabic = "الفجر",
      nameEnglish = "Al-Fajr",
      englishTranslation = "The Dawn",
      revelationType = "مكية",
      totalVerses = 30,
      startPage = 593,
      openingAyah = "وَالْفَجْرِ ۝ وَلَيَالٍ عَشْرٍ ۝ وَالشَّفْعِ وَالْوَتْرِ ۝ وَاللَّيْلِ إِذَا يَسْرِ ۝ هَلْ فِي ذَٰلِكَ قَسَمٌ لِّذِي حِجْرٍ ۝ أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِعَادٍ"
    ),
    SurahEntity(
      number = 90,
      nameArabic = "البلد",
      nameEnglish = "Al-Balad",
      englishTranslation = "The City",
      revelationType = "مكية",
      totalVerses = 20,
      startPage = 594,
      openingAyah = "لَا أُقْسِمُ بِهَٰذَا الْبَلَدِ ۝ وَأَنتَ حِلٌّ بِهَٰذَا الْبَلَدِ ۝ وَوَالِدٍ وَمَا وَلَدَ ۝ لَقَدْ خَلَقْنَا الْإِنسَانَ فِي كَبَدٍ ۝ أَيَحْسَبُ أَن لَّن يَقْدِرَ عَلَيْهِ أَحَدٌ"
    ),
    SurahEntity(
      number = 91,
      nameArabic = "الشمس",
      nameEnglish = "Ash-Shams",
      englishTranslation = "The Sun",
      revelationType = "مكية",
      totalVerses = 15,
      startPage = 595,
      openingAyah = "وَالشَّمْسِ وَضُحَاهَا ۝ وَالْقَمَرِ إِذَا تَلَاهَا ۝ وَالنَّهَارِ إِذَا جَلَّاهَا ۝ وَاللَّيْلِ إِذَا يَغْشَاهَا ۝ وَالسَّمَاءِ وَمَا بَنَاهَا ۝ وَالْأَرْضِ وَمَا طَحَاهَا"
    ),
    SurahEntity(
      number = 92,
      nameArabic = "الليل",
      nameEnglish = "Al-Layl",
      englishTranslation = "The Night",
      revelationType = "مكية",
      totalVerses = 21,
      startPage = 595,
      openingAyah = "وَاللَّيْلِ إِذَا يَغْشَىٰ ۝ وَالنَّهَارِ إِذَا تَجَلَّىٰ ۝ وَمَا خَلَقَ الذَّكَرَ وَالْأُنثَىٰ ۝ إِنَّ سَعْيَكُمْ لَشَتَّىٰ ۝ فَأَمَّا مَنْ أَعْطَىٰ وَاتَّقَىٰ"
    ),
    SurahEntity(
      number = 93,
      nameArabic = "الضحى",
      nameEnglish = "Ad-Duha",
      englishTranslation = "The Morning Hours",
      revelationType = "مكية",
      totalVerses = 11,
      startPage = 596,
      openingAyah = "وَالضُّحَىٰ ۝ وَاللَّيْلِ إِذَا سَجَىٰ ۝ مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ ۝ وَلَلْآخِرَةُ خَيْرٌ لَّكَ مِنَ الْأُولَىٰ ۝ وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ"
    ),
    SurahEntity(
      number = 94,
      nameArabic = "الشرح",
      nameEnglish = "Ash-Sharh",
      englishTranslation = "The Relief",
      revelationType = "مكية",
      totalVerses = 8,
      startPage = 596,
      openingAyah = "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ ۝ وَوَضَعْنَا عَنكَ وِزْرَكَ ۝ الَّذِي أَنقَضَ ظَهْرَكَ ۝ وَرَفَعْنَا لَكَ ذِكْرَكَ ۝ فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا"
    ),
    SurahEntity(
      number = 95,
      nameArabic = "التين",
      nameEnglish = "At-Tin",
      englishTranslation = "The Fig",
      revelationType = "مكية",
      totalVerses = 8,
      startPage = 597,
      openingAyah = "وَالتِّينِ وَالزَّيْتُونِ ۝ وَطُورِ سِينِينَ ۝ وَهَٰذَا الْبَلَدِ الْأَمِينِ ۝ لَقَدْ خَلَقْنَا الْإِنسَانَ فِي أَحْسَنِ تَقْوِيمٍ ۝ ثُمَّ رَدَدْنَاهُ أَسْفَلَ سَافِلِينَ"
    ),
    SurahEntity(
      number = 96,
      nameArabic = "العلق",
      nameEnglish = "Al-'Alaq",
      englishTranslation = "The Clot",
      revelationType = "مكية",
      totalVerses = 19,
      startPage = 597,
      openingAyah = "اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ ۝ خَلَقَ الْإِنسَانَ مِنْ عَلَقٍ ۝ اقْرَأْ وَرَبُّكَ الْأَكْرَمُ ۝ الَّذِي عَلَّمَ بِالْقَلَمِ ۝ عَلَّمَ الْإِنسَانَ مَا لَمْ يَعْلَمْ"
    ),
    SurahEntity(
      number = 97,
      nameArabic = "القدر",
      nameEnglish = "Al-Qadr",
      englishTranslation = "The Power",
      revelationType = "مكية",
      totalVerses = 5,
      startPage = 598,
      openingAyah = "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ ۝ وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ ۝ لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ ۝ تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا"
    ),
    SurahEntity(
      number = 98,
      nameArabic = "البينة",
      nameEnglish = "Al-Bayyinah",
      englishTranslation = "The Clear Proof",
      revelationType = "مدنية",
      totalVerses = 8,
      startPage = 598,
      openingAyah = "لَمْ يَكُنِ الَّذِينَ كَفَرُوا مِنْ أَهْلِ الْكِتَابِ وَالْمُشْرِكِينَ مُنفَكِّينَ حَتَّىٰ تَأْتِيَهُمُ الْبَيِّنَةُ ۝ رَسُولٌ مِّنَ اللَّهِ يَتْلُو صُحُفًا مُّطَهَّرَةً"
    ),
    SurahEntity(
      number = 99,
      nameArabic = "الزلزلة",
      nameEnglish = "Az-Zalzalah",
      englishTranslation = "The Earthquake",
      revelationType = "مدنية",
      totalVerses = 8,
      startPage = 599,
      openingAyah = "إِذَا زُلْزِلَتِ الْأَرْضُ زِلْزَالَهَا ۝ وَأَخْرَجَتِ الْأَرْضُ أَثْقَالَهَا ۝ وَقَالَ الْإِنسَانُ مَا لَهَا ۝ يَوْمَئِذٍ تُحَدِّثُ أَخْبَارَهَا ۝ بِأَنَّ رَبَّكَ أَوْحَىٰ لَهَا"
    ),
    SurahEntity(
      number = 100,
      nameArabic = "العاديات",
      nameEnglish = "Al-'Adiyat",
      englishTranslation = "The Courser",
      revelationType = "مكية",
      totalVerses = 11,
      startPage = 599,
      openingAyah = "وَالْعَادِيَاتِ ضَبْحًا ۝ فَالْمُورِيَاتِ قَدْحًا ۝ فَالْمُغِيرَاتِ صُبْحًا ۝ فَأَثَرْنَ بِهِ نَقْعًا ۝ فَوَسَطْنَ بِهِ جَمْعًا ۝ إِنَّ الْإِنسَانَ لِرَبِّهِ لَكَنُودٌ"
    ),
    SurahEntity(
      number = 101,
      nameArabic = "القارعة",
      nameEnglish = "Al-Qari'ah",
      englishTranslation = "The Calamity",
      revelationType = "مكية",
      totalVerses = 11,
      startPage = 600,
      openingAyah = "الْقَارِعَةُ ۝ مَا الْقَارِعَةُ ۝ وَمَا أَدْرَاكَ مَا الْقَارِعَةُ ۝ يَوْمَ يَكُونُ النَّاسُ كَالْفَرَاشِ الْمَبْثُوثِ ۝ وَتَكُونُ الْجِبَالُ كَالْعِهْنِ الْمَنفُوشِ"
    ),
    SurahEntity(
      number = 102,
      nameArabic = "التكاثر",
      nameEnglish = "At-Takathur",
      englishTranslation = "The Rivalry in World Increase",
      revelationType = "مكية",
      totalVerses = 8,
      startPage = 600,
      openingAyah = "أَلْهَاكُمُ التَّكَاثُرُ ۝ حَتَّىٰ زُرْتُمُ الْمَقَابِرَ ۝ كَلَّا سَوْفَ تَعْلَمُونَ ۝ ثُمَّ كَلَّا سَوْفَ تَعْلَمُونَ ۝ كَلَّا لَوْ تَعْلَمُونَ عِلْمَ الْيَقِينِ"
    ),
    SurahEntity(
      number = 103,
      nameArabic = "العصر",
      nameEnglish = "Al-'Asr",
      englishTranslation = "The Declining Day",
      revelationType = "مكية",
      totalVerses = 3,
      startPage = 601,
      openingAyah = "وَالْعَصْرِ ۝ إِنَّ الْإِنسَانَ لَفِي خُسْرٍ ۝ إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ"
    ),
    SurahEntity(
      number = 104,
      nameArabic = "الهمزة",
      nameEnglish = "Al-Humazah",
      englishTranslation = "The Traducer",
      revelationType = "مكية",
      totalVerses = 9,
      startPage = 601,
      openingAyah = "وَيْلٌ لِّكُلِّ هُمَزَةٍ لُّمَزَةٍ ۝ الَّذِي جَمَعَ مَالًا وَعَدَّدَهُ ۝ يَحْسَبُ أَنَّ مَالَهُ أَخْلَدَهُ ۝ كَلَّا ۖ لَيُنبَذَنَّ فِي الْحُطَمَةِ ۝ وَمَا أَدْرَاكَ مَا الْحُطَمَةُ"
    ),
    SurahEntity(
      number = 105,
      nameArabic = "الفيل",
      nameEnglish = "Al-Fil",
      englishTranslation = "The Elephant",
      revelationType = "مكية",
      totalVerses = 5,
      startPage = 601,
      openingAyah = "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَابِ الْفِيلِ ۝ أَلَمْ يَجْعَلْ كَيْدَهُمْ فِي تَضْلِيلٍ ۝ وَأَرْسَلَ عَلَيْهِمْ طَيْرًا أَبَابِيلَ ۝ تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ"
    ),
    SurahEntity(
      number = 106,
      nameArabic = "قريش",
      nameEnglish = "Quraysh",
      englishTranslation = "Quraysh",
      revelationType = "مكية",
      totalVerses = 4,
      startPage = 602,
      openingAyah = "لِإِيلَافِ قُرَيْشٍ ۝ إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ ۝ فَلْيَعْبُدُوا رَبَّ هَٰذَا الْبَيْتِ ۝ الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ"
    ),
    SurahEntity(
      number = 107,
      nameArabic = "الماعون",
      nameEnglish = "Al-Ma'un",
      englishTranslation = "Small Kindnesses",
      revelationType = "مكية",
      totalVerses = 7,
      startPage = 602,
      openingAyah = "أَرَأَيْتَ الَّذِي يُكَذِّبُ بِالدِّينِ ۝ فَذَٰلِكَ الَّذِي يَدُعُّ الْيَتِيمَ ۝ وَلَا يَحُضُّ عَلَىٰ طَعَامِ الْمِسْكِينِ ۝ فَوَيْلٌ لِّلْمُصَلِّينَ ۝ الَّذِينَ هُمْ عَن صَلَاتِهِمْ سَاهُونَ"
    ),
    SurahEntity(
      number = 108,
      nameArabic = "الكوثر",
      nameEnglish = "Al-Kawthar",
      englishTranslation = "Abundance",
      revelationType = "مكية",
      totalVerses = 3,
      startPage = 602,
      openingAyah = "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ ۝ فَصَلِّ لِرَبِّكَ وَانْحَرْ ۝ إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ"
    ),
    SurahEntity(
      number = 109,
      nameArabic = "الكافرون",
      nameEnglish = "Al-Kafirun",
      englishTranslation = "The Disbelievers",
      revelationType = "مكية",
      totalVerses = 6,
      startPage = 603,
      openingAyah = "قُلْ يَا أَيُّهَا الْكَافِرُونَ ۝ لَا أَعْبُدُ مَا تَعْبُدُونَ ۝ وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ ۝ وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ ۝ وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ ۝ لَكُمْ دِينُكُمْ وَلِيَ دِينِ"
    ),
    SurahEntity(
      number = 110,
      nameArabic = "النصر",
      nameEnglish = "An-Nasr",
      englishTranslation = "The Divine Support",
      revelationType = "مدنية",
      totalVerses = 3,
      startPage = 603,
      openingAyah = "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ ۝ وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا ۝ فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ ۚ إِنَّهُ كَانَ تَوَّابًا"
    ),
    SurahEntity(
      number = 111,
      nameArabic = "المسد",
      nameEnglish = "Al-Masad",
      englishTranslation = "The Palm Fiber",
      revelationType = "مكية",
      totalVerses = 5,
      startPage = 603,
      openingAyah = "تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ ۝ مَا أَغْنَىٰ عَنْهُ مَالُهُ وَمَا كَسَبَ ۝ سَيَصْلَىٰ نَارًا ذَاتَ لَهَبٍ ۝ وَامْرَأَتُهُ حَمَّالَةَ الْحَطَبِ ۝ فِي جِيدِهَا حَبْلٌ مِّن مَّسَدٍ"
    ),
    SurahEntity(
      number = 112,
      nameArabic = "الإخلاص",
      nameEnglish = "Al-Ikhlas",
      englishTranslation = "The Sincerity",
      revelationType = "مكية",
      totalVerses = 4,
      startPage = 604,
      openingAyah = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَّدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ"
    ),
    SurahEntity(
      number = 113,
      nameArabic = "الفلق",
      nameEnglish = "Al-Falaq",
      englishTranslation = "The Daybreak",
      revelationType = "مكية",
      totalVerses = 5,
      startPage = 604,
      openingAyah = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ"
    ),
    SurahEntity(
      number = 114,
      nameArabic = "الناس",
      nameEnglish = "An-Nas",
      englishTranslation = "Mankind",
      revelationType = "مكية",
      totalVerses = 6,
      startPage = 604,
      openingAyah = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ"
    )
  )

  fun getOpeningAyah(surahNumber: Int): String {
    return allSurahEntities.find { it.number == surahNumber }?.openingAyah
      ?: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
  }
}
