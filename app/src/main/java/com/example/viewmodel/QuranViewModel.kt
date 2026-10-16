package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayerManager
import com.example.audio.AudioPlayerState
import com.example.data.QuranRepository
import com.example.model.*
import com.example.qibla.QiblaManager
import com.example.qibla.QiblaState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.ai.AiMessage
import com.example.ai.IslamicAiAssistant
import com.example.ai.VoiceAssistantManager
import com.example.ai.VoiceCommandAction

enum class AppTab(val titleArabic: String) {
  HOME("الرئيسية"),
  QURAN("المصحف"),
  PRAYER_TIMES("الصلاة والقبلة"),
  AI("المساعد الذكي"),
  MADHAHIB("المذاهب والسنّة"),
  AUDIO("الاستماع"),
  AZKAR("الأذكار"),
  QIBLA("القبلة"),
  SEARCH("البحث والختمة")
}

enum class SearchCategory(val titleArabic: String) {
  ALL("الكل"),
  QURAN("القرآن الكريم"),
  HADITH("الأحاديث النبوية"),
  STORIES("قصص الأنبياء والصحابة")
}

data class SearchResultState(
  val matchingAyahs: List<Pair<Surah, Ayah>> = emptyList(),
  val matchingHadiths: List<HadithItem> = emptyList(),
  val matchingStories: List<IslamicStory> = emptyList(),
  val query: String = ""
)

class QuranViewModel(application: Application) : AndroidViewModel(application) {

  private val prefs: SharedPreferences =
    application.getSharedPreferences("quran_app_prefs", Context.MODE_PRIVATE)

  val quranDao = com.example.data.local.QuranDatabase.getDatabase(application).quranDao()
  val surahsFromRoom: StateFlow<List<com.example.data.local.SurahEntity>> =
    quranDao.getAllSurahsFlow().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val audioManager = AudioPlayerManager(application)
  val qiblaManager = QiblaManager(application)
  val prayerTimesManager = com.example.prayer.PrayerTimesManager(application)
  val prayerState = prayerTimesManager.prayerState
  val azkarManager = com.example.azkar.AzkarManager(application)

  private val _showMorningEveningDialog = MutableStateFlow(false)
  val showMorningEveningDialog: StateFlow<Boolean> = _showMorningEveningDialog.asStateFlow()

  private val _activeAzkarCategory = MutableStateFlow(com.example.azkar.AzkarCategory.MORNING)
  val activeAzkarCategory: StateFlow<com.example.azkar.AzkarCategory> = _activeAzkarCategory.asStateFlow()

  fun openMorningEveningAzkar(category: com.example.azkar.AzkarCategory = com.example.azkar.AzkarCategory.MORNING) {
    _activeAzkarCategory.value = category
    _showMorningEveningDialog.value = true
  }

  fun closeMorningEveningAzkar() {
    _showMorningEveningDialog.value = false
  }

  val ttsManager = com.example.audio.IslamicTtsManager(application)
  val isTtsSpeaking: StateFlow<Boolean> = ttsManager.isSpeaking
  val currentlySpokenText: StateFlow<String?> = ttsManager.currentlySpokenText

  val adhanPlayerManager = com.example.prayer.AdhanPlayerManager(application, ttsManager)
  val isAdhanPlaying: StateFlow<Boolean> = adhanPlayerManager.isPlayingAdhan
  val playingAdhanPrayerName: StateFlow<String?> = adhanPlayerManager.playingPrayerName

  fun playAdhan(prayerName: String = "الصلاة") {
    adhanPlayerManager.playAdhan(prayerName)
  }

  fun stopAdhan() {
    adhanPlayerManager.stopAdhan()
  }

  fun toggleAiSpeech(text: String) {
    ttsManager.toggleSpeech(text)
  }


