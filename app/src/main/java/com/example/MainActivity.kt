package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.Surah
import com.example.ui.dialogs.VoiceAssistantDialog
import com.example.ui.screens.*
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.QuranViewModel

class MainActivity : ComponentActivity() {

  private val viewModel: QuranViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      MyApplicationTheme {
        MainAppContent(viewModel)
      }
    }
  }
}

@Composable
fun MainAppContent(viewModel: QuranViewModel) {
  val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
  val selectedSurah by viewModel.selectedSurah.collectAsStateWithLifecycle()
  val currentVerses by viewModel.currentVerses.collectAsStateWithLifecycle()
  val isLoadingVerses by viewModel.isLoadingVerses.collectAsStateWithLifecycle()
  val bookmarkedAyahs by viewModel.bookmarkedAyahs.collectAsStateWithLifecycle()
  val targetAyahNumber by viewModel.targetAyahNumber.collectAsStateWithLifecycle()
  val isAiVoiceEnabled by viewModel.isAiVoiceEnabled.collectAsStateWithLifecycle()
  val readerFontSize by viewModel.readerFontSize.collectAsStateWithLifecycle()

  val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
  val userLocation by viewModel.userLocation.collectAsStateWithLifecycle()
  val selectedMethod by viewModel.selectedCalculationMethod.collectAsStateWithLifecycle()

  val quranPlayerState by viewModel.quranPlayerState.collectAsStateWithLifecycle()
  val adhanPlayerState by viewModel.adhanPlayerState.collectAsStateWithLifecycle()
  val qiblaState by viewModel.qiblaState.collectAsStateWithLifecycle()
  val minuteOffsets by viewModel.minuteOffsets.collectAsStateWithLifecycle()

  val azkarList by viewModel.azkarList.collectAsStateWithLifecycle()
  val currentCategory by viewModel.azkarCategory.collectAsStateWithLifecycle()
  val tasbihCount by viewModel.tasbihCount.collectAsStateWithLifecycle()
  val selectedTasbihPhrase by viewModel.selectedTasbihPhrase.collectAsStateWithLifecycle()

  val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
  val isAiThinking by viewModel.isAiThinking.collectAsStateWithLifecycle()
  val isTtsSpeaking by viewModel.ttsManager.isSpeaking.collectAsStateWithLifecycle()

  var isAssistantDialogOpen by remember { mutableStateOf(false) }

  // Permissions launcher
  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { permissions ->
    val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    if (locationGranted) {
      viewModel.refreshLocation()
    }
  }

  LaunchedEffect(Unit) {
    val neededPermissions = mutableListOf(
      Manifest.permission.ACCESS_FINE_LOCATION,
      Manifest.permission.ACCESS_COARSE_LOCATION,
      Manifest.permission.RECORD_AUDIO
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      neededPermissions.add(Manifest.permission.POST_NOTIFICATIONS)
    }
    permissionLauncher.launch(neededPermissions.toTypedArray())
  }

  // If a Surah is opened for reading, show reader screen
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
      onPlayAyah = { surah, ayahNum -> viewModel.playAyahAudio(surah, ayahNum) },
      onTogglePlayPause = { viewModel.toggleAudioPlayPause() },
      onToggleBookmark = { sNum, aNum -> viewModel.toggleBookmark(sNum, aNum) },
      onNextSurah = { viewModel.nextSurah() },
      onPreviousSurah = { viewModel.previousSurah() },
      onIncreaseFontSize = { viewModel.increaseFontSize() },
      onDecreaseFontSize = { viewModel.decreaseFontSize() },
      onSetPlaybackMode = { viewModel.setPlaybackMode(it) }
    )
  } else {
    Scaffold(
      topBar = {
        Surface(
          color = IslamicGreen,
          shadowElevation = 4.dp
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "القرآن الكريم والقبلة",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
              Text(
                text = "مواقيت الصلاة • الأذان • المساعد الإسلامي",
                fontSize = 11.sp,
                color = IslamicGold
              )
            }

            // Quick Assistant Voice Trigger
            IconButton(
              onClick = { isAssistantDialogOpen = true },
              modifier = Modifier
                .clip(CircleShape)
                .background(IslamicGold.copy(alpha = 0.2f))
                .testTag("top_assistant_button")
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "المساعد الذكي",
                tint = IslamicGold
              )
            }
          }
        }
      },
      bottomBar = {
        Column {
          // Mini Quran Audio Player Bar if playing
          if (quranPlayerState.currentSurah != null) {
            Surface(
              color = IslamicGreen,
              shadowElevation = 8.dp,
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = IslamicGold,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(
                      text = "سورة ${quranPlayerState.currentSurah?.nameArabic} (الآية ${quranPlayerState.currentAyahNumber})",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color.White
                    )
                    Text(
                      text = quranPlayerState.selectedReciter.nameArabic,
                      fontSize = 11.sp,
                      color = Color.White.copy(alpha = 0.8f)
                    )
                  }
                }

                Row {
                  IconButton(onClick = { viewModel.audioPlayerManager.previousAyah() }) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "السابق", tint = Color.White)
                  }
                  IconButton(onClick = { viewModel.toggleAudioPlayPause() }) {
                    Icon(
                      imageVector = if (quranPlayerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                      contentDescription = if (quranPlayerState.isPlaying) "إيقاف" else "تشغيل",
                      tint = IslamicGold
                    )
                  }
                  IconButton(onClick = { viewModel.audioPlayerManager.nextAyah() }) {
                    Icon(Icons.Default.SkipNext, contentDescription = "التالي", tint = Color.White)
                  }
                }
              }
            }
          }

          // Main Navigation Bar
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
          ) {
            NavigationBarItem(
              selected = selectedTab == AppTab.QURAN,
              onClick = { viewModel.selectTab(AppTab.QURAN) },
              icon = { Icon(Icons.Default.MenuBook, contentDescription = "المصحف") },
              label = { Text(AppTab.QURAN.title) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = IslamicGreen,
                selectedTextColor = IslamicGreen,
                indicatorColor = IslamicGreen.copy(alpha = 0.15f)
              ),
              modifier = Modifier.testTag("tab_quran")
            )

            NavigationBarItem(
              selected = selectedTab == AppTab.PRAYERS,
              onClick = { viewModel.selectTab(AppTab.PRAYERS) },
              icon = { Icon(Icons.Default.AccessTime, contentDescription = "المواقيت") },
              label = { Text(AppTab.PRAYERS.title) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = IslamicGreen,
                selectedTextColor = IslamicGreen,
                indicatorColor = IslamicGreen.copy(alpha = 0.15f)
              ),
              modifier = Modifier.testTag("tab_prayers")
            )

            NavigationBarItem(
              selected = selectedTab == AppTab.QIBLA,
              onClick = { viewModel.selectTab(AppTab.QIBLA) },
              icon = { Icon(Icons.Default.Explore, contentDescription = "القبلة") },
              label = { Text(AppTab.QIBLA.title) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = IslamicGreen,
                selectedTextColor = IslamicGreen,
                indicatorColor = IslamicGreen.copy(alpha = 0.15f)
              ),
              modifier = Modifier.testTag("tab_qibla")
            )

            NavigationBarItem(
              selected = selectedTab == AppTab.AUDIO,
              onClick = { viewModel.selectTab(AppTab.AUDIO) },
              icon = { Icon(Icons.Default.Headphones, contentDescription = "التلاوات") },
              label = { Text(AppTab.AUDIO.title) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = IslamicGreen,
                selectedTextColor = IslamicGreen,
                indicatorColor = IslamicGreen.copy(alpha = 0.15f)
              ),
              modifier = Modifier.testTag("tab_audio")
            )

            NavigationBarItem(
              selected = selectedTab == AppTab.SEARCH,
              onClick = { viewModel.selectTab(AppTab.SEARCH) },
              icon = { Icon(Icons.Default.Spa, contentDescription = "الأذكار والسبحة") },
              label = { Text(AppTab.SEARCH.title) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = IslamicGreen,
                selectedTextColor = IslamicGreen,
                indicatorColor = IslamicGreen.copy(alpha = 0.15f)
              ),
              modifier = Modifier.testTag("tab_search")
            )
          }
        }
      },
      floatingActionButton = {
        FloatingActionButton(
          onClick = { isAssistantDialogOpen = true },
          containerColor = IslamicGold,
          contentColor = Color.Black,
          modifier = Modifier.testTag("fab_voice_assistant")
        ) {
          Icon(Icons.Default.Mic, contentDescription = "المساعد الصوتي والإسلامي")
        }
      }
    ) { paddingValues ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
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
              onSearchAyahs = { query -> viewModel.searchAyahs(query) }
            )
          }
          AppTab.PRAYERS -> {
            PrayerTimesScreen(
              prayerTimes = prayerTimes,
              userLocation = userLocation,
              selectedMethod = selectedMethod,
              adhanPlayerState = adhanPlayerState,
              onRefreshLocation = { viewModel.refreshLocation() },
              onMethodChange = { viewModel.setCalculationMethod(it) },
              onToggleAdhan = { viewModel.toggleAdhanPlayPause() },
              onSelectCity = { viewModel.selectPredefinedCity(it) },
              minuteOffsets = minuteOffsets,
              onAdjustOffset = { name, delta -> viewModel.adjustPrayerOffset(name, delta) },
              onResetOffsets = { viewModel.resetPrayerOffsets() }
            )
          }
          AppTab.QIBLA -> {
            QiblaScreen(qiblaState = qiblaState)
          }
          AppTab.AUDIO -> {
            AudioScreen(
              playerState = quranPlayerState,
              surahs = viewModel.surahsList,
              onReciterSelected = { viewModel.setReciter(it) },
              onPlaySurah = { surah, ayah ->
                viewModel.playAyahAudio(surah, ayah)
              },
              onTogglePlayPause = { viewModel.toggleAudioPlayPause() },
              onNextAyah = { viewModel.audioPlayerManager.nextAyah() },
              onPreviousAyah = { viewModel.audioPlayerManager.previousAyah() }
            )
          }
          AppTab.SEARCH -> {
            SearchAndStoriesScreen(
              azkarList = azkarList,
              currentCategory = currentCategory,
              tasbihCount = tasbihCount,
              selectedTasbihPhrase = selectedTasbihPhrase,
              onCategorySelected = { viewModel.selectAzkarCategory(it) },
              onIncrementZikr = { viewModel.incrementZikrCount(it) },
              onIncrementTasbih = { viewModel.incrementTasbih() },
              onResetTasbih = { viewModel.resetTasbih() },
              onTasbihPhraseSelected = { viewModel.setTasbihPhrase(it) }
            )
          }
        }
      }
    }
  }

  // Voice & Islamic AI Assistant Dialog
  VoiceAssistantDialog(
    isOpen = isAssistantDialogOpen,
    aiMessages = aiMessages,
    isThinking = isAiThinking,
    isTtsSpeaking = isTtsSpeaking,
    isVoiceEnabled = isAiVoiceEnabled,
    onDismiss = {
      isAssistantDialogOpen = false
      viewModel.ttsManager.stop()
    },
    onSendMessage = { query ->
      viewModel.handleVoiceCommand(query) { tabIdx ->
        isAssistantDialogOpen = false
      }
    },
    onStopTts = { viewModel.ttsManager.stop() },
    onSpeakText = { text -> viewModel.toggleSpeakMessage(text) },
    onToggleVoice = { viewModel.toggleAiVoice() }
  )
}
