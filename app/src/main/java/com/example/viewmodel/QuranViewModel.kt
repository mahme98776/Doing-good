package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiMessage
import com.example.ai.IslamicAiAssistant
import com.example.ai.VoiceAssistantManager
import com.example.ai.VoiceCommandAction
import com.example.audio.AdhanPlayerManager
import com.example.audio.AdhanPlayerState
import com.example.audio.AudioPlayerManager
import com.example.audio.IslamicTtsManager
import com.example.audio.QuranPlayerState
import com.example.audio.Reciter
import com.example.data.AzkarRepository
import com.example.data.QuranRepository
import com.example.location.LocationService
import com.example.location.UserLocation
import com.example.model.Ayah
import com.example.model.CalculationMethod
import com.example.model.PrayerTimes
import com.example.model.Surah
import com.example.model.Zikr
import com.example.prayer.PrayerTimeCalculator
import com.example.qibla.QiblaCompassManager
import com.example.qibla.QiblaState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab(val title: String) {
  QURAN("المصحف"),
  PRAYERS("المواقيت"),
  QIBLA("القبلة"),
  AUDIO("التلاوات"),
  SEARCH("الأذكار والبحث")
}

class QuranViewModel(application: Application) : AndroidViewModel(application) {

  val locationService = LocationService(application)
  val audioPlayerManager = AudioPlayerManager(application)
  val adhanPlayerManager = AdhanPlayerManager(application)
  val ttsManager = IslamicTtsManager(application)
  val qiblaCompassManager = QiblaCompassManager(application)

  private val _selectedTab = MutableStateFlow(AppTab.QURAN)
  val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

  // Surahs
  val surahsList: List<Surah> = QuranRepository.surahsList

  private val _selectedSurah = MutableStateFlow<Surah?>(null)
  val selectedSurah: StateFlow<Surah?> = _selectedSurah.asStateFlow()

  private val _targetAyahNumber = MutableStateFlow<Int?>(null)
  val targetAyahNumber: StateFlow<Int?> = _targetAyahNumber.asStateFlow()

  private val _currentVerses = MutableStateFlow<List<Ayah>>(emptyList())
  val currentVerses: StateFlow<List<Ayah>> = _currentVerses.asStateFlow()

  private val _isLoadingVerses = MutableStateFlow(false)
  val isLoadingVerses: StateFlow<Boolean> = _isLoadingVerses.asStateFlow()

  private val _readerFontSize = MutableStateFlow(22f)
  val readerFontSize: StateFlow<Float> = _readerFontSize.asStateFlow()

  private val _bookmarkedAyahs = MutableStateFlow<Set<String>>(emptySet())
  val bookmarkedAyahs: StateFlow<Set<String>> = _bookmarkedAyahs.asStateFlow()

  // Prayer Times
  private val _userLocation = MutableStateFlow(UserLocation())
  val userLocation: StateFlow<UserLocation> = _userLocation.asStateFlow()

  private val _selectedCalculationMethod = MutableStateFlow(CalculationMethod.EGYPTIAN)
  val selectedCalculationMethod: StateFlow<CalculationMethod> = _selectedCalculationMethod.asStateFlow()

  private val _minuteOffsets = MutableStateFlow<Map<String, Int>>(emptyMap())
  val minuteOffsets: StateFlow<Map<String, Int>> = _minuteOffsets.asStateFlow()

  private val _prayerTimes = MutableStateFlow(
    PrayerTimeCalculator.calculatePrayerTimes(30.0444, 31.2357, method = CalculationMethod.EGYPTIAN)
  )
  val prayerTimes: StateFlow<PrayerTimes> = _prayerTimes.asStateFlow()

  // Player States
  val quranPlayerState: StateFlow<QuranPlayerState> = audioPlayerManager.state
  val adhanPlayerState: StateFlow<AdhanPlayerState> = adhanPlayerManager.state
  val qiblaState: StateFlow<QiblaState> = qiblaCompassManager.state

  // Azkar & Tasbih
  private val _azkarCategory = MutableStateFlow("أذكار الصباح")
  val azkarCategory: StateFlow<String> = _azkarCategory.asStateFlow()

  private val _azkarList = MutableStateFlow(AzkarRepository.morningAzkar)
  val azkarList: StateFlow<List<Zikr>> = _azkarList.asStateFlow()

  private val _tasbihCount = MutableStateFlow(0)
  val tasbihCount: StateFlow<Int> = _tasbihCount.asStateFlow()

  private val _selectedTasbihPhrase = MutableStateFlow(AzkarRepository.tasbihItems[0])
  val selectedTasbihPhrase: StateFlow<String> = _selectedTasbihPhrase.asStateFlow()

