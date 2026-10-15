package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.QuranRepository
import com.example.model.Bookmark
import com.example.model.ReadingBackgroundTheme
import com.example.model.Surah
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.QuranTopBar
import com.example.ui.dialogs.MorningEveningAzkarDialog
import com.example.ui.dialogs.TafsirBottomSheet
import com.example.ui.dialogs.VoiceAssistantDialog
import com.example.ui.screens.*
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.QuranViewModel

class MainActivity : ComponentActivity() {

  private val viewModel: QuranViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val azkarCat = intent.getStringExtra("OPEN_AZKAR_CATEGORY")
    if (azkarCat != null) {
      viewModel.openMorningEveningAzkar(
        if (azkarCat == "MORNING") com.example.azkar.AzkarCategory.MORNING else com.example.azkar.AzkarCategory.EVENING
      )
    }

    setContent {
      val readingTheme by viewModel.readingTheme.collectAsStateWithLifecycle()
      val isDark = readingTheme == ReadingBackgroundTheme.DARK_NIGHT

      MyApplicationTheme(darkTheme = isDark) {
        QuranAppRoot(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun QuranAppRoot(viewModel: QuranViewModel) {
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val activeSurah by viewModel.activeSurah.collectAsStateWithLifecycle()
  val activeAyahs by viewModel.activeAyahs.collectAsStateWithLifecycle()
  val readerFontSize by viewModel.readerFontSize.collectAsStateWithLifecycle()
  val readingTheme by viewModel.readingTheme.collectAsStateWithLifecycle()
  val selectedTafsirAyah by viewModel.selectedTafsirAyah.collectAsStateWithLifecycle()
  val playerState by viewModel.audioPlayerState.collectAsStateWithLifecycle()
  val qiblaState by viewModel.qiblaState.collectAsStateWithLifecycle()
  val prayerState by viewModel.prayerState.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val searchCategory by viewModel.searchCategory.collectAsStateWithLifecycle()
  val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
  val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
  val lastRead by viewModel.lastRead.collectAsStateWithLifecycle()
  val tasbihCount by viewModel.tasbihCount.collectAsStateWithLifecycle()
  val selectedTasbihPhrase by viewModel.selectedTasbihPhrase.collectAsStateWithLifecycle()
  val isTajweedColorEnabled by viewModel.isTajweedColorEnabled.collectAsStateWithLifecycle()
  val khatmaTargetDays by viewModel.khatmaTargetDays.collectAsStateWithLifecycle()
  val khatmaStartMillis by viewModel.khatmaStartMillis.collectAsStateWithLifecycle()
  val surahProgress by viewModel.surahProgress.collectAsStateWithLifecycle()
  val surahsFromRoom by viewModel.surahsFromRoom.collectAsStateWithLifecycle()

  val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
  val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
  val showVoiceDialog by viewModel.showVoiceDialog.collectAsStateWithLifecycle()
  val voiceFeedback by viewModel.voiceFeedback.collectAsStateWithLifecycle()
  val showMorningEveningDialog by viewModel.showMorningEveningDialog.collectAsStateWithLifecycle()
  val activeAzkarCategory by viewModel.activeAzkarCategory.collectAsStateWithLifecycle()
  val currentlySpokenText by viewModel.currentlySpokenText.collectAsStateWithLifecycle()

  // Full Screen Reader Screen if activeSurah is selected
  activeSurah?.let { surah ->
    val isSurahLoading by viewModel.isSurahLoading.collectAsStateWithLifecycle()
    SurahReaderScreen(
      surah = surah,
      ayahs = activeAyahs,
      isSurahLoading = isSurahLoading,
      onRetryLoadSurah = { viewModel.retryLoadSurah(surah) },
      playerState = playerState,
      fontSize = readerFontSize,
      readingTheme = readingTheme,
      isTajweedColorEnabled = isTajweedColorEnabled,
      onToggleTajweedColor = { viewModel.setTajweedColorEnabled(it) },
      isBookmarked = { s, a -> viewModel.isAyahBookmarked(s, a) },
      onToggleBookmark = { ayah -> viewModel.toggleBookmark(ayah, surah) },
      onPlayAyah = { ayah ->
        viewModel.audioManager.playAyah(ayah.surahNumber, ayah.ayahNumber, surah.nameArabic, surah.totalVerses)
      },
      onShowTafsir = { ayah -> viewModel.showTafsirForAyah(ayah) },
      onChangeFontSize = { viewModel.setFontSize(it) },
      onChangeReadingTheme = { viewModel.setReadingTheme(it) },
      onSelectReciter = { viewModel.audioManager.setReciter(it) },
      onBack = { viewModel.closeSurahReader() },
      initialAyahNumber = viewModel.getSurahLastReadAyah(surah.number),
      onRecordProgress = { sNum, aNum, text -> viewModel.recordSurahProgress(sNum, aNum, text) }
    )

    // Tafsir Modal Sheet if an Ayah is selected
    selectedTafsirAyah?.let { ayah ->
      TafsirBottomSheet(
        ayah = ayah,
        surahName = surah.nameArabic,
        onDismiss = { viewModel.dismissTafsir() },
        onPlayAudio = {
          viewModel.audioManager.playAyah(ayah.surahNumber, ayah.ayahNumber, surah.nameArabic, surah.totalVerses)
        }
      )
    }
    return
  }

  // Main navigation scaffold
  Scaffold(
    topBar = {
      QuranTopBar(
        title = when (currentTab) {
          AppTab.QURAN -> "القرآن الكريم"
          AppTab.AUDIO -> "التلاوات الصوتية"
          AppTab.AZKAR -> "الأذكار وحصن المسلم"
          AppTab.PRAYER_TIMES -> "مواقيت الصلاة"
          AppTab.QIBLA -> "اتجاه القبلة المشرفة"
          AppTab.AI -> "المساعد الصوتي الذكي"
          AppTab.SEARCH -> "البحث في القرآن والسنّة"
        },
        subtitle = when (currentTab) {
          AppTab.QIBLA -> "${qiblaState.currentCityName} • ${qiblaState.distanceToKaabaKm} كم إلى مكة"
          AppTab.AUDIO -> playerState.selectedReciter.nameArabic
          AppTab.AZKAR -> "أذكار الصباح والمساء والسبحة"
          AppTab.AI -> "مساعدك الصوتي • تحدث بالأمر الصوتي"
          else -> null
        },
        actions = {
          IconButton(
            onClick = { viewModel.openMorningEveningAzkar() },
            modifier = Modifier.testTag("top_bar_azkar_button")
          ) {
            Icon(
              imageVector = Icons.Default.WbSunny,
              contentDescription = "أذكار الصباح والمساء",
              tint = IslamicGold
            )
          }
          IconButton(
            onClick = { viewModel.openVoiceDialog() },
            modifier = Modifier.testTag("top_bar_voice_assistant_button")
          ) {
            Icon(
              imageVector = Icons.Default.Mic,
              contentDescription = "المساعد الصوتي الذكي",
              tint = IslamicGold
            )
          }
        }
      )
    },
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("main_bottom_nav_bar")
      ) {
        NavigationBarItem(
          selected = currentTab == AppTab.QURAN,
          onClick = { viewModel.switchTab(AppTab.QURAN) },
          icon = { Icon(Icons.Default.MenuBook, contentDescription = "المصحف") },
          label = { Text("المصحف", fontWeight = if (currentTab == AppTab.QURAN) FontWeight.Bold else FontWeight.Normal) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = EmeraldPrimary,
            selectedTextColor = EmeraldPrimary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
          ),
          modifier = Modifier.testTag("nav_tab_quran")
        )
        NavigationBarItem(
          selected = currentTab == AppTab.AUDIO,
          onClick = { viewModel.switchTab(AppTab.AUDIO) },
          icon = { Icon(Icons.Default.Headphones, contentDescription = "الاستماع") },
          label = { Text("الاستماع", fontWeight = if (currentTab == AppTab.AUDIO) FontWeight.Bold else FontWeight.Normal) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = EmeraldPrimary,
            selectedTextColor = EmeraldPrimary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
          ),
          modifier = Modifier.testTag("nav_tab_audio")
        )
        NavigationBarItem(
          selected = currentTab == AppTab.AZKAR,
          onClick = { viewModel.switchTab(AppTab.AZKAR) },
          icon = { Icon(Icons.Default.VolunteerActivism, contentDescription = "الأذكار") },
          label = { Text("الأذكار", fontWeight = if (currentTab == AppTab.AZKAR) FontWeight.Bold else FontWeight.Normal) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = EmeraldPrimary,
            selectedTextColor = EmeraldPrimary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
          ),
          modifier = Modifier.testTag("nav_tab_azkar")
        )
        NavigationBarItem(
          selected = currentTab == AppTab.PRAYER_TIMES,
          onClick = { viewModel.switchTab(AppTab.PRAYER_TIMES) },
          icon = { Icon(Icons.Default.AccessTime, contentDescription = "أوقات الصلاة") },
          label = { Text("الصلاة", fontWeight = if (currentTab == AppTab.PRAYER_TIMES) FontWeight.Bold else FontWeight.Normal) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = EmeraldPrimary,
            selectedTextColor = EmeraldPrimary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
          ),
          modifier = Modifier.testTag("nav_tab_prayer")
        )
        NavigationBarItem(
          selected = currentTab == AppTab.QIBLA,
          onClick = { viewModel.switchTab(AppTab.QIBLA) },
          icon = { Icon(Icons.Default.Explore, contentDescription = "القبلة") },
          label = { Text("القبلة", fontWeight = if (currentTab == AppTab.QIBLA) FontWeight.Bold else FontWeight.Normal) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = EmeraldPrimary,
            selectedTextColor = EmeraldPrimary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
          ),
          modifier = Modifier.testTag("nav_tab_qibla")
        )
        NavigationBarItem(
          selected = currentTab == AppTab.AI,
          onClick = { viewModel.switchTab(AppTab.AI) },
          icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "المساعد الذكي") },
          label = { Text("المساعد", fontWeight = if (currentTab == AppTab.AI) FontWeight.Bold else FontWeight.Normal) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = EmeraldPrimary,
            selectedTextColor = EmeraldPrimary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
          ),
          modifier = Modifier.testTag("nav_tab_ai")
        )
        NavigationBarItem(
          selected = currentTab == AppTab.SEARCH,
          onClick = { viewModel.switchTab(AppTab.SEARCH) },
          icon = { Icon(Icons.Default.AutoStories, contentDescription = "السنّة والبحث") },
          label = { Text("السنّة والبحث", fontWeight = if (currentTab == AppTab.SEARCH) FontWeight.Bold else FontWeight.Normal) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = EmeraldPrimary,
            selectedTextColor = EmeraldPrimary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
          ),
          modifier = Modifier.testTag("nav_tab_search")
        )
      }
    },
    modifier = Modifier.fillMaxSize()
  ) { paddingValues ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      // Tab Content
      when (currentTab) {
        AppTab.QURAN -> {
          SurahListScreen(
            surahsFromRoom = surahsFromRoom,
            onSelectSurah = { viewModel.openSurah(it) },
            onPlaySurah = { surah ->
              viewModel.audioManager.playAyah(surah.number, 1, surah.nameArabic, surah.totalVerses)
            },
            lastRead = lastRead,
            onResumeLastRead = { bookmark ->
              val surah = QuranRepository.surahsList.find { it.number == bookmark.surahNumber }
                ?: QuranRepository.surahsList[0]
              viewModel.openSurah(surah)
            },
            surahProgress = surahProgress,
            playerState = playerState,
            onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
            onNext = { viewModel.audioManager.nextAyah() },
            onPrevious = { viewModel.audioManager.previousAyah() },
            onStop = { viewModel.audioManager.stop() },
            onOpenAudioPlayer = { viewModel.switchTab(AppTab.AUDIO) }
          )
        }
        AppTab.AUDIO -> {
          AudioScreen(
            playerState = playerState,
            audioManager = viewModel.audioManager,
            onOpenSurahReader = { viewModel.openSurah(it) }
          )
        }
        AppTab.AZKAR -> {
          AzkarScreen(azkarManager = viewModel.azkarManager)
        }
        AppTab.PRAYER_TIMES -> {
          PrayerTimesScreen(
            prayerState = prayerState,
            prayerTimesManager = viewModel.prayerTimesManager
          )
        }
        AppTab.QIBLA -> {
          QiblaScreen(
            qiblaState = qiblaState,
            qiblaManager = viewModel.qiblaManager
          )
        }
        AppTab.AI -> {
          IslamicAiScreen(
            messages = aiMessages,
            isLoading = isAiLoading,
            onSendMessage = { viewModel.sendAiMessage(it) },
            onVoiceClick = { viewModel.openVoiceDialog() },
            onToggleSpeech = { viewModel.toggleAiSpeech(it) },
            currentlySpokenText = currentlySpokenText
          )
        }
        AppTab.SEARCH -> {
          SearchAndStoriesScreen(
            searchQuery = searchQuery,
            searchCategory = searchCategory,
            searchResults = searchResults,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            onCategoryChange = { viewModel.setSearchCategory(it) },
            onSelectSurah = { viewModel.openSurah(it) },
            onPlayAyah = { ayah, surah ->
              viewModel.audioManager.playAyah(ayah.surahNumber, ayah.ayahNumber, surah.nameArabic, surah.totalVerses)
            },
            onShowTafsir = { ayah, _ ->
              viewModel.showTafsirForAyah(ayah)
            },
            bookmarks = bookmarks,
            tasbihCount = tasbihCount,
            selectedTasbihPhrase = selectedTasbihPhrase,
            tasbihPhrases = viewModel.tasbihPhrases,
            khatmaTargetDays = khatmaTargetDays,
            khatmaStartMillis = khatmaStartMillis,
            lastReadBookmark = lastRead,
            onSetKhatmaTargetDays = { viewModel.setKhatmaTargetDays(it) },
            onResetKhatma = { viewModel.resetKhatma() },
            onIncrementTasbih = { viewModel.incrementTasbih() },
            onResetTasbih = { viewModel.resetTasbih() },
            onSelectTasbihPhrase = { viewModel.selectTasbihPhrase(it) },
            onSelectBookmark = { bookmark ->
              val surah = QuranRepository.surahsList.find { it.number == bookmark.surahNumber }
                ?: QuranRepository.surahsList[0]
              viewModel.openSurah(surah)
            }
          )
        }
      }

      // Floating Mini Audio Player pinned at the bottom above the NavigationBar
      MiniAudioPlayerBar(
        playerState = playerState,
        onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
        onNext = { viewModel.audioManager.nextAyah() },
        onPrevious = { viewModel.audioManager.previousAyah() },
        onStop = { viewModel.audioManager.stop() },
        onBarClick = {
          viewModel.switchTab(AppTab.AUDIO)
        },
        modifier = Modifier.align(Alignment.BottomCenter)
      )
    }
  }

  // Global Tafsir Bottom Sheet
  selectedTafsirAyah?.let { ayah ->
    val surah = QuranRepository.surahsList.find { it.number == ayah.surahNumber }
    TafsirBottomSheet(
      ayah = ayah,
      surahName = surah?.nameArabic ?: "",
      onDismiss = { viewModel.dismissTafsir() },
      onPlayAudio = {
        viewModel.audioManager.playAyah(
          ayah.surahNumber,
          ayah.ayahNumber,
          surah?.nameArabic ?: "",
          surah?.totalVerses ?: 7
        )
      }
    )
  }

  // Voice Assistant Modal Dialog (Like Alexa and Gemini)
  if (showVoiceDialog) {
    VoiceAssistantDialog(
      onDismiss = { viewModel.dismissVoiceDialog() },
      onProcessVoiceCommand = { command ->
        viewModel.handleVoiceCommand(command)
      },
      lastFeedback = voiceFeedback
    )
  }

  // Morning and Evening Azkar Quick Popup Dialog
  if (showMorningEveningDialog) {
    MorningEveningAzkarDialog(
      azkarManager = viewModel.azkarManager,
      initialCategory = activeAzkarCategory,
      onDismiss = { viewModel.closeMorningEveningAzkar() }
    )
  }
}
