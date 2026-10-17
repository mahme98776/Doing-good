package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlayerState
import com.example.data.QuranRepository
import com.example.model.Ayah
import com.example.model.ReadingBackgroundTheme
import com.example.model.Reciter
import com.example.model.Surah
import com.example.ui.components.QuranTopBar
import com.example.ui.dialogs.ShareAyahCardDialog
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
  surah: Surah,
  ayahs: List<Ayah>,
  isSurahLoading: Boolean = false,
  onRetryLoadSurah: () -> Unit = {},
  playerState: AudioPlayerState,
  fontSize: Float,
  readingTheme: ReadingBackgroundTheme,
  isTajweedColorEnabled: Boolean = false,
  onToggleTajweedColor: (Boolean) -> Unit = {},
  isBookmarked: (Int, Int) -> Boolean,
  onToggleBookmark: (Ayah) -> Unit,
  onPlayAyah: (Ayah) -> Unit,
  onShowTafsir: (Ayah) -> Unit,
  onChangeFontSize: (Float) -> Unit,
  onChangeReadingTheme: (ReadingBackgroundTheme) -> Unit,
  onSelectReciter: (Reciter) -> Unit,
  onBack: () -> Unit,
  initialAyahNumber: Int = 1,
  onRecordProgress: (surahNumber: Int, ayahNumber: Int, ayahText: String) -> Unit = { _, _, _ -> },
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  var showSettingsDialog by remember { mutableStateOf(false) }
  var showReciterDialog by remember { mutableStateOf(false) }
  var shareCardAyah by remember { mutableStateOf<Ayah?>(null) }
  var selectedAyahForInteraction by remember { mutableStateOf<Ayah?>(null) }
  val listState = rememberLazyListState()

  val PAGE_SIZE = 20
  var isPaginationEnabled by remember { mutableStateOf(false) }
  var currentPage by remember { mutableStateOf(0) }

  // Scroll to saved last read Ayah on initial open
  LaunchedEffect(surah.number, ayahs.size) {
    if (initialAyahNumber > 1 && ayahs.isNotEmpty() && !isPaginationEnabled) {
      val target = (initialAyahNumber - 1).coerceIn(0, ayahs.size - 1)
      listState.scrollToItem(target)
    }
  }

  // Automatically record reading progress as user scrolls
  LaunchedEffect(listState, surah.number, ayahs) {
    snapshotFlow { listState.firstVisibleItemIndex }
      .collect { firstIndex ->
        if (ayahs.isNotEmpty() && firstIndex in ayahs.indices) {
          val currentAyah = ayahs[firstIndex]
          onRecordProgress(surah.number, currentAyah.ayahNumber, currentAyah.textArabic)
        }
      }
  }

  // Scroll to currently playing Ayah if inside this Surah
  LaunchedEffect(playerState.currentAyahNumber, playerState.currentSurahNumber) {
    if (playerState.currentSurahNumber == surah.number && playerState.currentAyahNumber > 0 && ayahs.isNotEmpty()) {
      val targetIndex = (playerState.currentAyahNumber - 1).coerceIn(0, ayahs.size - 1)
      listState.animateScrollToItem(targetIndex)
    }
  }

  // Theme colors based on ReadingBackgroundTheme
  val (bgColor, surfaceColor, textColor) = when (readingTheme) {
    ReadingBackgroundTheme.WARM_PARCHMENT -> Triple(WarmParchmentBg, ParchmentSurface, TextPrimaryLight)
    ReadingBackgroundTheme.PURE_WHITE -> Triple(Color(0xFFFDFDFD), Color.White, Color(0xFF1A1A1A))
    ReadingBackgroundTheme.DARK_NIGHT -> Triple(DarkNightBg, DarkNightSurface, TextPrimaryDark)
  }

  val totalPages = remember(ayahs.size) {
    if (ayahs.isEmpty()) 1 else ((ayahs.size + PAGE_SIZE - 1) / PAGE_SIZE)
  }

  val displayedAyahs = remember(ayahs, isPaginationEnabled, currentPage) {
    if (!isPaginationEnabled || ayahs.size <= PAGE_SIZE) {
      ayahs
    } else {
      val start = (currentPage * PAGE_SIZE).coerceIn(0, ayahs.size)
      val end = ((currentPage + 1) * PAGE_SIZE).coerceIn(0, ayahs.size)
      ayahs.subList(start, end)
    }
  }

  Scaffold(
    topBar = {
      QuranTopBar(
        title = "سورة ${surah.nameArabic}",
        subtitle = "${surah.revelationType} • ${surah.totalVerses} آية" + if (isPaginationEnabled) " • صفحة ${currentPage + 1}/$totalPages" else "",
        onNavigationClick = onBack,
        actions = {
          IconButton(
            onClick = {
              isPaginationEnabled = !isPaginationEnabled
              currentPage = 0
            },
            modifier = Modifier.testTag("toggle_pagination_button")
          ) {
            Icon(
              imageVector = if (isPaginationEnabled) Icons.Default.ViewAgenda else Icons.Default.AutoStories,
              contentDescription = if (isPaginationEnabled) "عرض متواصل" else "عرض مقسم لصفحات",
              tint = if (isPaginationEnabled) IslamicGold else MaterialTheme.colorScheme.primary
            )
          }
          IconButton(
            onClick = { showReciterDialog = true },
            modifier = Modifier.testTag("reciter_selector_button")
          ) {
            Icon(
              imageVector = Icons.Default.RecordVoiceOver,
              contentDescription = "اختيار القارئ",
              tint = IslamicGold
            )
          }
          IconButton(
            onClick = { showSettingsDialog = true },
            modifier = Modifier.testTag("reader_settings_button")
          ) {
            Icon(
              imageVector = Icons.Default.FormatSize,
              contentDescription = "إعدادات القراءة",
              tint = MaterialTheme.colorScheme.primary
            )
          }
        }
      )
    },
    bottomBar = {
      if (isPaginationEnabled && totalPages > 1) {
        Surface(
          color = surfaceColor,
          tonalElevation = 6.dp,
          shadowElevation = 8.dp,
          modifier = Modifier.fillMaxWidth().testTag("pagination_nav_bar")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Button(
              onClick = { if (currentPage > 0) currentPage-- },
              enabled = currentPage > 0,
              colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("pagination_prev_btn")
            ) {
              Icon(Icons.Default.ArrowForward, contentDescription = "السابق")
              Spacer(modifier = Modifier.width(4.dp))
              Text("الصفحة السابقة")
            }

            Text(
              text = "الصفحة ${currentPage + 1} من $totalPages",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = textColor
            )

            Button(
              onClick = { if (currentPage < totalPages - 1) currentPage++ },
              enabled = currentPage < totalPages - 1,
              colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("pagination_next_btn")
            ) {
              Text("الصفحة التالية")
              Spacer(modifier = Modifier.width(4.dp))
              Icon(Icons.Default.ArrowBack, contentDescription = "التالي")
            }
          }
        }
      }
    },
    containerColor = bgColor,
    modifier = modifier.fillMaxSize()
  ) { paddingValues ->
    if (ayahs.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
          .padding(32.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          CircularProgressIndicator(
            color = IslamicGold,
            strokeWidth = 3.dp,
            modifier = Modifier.size(48.dp)
          )
          Spacer(modifier = Modifier.height(18.dp))
          Text(
            text = "جاري تحميل سورة ${surah.nameArabic}...",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "الرسم العثماني برواية حفص عن عاصم",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(20.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
              onClick = onBack,
              colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary)
            ) {
              Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("رجوع للقائمة")
            }
            Button(
              onClick = onRetryLoadSurah,
              colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
              Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("إعادة المحاولة")
            }
          }
        }
      }
    } else {
      LazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
          .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // Surah Header Ornament & Bismillah (shown on page 1 or in continuous mode)
        if (!isPaginationEnabled || currentPage == 0) {
          item {
            Spacer(modifier = Modifier.height(8.dp))
            SurahOrnamentHeader(
              surah = surah,
              onPlayWholeSurah = {
                if (ayahs.isNotEmpty()) onPlayAyah(ayahs.first())
              }
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (initialAyahNumber > 1) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = IslamicGold.copy(alpha = 0.15f),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(bottom = 6.dp)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = null,
                    tint = IslamicGold,
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "تمت المتابعة من آخر آية توقفت عندها (الآية $initialAyahNumber)",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                  )
                }
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
          }
        }

        // Interactive Quran Banner
        item {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = EmeraldContainer.copy(alpha = 0.5f),
            border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "المصحف التفاعلي: المس أي آية لتحديدها وعرض تفسيرها المباشر من أمهات التفاسير بالذكاء الاصطناعي.",
                style = MaterialTheme.typography.bodySmall,
                color = textColor,
                fontWeight = FontWeight.Medium
              )
            }
          }
        }

        // Ayahs List (either all or paged)
        items(displayedAyahs, key = { "${it.surahNumber}_${it.ayahNumber}" }) { ayah ->
          val isCurrentlyPlaying = playerState.isPlaying &&
              playerState.currentSurahNumber == surah.number &&
              playerState.currentAyahNumber == ayah.ayahNumber

          val isMarked = isBookmarked(ayah.surahNumber, ayah.ayahNumber)
          val isSelected = selectedAyahForInteraction?.ayahNumber == ayah.ayahNumber &&
              selectedAyahForInteraction?.surahNumber == ayah.surahNumber

          AyahReaderCard(
            ayah = ayah,
            surahName = surah.nameArabic,
            fontSize = fontSize,
            isCurrentlyPlaying = isCurrentlyPlaying,
            isSelected = isSelected,
            isBookmarked = isMarked,
            surfaceColor = surfaceColor,
            textColor = textColor,
            isTajweedColorEnabled = isTajweedColorEnabled,
            onSelectAyah = {
              selectedAyahForInteraction = if (isSelected) null else ayah
            },
            onPlayAudio = { onPlayAyah(ayah) },
            onShowTafsir = { onShowTafsir(ayah) },
            onToggleBookmark = { onToggleBookmark(ayah) },
            onShare = { shareCardAyah = ayah },
            onCopy = {
              clipboardManager.setText(AnnotatedString("﴿${ayah.textArabic}﴾ [سورة ${surah.nameArabic}: ${ayah.ayahNumber}]"))
            }
          )
        }

        item {
          Spacer(modifier = Modifier.height(90.dp))
        }
      }
    }
  }

  // Reader Settings Dialog (Font size & Theme)
  if (showSettingsDialog) {
    AlertDialog(
      onDismissRequest = { showSettingsDialog = false },
      title = {
        Text("تخصيص القراءة وراحة العين", fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
          // Font size controls
          Text(
            text = "حجم الخط: ${fontSize.toInt()} نقطة",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            FilledTonalButton(
              onClick = { onChangeFontSize(fontSize - 2f) },
              enabled = fontSize > 18f
            ) {
              Text("A- أصغر")
            }
            Slider(
              value = fontSize,
              onValueChange = { onChangeFontSize(it) },
              valueRange = 18f..36f,
              modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
            )
            FilledTonalButton(
              onClick = { onChangeFontSize(fontSize + 2f) },
              enabled = fontSize < 36f
            ) {
              Text("A+ أكبر")
            }
          }

          Divider()

          // Reading background theme
          Text(
            text = "نمط خلفية القراءة:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
          )
          ReadingBackgroundTheme.entries.forEach { theme ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { onChangeReadingTheme(theme) }
                .padding(vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = readingTheme == theme,
                onClick = { onChangeReadingTheme(theme) }
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = theme.titleArabic)
            }
          }

          Divider()

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .clickable {
                val newTheme = if (readingTheme == ReadingBackgroundTheme.DARK_NIGHT) ReadingBackgroundTheme.WARM_PARCHMENT else ReadingBackgroundTheme.DARK_NIGHT
                onChangeReadingTheme(newTheme)
              }
              .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("الوضع الليلي / وضع القراءة المريح", fontWeight = FontWeight.Bold)
              Text("يقلل إجهاد العين ويغير الخلفية لألوان داكنة مريحة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
              checked = readingTheme == ReadingBackgroundTheme.DARK_NIGHT,
              onCheckedChange = { checked ->
                onChangeReadingTheme(if (checked) ReadingBackgroundTheme.DARK_NIGHT else ReadingBackgroundTheme.WARM_PARCHMENT)
              },
              colors = SwitchDefaults.colors(checkedThumbColor = IslamicGold, checkedTrackColor = EmeraldPrimary)
            )
          }

          Divider()

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .clickable { onToggleTajweedColor(!isTajweedColorEnabled) }
              .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("تلوين أحكام التجويد (الغننة، القلقلة، المدود)", fontWeight = FontWeight.Bold)
              Text("يساعد على معرفة أحكام التجويد الصحيحة أثناء القراءة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
              checked = isTajweedColorEnabled,
              onCheckedChange = { onToggleTajweedColor(it) },
              colors = SwitchDefaults.colors(checkedThumbColor = IslamicGold, checkedTrackColor = EmeraldPrimary)
            )
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showSettingsDialog = false }) {
          Text("تم")
        }
      }
    )
  }

  // Reciter Selection Dialog
  if (showReciterDialog) {
    AlertDialog(
      onDismissRequest = { showReciterDialog = false },
      title = {
        Text("اختر قارئ التلاوة الصوتية", fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          QuranRepository.reciters.forEach { reciter ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (playerState.selectedReciter.id == reciter.id) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onSelectReciter(reciter)
                  showReciterDialog = false
                }
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                RadioButton(
                  selected = playerState.selectedReciter.id == reciter.id,
                  onClick = {
                    onSelectReciter(reciter)
                    showReciterDialog = false
                  }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = reciter.nameArabic,
                    fontWeight = FontWeight.Bold,
                    color = if (playerState.selectedReciter.id == reciter.id) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    text = reciter.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showReciterDialog = false }) {
          Text("إلغاء")
        }
      }
    )
  }

  shareCardAyah?.let { ayahToShare ->
    ShareAyahCardDialog(
      ayah = ayahToShare,
      surahName = surah.nameArabic,
      surahNumber = surah.number,
      initialIncludeTafsir = false,
      onDismiss = { shareCardAyah = null }
    )
  }
}

