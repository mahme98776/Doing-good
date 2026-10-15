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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlayerState
import com.example.data.QuranRepository
import com.example.data.local.SurahEntity
import com.example.model.Bookmark
import com.example.model.Surah
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IslamicGold
import com.example.utils.HijriCalendarHelper

data class SurahDisplayItem(
  val number: Int,
  val nameArabic: String,
  val nameEnglish: String,
  val englishTranslation: String,
  val revelationType: String, // مكية أو مدنية
  val totalVerses: Int,
  val startPage: Int,
  val openingAyah: String
)

@Composable
fun SurahListScreen(
  surahsFromRoom: List<SurahEntity> = emptyList(),
  onSelectSurah: (Surah) -> Unit,
  onPlaySurah: (Surah) -> Unit = {},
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
  var sortOrder by remember { mutableStateOf("ORDER") } // ORDER, MOST_VERSES, LEAST_VERSES
  var searchQuery by remember { mutableStateOf("") }

  // Unify list from Room Database (or fallback to QuranSurahMetadata while loading)
  val allSurahs = remember(surahsFromRoom) {
    if (surahsFromRoom.isNotEmpty()) {
      surahsFromRoom.map { entity ->
        SurahDisplayItem(
          number = entity.number,
          nameArabic = entity.nameArabic,
          nameEnglish = entity.nameEnglish,
          englishTranslation = entity.englishTranslation,
          revelationType = entity.revelationType,
          totalVerses = entity.totalVerses,
          startPage = entity.startPage,
          openingAyah = if (entity.openingAyah.isNotBlank()) entity.openingAyah else {
            com.example.data.local.QuranSurahMetadata.getOpeningAyah(entity.number)
          }
        )
      }
    } else {
      com.example.data.local.QuranSurahMetadata.allSurahEntities.map { entity ->
        SurahDisplayItem(
          number = entity.number,
          nameArabic = entity.nameArabic,
          nameEnglish = entity.nameEnglish,
          englishTranslation = entity.englishTranslation,
          revelationType = entity.revelationType,
          totalVerses = entity.totalVerses,
          startPage = entity.startPage,
          openingAyah = entity.openingAyah
        )
      }
    }
  }

  // Filter and sort surahs interactively
  val filteredSurahs = remember(allSurahs, filterType, sortOrder, searchQuery) {
    var list = allSurahs.filter { item ->
      val matchesType = when (filterType) {
        "MAKKI" -> item.revelationType == "مكية"
        "MADANI" -> item.revelationType == "مدنية"
        else -> true
      }
      val q = searchQuery.trim()
      val matchesSearch = if (q.isBlank()) true else {
        item.nameArabic.contains(q) ||
            item.nameEnglish.contains(q, ignoreCase = true) ||
            item.number.toString() == q ||
            item.openingAyah.contains(q)
      }
      matchesType && matchesSearch
    }

    when (sortOrder) {
      "MOST_VERSES" -> list.sortedByDescending { it.totalVerses }
      "LEAST_VERSES" -> list.sortedBy { it.totalVerses }
      else -> list.sortedBy { it.number }
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Top Hero Card (Last Read & Welcome)
      item {
        Spacer(modifier = Modifier.height(8.dp))
        HeroQuranHeader(
          lastRead = lastRead,
          onResumeLastRead = onResumeLastRead,
          databaseCount = if (surahsFromRoom.isNotEmpty()) surahsFromRoom.size else 114
        )
        Spacer(modifier = Modifier.height(10.dp))
      }

      // Search bar for quick Surah lookup
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("surah_search_input"),
          placeholder = { Text("ابحث عن سورة بالاسم، الرقم، أو آية من مطلعها...") },
          leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = "بحث", tint = EmeraldPrimary)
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
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
          )
        )
        Spacer(modifier = Modifier.height(6.dp))
      }

      // Filter Chips (مكان النزول: الكل، مكية، مدنية)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          FilterChip(
            selected = filterType == "ALL",
            onClick = { filterType = "ALL" },
            label = { Text("الكل (١١٤)") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = EmeraldPrimary,
              selectedLabelColor = Color.White
            ),
            modifier = Modifier.testTag("filter_all_surahs")
          )
          FilterChip(
            selected = filterType == "MAKKI",
            onClick = { filterType = "MAKKI" },
            label = { Text("مكية 🕋 (٨٦)") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = EmeraldPrimary,
              selectedLabelColor = Color.White
            ),
            modifier = Modifier.testTag("filter_makki_surahs")
          )
          FilterChip(
            selected = filterType == "MADANI",
            onClick = { filterType = "MADANI" },
            label = { Text("مدنية 🕌 (٢٨)") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = EmeraldPrimary,
              selectedLabelColor = Color.White
            ),
            modifier = Modifier.testTag("filter_madani_surahs")
          )
        }
      }

      // Sort / Ordering Row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "قائمة السور من قاعدة بيانات Room (${filteredSurahs.size} سورة)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldDark
          )

          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            AssistChip(
              onClick = {
                sortOrder = when (sortOrder) {
                  "ORDER" -> "MOST_VERSES"
                  "MOST_VERSES" -> "LEAST_VERSES"
                  else -> "ORDER"
                }
              },
              label = {
                Text(
                  text = when (sortOrder) {
                    "MOST_VERSES" -> "الأكثر آيات ⬇"
                    "LEAST_VERSES" -> "الأقل آيات ⬆"
                    else -> "ترتيب المصحف 🔢"
                  },
                  fontSize = 11.sp
                )
              },
              leadingIcon = {
                Icon(Icons.Default.Sort, contentDescription = null, modifier = Modifier.size(14.dp), tint = EmeraldPrimary)
              }
            )
          }
        }
      }

      // List of Surahs with Outward Verse Previews
      items(filteredSurahs, key = { it.number }) { item ->
        val surahObj = Surah(
          number = item.number,
          nameArabic = item.nameArabic,
          nameEnglish = item.nameEnglish,
          englishTranslation = item.englishTranslation,
          revelationType = item.revelationType,
          totalVerses = item.totalVerses,
          startPage = item.startPage
        )

        SurahInteractiveItemCard(
          item = item,
          savedAyah = surahProgress[item.number],
          onOpenSurah = { onSelectSurah(surahObj) },
          onPlaySurah = { onPlaySurah(surahObj) }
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
  onResumeLastRead: (Bookmark) -> Unit,
  databaseCount: Int = 114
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
        .padding(16.dp)
    ) {
      Column {
        // Hijri Date and Room DB Badge
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = IslamicGold.copy(alpha = 0.25f)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = "التاريخ الهجري",
                tint = IslamicGold,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = HijriCalendarHelper.getCurrentHijriDateString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.White.copy(alpha = 0.2f)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Storage,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(13.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "قاعدة بيانات Room • $databaseCount سورة",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "المصحف الشريف بالرسم العثماني",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
            Text(
              text = "جميع الآيات تظهر بوضوح في القائمة مع التلاوة الصوتية",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.85f)
            )
          }

          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(IslamicGold.copy(alpha = 0.2f))
              .border(1.dp, IslamicGold, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.AutoStories,
              contentDescription = null,
              tint = IslamicGold,
              modifier = Modifier.size(22.dp)
            )
          }
        }

        // Resume Reading Widget
        if (lastRead != null) {
          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.Black.copy(alpha = 0.25f),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onResumeLastRead(lastRead) }
              .testTag("resume_reading_card")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
              ) {
                Box(
                  modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(IslamicGold.copy(alpha = 0.3f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = null,
                    tint = IslamicGold,
                    modifier = Modifier.size(16.dp)
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "مواصلة القراءة: سورة ${lastRead.surahName}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                  )
                  Text(
                    text = "الآية رقم ${lastRead.ayahNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = IslamicGold
                  )
                }
              }

              Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "متابعة",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun SurahInteractiveItemCard(
  item: SurahDisplayItem,
  savedAyah: Int? = null,
  onOpenSurah: () -> Unit,
  onPlaySurah: () -> Unit
) {
  val isMakki = item.revelationType == "مكية"
  var isVerseExpanded by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
        RoundedCornerShape(14.dp)
      )
      .clickable { onOpenSurah() }
      .testTag("surah_item_${item.number}")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
      // Top Row: Number, Surah Name, Revelation Place, Verses Count
      Row(
        modifier = Modifier.fillMaxWidth(),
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
              text = "${item.number}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = EmeraldPrimary
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column {
            Text(
              text = "سورة ${item.nameArabic}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              // Revelation place (مكية / مدنية)
              Surface(
                shape = RoundedCornerShape(4.dp),
                color = if (isMakki) EmeraldPrimary.copy(alpha = 0.12f) else IslamicGold.copy(alpha = 0.18f)
              ) {
                Text(
                  text = if (isMakki) "مكية 🕋" else "مدنية 🕌",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (isMakki) EmeraldPrimary else IslamicGold,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
              // Number of Verses
              Text(
                text = "• ${item.totalVerses} آية",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              // Page in Quran
              Text(
                text = "• ص ${item.startPage}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }

        // English Name & Translation Calligraphy
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = item.nameEnglish,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = item.englishTranslation,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // الآيات القرآنية المعروضة بره على البطاقة بشكل تفاعلي وكامل
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = GoldContainer.copy(alpha = 0.32f),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { isVerseExpanded = !isVerseExpanded }
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(13.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "مطلع السورة الكريمة (قاعدة بيانات Room):",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldDark,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
              )
            }

            Text(
              text = if (isVerseExpanded) "عرض أقل ▲" else "عرض كامل الآية ▼",
              style = MaterialTheme.typography.labelSmall,
              color = EmeraldPrimary,
              fontWeight = FontWeight.SemiBold,
              fontSize = 10.sp
            )
          }

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "﴿ ${item.openingAyah} ﴾",
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Right,
            maxLines = if (isVerseExpanded) 20 else 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Bottom Action Bar: Quick Play, Saved Ayah, Open Surah
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        if (savedAyah != null && savedAyah > 1) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = IslamicGold.copy(alpha = 0.15f)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Bookmark,
                contentDescription = null,
                tint = IslamicGold,
                modifier = Modifier.size(13.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "وصلت لآية $savedAyah",
                style = MaterialTheme.typography.labelSmall,
                color = IslamicGold,
                fontWeight = FontWeight.Bold
              )
            }
          }
        } else {
          Spacer(modifier = Modifier.width(1.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          // Quick Audio Play Button from Outside
          FilledTonalButton(
            onClick = onPlaySurah,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = EmeraldContainer),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.height(34.dp)
          ) {
            Icon(Icons.Default.VolumeUp, contentDescription = "استماع", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("استماع", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
          }

          // Full Reader Open Button
          Button(
            onClick = onOpenSurah,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.height(34.dp)
          ) {
            Text("قراءة السورة", style = MaterialTheme.typography.labelSmall)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.Default.ArrowForward, contentDescription = "قراءة", modifier = Modifier.size(14.dp))
          }
        }
      }
    }
  }
}
