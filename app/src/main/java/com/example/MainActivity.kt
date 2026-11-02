package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CalculationMethod
import com.example.ui.dialogs.SettingsDialog
import com.example.ui.dialogs.VoiceAssistantDialog
import com.example.ui.screens.*
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.IslamicGreenDark
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.QuranViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: QuranViewModel = viewModel()
      val themeColors by viewModel.themeColors.collectAsStateWithLifecycle()
      MyApplicationTheme(themeColors = themeColors) {
        CompositionLocalProvider(
          LocalContentColor provides Color(themeColors.textHex)
        ) {
          MainAppContent(viewModel = viewModel)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: QuranViewModel = viewModel()) {
  val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
  val selectedSurah by viewModel.selectedSurah.collectAsStateWithLifecycle()
  val currentVerses by viewModel.currentVerses.collectAsStateWithLifecycle()
  val isLoadingVerses by viewModel.isLoadingVerses.collectAsStateWithLifecycle()
  val readerFontSize by viewModel.readerFontSize.collectAsStateWithLifecycle()
  val bookmarkedAyahs by viewModel.bookmarkedAyahs.collectAsStateWithLifecycle()
  val targetAyahNumber by viewModel.targetAyahNumber.collectAsStateWithLifecycle()

  val quranPlayerState by viewModel.quranPlayerState.collectAsStateWithLifecycle()
  val adhanPlayerState by viewModel.adhanPlayerState.collectAsStateWithLifecycle()
  val qiblaState by viewModel.qiblaState.collectAsStateWithLifecycle()

  val userLocation by viewModel.userLocation.collectAsStateWithLifecycle()
  val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
  val selectedCalculationMethod by viewModel.selectedCalculationMethod.collectAsStateWithLifecycle()
  val minuteOffsets by viewModel.minuteOffsets.collectAsStateWithLifecycle()

  val azkarCategory by viewModel.azkarCategory.collectAsStateWithLifecycle()
  val azkarList by viewModel.azkarList.collectAsStateWithLifecycle()
  val tasbihCount by viewModel.tasbihCount.collectAsStateWithLifecycle()
  val selectedTasbihPhrase by viewModel.selectedTasbihPhrase.collectAsStateWithLifecycle()

  val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
  val isAiThinking by viewModel.isAiThinking.collectAsStateWithLifecycle()
  val isAiVoiceEnabled by viewModel.isAiVoiceEnabled.collectAsStateWithLifecycle()
  val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

  val isAutoTafseerAudioEnabled by viewModel.isAutoTafseerAudioEnabled.collectAsStateWithLifecycle()
  val playingTafseerAyah by viewModel.playingTafseerAyah.collectAsStateWithLifecycle()
  val favoriteAyahs by viewModel.favoriteAyahs.collectAsStateWithLifecycle()
  val favoriteAyahsList by viewModel.allFavoritesList.collectAsStateWithLifecycle(initialValue = emptyList())
  val roomHadiths by viewModel.roomHadithsList.collectAsStateWithLifecycle(initialValue = emptyList())
  val roomSunan by viewModel.roomSunanList.collectAsStateWithLifecycle(initialValue = emptyList())
  val appThemeMode by viewModel.appThemeMode.collectAsStateWithLifecycle()
  val themeColors by viewModel.themeColors.collectAsStateWithLifecycle()
  val khatmahCurrentJuz by viewModel.khatmahCurrentJuz.collectAsStateWithLifecycle()
  val isPrayerNotificationsEnabled by viewModel.isPrayerNotificationsEnabled.collectAsStateWithLifecycle()
  val currentBrandNewZikr by viewModel.currentBrandNewZikr.collectAsStateWithLifecycle()
  val seenAzkarCount by viewModel.seenAzkarCount.collectAsStateWithLifecycle(initialValue = 0)
  val allSeenZikrs by viewModel.allSeenZikrsList.collectAsStateWithLifecycle(initialValue = emptyList())

  var isVoiceAssistantOpen by remember { mutableStateOf(false) }
  var isSettingsDialogOpen by remember { mutableStateOf(false) }

  // If a Surah is opened, show SurahReaderScreen with BackHandler
  if (selectedSurah != null) {
    SurahReaderScreen(
      surah = selectedSurah!!,
      verses = currentVerses,
      isLoading = isLoadingVerses,
      bookmarkedAyahs = bookmarkedAyahs,
      playerState = quranPlayerState,
      fontSize = readerFontSize,
      targetAyah = targetAyahNumber,
      onBack = { viewModel.closeSurahReader() },
      onPlayAyah = { s, a -> viewModel.playAyahAudio(s, a) },
      onTogglePlayPause = { viewModel.toggleAudioPlayPause() },
      onToggleBookmark = { s, a -> viewModel.toggleBookmark(s, a) },
      onNextSurah = { viewModel.nextSurah() },
      onPreviousSurah = { viewModel.previousSurah() },
      onIncreaseFontSize = { viewModel.increaseFontSize() },
      onDecreaseFontSize = { viewModel.decreaseFontSize() },
      onSetPlaybackMode = { mode -> viewModel.setPlaybackMode(mode) },
      onSpeakTafseer = { tafseerText -> viewModel.speakText(tafseerText) },
      isAutoTafseerAudioEnabled = isAutoTafseerAudioEnabled,
      onToggleAutoTafseerAudio = { viewModel.toggleAutoTafseerAudio() },
      playingTafseerAyah = playingTafseerAyah,
      onToggleTafseerAudio = { ayahNum ->
        val s = selectedSurah
        if (s != null) {
          viewModel.toggleTafseerAudio(s.number, ayahNum)
        }
      },
      favoriteAyahs = favoriteAyahs,
      onToggleFavorite = { s, a -> viewModel.toggleFavorite(s, a) },
      themeMode = appThemeMode,
      themeBgColor = themeColors.bgHex,
      themeTextColor = themeColors.textHex,
      themeCardColor = themeColors.cardHex,
      isTajweedEnabled = themeColors.isTajweedEnabled,
      onOpenSettings = { isSettingsDialogOpen = true },
      onToggleDayNight = { viewModel.toggleDayNightMode() }
    )
  } else {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = Color(themeColors.bgHex),
      topBar = {
        TopAppBar(
          title = {
            Column {
              Text(
                text = "القرآن الكريم والقبلة",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
              Text(
                text = "تلاوة • تفسير • أذان • مواقيت الصلاة",
                fontSize = 11.sp,
                color = IslamicGold
              )
            }
          },
          actions = {

            // Quick Jump to Bookmark / Last Read
            if (bookmarkedAyahs.isNotEmpty()) {
              IconButton(
                onClick = {
                  val firstBm = bookmarkedAyahs.firstOrNull()
                  if (firstBm != null) {
                    val parts = firstBm.split(":")
                    if (parts.size == 2) {
                      val sNum = parts[0].toIntOrNull() ?: 1
                      val aNum = parts[1].toIntOrNull() ?: 1
                      viewModel.openSurahAtAyah(sNum, aNum)
                    }
                  }
                },
                modifier = Modifier.testTag("bookmark_jump_button")
              ) {
                Icon(
                  imageVector = Icons.Default.Bookmark,
                  contentDescription = "متابعة القراءة من العلامة المرجعية",
                  tint = IslamicGold
                )
              }
            }

            // Quick Day / Night Mode Toggle (حماية العين - التبديل الفوري بين الوضع النهاري والليلي)
            IconButton(
              onClick = { viewModel.toggleDayNightMode() },
              modifier = Modifier.testTag("day_night_toggle_button")
            ) {
              Icon(
                imageVector = if (themeColors.isDarkBg) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = if (themeColors.isDarkBg) "التبديل إلى الوضع النهاري" else "التبديل إلى الوضع الليلي لحماية العين",
                tint = if (themeColors.isDarkBg) IslamicGold else Color.White
              )
            }

            // Settings Dialog Button (مكان الإعدادات الشاملة)
            IconButton(
              onClick = { isSettingsDialogOpen = true },
              modifier = Modifier.testTag("main_settings_button")
            ) {
              Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "الإعدادات العامة والمظهر",
                tint = Color.White
              )
            }

            // Voice Assistant Button (يظهر فقط عند توفر الإنترنت ويختفي عند انقطاعه)
            if (isOnline) {
              IconButton(
                onClick = { isVoiceAssistantOpen = true },
                modifier = Modifier.testTag("voice_assistant_top_button")
              ) {
                Icon(
                  imageVector = Icons.Default.Mic,
                  contentDescription = "المساعد الصوتي الذكي",
                  tint = IslamicGold
                )
              }
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = if (themeColors.isDarkBg) Color(0xFF141C16) else IslamicGreen,
            titleContentColor = Color.White
          )
        )
      },
      bottomBar = {
        NavigationBar(
          containerColor = Color(themeColors.cardHex),
          tonalElevation = 8.dp
        ) {
          AppTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            NavigationBarItem(
              selected = isSelected,
              onClick = { viewModel.selectTab(tab) },
              icon = {
                val icon = when (tab) {
                  AppTab.QURAN -> Icons.Default.MenuBook
                  AppTab.PRAYERS -> Icons.Default.AccessTime
                  AppTab.QIBLA -> Icons.Default.Explore
                  AppTab.AUDIO -> Icons.Default.Headphones
                  AppTab.SEARCH -> Icons.Default.FavoriteBorder
                }
                Icon(
                  imageVector = icon,
                  contentDescription = tab.title,
                  tint = if (isSelected) (if (themeColors.isDarkBg) IslamicGold else IslamicGreen)
                         else if (themeColors.isDarkBg) Color(0xFF9E9E9E) else Color.Gray
                )
              },
              label = {
                Text(
                  text = when (tab) {
                    AppTab.QURAN -> "المصحف"
                    AppTab.PRAYERS -> "المواقيت"
                    AppTab.QIBLA -> "القبلة"
                    AppTab.AUDIO -> "التلاوات"
                    AppTab.SEARCH -> "الأذكار والمرئيات"
                  },
                  fontSize = 11.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color = if (isSelected) (if (themeColors.isDarkBg) IslamicGold else IslamicGreen)
                          else if (themeColors.isDarkBg) Color(0xFF9E9E9E) else Color.Gray
                )
              },
              colors = NavigationBarItemDefaults.colors(
                indicatorColor = (if (themeColors.isDarkBg) IslamicGold else IslamicGreen).copy(alpha = 0.16f)
              )
            )
          }
        }
      },
      floatingActionButton = {
        if (isOnline) {
          FloatingActionButton(
            onClick = { isVoiceAssistantOpen = true },
            containerColor = IslamicGreen,
            contentColor = IslamicGold,
            shape = CircleShape,
            modifier = Modifier.testTag("voice_assistant_fab")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "المساعد الصوتي الذكي",
                tint = IslamicGold
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "المساعد الذكي",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            }
          }
        }
      }
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        when (selectedTab) {
          AppTab.QURAN -> {
            QuranListScreen(
              surahs = viewModel.surahsList,
              onSurahClick = { surah -> viewModel.openSurah(surah) },
              onPlaySurah = { surah ->
                viewModel.openSurah(surah)
                viewModel.playAyahAudio(surah, 1)
              },
              onAyahClick = { sNum, aNum -> viewModel.openSurahAtAyah(sNum, aNum) },
              onSearchAyahs = { query -> viewModel.searchAyahs(query) },
              favoriteAyahsList = favoriteAyahsList,
              onRemoveFavorite = { s, a -> viewModel.removeFavorite(s, a) },
              userLocation = userLocation,
              prayerTimes = prayerTimes,
              qiblaState = qiblaState,
              onOpenPrayersTab = { viewModel.selectTab(AppTab.PRAYERS) },
              onOpenQiblaTab = { viewModel.selectTab(AppTab.QIBLA) }
            )
          }

          AppTab.PRAYERS -> {
            PrayerTimesScreen(
              prayerTimes = prayerTimes,
              userLocation = userLocation,
              selectedMethod = selectedCalculationMethod,
              adhanPlayerState = adhanPlayerState,
              onRefreshLocation = { viewModel.refreshLocation() },
              onMethodChange = { method -> viewModel.setCalculationMethod(method) },
              onToggleAdhan = { viewModel.toggleAdhanPlayPause() },
              onSelectCity = { city -> viewModel.selectPredefinedCity(city) },
              minuteOffsets = minuteOffsets,
              onAdjustOffset = { name, delta -> viewModel.adjustPrayerOffset(name, delta) },
              onResetOffsets = { viewModel.resetPrayerOffsets() },
              onSelectVoice = { viewModel.setAdhanVoice(it) },
              isNotificationsEnabled = isPrayerNotificationsEnabled,
              onToggleNotifications = { viewModel.setPrayerNotificationsEnabled(it) },
              onTestNotification = { viewModel.triggerTestPrayerNotification() }
            )
          }

          AppTab.QIBLA -> {
            QiblaScreen(
              qiblaState = qiblaState,
              userLocation = userLocation,
              onRefreshLocation = { viewModel.refreshLocation() },
              onSelectCity = { city -> viewModel.selectPredefinedCity(city) },
              onStartCompass = { viewModel.startQiblaCompass() },
              onStopCompass = { viewModel.stopQiblaCompass() },
              onManualHeadingChange = { angle -> viewModel.setManualQiblaAzimuth(angle) }
            )
          }

          AppTab.AUDIO -> {
            AudioScreen(
              playerState = quranPlayerState,
              surahs = viewModel.surahsList,
              onPlaySurah = { surah -> viewModel.playAyahAudio(surah, 1) },
              onTogglePlayPause = { viewModel.toggleAudioPlayPause() },
              onNextAyah = { viewModel.nextAudioAyah() },
              onPreviousAyah = { viewModel.previousAudioAyah() },
              onSelectReciter = { reciter -> viewModel.audioPlayerManager.setReciter(reciter) }
            )
          }

          AppTab.SEARCH -> {
            SearchAndStoriesScreen(
              azkarList = azkarList,
              currentCategory = azkarCategory,
              tasbihCount = tasbihCount,
              selectedTasbihPhrase = selectedTasbihPhrase,
              onCategorySelected = { cat -> viewModel.selectAzkarCategory(cat) },
              onIncrementZikr = { id -> viewModel.incrementZikrCount(id) },
              onIncrementTasbih = { viewModel.incrementTasbih() },
              onResetTasbih = { viewModel.resetTasbih() },
              onTasbihPhraseSelected = { phrase -> viewModel.setTasbihPhrase(phrase) },
              roomHadiths = roomHadiths,
              roomSunan = roomSunan,
              onToggleHadithFavorite = { id, isFav -> viewModel.toggleHadithFavorite(id, isFav) },
              onToggleSunnahCompleted = { id, isComp -> viewModel.toggleSunnahCompleted(id, isComp) },
              onToggleSunnahFavorite = { id, isFav -> viewModel.toggleSunnahFavorite(id, isFav) },
              onResetAzkarCounts = { viewModel.resetAllAzkarCounts() },
              brandNewZikr = currentBrandNewZikr,
              seenAzkarCount = seenAzkarCount,
              allSeenZikrs = allSeenZikrs,
              onFetchNextBrandNewZikr = { viewModel.fetchNextBrandNewZikr() },
              onDecrementBrandNewZikrCount = { id -> viewModel.decrementBrandNewZikrCount(id) },
              onToggleZikrFavorite = { id, isFav -> viewModel.toggleZikrFavorite(id, isFav) }
            )
          }
        }
      }
    }
  }

  // Voice Assistant Dialog (يظهر فقط عند توفر الإنترنت ويختفي تماماً بدونه)
  if (isOnline) {
    VoiceAssistantDialog(
      isOpen = isVoiceAssistantOpen,
      aiMessages = aiMessages,
      isThinking = isAiThinking,
      isTtsSpeaking = false,
      isVoiceEnabled = isAiVoiceEnabled,
      onDismiss = { isVoiceAssistantOpen = false },
      onSendMessage = { q ->
        viewModel.handleVoiceCommand(q) { tabIdx ->
          // Tab handled inside viewModel
        }
      },
      onStopTts = { viewModel.stopTts() },
      onSpeakText = { t -> viewModel.speakText(t) },
      onToggleVoice = { viewModel.toggleAiVoice() }
    )
  }


  // Unified Settings Dialog (مكان الإعدادات الشاملة المجمعة)
  SettingsDialog(
    isOpen = isSettingsDialogOpen,
    currentTheme = appThemeMode,
    fontSize = readerFontSize,
    isAutoTafseerAudioEnabled = isAutoTafseerAudioEnabled,
    selectedCalculationMethod = selectedCalculationMethod,
    isAiVoiceEnabled = isAiVoiceEnabled,
    onDismiss = { isSettingsDialogOpen = false },
    onSelectTheme = { viewModel.setAppTheme(it) },
    onFontSizeChange = { viewModel.setReaderFontSize(it) },
    onIncreaseFontSize = { viewModel.increaseFontSize() },
    onDecreaseFontSize = { viewModel.decreaseFontSize() },
    onResetFontSize = { viewModel.resetFontSize() },
    onToggleAutoTafseerAudio = { viewModel.toggleAutoTafseerAudio() },
    onSelectCalculationMethod = { viewModel.setCalculationMethod(it) },
    onToggleAiVoice = { viewModel.toggleAiVoice() },
    selectedAdhanVoice = adhanPlayerState.selectedVoice,
    isAdhanPlaying = adhanPlayerState.isPlaying,
    onSelectAdhanVoice = { viewModel.setAdhanVoice(it) },
    onTogglePlayAdhan = { viewModel.toggleAdhanPlayPause() },
    khatmahCurrentJuz = khatmahCurrentJuz,
    onIncrementKhatmah = { viewModel.incrementKhatmah() },
    onResetKhatmah = { viewModel.resetKhatmah() },
    themeColors = themeColors,
    onSelectThemeIndex = { viewModel.setThemeByIndex(it) },
    onBgRgbChange = { r, g, b -> viewModel.setBgRgb(r, g, b) },
    onTextRgbChange = { r, g, b -> viewModel.setTextRgb(r, g, b) },
    onToggleTajweed = { viewModel.setTajweedEnabled(it) },
    onBgSliderChange = { hue, isDark -> viewModel.updateBackgroundSlider(hue, isDark) },
    onTextSliderChange = { hue -> viewModel.updateTextSlider(hue) },
    onToggleBgDark = { isDark -> viewModel.toggleBackgroundDark(isDark) },
    isPrayerNotificationsEnabled = isPrayerNotificationsEnabled,
    onTogglePrayerNotifications = { viewModel.setPrayerNotificationsEnabled(it) },
    onTestPrayerNotification = { viewModel.triggerTestPrayerNotification() }
  )
}