  // AI Assistant Messages
  private val _aiMessages = MutableStateFlow<List<AiMessage>>(
    listOf(
      AiMessage(
        sender = "ai",
        text = "أهلاً بك يا أخي الكريم. أنا مساعدك الإسلامي الفقهي المعتمد في التطبيق. اسألني عن أي مسألة فقهية أو شرعية، وسأجيبك فوراً بالدليل الشرعي من القرآن والسنة أولاً ثم بيان آراء أئمة الفقه الأربعة."
      )
    )
  )
  val aiMessages: StateFlow<List<AiMessage>> = _aiMessages.asStateFlow()

  private val _isAiThinking = MutableStateFlow(false)
  val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

  private val _isAiVoiceEnabled = MutableStateFlow(true)
  val isAiVoiceEnabled: StateFlow<Boolean> = _isAiVoiceEnabled.asStateFlow()

  init {
    viewModelScope.launch {
      QuranRepository.ensureAllSurahsLoaded(getApplication())
    }
    viewModelScope.launch {
      locationService.requestCurrentCoordinates { loc ->
        _userLocation.value = loc
        qiblaCompassManager.setCoordinates(loc.latitude, loc.longitude)
        recalculatePrayers()
      }
    }
    audioPlayerManager.onSurahCompleted = { finishedSurah ->
      if (finishedSurah.number < 114) {
        val nextSurah = QuranRepository.getSurahByNumber(finishedSurah.number + 1)
        if (nextSurah != null) {
          openSurah(nextSurah)
          playAyahAudio(nextSurah, 1)
        }
      } else {
        audioPlayerManager.stopAudio()
      }
    }
    startPrayerCountdownTimer()
  }

  fun selectTab(tab: AppTab) {
    _selectedTab.value = tab
    if (tab == AppTab.QIBLA) {
      qiblaCompassManager.start()
    } else {
      qiblaCompassManager.stop()
    }
  }

  fun openSurah(surah: Surah, targetAyah: Int? = null) {
    _selectedSurah.value = surah
    _targetAyahNumber.value = targetAyah
    viewModelScope.launch {
      _isLoadingVerses.value = true
      val verses = QuranRepository.getVersesForSurah(getApplication(), surah.number)
      _currentVerses.value = verses
      _isLoadingVerses.value = false
    }
  }

  fun openSurahAtAyah(surahNumber: Int, ayahNumber: Int) {
    val surah = QuranRepository.getSurahByNumber(surahNumber)
    if (surah != null) {
      openSurah(surah, ayahNumber)
    }
  }

  fun searchAyahs(query: String) = QuranRepository.searchAyahs(query)

  fun increaseFontSize() {
    if (_readerFontSize.value < 38f) {
      _readerFontSize.value = _readerFontSize.value + 2f
    }
  }

  fun decreaseFontSize() {
    if (_readerFontSize.value > 16f) {
      _readerFontSize.value = _readerFontSize.value - 2f
    }
  }

  fun nextSurah() {
    val current = _selectedSurah.value ?: return
    if (current.number < 114) {
      val next = QuranRepository.getSurahByNumber(current.number + 1)
      if (next != null) {
        openSurah(next)
      }
    }
  }

  fun previousSurah() {
    val current = _selectedSurah.value ?: return
    if (current.number > 1) {
      val prev = QuranRepository.getSurahByNumber(current.number - 1)
      if (prev != null) {
        openSurah(prev)
      }
    }
  }

  fun setPlaybackMode(mode: com.example.audio.PlaybackMode) {
    audioPlayerManager.setPlaybackMode(mode)
  }

  fun closeSurahReader() {
    _selectedSurah.value = null
    _targetAyahNumber.value = null
  }

  fun toggleBookmark(surahNumber: Int, ayahNumber: Int) {
    val key = "$surahNumber:$ayahNumber"
    val current = _bookmarkedAyahs.value.toMutableSet()
    if (current.contains(key)) current.remove(key) else current.add(key)
    _bookmarkedAyahs.value = current
  }

  fun hasLocationPermission(): Boolean = locationService.hasLocationPermission()

  fun refreshLocation() {
    viewModelScope.launch {
      locationService.requestCurrentCoordinates { loc ->
        _userLocation.value = loc
        qiblaCompassManager.setCoordinates(loc.latitude, loc.longitude)
        recalculatePrayers()
      }
    }
  }

  fun selectPredefinedCity(city: com.example.location.PredefinedCity) {
    locationService.setManualCity(city) { loc ->
      _userLocation.value = loc
      qiblaCompassManager.setCoordinates(loc.latitude, loc.longitude)
      recalculatePrayers()
    }
  }

