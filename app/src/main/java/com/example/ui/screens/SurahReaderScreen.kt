package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PlaybackMode
import com.example.audio.QuranPlayerState
import com.example.data.QuranJuzHizbData
import com.example.data.TafseerRepository
import com.example.data.TafseerSource
import com.example.model.Ayah
import com.example.model.Surah
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.QuranPageBgLight
import com.example.ui.theme.TajweedColorizer
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
  surah: Surah,
  verses: List<Ayah>,
  isLoading: Boolean,
  bookmarkedAyahs: Set<String>,
  playerState: QuranPlayerState,
  fontSize: Float,
  onBack: () -> Unit,
  onPlayAyah: (Surah, Int) -> Unit,
  onTogglePlayPause: () -> Unit,
  onToggleBookmark: (Int, Int) -> Unit,
  onNextSurah: () -> Unit,
  onPreviousSurah: () -> Unit,
  onIncreaseFontSize: () -> Unit,
  onDecreaseFontSize: () -> Unit,
  onSetPlaybackMode: (PlaybackMode) -> Unit,
  targetAyah: Int? = null,
  onSpeakTafseer: (String) -> Unit = {},
  isAutoTafseerAudioEnabled: Boolean = false,
  onToggleAutoTafseerAudio: () -> Unit = {},
  playingTafseerAyah: Int? = null,
  onToggleTafseerAudio: (Int) -> Unit = {},
  favoriteAyahs: Set<String> = emptySet(),
  onToggleFavorite: (Surah, Ayah) -> Unit = { _, _ -> },
  themeMode: com.example.viewmodel.AppThemeMode = com.example.viewmodel.AppThemeMode.PARCHMENT,
  themeBgColor: Long? = null,
  themeTextColor: Long? = null,
  themeCardColor: Long? = null,
  isTajweedEnabled: Boolean = true,
  onOpenSettings: () -> Unit = {},
  onToggleDayNight: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }
  val context = LocalContext.current
  val listState = rememberLazyListState()

  val effectiveBg = themeBgColor ?: themeMode.bgHex
  val effectiveText = themeTextColor ?: themeMode.textHex
  val effectiveCard = themeCardColor ?: themeMode.cardHex

  // Auto-scroll states
  var isAutoScrolling by remember { mutableStateOf(false) }
  var scrollSpeedLevel by remember { mutableFloatStateOf(1.5f) }
  var showPlaybackMenu by remember { mutableStateOf(false) }

  // Expanded Tafseer tracker: map of ayahNumber -> isExpanded
  var expandedTafseerAyah by remember { mutableStateOf<Int?>(null) }
  var currentTafseerSource by remember { mutableStateOf(TafseerSource.MUYASSAR) }

  // Smooth Auto-scroll coroutine
  LaunchedEffect(isAutoScrolling, scrollSpeedLevel) {
    if (isAutoScrolling) {
      while (isAutoScrolling && isActive) {
        listState.scrollBy(scrollSpeedLevel)
        delay(30L)
      }
    }
  }

  // Scroll to target Ayah if opened from search or Juz/Hizb navigation
  LaunchedEffect(targetAyah, verses, isLoading) {
    if (targetAyah != null && verses.isNotEmpty() && !isLoading) {
      val targetIndex = verses.indexOfFirst { it.numberInSurah == targetAyah }
      if (targetIndex >= 0) {
        // Yield for layout pass so LazyColumn receives and attaches items before scrolling
        delay(60L)
        listState.scrollToItem(targetIndex + 1)
      }
    }
  }

  val isCurrentSurahPlaying = playerState.isPlaying && playerState.currentSurah?.number == surah.number

  Scaffold(
    containerColor = Color(effectiveBg),
    topBar = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(IslamicGreen)
      ) {
        // Main Top Bar
        TopAppBar(
          title = {
            Column {
              Text(
                text = "سورة ${surah.nameArabic}",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White
              )
              val targetJuz = targetAyah?.let { QuranJuzHizbData.getJuzForAyah(surah.number, it) }
                ?: QuranJuzHizbData.getJuzForAyah(surah.number, 1)
              val targetHizb = targetAyah?.let { QuranJuzHizbData.getHizbForAyah(surah.number, it) }
                ?: QuranJuzHizbData.getHizbForAyah(surah.number, 1)
              Text(
                text = "${surah.revelationType} • الجزء $targetJuz • الحزب $targetHizb • صـ ${surah.pageNumber}",
                fontSize = 11.sp,
                color = IslamicGold
              )
            }
          },
          navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "الرجوع للفهرس",
                tint = Color.White
              )
            }
          },
          actions = {
            // Audio Play/Pause Button
            FilledIconButton(
              onClick = {
                if (isCurrentSurahPlaying) {
                  onTogglePlayPause()
                } else {
                  onPlayAyah(surah, 1)
                }
              },
              modifier = Modifier
                .size(36.dp)
                .testTag("reader_audio_play_pause_btn"),
              colors = IconButtonDefaults.filledIconButtonColors(containerColor = IslamicGold)
            ) {
              Icon(
                imageVector = if (isCurrentSurahPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isCurrentSurahPlaying) "إيقاف مؤقت للتلاوة" else "تشغيل تلاوة السورة",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
              )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Playback Mode Menu Button
            Box {
              IconButton(onClick = { showPlaybackMenu = true }, modifier = Modifier.size(36.dp)) {
                Icon(
                  imageVector = Icons.Default.Repeat,
                  contentDescription = "وضع التلاوة",
                  tint = Color.White
                )
              }
              DropdownMenu(
                expanded = showPlaybackMenu,
                onDismissRequest = { showPlaybackMenu = false }
              ) {
                PlaybackMode.entries.forEach { mode ->
                  DropdownMenuItem(
                    text = {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                          selected = playerState.playbackMode == mode,
                          onClick = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(mode.title)
                      }
                    },
                    onClick = {
                      onSetPlaybackMode(mode)
                      showPlaybackMenu = false
                    }
                  )
                }
              }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Font Size Decrease
            IconButton(
              onClick = onDecreaseFontSize,
              modifier = Modifier.size(36.dp)
            ) {
              Text(
                text = "A-",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
              )
            }

            // Font Size Increase
            IconButton(
              onClick = onIncreaseFontSize,
              modifier = Modifier.size(36.dp)
            ) {
              Text(
                text = "A+",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
              )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Quick Day / Night Eye-Protection Mode Button
            IconButton(
              onClick = onToggleDayNight,
              modifier = Modifier.size(36.dp).testTag("reader_day_night_btn")
            ) {
              val isDark = com.example.ui.theme.ColorPaletteHelper.getLuminance(effectiveBg) < 0.4
              Icon(
                imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = if (isDark) "التبديل إلى الوضع النهاري" else "التبديل إلى الوضع الليلي لحماية العين",
                tint = if (isDark) IslamicGold else Color.White
              )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Settings Button (مكان الإعدادات المجمع للألوان والخط والتفسير)
            IconButton(
              onClick = onOpenSettings,
              modifier = Modifier.size(36.dp).testTag("reader_settings_button")
            ) {
              Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "إعدادات المصحف والألوان",
                tint = Color.White
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = if (com.example.ui.theme.ColorPaletteHelper.getLuminance(effectiveBg) < 0.4) Color(0xFF141C16) else IslamicGreen
          )
        )

        // Surah Navigation Strip (السورة السابقة / السورة التالية)
        Surface(
          color = IslamicGreen.copy(alpha = 0.88f),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Previous Surah Button
            TextButton(
              onClick = onPreviousSurah,
              enabled = surah.number > 1,
              colors = ButtonDefaults.textButtonColors(
                contentColor = Color.White,
                disabledContentColor = Color.White.copy(alpha = 0.35f)
              ),
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("السورة السابقة", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }

            // Current Mode Badge
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color.White.copy(alpha = 0.15f)
            ) {
              Text(
                text = playerState.playbackMode.title,
                fontSize = 11.sp,
                color = IslamicGold,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
              )
            }

            // Next Surah Button
            TextButton(
              onClick = onNextSurah,
              enabled = surah.number < 114,
              colors = ButtonDefaults.textButtonColors(
                contentColor = Color.White,
                disabledContentColor = Color.White.copy(alpha = 0.35f)
              ),
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
              Text("السورة التالية", fontSize = 12.sp, fontWeight = FontWeight.Medium)
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }

        // Auto-Tafseer Audio Setting Banner (خيار إعدادات تفعيل أو تعطيل التلاوة الصوتية التلقائية للتفسير)
        Surface(
          color = if (isAutoTafseerAudioEnabled) IslamicGold.copy(alpha = 0.15f) else Color(0xFFF7F7F7),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (isAutoTafseerAudioEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                contentDescription = null,
                tint = if (isAutoTafseerAudioEnabled) IslamicGreen else Color.Gray,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "التلاوة الصوتية التلقائية للتفسير",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isAutoTafseerAudioEnabled) IslamicGreen else Color.DarkGray
              )
            }

            Switch(
              checked = isAutoTafseerAudioEnabled,
              onCheckedChange = { onToggleAutoTafseerAudio() },
              modifier = Modifier.testTag("auto_tafseer_switch")
            )
          }
        }
      }
    },
    floatingActionButton = {
      // Floating Auto-Scroll Quick Button
      FloatingActionButton(
        onClick = { isAutoScrolling = !isAutoScrolling },
        containerColor = if (isAutoScrolling) IslamicGold else IslamicGreen,
        contentColor = Color.White,
        modifier = Modifier.testTag("auto_scroll_fab")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = if (isAutoScrolling) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isAutoScrolling) "إيقاف التمرير" else "بدء التمرير التلقائي"
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isAutoScrolling) "إيقاف التمرير" else "تمرير تلقائي",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
          )
        }
      }
    },
    bottomBar = {
      // Speed Control Bar (visible when auto-scrolling is active)
      if (isAutoScrolling) {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = 8.dp,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "سرعة التمرير:",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGreen
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              listOf(
                "بطيء" to 0.8f,
                "متوسط" to 1.6f,
                "سريع" to 2.8f
              ).forEach { (label, speed) ->
                FilterChip(
                  selected = scrollSpeedLevel == speed,
                  onClick = { scrollSpeedLevel = speed },
                  label = { Text(label, fontSize = 11.sp) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = IslamicGreen,
                    selectedLabelColor = Color.White
                  )
                )
              }
            }

            IconButton(onClick = { isAutoScrolling = false }) {
              Icon(Icons.Default.Close, contentDescription = "إغلاق التمرير", tint = Color.Gray)
            }
          }
        }
      }
    }
  ) { paddingValues ->
    Box(
      modifier = modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(Color(effectiveBg))
    ) {
      if (isLoading) {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          CircularProgressIndicator(color = IslamicGreen)
          Spacer(modifier = Modifier.height(12.dp))
          Text("جاري تحميل الآيات الكريمة...", color = IslamicGreen)
        }
      } else {
        LazyColumn(
          state = listState,
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 90.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          // Surah Decorative Frame
          item {
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, IslamicGold, RoundedCornerShape(16.dp)),
              colors = CardDefaults.cardColors(containerColor = Color(effectiveCard)),
              shape = RoundedCornerShape(16.dp)
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "سورة ${surah.nameArabic}",
                  fontSize = (fontSize + 4f).sp,
                  fontWeight = FontWeight.Bold,
                  color = IslamicGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "آياتها ${surah.numberOfAyahs} • نزلت بـ ${if (surah.revelationType == "مكية") "مكة المكرمة" else "المدينة المنورة"} • صفحة ${surah.pageNumber}",
                  fontSize = 13.sp,
                  color = Color.Gray
                )

                if (surah.number != 1 && surah.number != 9) {
                  Spacer(modifier = Modifier.height(12.dp))
                  Text(
                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
                    fontSize = fontSize.sp,
                    fontWeight = FontWeight.Bold,
                    color = IslamicGreen,
                    textAlign = TextAlign.Center
                  )
                }

                if (isTajweedEnabled) {
                  Spacer(modifier = Modifier.height(10.dp))
                  Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = IslamicGreen.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, IslamicGreen.copy(alpha = 0.25f))
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      Text("مصحف التجويد:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = IslamicGreen)
                      Text("🔴 مد", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TajweedColorizer.COLOR_MADD)
                      Text("🟢 غنة وإخفاء", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TajweedColorizer.COLOR_GHUNNAH)
                      Text("🔵 قلقلة", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TajweedColorizer.COLOR_QALQALAH)
                    }
                  }
                }
              }
            }
          }

          // Ayahs List
          items(verses, key = { "${it.surahNumber}:${it.numberInSurah}" }) { ayah ->
            val isBookmarked = bookmarkedAyahs.contains("${surah.number}:${ayah.numberInSurah}")
            val isTarget = targetAyah != null && ayah.numberInSurah == targetAyah
            val isPlayingThisAyah = playerState.isPlaying &&
                playerState.currentSurah?.number == surah.number &&
                playerState.currentAyahNumber == ayah.numberInSurah
            val isTafseerExpanded = expandedTafseerAyah == ayah.numberInSurah

            AyahCard(
              ayah = ayah,
              surah = surah,
              fontSize = fontSize,
              isBookmarked = isBookmarked,
              isHighlighted = isTarget,
              isPlaying = isPlayingThisAyah,
              isTafseerExpanded = isTafseerExpanded,
              selectedTafseerSource = currentTafseerSource,
              onPlayClick = { onPlayAyah(surah, ayah.numberInSurah) },
              onBookmarkClick = { onToggleBookmark(surah.number, ayah.numberInSurah) },
              onToggleTafseer = {
                expandedTafseerAyah = if (isTafseerExpanded) null else ayah.numberInSurah
              },
              onSelectTafseerSource = { source ->
                currentTafseerSource = source
              },
              onCopyAyah = {
                val fullCitation = "﴿ ${ayah.text.trim()} ﴾ [سورة ${surah.nameArabic}: الآية ${ayah.numberInSurah}]"
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("آية من القرآن الكريم", fullCitation)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(context, "تم نسخ الآية بالتوثيق الكامل ✓", Toast.LENGTH_SHORT).show()
              },
              onSpeakTafseer = {
                val tText = TafseerRepository.getTafseer(surah.number, ayah.numberInSurah, currentTafseerSource)
                onSpeakTafseer("تفسير الآية ${ayah.numberInSurah} من سورة ${surah.nameArabic}: $tText")
              },
              isTafseerAudioPlaying = (playingTafseerAyah == ayah.numberInSurah),
              onToggleTafseerAudio = { onToggleTafseerAudio(ayah.numberInSurah) },
              isFavorite = favoriteAyahs.contains("${surah.number}:${ayah.numberInSurah}"),
              onFavoriteClick = { onToggleFavorite(surah, ayah) },
              themeMode = themeMode,
              themeCardColor = effectiveCard,
              themeTextColor = effectiveText,
              isTajweedEnabled = isTajweedEnabled
            )
          }
        }
      }
    }
  }
}