@Composable
fun SurahOrnamentHeader(
  surah: Surah,
  onPlayWholeSurah: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, IslamicGold.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = "سورة ${surah.nameArabic}",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = EmeraldPrimary
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "آياتها ${surah.totalVerses} • ${surah.revelationType} • صفحة ${surah.startPage}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(10.dp))

      Button(
        onClick = onPlayWholeSurah,
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
        shape = RoundedCornerShape(10.dp)
      ) {
        Icon(
          imageVector = Icons.Default.PlayArrow,
          contentDescription = "استماع للسورة",
          tint = Color.White
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("بدء الاستماع للسورة")
      }

      if (surah.number != 9 && surah.number != 1) { // Except At-Tawbah and Al-Fatihah (which starts with Basmala as Ayah 1)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.SemiBold,
          color = IslamicGold
        )
      }
    }
  }
}

@Composable
fun AyahReaderCard(
  ayah: Ayah,
  surahName: String = "",
  fontSize: Float,
  isCurrentlyPlaying: Boolean,
  isSelected: Boolean = false,
  isBookmarked: Boolean,
  surfaceColor: Color,
  textColor: Color,
  isTajweedColorEnabled: Boolean = false,
  onSelectAyah: () -> Unit = {},
  onPlayAudio: () -> Unit,
  onShowTafsir: () -> Unit,
  onToggleBookmark: () -> Unit,
  onShare: () -> Unit,
  onCopy: () -> Unit
) {
  val cardBg by animateColorAsState(
    targetValue = when {
      isCurrentlyPlaying -> IslamicGold.copy(alpha = 0.18f)
      isSelected -> EmeraldPrimary.copy(alpha = 0.12f)
      else -> surfaceColor
    },
    label = "card_color"
  )

  val borderColor by animateColorAsState(
    targetValue = when {
      isCurrentlyPlaying -> IslamicGold
      isSelected -> EmeraldPrimary
      else -> ParchmentBorder.copy(alpha = 0.4f)
    },
    label = "card_border"
  )

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = cardBg,
    tonalElevation = if (isCurrentlyPlaying || isSelected) 4.dp else 1.dp,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = if (isCurrentlyPlaying || isSelected) 2.dp else 1.dp,
        color = borderColor,
        shape = RoundedCornerShape(14.dp)
      )
      .clip(RoundedCornerShape(14.dp))
      .clickable { onSelectAyah() }
      .testTag("ayah_${ayah.ayahNumber}")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp)
    ) {
      // Top Ayah action row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Ayah badge + selected indicator
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(
                when {
                  isCurrentlyPlaying -> IslamicGold
                  isSelected -> EmeraldPrimary
                  else -> EmeraldContainer
                }
              ),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "${ayah.ayahNumber}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = if (isCurrentlyPlaying || isSelected) Color.White else EmeraldPrimary
            )
          }

          if (isSelected) {
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = EmeraldContainer
            ) {
              Text(
                text = "آية محددة",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
        }

        // Action icons: Direct AI Tafsir, Listen, Bookmark, Share
        Row(verticalAlignment = Alignment.CenterVertically) {
          // Direct AI Tafsir Button
          FilledTonalButton(
            onClick = onShowTafsir,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
              containerColor = if (isSelected) EmeraldPrimary else EmeraldContainer,
              contentColor = if (isSelected) Color.White else EmeraldPrimary
            ),
            modifier = Modifier.testTag("tafsir_button_${ayah.ayahNumber}")
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "التفسير المباشر بالذكاء الاصطناعي",
              modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("تفسير ذكي 🤖", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          }

          Spacer(modifier = Modifier.width(4.dp))

          // Audio Button
          IconButton(
            onClick = onPlayAudio,
            modifier = Modifier.size(36.dp)
          ) {
            Icon(
              imageVector = if (isCurrentlyPlaying) Icons.Default.GraphicEq else Icons.Default.VolumeUp,
              contentDescription = "استماع",
              tint = if (isCurrentlyPlaying) IslamicGold else EmeraldPrimary
            )
          }

          // Bookmark Button
          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier.size(36.dp)
          ) {
            Icon(
              imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = "حفظ علامة",
              tint = if (isBookmarked) IslamicGold else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          // Share Button
          IconButton(
            onClick = onShare,
            modifier = Modifier.size(36.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Share,
              contentDescription = "مشاركة",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      val annotatedText = if (isTajweedColorEnabled) {
        buildTajweedAnnotatedString("${ayah.textArabic} ﴿${ayah.ayahNumber}﴾", textColor)
      } else {
        AnnotatedString("${ayah.textArabic} ﴿${ayah.ayahNumber}﴾")
      }

      // Arabic Ayah text with clean typography and spacing
      Text(
        text = annotatedText,
        style = MaterialTheme.typography.bodyLarge.copy(
          fontSize = fontSize.sp,
          lineHeight = (fontSize * 1.85f).sp
        ),
        textAlign = TextAlign.Right,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.fillMaxWidth()
      )

      // Interactive Action Panel when Selected
      AnimatedVisibility(visible = isSelected) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
        ) {
          Divider(color = EmeraldPrimary.copy(alpha = 0.3f), thickness = 1.dp)
          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Button(
              onClick = onShowTafsir,
              colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f)
            ) {
              Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("عرض التفسير المباشر بالذكاء الاصطناعي", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
              onClick = onCopy,
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("نسخ", fontSize = 12.sp)
            }
          }
        }
      }
    }
  }
}

