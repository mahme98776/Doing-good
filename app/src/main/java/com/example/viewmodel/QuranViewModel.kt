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
import com.example.audio.PlaybackMode
import com.example.audio.QuranPlayerState
import com.example.compass.QiblaCompassManager
import com.example.compass.QiblaState
import com.example.data.AzkarRepository
import com.example.data.QuranRepository
import com.example.data.TafseerRepository
import com.example.data.TafseerSource
import com.example.model.Zikr
import com.example.data.local.FavoriteAyahEntity
import com.example.data.local.QuranRoomRepository
import com.example.data.local.QuranSurahEntity
import com.example.location.LocationService
import kotlinx.coroutines.flow.Flow
import com.example.location.UserLocation
import com.example.model.Ayah
import com.example.model.CalculationMethod
import com.example.model.PrayerTimes
import com.example.model.Surah
import com.example.prayer.PrayerTimeCalculator
import com.example.prayer.PrayerWorkScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

import com.example.data.local.ZikrEntity
import com.example.ui.theme.ColorPaletteHelper
import com.example.ui.theme.CustomThemeColors

enum class AppTab(val title: String) {
  QURAN("المصحف الشريف"),
  PRAYERS("المواقيت والأذان"),
  QIBLA("القبلة"),
  AUDIO("التلاوات"),
  SEARCH("الأذكار والبحث")
}

enum class AppThemeMode(val title: String, val bgHex: Long, val cardHex: Long, val textHex: Long) {
  PARCHMENT("ورق المصحف المريح", 0xFFFAF7EE, 0xFFFFFFFF, 0xFF1B2E1D),
  EMERALD("الأخضر الزمردي الملكي", 0xFFE8F5E9, 0xFFFFFFFF, 0xFF0D3311),
  NIGHT("الوضع الليلي الهادئ", 0xFF181A1B, 0xFF242728, 0xFFE0E0E0),
  SEPIA("السيبيا العتيق المريح", 0xFFF4ECE1, 0xFFFAF4EB, 0xFF3E2723),
  CUSTOM("لون مخصص من الشريط", 0xFFFAF7EE, 0xFFFFFFFF, 0xFF1B2E1D)
}

class QuranViewModel(application: Application) : AndroidViewModel(application) {

  val locationService = LocationService(application)
  val audioPlayerManager = AudioPlayerManager(application)
  val adhanPlayerManager = AdhanPlayerManager(application)
  val ttsManager = IslamicTtsManager(application)
  val qiblaCompassManager = QiblaCompassManager(application)

  val networkMonitor = com.example.util.NetworkMonitor(application)
  private val _isOnline = MutableStateFlow(networkMonitor.isCurrentlyOnline())
  val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

  private val _selectedTab = MutableStateFlow(AppTab.QURAN)
  val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

  val roomRepo = QuranRoomRepository(application)
  val roomSurahsList = roomRepo.getAllSurahs()

  private val _isAutoTafseerAudioEnabled = MutableStateFlow(false)
  val isAutoTafseerAudioEnabled: StateFlow<Boolean> = _isAutoTafseerAudioEnabled.asStateFlow()

  private val _playingTafseerAyah = MutableStateFlow<Int?>(null)
  val playingTafseerAyah: StateFlow<Int?> = _playingTafseerAyah.asStateFlow()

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

  private val _selectedTafseerSource = MutableStateFlow(TafseerSource.MUYASSAR)
  val selectedTafseerSource: StateFlow<TafseerSource> = _selectedTafseerSource.asStateFlow()

  private val _bookmarkedAyahs = MutableStateFlow<Set<String>>(emptySet())
  val bookmarkedAyahs: StateFlow<Set<String>> = _bookmarkedAyahs.asStateFlow()

  // Favorite Ayahs Room table integration (المفضلة مع القلب)
  private val _favoriteAyahs = MutableStateFlow<Set<String>>(emptySet())
  val favoriteAyahs: StateFlow<Set<String>> = _favoriteAyahs.asStateFlow()

