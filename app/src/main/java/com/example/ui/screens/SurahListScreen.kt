package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlayerState
import com.example.data.QuranRepository
import com.example.model.Bookmark
import com.example.model.Surah
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IslamicGold
import com.example.utils.HijriCalendarHelper

@Composable
fun SurahListScreen(
  onSelectSurah: (Surah) -> Unit,
  lastRead: Bookmark?,
  onResumeLastRead: (Bookmark) -> Unit,
  surahProgress: Map<Int, Int> = emptyMap(),
  playerState: AudioPlayerState,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onStop: () -> Unit,
  onOpenAudioPlayer: () -> Unit,
  modifier: Modifier = Modifier
) {
  var filterType by remember { mutableStateOf("ALL") }
  var searchQuery by remember { mutableStateOf("") }

  val filteredSurahs = remember(filterType, searchQuery) {
    QuranRepository.surahsList.filter { surah ->
      val matchesType = when (filterType) {
        "MAKKI" -> surah.revelationType == "مكية"
        "MADANI" -> surah.revelationType == "مدنية"
        else -> true
      }
      val matchesSearch = if (searchQuery.isBlank()) true else {
        surah.nameArabic.contains(searchQuery.trim()) ||
            surah.nameEnglish.contains(searchQuery.trim(), ignoreCase = true) ||
            surah.number.toString() == searchQuery.trim()
      }
      matchesType && matchesSearch
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Top Hero Card (Last Read & Welcome)
      item {
        Spacer(modifier = Modifier.height(8.dp))
        HeroQuranHeader(
          lastRead = lastRead,
          onResumeLastRead = onResumeLastRead
        )
        Spacer(modifier = Modifier.height(14.dp))
      }

      // Search bar for quick Surah lookup
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("surah_search_input"),
          placeholder = { Text("ابحث عن سورة بالاسم أو الرقم...") },
          leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = "بحث")
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(imageVector = Icons.Default.Clear, contentDescription = "مسح")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
          )
        )
        Spacer(modifier = Modifier.height(10.dp))
      }

      // Filter Chips (الكل، مكية، مدنية)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FilterChip(
            selected = filterType == "ALL",
            onClick = { filterType = "ALL" },
            label = { Text("جميع السور (114)") },
            modifier = Modifier.testTag("filter_all_surahs")
          )
          FilterChip(
            selected = filterType == "MAKKI",
            onClick = { filterType = "MAKKI" },
            label = { Text("مكية (86)") },
            modifier = Modifier.testTag("filter_makki_surahs")
          )
          FilterChip(
            selected = filterType == "MADANI",
            onClick = { filterType = "MADANI" },
            label = { Text("مدنية (28)") },
            modifier = Modifier.testTag("filter_madani_surahs")
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
      }

      // List of Surahs
      items(filteredSurahs, key = { it.number }) { surah ->
        SurahItemCard(
          surah = surah,
          savedAyah = surahProgress[surah.number],
          onClick = { onSelectSurah(surah) }
        )
      }

      item {
        Spacer(modifier = Modifier.height(100.dp)) // space for mini player
      }
    }

    // Persistent Mini Player at the bottom of the Quran screen
    MiniAudioPlayerBar(
      playerState = playerState,
      onTogglePlayPause = onTogglePlayPause,
      onNext = onNext,
      onPrevious = onPrevious,
      onStop = onStop,
      onBarClick = onOpenAudioPlayer,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 8.dp, start = 8.dp, end = 8.dp)
    )
  }
}

@Composable
fun HeroQuranHeader(
  lastRead: Bookmark?,
  onResumeLastRead: (Bookmark) -> Unit
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = EmeraldDark,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("quran_hero_header")
  ) {
    Box(
      modifier = Modifier
        .background(
          Brush.horizontalGradient(
            colors = listOf(EmeraldDark, EmeraldPrimary)
          )
        )
        .padding(18.dp)
    ) {
      Column {
        // Prominent Hijri Date Display
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = IslamicGold.copy(alpha = 0.25f),
          modifier = Modifier.padding(bottom = 8.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.CalendarMonth,
              contentDescription = "التاريخ الهجري",
              tint = IslamicGold,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = HijriCalendarHelper.getCurrentHijriDateString(),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "السلام عليكم ورحمة الله وبركاته",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = IslamicGold
            )
            Text(
              text = "القرآن الكريم كامل • بدون إنترنت (Offline)",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
            Text(
              text = "١١٤ سورة كاملة بـ ٦٢٣٦ آية مع التفسير والبحث المدمج",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.85f)
            )
          }

          Box(
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(IslamicGold.copy(alpha = 0.2f))
              .border(1.dp, IslamicGold, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.MenuBook,
              contentDescription = "المصحف الشريف",
              tint = IslamicGold,
              modifier = Modifier.size(26.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Last Read Bar
        if (lastRead != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.12f),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onResumeLastRead(lastRead) }
              .testTag("resume_last_read_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Bookmark,
                  contentDescription = "آخر موضع",
                  tint = IslamicGold,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = "آخر قراءة: سورة ${lastRead.surahName}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                  )
                  Text(
                    text = "آية رقم ${lastRead.ayahNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f)
                  )
                }
              }

              FilledTonalButton(
                onClick = { onResumeLastRead(lastRead) },
                colors = ButtonDefaults.filledTonalButtonColors(
                  containerColor = IslamicGold,
                  contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
              ) {
                Text("متابعة", style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        } else {
          Text(
            text = "اختر سورة مباركة لتبدأ التلاوة والاستماع والتفسير",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.85f)
          )
        }
      }
    }
  }
}

@Composable
fun SurahItemCard(
  surah: Surah,
  savedAyah: Int? = null,
  onClick: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
        RoundedCornerShape(14.dp)
      )
      .clickable { onClick() }
      .testTag("surah_item_${surah.number}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        // Islamic Number Badge
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(EmeraldContainer),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "${surah.number}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
          Text(
            text = "سورة ${surah.nameArabic}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(2.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Surface(
              shape = RoundedCornerShape(4.dp),
              color = if (surah.revelationType == "مكية") EmeraldPrimary.copy(alpha = 0.1f) else IslamicGold.copy(alpha = 0.15f)
            ) {
              Text(
                text = surah.revelationType,
                style = MaterialTheme.typography.labelSmall,
                color = if (surah.revelationType == "مكية") EmeraldPrimary else IslamicGold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
            Text(
              text = "• ${surah.totalVerses} آية",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (savedAyah != null && savedAyah > 1) {
              Surface(
                shape = RoundedCornerShape(4.dp),
                color = IslamicGold.copy(alpha = 0.2f)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = null,
                    tint = IslamicGold,
                    modifier = Modifier.size(11.dp)
                  )
                  Spacer(modifier = Modifier.width(3.dp))
                  Text(
                    text = "آية $savedAyah",
                    style = MaterialTheme.typography.labelSmall,
                    color = IslamicGold,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            } else {
              Text(
                text = "• ص ${surah.startPage}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // English Name & Translation Calligraphy
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = surah.nameEnglish,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = surah.englishTranslation,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}