fun buildTajweedAnnotatedString(text: String, defaultColor: Color): AnnotatedString {
  val builder = AnnotatedString.Builder()
  val words = text.split(" ")
  for ((index, word) in words.withIndex()) {
    if (index > 0) builder.append(" ")
    when {
      word.contains("اللَّه") || word.contains("اللَّهِ") || word.contains("اللَّهُ") || word.contains("اللـه") -> {
        builder.pushStyle(androidx.compose.ui.text.SpanStyle(color = IslamicGold, fontWeight = FontWeight.Bold))
        builder.append(word)
        builder.pop()
      }
      word.contains("نّ") || word.contains("مّ") || word.contains("مّـ") -> {
        builder.pushStyle(androidx.compose.ui.text.SpanStyle(color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold))
        builder.append(word)
        builder.pop()
      }
      word.contains("قْ") || word.contains("طْ") || word.contains("بْ") || word.contains("جْ") || word.contains("دْ") -> {
        builder.pushStyle(androidx.compose.ui.text.SpanStyle(color = Color(0xFFC62828), fontWeight = FontWeight.Bold))
        builder.append(word)
        builder.pop()
      }
      word.contains("الْم") || word.contains("الر") || word.contains("الـ") -> {
        builder.pushStyle(androidx.compose.ui.text.SpanStyle(color = Color(0xFF1565C0)))
        builder.append(word)
        builder.pop()
      }
      else -> {
        builder.pushStyle(androidx.compose.ui.text.SpanStyle(color = defaultColor))
        builder.append(word)
        builder.pop()
      }
    }
  }
  return builder.toAnnotatedString()
}