  val allFavoritesList: Flow<List<FavoriteAyahEntity>> = roomRepo.getAllFavorites()

  // Room Hadiths & Sunan (مصفوفات الأحاديث والسنن المحفوظة محلياً في Room)
  val roomHadithsList = roomRepo.getAllHadiths()
  val roomSunanList = roomRepo.getAllSunan()

  fun toggleHadithFavorite(id: Int, isFav: Boolean) {
    viewModelScope.launch {
      roomRepo.toggleHadithFavorite(id, isFav)
    }
  }

  fun toggleSunnahCompleted(id: Int, isCompleted: Boolean) {
    viewModelScope.launch {
      roomRepo.toggleSunnahCompleted(id, isCompleted)
    }
  }

  fun toggleSunnahFavorite(id: Int, isFav: Boolean) {
    viewModelScope.launch {
      roomRepo.toggleSunnahFavorite(id, isFav)
    }
  }

  // Theme Mode & Unified Custom Colors (ورق المصحف / الزمردي / الليلي / السيبيا / الشريط المخصص)
  private val _appThemeMode = MutableStateFlow(AppThemeMode.PARCHMENT)
  val appThemeMode: StateFlow<AppThemeMode> = _appThemeMode.asStateFlow()

  private val _themeColors = MutableStateFlow(
    CustomThemeColors(
      bgHex = AppThemeMode.PARCHMENT.bgHex,
      cardHex = AppThemeMode.PARCHMENT.cardHex,
      textHex = AppThemeMode.PARCHMENT.textHex,
      themeIndex = 0,
      isDarkBg = false,
      isCustom = false
    )
  )
  val themeColors: StateFlow<CustomThemeColors> = _themeColors.asStateFlow()

  fun setThemeByIndex(index: Int) {
    val theme = com.example.ui.theme.QuranColorPalette.getThemeByIndex(index)
    _themeColors.value = CustomThemeColors(
      bgHex = theme.bgHex,
      cardHex = theme.cardHex,
      textHex = theme.textHex,
      themeIndex = theme.id,
      isDarkBg = theme.isDark,
      isCustom = true
    )
    _appThemeMode.value = when (theme.id) {
      0 -> AppThemeMode.PARCHMENT
      1 -> AppThemeMode.EMERALD
      3 -> AppThemeMode.SEPIA
      6 -> AppThemeMode.NIGHT
      else -> AppThemeMode.CUSTOM
    }
  }

  fun updateThemeSlider(step: Float) {
    val index = step.toInt().coerceIn(0, com.example.ui.theme.QuranColorPalette.ALL_THEMES.size - 1)
    setThemeByIndex(index)
  }

  fun setAppTheme(mode: AppThemeMode) {
    _appThemeMode.value = mode
    when (mode) {
      AppThemeMode.PARCHMENT -> setThemeByIndex(0)
      AppThemeMode.EMERALD -> setThemeByIndex(1)
      AppThemeMode.SEPIA -> setThemeByIndex(3)
      AppThemeMode.NIGHT -> setThemeByIndex(6)
      AppThemeMode.CUSTOM -> {
        // Keep current
      }
    }
  }

  fun setBgRgb(r: Int, g: Int, b: Int) {
    val newBg = CustomThemeColors.rgbToHex(r, g, b)
    val isDark = ColorPaletteHelper.getLuminance(newBg) < 0.4
    val newCard = if (isDark) 0xFF1E2227L else 0xFFFFFFFFL
    _themeColors.value = _themeColors.value.copy(
      bgHex = newBg,
      cardHex = newCard,
      isDarkBg = isDark,
      isCustom = true
    )
  }

  fun setTextRgb(r: Int, g: Int, b: Int) {
    val newText = CustomThemeColors.rgbToHex(r, g, b)
    _themeColors.value = _themeColors.value.copy(
      textHex = newText,
      isCustom = true
    )
  }