  fun adjustPrayerOffset(prayerName: String, deltaMinutes: Int) {
    val current = _minuteOffsets.value.toMutableMap()
    val newVal = (current[prayerName] ?: 0) + deltaMinutes
    current[prayerName] = newVal
    _minuteOffsets.value = current
    recalculatePrayers()
  }

  fun resetPrayerOffsets() {
    _minuteOffsets.value = emptyMap()
    recalculatePrayers()
  }

  fun setCalculationMethod(method: CalculationMethod) {
    _selectedCalculationMethod.value = method
    recalculatePrayers()
  }

  private fun recalculatePrayers() {
    val loc = _userLocation.value
    val calc = PrayerTimeCalculator.calculatePrayerTimes(
      latitude = loc.latitude,
      longitude = loc.longitude,
      method = _selectedCalculationMethod.value,
      minuteOffsets = _minuteOffsets.value
    ).copy(locationName = loc.cityName)
    _prayerTimes.value = calc
  }

  private fun startPrayerCountdownTimer() {
    viewModelScope.launch {
      while (isActive) {
        recalculatePrayers()
        delay(1000)
      }
    }
  }

  fun playAyahAudio(surah: Surah, ayahNumber: Int) {
    audioPlayerManager.playAyah(surah, ayahNumber)
  }

  fun toggleAudioPlayPause() {
    audioPlayerManager.togglePlayPause()
  }

  fun setReciter(reciter: Reciter) {
    audioPlayerManager.setReciter(reciter)
  }

  fun toggleAdhanPlayPause() {
    adhanPlayerManager.togglePlayPause()
  }

  fun selectAzkarCategory(category: String) {
    _azkarCategory.value = category
    _azkarList.value = when (category) {
      "أذكار المساء" -> AzkarRepository.eveningAzkar
      "أذكار بعد الصلاة" -> AzkarRepository.postPrayerAzkar
      else -> AzkarRepository.morningAzkar
    }
  }

  fun incrementZikrCount(zikrId: Int) {
    val updated = _azkarList.value.map { z ->
      if (z.id == zikrId && z.currentCount < z.count) {
        z.copy(currentCount = z.currentCount + 1)
      } else z
    }
    _azkarList.value = updated
  }

  fun incrementTasbih() {
    _tasbihCount.value = _tasbihCount.value + 1
  }

  fun resetTasbih() {
    _tasbihCount.value = 0
  }

  fun setTasbihPhrase(phrase: String) {
    _selectedTasbihPhrase.value = phrase
    _tasbihCount.value = 0
  }

  fun handleVoiceCommand(spokenText: String, onNavigate: (Int) -> Unit) {
    val action = VoiceAssistantManager.processVoiceInput(spokenText)
    when (action) {
      is VoiceCommandAction.PlaySurah -> {
        openSurah(action.surah)
        playAyahAudio(action.surah, 1)
        ttsManager.speak(action.responseText)
      }
      is VoiceCommandAction.OpenSurah -> {
        openSurah(action.surah)
        ttsManager.speak(action.responseText)
      }
      is VoiceCommandAction.NavigateTab -> {
        selectTab(AppTab.entries[action.tabIndex])
        onNavigate(action.tabIndex)
        ttsManager.speak(action.responseText)
      }
      is VoiceCommandAction.AskAssistant -> {
        askIslamicAssistant(action.question)
      }
    }
  }

  fun toggleAiVoice() {
    val current = _isAiVoiceEnabled.value
    _isAiVoiceEnabled.value = !current
    if (current) {
      ttsManager.stop()
    }
  }

  fun setAiVoiceEnabled(enabled: Boolean) {
    _isAiVoiceEnabled.value = enabled
    if (!enabled) {
      ttsManager.stop()
    }
  }

  fun toggleSpeakMessage(text: String) {
    if (ttsManager.isSpeaking.value) {
      ttsManager.stop()
    } else {
      ttsManager.speak(text)
    }
  }

  fun askIslamicAssistant(question: String) {
    val userMsg = AiMessage(sender = "user", text = question)
    _aiMessages.value = _aiMessages.value + userMsg
    _isAiThinking.value = true

    viewModelScope.launch {
      val answer = IslamicAiAssistant.askAssistant(question)
      _isAiThinking.value = false
      _aiMessages.value = _aiMessages.value + AiMessage(sender = "ai", text = answer)
      if (_isAiVoiceEnabled.value) {
        ttsManager.speak(answer)
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    audioPlayerManager.stopAudio()
    adhanPlayerManager.stopAdhan()
    ttsManager.shutdown()
    qiblaCompassManager.stop()
  }
}
