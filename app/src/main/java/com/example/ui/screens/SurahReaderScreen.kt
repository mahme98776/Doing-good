package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PlaybackMode
import com.example.audio.QuranPlayerState
import com.example.model.Ayah
import com.example.model.Surah
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.QuranPageBgLight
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
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val listState = rememberLazyListState()

  // Auto-scroll states
  var isAutoScrolling by remember { mutableStateOf(false) }
  var scrollSpeedLevel by remember { mutableFloatStateOf(1.5f) } // 1x to 4x
  var showPlaybackMenu by remember { mutableStateOf(false) }

  // Smooth Auto-scroll coroutine
  LaunchedEffect(isAutoScrolling, scrollSpeedLevel) {
    if (isAutoScrolling) {
      while (isAutoScrolling && isActive) {
        listState.scrollBy(scrollSpeedLevel)
        delay(30L)
      }
    }
  }

  // Scroll to target Ayah if opened from search
  LaunchedEffect(targetAyah, verses) {
    if (targetAyah != null && verses.isNotEmpty()) {
      val targetIndex = verses.indexOfFirst { it.numberInSurah == targetAyah }
      if (targetIndex >= 0) {
        // +1 to account for the decorative header item at index 0
        listState.animateScrollToItem(targetIndex + 1)
      }
    }
  }

  val isCurrentSurahPlaying = playerState.isPlaying && playerState.currentSurah?.number == surah.number

  Scaffold(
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
              Text(
                text = "${surah.revelationType} • ${surah.numberOfAyahs} آيات • صـ ${surah.pageNumber}",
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
          },
          colors = TopAppBarDefaults.topAppBarColors(containerColor = IslamicGreen)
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
        .background(QuranPageBgLight)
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
              colors = CardDefaults.cardColors(containerColor = Color.White),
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

            AyahCard(
              ayah = ayah,
              fontSize = fontSize,
              isBookmarked = isBookmarked,
              isHighlighted = isTarget,
              isPlaying = isPlayingThisAyah,
              onPlayClick = { onPlayAyah(surah, ayah.numberInSurah) },
              onBookmarkClick = { onToggleBookmark(surah.number, ayah.numberInSurah) }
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
  fontSize: Float,
  isBookmarked: Boolean,
  isHighlighted: Boolean = false,
  isPlaying: Boolean = false,
  onPlayClick: () -> Unit,
  onBookmarkClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .then(
        if (isPlaying) Modifier.border(2.dp, IslamicGreen, RoundedCornerShape(12.dp))
        else if (isHighlighted) Modifier.border(2.dp, IslamicGold, RoundedCornerShape(12.dp))
        else Modifier
      )
      .testTag("ayah_card_${ayah.numberInSurah}"),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isPlaying) IslamicGreen.copy(alpha = 0.08f)
      else if (isHighlighted) IslamicGold.copy(alpha = 0.08f)
      else Color.White
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp)
    ) {
      // Verse Text
      Text(
        text = ayah.text,
        fontSize = fontSize.sp,
        lineHeight = (fontSize * 1.8f).sp,
        fontWeight = FontWeight.Normal,
        textAlign = TextAlign.Right,
        color = Color(0xFF1B2E1D),
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Footer Actions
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

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (isPlaying) {
            Text(
              text = "جاري الاستماع",
              fontSize = 11.sp,
              color = IslamicGreen,
              fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(6.dp))
          }

          // Play Audio Button
          IconButton(onClick = onPlayClick) {
            Icon(
              imageVector = if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayArrow,
              contentDescription = if (isPlaying) "إيقاف مؤقت" else "استماع للآية",
              tint = IslamicGreen
            )
          }

          // Bookmark Button
          IconButton(onClick = onBookmarkClick) {
            Icon(
              imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = if (isBookmarked) "إزالة الإشارة المرجعية" else "إضافة إشارة مرجعية",
              tint = if (isBookmarked) IslamicGold else Color.Gray
            )
          }
        }
      }
    }
  }
}