  fun setTajweedEnabled(enabled: Boolean) {
    _themeColors.value = _themeColors.value.copy(isTajweedEnabled = enabled)
  }

  fun updateBackgroundSlider(hue: Float, isDark: Boolean = _themeColors.value.isDarkBg) {
    val index = ((hue / 360f) * 6f).toInt().coerceIn(0, 6)
    setThemeByIndex(index)
  }

  fun updateTextSlider(hue: Float) {
    val index = ((hue / 360f) * 6f).toInt().coerceIn(0, 6)
    setThemeByIndex(index)
  }

  fun toggleBackgroundDark(isDark: Boolean) {
    if (isDark) {
      setThemeByIndex(6)
    } else {
      setThemeByIndex(0)
    }
  }

  fun toggleDayNightMode() {
    val willBeDark = !_themeColors.value.isDarkBg
    toggleBackgroundDark(willBeDark)
  }

  fun toggleFavorite(surah: Surah, ayah: Ayah) {
    val key = "${surah.number}:${ayah.numberInSurah}"
    val current = _favoriteAyahs.value.toMutableSet()
    viewModelScope.launch {
      if (current.contains(key)) {
        current.remove(key)
        _favoriteAyahs.value = current
        roomRepo.removeFavorite(surah.number, ayah.numberInSurah)
      } else {
        current.add(key)
        _favoriteAyahs.value = current
        roomRepo.addFavorite(surah.number, ayah.numberInSurah, surah.nameArabic, ayah.text)
      }
    }
  }

  fun removeFavorite(surahNumber: Int, ayahNumber: Int) {
    val key = "$surahNumber:$ayahNumber"
    val current = _favoriteAyahs.value.toMutableSet()
    current.remove(key)
    _favoriteAyahs.value = current
    viewModelScope.launch {
      roomRepo.removeFavorite(surahNumber, ayahNumber)
    }
  }

  fun setReaderFontSize(size: Float) {
    _readerFontSize.value = size.coerceIn(16f, 44f)
  }

  fun resetFontSize() {
    _readerFontSize.value = 24f
  }

  // Prayer Times properties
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

  // WorkManager Prayer Notifications
  private val _isPrayerNotificationsEnabled = MutableStateFlow(
    PrayerWorkScheduler.isNotificationsEnabled(application)
  )
  val isPrayerNotificationsEnabled: StateFlow<Boolean> = _isPrayerNotificationsEnabled.asStateFlow()

  fun setPrayerNotificationsEnabled(enabled: Boolean) {
    _isPrayerNotificationsEnabled.value = enabled
    PrayerWorkScheduler.setNotificationsEnabled(getApplication(), enabled)
    if (enabled) {
      schedulePrayerWorks()
    }
  }

  fun triggerTestPrayerNotification() {
    PrayerWorkScheduler.triggerTestNotification(getApplication(), _prayerTimes.value.nextPrayerName)
  }

  fun schedulePrayerWorks() {
    viewModelScope.launch {
      PrayerWorkScheduler.scheduleAllPrayers(
        context = getApplication(),
        userLocation = _userLocation.value,
        method = _selectedCalculationMethod.value,
        minuteOffsets = _minuteOffsets.value
      )
    }
  }

  // Player States
  val quranPlayerState: StateFlow<QuranPlayerState> = audioPlayerManager.state
  val adhanPlayerState: StateFlow<AdhanPlayerState> = adhanPlayerManager.state
  val qiblaState: StateFlow<QiblaState> = qiblaCompassManager.state

  // Khatmah Tracking (متابعة ختمة القرآن الكريم والورد اليومي)
  private val _khatmahCurrentJuz = MutableStateFlow(1)
  val khatmahCurrentJuz: StateFlow<Int> = _khatmahCurrentJuz.asStateFlow()

