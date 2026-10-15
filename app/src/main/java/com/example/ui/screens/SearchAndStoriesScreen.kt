package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranRepository
import com.example.model.*
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IslamicGold
import com.example.viewmodel.SearchCategory
import com.example.viewmodel.SearchResultState
import kotlin.math.ceil

@Composable
fun SearchAndStoriesScreen(
  searchQuery: String,
  searchCategory: SearchCategory,
  searchResults: SearchResultState,
  onQueryChange: (String) -> Unit,
  onCategoryChange: (SearchCategory) -> Unit,
  onSelectSurah: (Surah) -> Unit,
  onPlayAyah: (Ayah, Surah) -> Unit,
  onShowTafsir: (Ayah, Surah) -> Unit,
  bookmarks: List<Bookmark>,
  tasbihCount: Int,
  selectedTasbihPhrase: String,
  tasbihPhrases: List<String>,
  khatmaTargetDays: Int,
  khatmaStartMillis: Long,
  lastReadBookmark: Bookmark?,
  onSetKhatmaTargetDays: (Int) -> Unit,
  onResetKhatma: () -> Unit,
  onIncrementTasbih: () -> Unit,
  onResetTasbih: () -> Unit,
  onSelectTasbihPhrase: (String) -> Unit,
  onSelectBookmark: (Bookmark) -> Unit,
  modifier: Modifier = Modifier
) {
  var activeMainSection by remember { mutableIntStateOf(0) }
  val sections = listOf(
    "السنّة النبوية 📜",
    "قصص الأنبياء 🕌",
    "البحث القرآني 🔍",
    "ختمة القرآن 📖",
    "المحفوظات (${bookmarks.size})",
    "السبحة الإلكترونية 📿"
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 14.dp)
  ) {
    Spacer(modifier = Modifier.height(6.dp))

    // Top Scrollable Segmented Tabs
    ScrollableTabRow(
      selectedTabIndex = activeMainSection,
      edgePadding = 6.dp,
      containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
      contentColor = EmeraldPrimary,
      modifier = Modifier.clip(RoundedCornerShape(12.dp))
    ) {
      sections.forEachIndexed { index, title ->
        Tab(
          selected = activeMainSection == index,
          onClick = { activeMainSection = index },
          text = {
            Text(
              text = title,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (activeMainSection == index) FontWeight.Bold else FontWeight.Normal
            )
          }
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    when (activeMainSection) {
      0 -> SunnahSection()
      1 -> StoriesSection()
      2 -> SearchAndStoriesContent(
        searchQuery = searchQuery,
        searchCategory = searchCategory,
        searchResults = searchResults,
        onQueryChange = onQueryChange,
        onCategoryChange = onCategoryChange,
        onSelectSurah = onSelectSurah,
        onPlayAyah = onPlayAyah,
        onShowTafsir = onShowTafsir
      )
      3 -> KhatmaSection(
        targetDays = khatmaTargetDays,
        startMillis = khatmaStartMillis,
        lastReadBookmark = lastReadBookmark,
        onSetTargetDays = onSetKhatmaTargetDays,
        onResetKhatma = onResetKhatma
      )
      4 -> BookmarksSection(bookmarks = bookmarks, onSelect = onSelectBookmark)
      5 -> Column(modifier = Modifier.fillMaxSize()) {
        TasbihSection(
          count = tasbihCount,
          selectedPhrase = selectedTasbihPhrase,
          phrases = tasbihPhrases,
          onIncrement = onIncrementTasbih,
          onReset = onResetTasbih,
          onSelectPhrase = onSelectTasbihPhrase
        )
      }
    }
  }
}

@Composable
fun KhatmaSection(
  targetDays: Int,
  startMillis: Long,
  lastReadBookmark: Bookmark?,
  onSetTargetDays: (Int) -> Unit,
  onResetKhatma: () -> Unit
) {
  val daysElapsed = maxOf(1L, (System.currentTimeMillis() - startMillis) / (1000 * 60 * 60 * 24)).toInt()
  val daysRemaining = maxOf(0, targetDays - daysElapsed)
  
  val estimatedPage = lastReadBookmark?.let { mark ->
    val s = QuranRepository.surahsList.find { it.number == mark.surahNumber }
    val basePage = s?.startPage ?: 1
    (basePage + (mark.ayahNumber / 15)).coerceIn(1, 604)
  } ?: 1

  val progressPercent = (estimatedPage.toFloat() / 604f).coerceIn(0f, 1f)
  val pagesRemaining = maxOf(0, 604 - estimatedPage)
  val dailyTarget = if (daysRemaining > 0) ceil(pagesRemaining.toFloat() / daysRemaining.toFloat()).toInt() else pagesRemaining

  LazyColumn(
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    item {
      Spacer(modifier = Modifier.height(4.dp))
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = EmeraldContainer.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "📖 متابعة ختمة القرآن الكريم",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "حدد مدة الختمة وتابع وردك اليومي للوصول لختم القرآن الكريم في الموعد المستهدف.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          Spacer(modifier = Modifier.height(16.dp))

          LinearProgressIndicator(
            progress = { progressPercent },
            modifier = Modifier
              .fillMaxWidth()
              .height(12.dp)
              .clip(RoundedCornerShape(6.dp)),
            color = IslamicGold,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
          )

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(text = "الصفحة الحالية: $estimatedPage / 604", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Text(text = "${(progressPercent * 100).toInt()}% مكتمل", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "الورد اليومي المطلوب", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "$dailyTarget صفحة",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = EmeraldPrimary
            )
            Text(text = "يومياً لإتمام الختمة", style = MaterialTheme.typography.labelSmall, color = IslamicGold)
          }
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "الأيام المتبقية", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "$daysRemaining يوم",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = IslamicGold
            )
            Text(text = "من إجمالي $targetDays يوماً", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }

    item {
      Text(
        text = "اختر مدة الختمة المستهدفة:",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        val options = listOf(15, 30, 60, 120)
        options.forEach { days ->
          FilterChip(
            selected = targetDays == days,
            onClick = { onSetTargetDays(days) },
            label = { Text(if (days == 30) "٣٠ يوماً (رمضان)" else "$days يوماً") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = EmeraldContainer,
              selectedLabelColor = EmeraldPrimary
            ),
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedButton(
        onClick = { onResetKhatma() },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary)
      ) {
        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("بدء ختمة جديدة من البداية")
      }
    }

    item {
      Spacer(modifier = Modifier.height(80.dp))
    }
  }
}

@Composable
fun SearchAndStoriesContent(
  searchQuery: String,
  searchCategory: SearchCategory,
  searchResults: SearchResultState,
  onQueryChange: (String) -> Unit,
  onCategoryChange: (SearchCategory) -> Unit,
  onSelectSurah: (Surah) -> Unit,
  onPlayAyah: (Ayah, Surah) -> Unit,
  onShowTafsir: (Ayah, Surah) -> Unit
) {
  var selectedStoryDetail by remember { mutableStateOf<IslamicStory?>(null) }
  var selectedHadithDetail by remember { mutableStateOf<HadithItem?>(null) }

  val popularWords = listOf("الله", "الصلاة", "الصبر", "الوالدين", "الجنة", "الاستغفار", "الرحمن", "موسى", "إبراهيم", "يوسف")

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // Search Box for Words and Verses
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onQueryChange,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("search_main_input"),
        placeholder = { Text("ابحث عن أي كلمة في القرآن الكريم أو السنّة...") },
        leadingIcon = {
          Icon(imageVector = Icons.Default.Search, contentDescription = "بحث", tint = EmeraldPrimary)
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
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
      Spacer(modifier = Modifier.height(4.dp))
    }

    // Popular Quranic words quick chips
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "كلمات وموضوعات قرآنية شائعة:",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        items(popularWords) { word ->
          SuggestionChip(
            onClick = { onQueryChange(word) },
            label = { Text(word, style = MaterialTheme.typography.labelSmall) }
          )
        }
      }
      Spacer(modifier = Modifier.height(2.dp))
    }

    // Category Selector
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        SearchCategory.entries.forEach { cat ->
          FilterChip(
            selected = searchCategory == cat,
            onClick = { onCategoryChange(cat) },
            label = { Text(cat.titleArabic, style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier.testTag("filter_chip_${cat.name}")
          )
        }
      }
    }

    // Search Results
    if (searchQuery.isNotBlank()) {
      val totalResults = searchResults.matchingAyahs.size +
          searchResults.matchingHadiths.size +
          searchResults.matchingStories.size

      item {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = GoldContainer,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "نتائج البحث عن كلمة «$searchQuery» في القرآن والسنّة: $totalResults نتيجة",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = IslamicGold,
            modifier = Modifier.padding(10.dp)
          )
        }
      }

      // Matching Quran Verses
      if (searchResults.matchingAyahs.isNotEmpty()) {
        item {
          Text(
            text = "📖 مواضع الآيات الكريمة في القرآن الكريم (${searchResults.matchingAyahs.size}):",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
        }
        items(searchResults.matchingAyahs) { (surah, ayah) ->
          AyahSearchResultCard(
            surah = surah,
            ayah = ayah,
            onOpenSurah = { onSelectSurah(surah) },
            onPlay = { onPlayAyah(ayah, surah) },
            onTafsir = { onShowTafsir(ayah, surah) }
          )
        }
      }

      // Matching Hadiths
      if (searchResults.matchingHadiths.isNotEmpty()) {
        item {
          Text(
            text = "📜 الأحاديث النبوية الصحيحة (${searchResults.matchingHadiths.size}):",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
        }
        items(searchResults.matchingHadiths) { hadith ->
          HadithCard(
            hadith = hadith,
            onClick = { selectedHadithDetail = hadith }
          )
        }
      }

      // Matching Stories
      if (searchResults.matchingStories.isNotEmpty()) {
        item {
          Text(
            text = "🕌 قصص الأنبياء والصحابة (${searchResults.matchingStories.size}):",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
        }
        items(searchResults.matchingStories) { story ->
          IslamicStoryCard(
            story = story,
            onClick = { selectedStoryDetail = story }
          )
        }
      }

      if (totalResults == 0) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 28.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                imageVector = Icons.Default.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(44.dp)
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "لم يتم العثور على نتائج تطابق كلمة «$searchQuery»",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }
    } else {
      // Default Authentic Hadiths & Stories
      item {
        Text(
          text = "الأحاديث النبوية الصحيحة من صحيحي البخاري ومسلم",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = EmeraldPrimary
        )
      }

      items(QuranRepository.authenticHadiths) { hadith ->
        HadithCard(
          hadith = hadith,
          onClick = { selectedHadithDetail = hadith }
        )
      }

      item {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "قصص الأنبياء والصحابة الكرام والعبر المستفادة",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = EmeraldPrimary
        )
      }

      items(QuranRepository.islamicStories) { story ->
        IslamicStoryCard(
          story = story,
          onClick = { selectedStoryDetail = story }
        )
      }
    }

    item {
      Spacer(modifier = Modifier.height(80.dp))
    }
  }

  // Hadith Dialog
  selectedHadithDetail?.let { hadith ->
    AlertDialog(
      onDismissRequest = { selectedHadithDetail = null },
      title = {
        Text(
          text = hadith.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = EmeraldPrimary
        )
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = GoldContainer,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "عن ${hadith.narrator}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = IslamicGold,
              modifier = Modifier.padding(10.dp)
            )
          }

          Text(
            text = hadith.matn,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Right
          )

          Divider()

          Text(
            text = "المصدر: ${hadith.source}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )

          Text(
            text = "الشرح: ${hadith.explanation}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { selectedHadithDetail = null }) {
          Text("إغلاق")
        }
      }
    )
  }

  // Story Dialog
  selectedStoryDetail?.let { story ->
    AlertDialog(
      onDismissRequest = { selectedStoryDetail = null },
      title = {
        Column {
          Text(
            text = story.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
          Text(
            text = story.category,
            style = MaterialTheme.typography.labelSmall,
            color = IslamicGold
          )
        }
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Text(
            text = story.fullText,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp),
            textAlign = TextAlign.Right
          )

          Divider()

          Text(
            text = "الدروس والعبر المستفادة:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )

          story.lessons.forEach { lesson ->
            Row(verticalAlignment = Alignment.Top) {
              Text("• ", color = IslamicGold, fontWeight = FontWeight.Bold)
              Text(text = lesson, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { selectedStoryDetail = null }) {
          Text("إغلاق")
        }
      }
    )
  }
}

@Composable
fun AyahSearchResultCard(
  surah: Surah,
  ayah: Ayah,
  onOpenSurah: () -> Unit,
  onPlay: () -> Unit,
  onTafsir: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
      .padding(vertical = 2.dp)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "سورة ${surah.nameArabic} • الآية ${ayah.ayahNumber}",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = EmeraldPrimary
        )

        Row {
          IconButton(onClick = onPlay, modifier = Modifier.size(32.dp)) {
            Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "استماع", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
          }
          IconButton(onClick = onTafsir, modifier = Modifier.size(32.dp)) {
            Icon(imageVector = Icons.Default.MenuBook, contentDescription = "تفسير", tint = IslamicGold, modifier = Modifier.size(18.dp))
          }
          IconButton(onClick = onOpenSurah, modifier = Modifier.size(32.dp)) {
            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "فتح السورة", modifier = Modifier.size(18.dp))
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "${ayah.textArabic} ﴿${ayah.ayahNumber}﴾",
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
        textAlign = TextAlign.Right,
        fontWeight = FontWeight.Medium
      )
    }
  }
}