@Composable
fun AyahCard(
  ayah: Ayah,
  surah: Surah,
  fontSize: Float,
  isBookmarked: Boolean,
  isHighlighted: Boolean = false,
  isPlaying: Boolean = false,
  isTafseerExpanded: Boolean = false,
  selectedTafseerSource: TafseerSource = TafseerSource.MUYASSAR,
  onPlayClick: () -> Unit,
  onBookmarkClick: () -> Unit,
  onToggleTafseer: () -> Unit,
  onSelectTafseerSource: (TafseerSource) -> Unit,
  onCopyAyah: () -> Unit,
  onSpeakTafseer: () -> Unit = {},
  isTafseerAudioPlaying: Boolean = false,
  onToggleTafseerAudio: () -> Unit = {},
  isFavorite: Boolean = false,
  onFavoriteClick: () -> Unit = {},
  themeMode: com.example.viewmodel.AppThemeMode = com.example.viewmodel.AppThemeMode.PARCHMENT,
  themeCardColor: Long? = null,
  themeTextColor: Long? = null,
  isTajweedEnabled: Boolean = true
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .then(
        if (isPlaying) Modifier.border(2.dp, IslamicGreen, RoundedCornerShape(14.dp))
        else if (isHighlighted) Modifier.border(2.dp, IslamicGold, RoundedCornerShape(14.dp))
        else Modifier
      )
      .testTag("ayah_card_${ayah.numberInSurah}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isPlaying) IslamicGreen.copy(alpha = 0.12f)
      else if (isHighlighted) IslamicGold.copy(alpha = 0.12f)
      else Color(themeCardColor ?: themeMode.cardHex)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp)
    ) {
      val startingHizb = remember(ayah.surahNumber, ayah.numberInSurah) {
        QuranJuzHizbData.HIZB_LIST.find {
          it.startSurahNumber == ayah.surahNumber && it.startAyahNumber == ayah.numberInSurah
        }
      }

      if (startingHizb != null) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = IslamicGold.copy(alpha = 0.15f),
          border = BorderStroke(1.dp, IslamicGold),
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "۞ بداية الحزب ${startingHizb.number} (${if (startingHizb.isSecondHalf) "النصف الثاني من الجزء ${startingHizb.juzNumber}" else "بداية الجزء ${startingHizb.juzNumber}"})",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGold
            )
            Text(
              text = "صـ ${startingHizb.startPageNumber}",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGold
            )
          }
        }
      }

      if (isHighlighted) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = IslamicGreen.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, IslamicGreen),
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
        ) {
          Text(
            text = "✓ الموضع المحدد: الجزء ${QuranJuzHizbData.getJuzForAyah(surah.number, ayah.numberInSurah)} • الحزب ${QuranJuzHizbData.getHizbForAyah(surah.number, ayah.numberInSurah)} • صفحة ${surah.pageNumber}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = IslamicGreen,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
      }

      // Verse Text with Tajweed Coloring
      val activeTextColor = Color(themeTextColor ?: themeMode.textHex)
      val colorizedText = remember(ayah.text, activeTextColor, isTajweedEnabled) {
        TajweedColorizer.colorizeAyah(
          text = ayah.text,
          defaultColor = activeTextColor,
          isTajweedEnabled = isTajweedEnabled
        )
      }
      Text(
        text = colorizedText,
        fontSize = fontSize.sp,
        lineHeight = (fontSize * 1.8f).sp,
        fontWeight = FontWeight.Normal,
        textAlign = TextAlign.Right,
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Footer Actions Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Verse Number Badge
        Surface(
          shape = CircleShape,
          color = if (isPlaying) IslamicGreen else if (isHighlighted) IslamicGold else IslamicGreen.copy(alpha = 0.1f),
          modifier = Modifier.size(34.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = "${ayah.numberInSurah}",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = if (isPlaying || isHighlighted) Color.White else IslamicGreen
            )
          }
        }

        // Action Icons: Tafseer, Copy, Audio, Bookmark
        Row(verticalAlignment = Alignment.CenterVertically) {
          // Tafseer Toggle Button
          FilledTonalButton(
            onClick = onToggleTafseer,
            modifier = Modifier.height(34.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
              containerColor = if (isTafseerExpanded) IslamicGreen else IslamicGreen.copy(alpha = 0.1f),
              contentColor = if (isTafseerExpanded) Color.White else IslamicGreen
            ),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
          ) {
            Icon(
              imageVector = Icons.Default.MenuBook,
              contentDescription = "تفسير الآية",
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("التفسير", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          Spacer(modifier = Modifier.width(4.dp))

          // Copy Ayah Button
          IconButton(onClick = onCopyAyah, modifier = Modifier.size(34.dp)) {
            Icon(
              imageVector = Icons.Default.ContentCopy,
              contentDescription = "نسخ الآية الكريمة بالتوثيق الكامل",
              tint = IslamicGreen,
              modifier = Modifier.size(19.dp)
            )
          }

          // Play Audio Button
          IconButton(onClick = onPlayClick, modifier = Modifier.size(34.dp)) {
            Icon(
              imageVector = if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayArrow,
              contentDescription = if (isPlaying) "إيقاف مؤقت" else "استماع للآية",
              tint = IslamicGreen,
              modifier = Modifier.size(20.dp)
            )
          }

          // Bookmark Button
          IconButton(onClick = onBookmarkClick, modifier = Modifier.size(34.dp)) {
            Icon(
              imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = if (isBookmarked) "إزالة الإشارة المرجعية" else "إضافة إشارة مرجعية",
              tint = if (isBookmarked) IslamicGold else Color.Gray,
              modifier = Modifier.size(20.dp)
            )
          }

          // Favorite Heart Button (زر أيقونة القلب لحفظ الآيات المفضلة)
          IconButton(
            onClick = onFavoriteClick,
            modifier = Modifier
              .size(34.dp)
              .testTag("favorite_btn_${ayah.numberInSurah}")
          ) {
            Icon(
              imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
              contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
              tint = if (isFavorite) Color(0xFFE91E63) else Color.Gray,
              modifier = Modifier.size(20.dp)
            )
          }
        }
      }

      // Inline Expandable Tafseer Section (مباشرة تحت نص الآية)
      AnimatedVisibility(
        visible = isTafseerExpanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(IslamicGreen.copy(alpha = 0.05f))
            .border(1.dp, IslamicGreen.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(12.dp)
        ) {
          // Tafseer Source Selector Chips (الميسر / السعدي / ابن كثير)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            TafseerSource.entries.forEach { source ->
              val isSelected = selectedTafseerSource == source
              FilterChip(
                selected = isSelected,
                onClick = { onSelectTafseerSource(source) },
                label = { Text(source.displayName, fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = IslamicGreen,
                  selectedLabelColor = Color.White
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Author / Book subtitle and Prominent Audio Control Button (زر تحكم ظاهر بجانب نص كل تفسير)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = selectedTafseerSource.author,
              fontSize = 11.sp,
              color = IslamicGold,
              fontWeight = FontWeight.Bold
            )

            Button(
              onClick = onToggleTafseerAudio,
              shape = RoundedCornerShape(8.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isTafseerAudioPlaying) Color(0xFFD32F2F) else IslamicGreen
              ),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.testTag("tafseer_audio_btn_${ayah.numberInSurah}")
            ) {
              Icon(
                imageVector = if (isTafseerAudioPlaying) Icons.Default.StopCircle else Icons.Default.VolumeUp,
                contentDescription = if (isTafseerAudioPlaying) "إيقاف تلاوة التفسير" else "تشغيل صوت التفسير",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (isTafseerAudioPlaying) "إيقاف التفسير" else "تشغيل صوت التفسير",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          // The actual Tafseer text
          Text(
            text = TafseerRepository.getTafseer(surah.number, ayah.numberInSurah, selectedTafseerSource),
            fontSize = 13.sp,
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Right,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
    }
  }
}