  fun setAdhanVoice(voice: com.example.audio.AdhanVoice) {
    adhanPlayerManager.setVoice(voice)
  }

  fun incrementKhatmah() {
    if (_khatmahCurrentJuz.value < 30) {
      _khatmahCurrentJuz.value += 1
    } else {
      _khatmahCurrentJuz.value = 1
    }
  }

  fun resetKhatmah() {
    _khatmahCurrentJuz.value = 1
  }

  // Azkar & Tasbih (تحديد ذكي تلقائي بحسب وقت اليوم: أذكار الصباح، المساء، بعد الصلاة، أو النوم)
  private val _azkarCategory = MutableStateFlow(AzkarRepository.getRecommendedCategoryForTime())
  val azkarCategory: StateFlow<String> = _azkarCategory.asStateFlow()

  private val _azkarList = MutableStateFlow(AzkarRepository.getAzkarByCategory(_azkarCategory.value))
  val azkarList: StateFlow<List<Zikr>> = _azkarList.asStateFlow()

  private val _tasbihCount = MutableStateFlow(0)
  val tasbihCount: StateFlow<Int> = _tasbihCount.asStateFlow()

  private val _selectedTasbihPhrase = MutableStateFlow(AzkarRepository.tasbihItems[0])
  val selectedTasbihPhrase: StateFlow<String> = _selectedTasbihPhrase.asStateFlow()

  // Fresh Room Azkar Engine (الأذكار المتجددة كلياً في قاعدة بيانات Room مع منع التكرار)
  val seenAzkarCount: Flow<Int> = roomRepo.getSeenAzkarCount()
  val allSeenZikrsList: Flow<List<ZikrEntity>> = roomRepo.getAllSeenZikrs()

  private val _currentBrandNewZikr = MutableStateFlow<ZikrEntity?>(null)
  val currentBrandNewZikr: StateFlow<ZikrEntity?> = _currentBrandNewZikr.asStateFlow()