@Composable
fun HadithCard(
  hadith: HadithItem,
  onClick: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
      .clickable { onClick() }
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = hadith.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = EmeraldPrimary
        )

        Surface(
          shape = RoundedCornerShape(6.dp),
          color = EmeraldContainer
        ) {
          Text(
            text = hadith.category,
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldPrimary,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = hadith.matn,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = hadith.source,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
          text = "عرض الشرح بالتفصيل ←",
          style = MaterialTheme.typography.labelSmall,
          color = IslamicGold,
          fontWeight = FontWeight.SemiBold
        )
      }
    }
  }
}

@Composable
fun IslamicStoryCard(
  story: IslamicStory,
  onClick: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
      .clickable { onClick() }
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = story.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = EmeraldPrimary
        )
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = GoldContainer
        ) {
          Text(
            text = story.category,
            style = MaterialTheme.typography.labelSmall,
            color = IslamicGold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = story.summary,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
      ) {
        Text(
          text = "اقرأ القصة والعبر المستفادة ←",
          style = MaterialTheme.typography.labelSmall,
          color = EmeraldPrimary,
          fontWeight = FontWeight.SemiBold
        )
      }
    }
  }
}

@Composable
fun BookmarksSection(
  bookmarks: List<Bookmark>,
  onSelect: (Bookmark) -> Unit
) {
  if (bookmarks.isEmpty()) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(32.dp),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
          imageVector = Icons.Default.BookmarkBorder,
          contentDescription = null,
          tint = IslamicGold,
          modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "لا توجد علامات مرجعية محفوظة بعد",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "أثناء قراءة السورة، اضغط على رمز العلامة المرجعية بجانب أي آية للرجوع إليها لاحقاً بسهولة.",
          style = MaterialTheme.typography.bodySmall,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  } else {
    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(bookmarks) { mark ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
            .clickable { onSelect(mark) }
            .testTag("bookmark_item_${mark.surahNumber}_${mark.ayahNumber}")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(EmeraldContainer),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Bookmark,
                  contentDescription = null,
                  tint = EmeraldPrimary,
                  modifier = Modifier.size(20.dp)
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "سورة ${mark.surahName}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "الآية رقم ${mark.ayahNumber}",
                  style = MaterialTheme.typography.bodySmall,
                  color = IslamicGold
                )
              }
            }

            Icon(
              imageVector = Icons.Default.ArrowForward,
              contentDescription = "الانتقال للآية",
              tint = EmeraldPrimary
            )
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(80.dp))
      }
    }
  }
}

@Composable
fun TasbihSection(
  count: Int,
  selectedPhrase: String,
  phrases: List<String>,
  onIncrement: () -> Unit,
  onReset: () -> Unit,
  onSelectPhrase: (String) -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmeraldContainer.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth().padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "📿 المسبحة الإلكترونية المباركة",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = selectedPhrase,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(24.dp))

          Box(
            modifier = Modifier
              .size(170.dp)
              .clip(CircleShape)
              .background(EmeraldPrimary)
              .clickable { onIncrement() }
              .testTag("tasbih_click_button"),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "$count",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
              Text(
                text = "اضغط للالتسبيح",
                style = MaterialTheme.typography.labelSmall,
                color = IslamicGold
              )
            }
          }

          Spacer(modifier = Modifier.height(24.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            OutlinedButton(
              onClick = onReset,
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("تصفير")
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(text = "اختر الذكر:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.height(8.dp))
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(phrases) { phrase ->
              FilterChip(
                selected = phrase == selectedPhrase,
                onClick = { onSelectPhrase(phrase) },
                label = { Text(phrase) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = IslamicGold,
                  selectedLabelColor = Color.White
                )
              )
            }
          }
        }
      }
    }
  }
}