  private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    val vibratorManager = application.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
    vibratorManager?.defaultVibrator
  } else {
    @Suppress("DEPRECATION")
    application.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
  }

  // Navigation (Starts at Home for seniors and all users)
  private val _currentTab = MutableStateFlow(AppTab.HOME)
  val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

  private val _activeSurah = MutableStateFlow<Surah?>(null)
  val activeSurah: StateFlow<Surah?> = _activeSurah.asStateFlow()

  private val _activeAyahs = MutableStateFlow<List<Ayah>>(emptyList())
  val activeAyahs: StateFlow<List<Ayah>> = _activeAyahs.asStateFlow()

  // Reader Settings
  private val _readerFontSize = MutableStateFlow(prefs.getFloat("reader_font_size", 24f))
  val readerFontSize: StateFlow<Float> = _readerFontSize.asStateFlow()

  private val _readingTheme = MutableStateFlow(
    ReadingBackgroundTheme.entries.getOrElse(prefs.getInt("reading_theme", 0)) { ReadingBackgroundTheme.WARM_PARCHMENT }
  )
  val readingTheme: StateFlow<ReadingBackgroundTheme> = _readingTheme.asStateFlow()

  // Tajweed Settings
  private val _isTajweedColorEnabled = MutableStateFlow(prefs.getBoolean("tajweed_color_enabled", false))
  val isTajweedColorEnabled: StateFlow<Boolean> = _isTajweedColorEnabled.asStateFlow()

  fun setTajweedColorEnabled(enabled: Boolean) {
    _isTajweedColorEnabled.value = enabled
    prefs.edit().putBoolean("tajweed_color_enabled", enabled).apply()
  }

  // Khatma Tracker State
  private val _khatmaTargetDays = MutableStateFlow(prefs.getInt("khatma_target_days", 30))
  val khatmaTargetDays: StateFlow<Int> = _khatmaTargetDays.asStateFlow()

  private val _khatmaStartMillis = MutableStateFlow(prefs.getLong("khatma_start_millis", System.currentTimeMillis()))
  val khatmaStartMillis: StateFlow<Long> = _khatmaStartMillis.asStateFlow()

  fun setKhatmaTargetDays(days: Int) {
    _khatmaTargetDays.value = days
    prefs.edit().putInt("khatma_target_days", days).apply()
  }

  fun resetKhatma() {
    val now = System.currentTimeMillis()
    _khatmaStartMillis.value = now
    prefs.edit().putLong("khatma_start_millis", now).apply()
  }

  // Tafsir Dialog State
  private val _selectedTafsirAyah = MutableStateFlow<Ayah?>(null)
  val selectedTafsirAyah: StateFlow<Ayah?> = _selectedTafsirAyah.asStateFlow()

  // Search
  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _searchCategory = MutableStateFlow(SearchCategory.ALL)
  val searchCategory: StateFlow<SearchCategory> = _searchCategory.asStateFlow()

  private val _searchResults = MutableStateFlow(SearchResultState())
  val searchResults: StateFlow<SearchResultState> = _searchResults.asStateFlow()

  // Bookmarks & History
  private val _bookmarks = MutableStateFlow<List<Bookmark>>(loadBookmarks())
  val bookmarks: StateFlow<List<Bookmark>> = _bookmarks.asStateFlow()

  private val _surahProgress = MutableStateFlow<Map<Int, Int>>(loadSurahProgress())
  val surahProgress: StateFlow<Map<Int, Int>> = _surahProgress.asStateFlow()

  private val _lastRead = MutableStateFlow<Bookmark?>(loadLastRead())
  val lastRead: StateFlow<Bookmark?> = _lastRead.asStateFlow()

  // Tasbih
  private val _tasbihCount = MutableStateFlow(prefs.getInt("tasbih_count", 0))
  val tasbihCount: StateFlow<Int> = _tasbihCount.asStateFlow()

  val tasbihPhrases = listOf(
    "سبحان الله وبحمده",
    "الحمد لله رب العالمين",
    "لا إله إلا الله وحده لا شريك له",
    "الله أكبر كبيراً",
    "أستغفر الله العظيم وأتوب إليه",
    "اللهم صلِّ وسلم على نبينا محمد"
  )
  private val _selectedTasbihPhrase = MutableStateFlow(tasbihPhrases[0])
  val selectedTasbihPhrase: StateFlow<String> = _selectedTasbihPhrase.asStateFlow()

  // Islamic AI Assistant State
  private val _aiMessages = MutableStateFlow<List<AiMessage>>(listOf(
    AiMessage(
      sender = "ai",
      text = "أهلاً بيك، أنا مساعدك الصوتي والذكي.\nتقدر تطلب مني تشغيل أي سورة، فتحها للقراءة، اتجاه القبلة، أو تسألني في أي حكم تجويد وتفسير آية."
    )
  ))
  val aiMessages: StateFlow<List<AiMessage>> = _aiMessages.asStateFlow()

  private val _isAiLoading = MutableStateFlow(false)
  val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

  // Voice Assistant Modal State
  private val _showVoiceDialog = MutableStateFlow(false)
  val showVoiceDialog: StateFlow<Boolean> = _showVoiceDialog.asStateFlow()

  private val _voiceFeedback = MutableStateFlow<String?>(null)
  val voiceFeedback: StateFlow<String?> = _voiceFeedback.asStateFlow()

  fun openVoiceDialog() {
    _showVoiceDialog.value = true
    _voiceFeedback.value = null
  }

  fun dismissVoiceDialog() {
    _showVoiceDialog.value = false
  }

  fun handleVoiceCommand(spokenText: String) {
    if (spokenText.isBlank()) return
    val action = VoiceAssistantManager.processVoiceInput(spokenText)
    when (action) {
      is VoiceCommandAction.PlaySurah -> {
        _voiceFeedback.value = action.responseText
        ttsManager.speak(action.responseText)
        val surah = action.surah
        audioManager.playAyah(surah.number, 1, surah.nameArabic, surah.totalVerses)
        _currentTab.value = AppTab.AUDIO
      }
      is VoiceCommandAction.OpenSurah -> {
        _voiceFeedback.value = action.responseText
        ttsManager.speak(action.responseText)
        openSurah(action.surah)
        _showVoiceDialog.value = false
      }
      is VoiceCommandAction.NavigateTab -> {
        _voiceFeedback.value = action.responseText
        ttsManager.speak(action.responseText)
        val targetTab = when (action.tabIndex) {
          0 -> AppTab.QURAN
          1 -> AppTab.AUDIO
          2 -> AppTab.QIBLA
          3 -> AppTab.AI
          4 -> AppTab.AZKAR
          else -> AppTab.SEARCH
        }
        _currentTab.value = targetTab
      }
      is VoiceCommandAction.AskAssistant -> {
        _voiceFeedback.value = "جاري تحضير الإجابة المباشرة..."
        _currentTab.value = AppTab.AI
        sendAiMessage(action.question, speakAudio = true)
      }
    }
  }

  fun sendAiMessage(prompt: String, speakAudio: Boolean = true) {
    if (prompt.isBlank() || _isAiLoading.value) return
    val userMsg = AiMessage(sender = "user", text = prompt)
    _aiMessages.value = _aiMessages.value + userMsg
    _isAiLoading.value = true

    viewModelScope.launch {
      val answer = IslamicAiAssistant.askAssistant(prompt)
      val aiMsg = AiMessage(sender = "ai", text = answer)
      _aiMessages.value = _aiMessages.value + aiMsg
      _isAiLoading.value = false
      _voiceFeedback.value = answer
      if (speakAudio) {
        ttsManager.speak(answer)
      }
    }
  }

  // Audio & Qibla flows
  val audioPlayerState: StateFlow<AudioPlayerState> = audioManager.playerState
  val qiblaState: StateFlow<QiblaState> = qiblaManager.qiblaState

  init {
    qiblaManager.startListening()
    viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
      try {
        if (quranDao.getSurahsCount() < 114) {
          quranDao.insertSurahs(com.example.data.local.QuranSurahMetadata.allSurahEntities)
        }
      } catch (e: Exception) {
        e.printStackTrace()
      }
      QuranRepository.ensureAllSurahsLoaded(getApplication())
    }
  }

  fun switchTab(tab: AppTab) {
    _currentTab.value = tab
  }

  private val _isSurahLoading = MutableStateFlow(false)
  val isSurahLoading: StateFlow<Boolean> = _isSurahLoading.asStateFlow()

  fun openSurah(surah: Surah) {
    _activeSurah.value = surah
    QuranRepository.ensureAllSurahsLoaded(getApplication())
    val fullAyahs = QuranRepository.getVersesForSurah(surah.number, getApplication())
    _activeAyahs.value = fullAyahs

    if (fullAyahs.isEmpty()) {
      _isSurahLoading.value = true
    } else {
      _isSurahLoading.value = false
    }

    viewModelScope.launch {
      if (fullAyahs.isEmpty() || fullAyahs.size < surah.totalVerses) {
        val complete = QuranRepository.fetchCompleteSurahOnline(getApplication(), surah.number)
        if (complete != null && complete.isNotEmpty()) {
          _activeAyahs.value = complete
        }
      }
      _isSurahLoading.value = false
    }

    if (fullAyahs.isNotEmpty()) {
      val savedAyah = getSurahLastReadAyah(surah.number)
      val effectiveAyah = savedAyah.coerceIn(1, fullAyahs.size)
      val ayahText = fullAyahs.getOrNull(effectiveAyah - 1)?.textArabic ?: fullAyahs.first().textArabic
      saveLastRead(Bookmark(
        id = "${surah.number}_$effectiveAyah",
        surahNumber = surah.number,
        ayahNumber = effectiveAyah,
        surahName = surah.nameArabic,
        ayahText = ayahText
      ))
    }
  }

  fun retryLoadSurah(surah: Surah) {
    openSurah(surah)
  }

  fun closeSurahReader() {
    _activeSurah.value = null
  }

  fun setFontSize(size: Float) {
    val clamped = size.coerceIn(16f, 38f)
    _readerFontSize.value = clamped
    prefs.edit().putFloat("reader_font_size", clamped).apply()
  }

  fun setReadingTheme(theme: ReadingBackgroundTheme) {
    _readingTheme.value = theme
    prefs.edit().putInt("reading_theme", theme.ordinal).apply()
  }

  fun showTafsirForAyah(ayah: Ayah) {
    _selectedTafsirAyah.value = ayah
  }

  fun dismissTafsir() {
    _selectedTafsirAyah.value = null
  }

  fun toggleBookmark(ayah: Ayah, surah: Surah) {
    val current = _bookmarks.value.toMutableList()
    val exists = current.find { it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.ayahNumber }
    if (exists != null) {
      current.remove(exists)
    } else {
      current.add(
        0,
        Bookmark(
          id = "${ayah.surahNumber}_${ayah.ayahNumber}",
          surahNumber = ayah.surahNumber,
          ayahNumber = ayah.ayahNumber,
          surahName = surah.nameArabic,
          ayahText = ayah.textArabic
        )
      )
    }
    _bookmarks.value = current
    saveBookmarks(current)
  }

  fun isAyahBookmarked(surahNumber: Int, ayahNumber: Int): Boolean {
    return _bookmarks.value.any { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }
  }

  private fun saveLastRead(bookmark: Bookmark) {
    _lastRead.value = bookmark
    prefs.edit()
      .putInt("last_surah_num", bookmark.surahNumber)
      .putInt("last_ayah_num", bookmark.ayahNumber)
      .putString("last_surah_name", bookmark.surahName)
      .putString("last_ayah_text", bookmark.ayahText)
      .apply()
  }

  fun recordSurahProgress(surahNumber: Int, ayahNumber: Int, ayahText: String? = null) {
    if (surahNumber !in 1..114 || ayahNumber < 1) return
    val currentMap = _surahProgress.value.toMutableMap()
    currentMap[surahNumber] = ayahNumber
    _surahProgress.value = currentMap
    prefs.edit().putInt("surah_progress_$surahNumber", ayahNumber).apply()

    // Also update global last read
    val surah = QuranRepository.surahsList.find { it.number == surahNumber }
    if (surah != null) {
      val text = ayahText ?: ""
      saveLastRead(Bookmark(
        id = "${surahNumber}_$ayahNumber",
        surahNumber = surahNumber,
        ayahNumber = ayahNumber,
        surahName = surah.nameArabic,
        ayahText = text
      ))
    }
  }

  fun getSurahLastReadAyah(surahNumber: Int): Int {
    return _surahProgress.value[surahNumber] ?: prefs.getInt("surah_progress_$surahNumber", 1)
  }

  private fun loadSurahProgress(): Map<Int, Int> {
    val map = mutableMapOf<Int, Int>()
    for (i in 1..114) {
      val saved = prefs.getInt("surah_progress_$i", -1)
      if (saved > 0) {
        map[i] = saved
      }
    }
    return map
  }

  private fun loadLastRead(): Bookmark? {
    val surahNum = prefs.getInt("last_surah_num", -1)
    if (surahNum == -1) return null
    return Bookmark(
      surahNumber = surahNum,
      ayahNumber = prefs.getInt("last_ayah_num", 1),
      surahName = prefs.getString("last_surah_name", "الفاتحة") ?: "الفاتحة",
      ayahText = prefs.getString("last_ayah_text", "") ?: ""
    )
  }

  private fun saveBookmarks(bookmarks: List<Bookmark>) {
    val encoded = bookmarks.take(50).joinToString(";;") {
      "${it.surahNumber}|${it.ayahNumber}|${it.surahName}|${it.ayahText.replace("|", "")}"
    }
    prefs.edit().putString("bookmarks_list", encoded).apply()
  }

  private fun loadBookmarks(): List<Bookmark> {
    val raw = prefs.getString("bookmarks_list", null) ?: return emptyList()
    return try {
      raw.split(";;").filter { it.isNotBlank() }.mapNotNull { part ->
        val pieces = part.split("|")
        if (pieces.size >= 4) {
          Bookmark(
            surahNumber = pieces[0].toInt(),
            ayahNumber = pieces[1].toInt(),
            surahName = pieces[2],
            ayahText = pieces[3]
          )
        } else null
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  // Search Engine
  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
    performSearch(query, _searchCategory.value)
  }

  fun setSearchCategory(category: SearchCategory) {
    _searchCategory.value = category
    performSearch(_searchQuery.value, category)
  }

  private fun performSearch(query: String, category: SearchCategory) {
    val clean = query.trim()
    if (clean.isBlank()) {
      _searchResults.value = SearchResultState()
      return
    }

    val normalizedQuery = normalizeArabic(clean)

    // Search Quran
    val matchedAyahs = mutableListOf<Pair<Surah, Ayah>>()
    if (category == SearchCategory.ALL || category == SearchCategory.QURAN) {
      for (surah in QuranRepository.surahsList) {
        val ayahs = QuranRepository.getVersesForSurah(surah.number, getApplication())
        for (ayah in ayahs) {
          if (normalizeArabic(ayah.textArabic).contains(normalizedQuery) ||
              normalizeArabic(ayah.textSimple).contains(normalizedQuery) ||
              normalizeArabic(surah.nameArabic).contains(normalizedQuery) ||
              surah.number.toString() == clean ||
              ayah.tafsirMuyassar.contains(clean)
          ) {
            matchedAyahs.add(surah to ayah)
            if (matchedAyahs.size >= 25) break
          }
        }
        if (matchedAyahs.size >= 25) break
      }
    }

    // Search Hadiths
    val matchedHadiths = mutableListOf<HadithItem>()
    if (category == SearchCategory.ALL || category == SearchCategory.HADITH) {
      for (hadith in QuranRepository.authenticHadiths) {
        if (normalizeArabic(hadith.matn).contains(normalizedQuery) ||
            normalizeArabic(hadith.title).contains(normalizedQuery) ||
            hadith.explanation.contains(clean) ||
            hadith.category.contains(clean)
        ) {
          matchedHadiths.add(hadith)
        }
      }
    }

    // Search Stories
    val matchedStories = mutableListOf<IslamicStory>()
    if (category == SearchCategory.ALL || category == SearchCategory.STORIES) {
      for (story in QuranRepository.islamicStories) {
        if (normalizeArabic(story.title).contains(normalizedQuery) ||
            normalizeArabic(story.summary).contains(normalizedQuery) ||
            story.fullText.contains(clean) ||
            story.category.contains(clean)
        ) {
          matchedStories.add(story)
        }
      }
    }

    _searchResults.value = SearchResultState(
      matchingAyahs = matchedAyahs,
      matchingHadiths = matchedHadiths,
      matchingStories = matchedStories,
      query = clean
    )
  }

  private fun normalizeArabic(text: String): String {
    return text
      .replace(Regex("[\\u064B-\\u065F\\u0670]"), "") // remove tashkeel
      .replace('أ', 'ا')
      .replace('إ', 'ا')
      .replace('آ', 'ا')
      .replace('ى', 'ي')
      .replace('ة', 'ه')
      .lowercase()
  }

  // Tasbih Methods
  fun incrementTasbih() {
    val newCount = _tasbihCount.value + 1
    _tasbihCount.value = newCount
    prefs.edit().putInt("tasbih_count", newCount).apply()
    vibrateShort()
  }

  fun resetTasbih() {
    _tasbihCount.value = 0
    prefs.edit().putInt("tasbih_count", 0).apply()
  }

  fun selectTasbihPhrase(phrase: String) {
    _selectedTasbihPhrase.value = phrase
    resetTasbih()
  }

  private fun vibrateShort() {
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator?.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        @Suppress("DEPRECATION")
        vibrator?.vibrate(30)
      }
    } catch (_: Exception) {}
  }

  override fun onCleared() {
    super.onCleared()
    adhanPlayerManager.stopAdhan()
    ttsManager.shutdown()
    qiblaManager.stopListening()
    audioManager.release()
  }
}