  // AI Assistant Messages & Voice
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
      roomRepo.ensureInitialized()
      val latest = roomRepo.getLatestSeenZikr()
      if (latest != null) {
        _currentBrandNewZikr.value = latest
      } else {
        _currentBrandNewZikr.value = roomRepo.getNextBrandNewZikr()
      }
    }
    viewModelScope.launch {
      roomRepo.getAllFavorites().collect { list ->
        _favoriteAyahs.value = list.map { "${it.surahNumber}:${it.ayahNumber}" }.toSet()
      }
    }
    viewModelScope.launch {
      ttsManager.isSpeaking.collect { isSpeaking ->
        if (!isSpeaking) {
          _playingTafseerAyah.value = null
        }
      }
    }
    audioPlayerManager.onAyahCompletedCallback = { surah, ayahNumber ->
      if (_isAutoTafseerAudioEnabled.value) {
        val tafseer = getAyahTafseer(surah.number, ayahNumber)
        val speakTxt = "تفسير الآية $ayahNumber من سورة ${surah.nameArabic}: $tafseer"
        _playingTafseerAyah.value = ayahNumber
        ttsManager.speak(speakTxt)
      }
    }
    viewModelScope.launch {
      networkMonitor.isOnline.collect { online ->
        _isOnline.value = online
      }
    }
    viewModelScope.launch {
      locationService.requestCurrentCoordinates { loc ->
        _userLocation.value = loc
        qiblaCompassManager.setCoordinates(loc.latitude, loc.longitude, loc.bearing)
        recalculatePrayers()
        schedulePrayerWorks()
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

  fun setTafseerSource(source: TafseerSource) {
    _selectedTafseerSource.value = source
  }

  fun getAyahTafseer(surahNumber: Int, ayahNumber: Int, source: TafseerSource = _selectedTafseerSource.value): String {
    return TafseerRepository.getTafseer(surahNumber, ayahNumber, source)
  }

  fun formatAyahForClipboard(ayah: Ayah, surah: Surah): String {
    return "﴿ ${ayah.text.trim()} ﴾ [سورة ${surah.nameArabic}: الآية ${ayah.numberInSurah}]"
  }

  fun toggleAutoTafseerAudio() {
    _isAutoTafseerAudioEnabled.value = !_isAutoTafseerAudioEnabled.value
  }

  fun setAutoTafseerAudio(enabled: Boolean) {
    _isAutoTafseerAudioEnabled.value = enabled
  }

  fun toggleTafseerAudio(surahNumber: Int, ayahNumber: Int, source: TafseerSource = _selectedTafseerSource.value) {
    if (_playingTafseerAyah.value == ayahNumber && ttsManager.isSpeaking.value) {
      ttsManager.stop()
      _playingTafseerAyah.value = null
    } else {
      val surah = QuranRepository.getSurahByNumber(surahNumber)
      val tafseer = getAyahTafseer(surahNumber, ayahNumber, source)
      val speakTxt = "تفسير الآية $ayahNumber من سورة ${surah?.nameArabic ?: ""}. $tafseer"
      _playingTafseerAyah.value = ayahNumber
      ttsManager.speak(speakTxt)
    }
  }

  fun stopTafseerAudio() {
    ttsManager.stop()
    _playingTafseerAyah.value = null
  }

  fun setPlaybackMode(mode: PlaybackMode) {
    audioPlayerManager.setPlaybackMode(mode)
  }

  fun searchAyahs(query: String) = QuranRepository.searchAyahs(query)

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
        qiblaCompassManager.setCoordinates(loc.latitude, loc.longitude, loc.bearing)
        // Automatically select accurate official calculation method based on GPS location
        if (loc.latitude in 21.0..32.5 && loc.longitude in 24.5..37.0) {
          _selectedCalculationMethod.value = CalculationMethod.EGYPTIAN
        } else if (loc.latitude in 16.0..32.5 && loc.longitude in 34.5..55.7) {
          _selectedCalculationMethod.value = CalculationMethod.UMM_AL_QURA
        }
        recalculatePrayers()
        schedulePrayerWorks()
      }
    }
  }

  fun startQiblaCompass() {
    qiblaCompassManager.start()
  }

  fun stopQiblaCompass() {
    qiblaCompassManager.stop()
  }

  fun setManualQiblaAzimuth(angle: Float) {
    qiblaCompassManager.setManualAzimuth(angle)
  }

  fun selectPredefinedCity(city: com.example.location.PredefinedCity) {
    locationService.setManualCity(city) { loc ->
      _userLocation.value = loc
      qiblaCompassManager.setCoordinates(loc.latitude, loc.longitude)
      // Automatically choose accurate official calculation method for the selected city
      val cityName = loc.cityName
      if (cityName.contains("مصر") || cityName.contains("القاهرة") || cityName.contains("الإسكندرية") ||
        cityName.contains("الجيزة") || cityName.contains("طنطا") || cityName.contains("المنصورة") || cityName.contains("أسيوط")
      ) {
        _selectedCalculationMethod.value = CalculationMethod.EGYPTIAN
      } else if (cityName.contains("مكة") || cityName.contains("المدينة") || cityName.contains("الرياض") ||
        cityName.contains("جدة") || cityName.contains("السعودية")
      ) {
        _selectedCalculationMethod.value = CalculationMethod.UMM_AL_QURA
      }
      recalculatePrayers()
      schedulePrayerWorks()
    }
  }

  fun adjustPrayerOffset(prayerName: String, deltaMinutes: Int) {
    val current = _minuteOffsets.value.toMutableMap()
    val newVal = (current[prayerName] ?: 0) + deltaMinutes
    current[prayerName] = newVal
    _minuteOffsets.value = current
    recalculatePrayers()
    schedulePrayerWorks()
  }

  fun resetPrayerOffsets() {
    _minuteOffsets.value = emptyMap()
    recalculatePrayers()
    schedulePrayerWorks()
  }

  fun setCalculationMethod(method: CalculationMethod) {
    _selectedCalculationMethod.value = method
    recalculatePrayers()
    schedulePrayerWorks()
  }

  private fun recalculatePrayers() {
    val loc = _userLocation.value
    val calc = PrayerTimeCalculator.calculatePrayerTimes(
      latitude = loc.latitude,
      longitude = loc.longitude,
      method = _selectedCalculationMethod.value,
      minuteOffsets = _minuteOffsets.value,
      cityName = loc.cityName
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

  fun nextAudioAyah() {
    audioPlayerManager.nextAyah()
  }

  fun previousAudioAyah() {
    audioPlayerManager.previousAyah()
  }

  fun toggleAdhanPlayPause() {
    adhanPlayerManager.togglePlayPause()
  }

  fun selectAzkarCategory(cat: String) {
    _azkarCategory.value = cat
    _azkarList.value = AzkarRepository.getAzkarByCategory(cat)
  }

  fun resetAllAzkarCounts() {
    _azkarList.value = AzkarRepository.getAzkarByCategory(_azkarCategory.value)
  }

  fun incrementZikrCount(zikrId: Int) {
    _azkarList.value = _azkarList.value.map { z ->
      if (z.id == zikrId && z.count > 0) z.copy(count = z.count - 1) else z
    }
  }

  fun incrementTasbih() {
    _tasbihCount.value = _tasbihCount.value + 1
  }

  fun resetTasbih() {
    _tasbihCount.value = 0
  }

  // Fresh Non-Repeating Azkar Methods
  fun fetchNextBrandNewZikr() {
    viewModelScope.launch {
      val fresh = roomRepo.getNextBrandNewZikr()
      _currentBrandNewZikr.value = fresh
    }
  }

  fun decrementBrandNewZikrCount(id: Int) {
    val current = _currentBrandNewZikr.value ?: return
    if (current.id == id && current.remainingCount > 0) {
      val updated = current.copy(remainingCount = current.remainingCount - 1)
      _currentBrandNewZikr.value = updated
      viewModelScope.launch {
        roomRepo.updateZikrCount(id, updated.remainingCount)
      }
    }
  }

  fun toggleZikrFavorite(id: Int, isFav: Boolean) {
    val current = _currentBrandNewZikr.value
    if (current?.id == id) {
      _currentBrandNewZikr.value = current.copy(isFavorite = isFav)
    }
    viewModelScope.launch {
      roomRepo.setZikrFavorite(id, isFav)
    }
  }


  fun setTasbihPhrase(phrase: String) {
    _selectedTasbihPhrase.value = phrase
  }

  fun handleVoiceCommand(rawText: String, onNavigate: (Int) -> Unit) {
    val clean = rawText.trim()
    val action = VoiceAssistantManager.processVoiceInput(clean)
    when (action) {
      is VoiceCommandAction.PlaySurah -> {
        openSurah(action.surah)
        playAyahAudio(action.surah, 1)
        ttsManager.speak(action.responseText)
      }
      is VoiceCommandAction.OpenSurah -> {
        if (action.ayahNumber != null) {
          openSurahAtAyah(action.surah.number, action.ayahNumber)
        } else {
          openSurah(action.surah)
        }
        ttsManager.speak(action.responseText)
      }
      is VoiceCommandAction.NavigateTab -> {
        selectTab(AppTab.entries[action.tabIndex])
        onNavigate(action.tabIndex)
        ttsManager.speak(action.responseText)
      }
      is VoiceCommandAction.StopAudio -> {
        audioPlayerManager.stopAudio()
        adhanPlayerManager.stopAdhan()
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

  fun speakText(text: String) {
    ttsManager.speak(text)
  }

  fun stopTts() {
    ttsManager.stop()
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
