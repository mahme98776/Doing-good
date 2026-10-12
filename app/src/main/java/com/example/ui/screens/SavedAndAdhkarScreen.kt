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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranRepository
import com.example.model.Bookmark
import com.example.model.Surah
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IslamicGold

@Composable
fun SavedAndAdhkarScreen(
  bookmarks: List<Bookmark>,
  tasbihCount: Int,
  selectedPhrase: String,
  tasbihPhrases: List<String>,
  onIncrementTasbih: () -> Unit,
  onResetTasbih: () -> Unit,
  onSelectPhrase: (String) -> Unit,
  onSelectBookmark: (Bookmark) -> Unit,
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  val tabs = listOf("العلامات المرجعية", "الأذكار اليومية", "المسبحة الإلكترونية")

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
  ) {
    Spacer(modifier = Modifier.height(8.dp))

    // Top Tabs
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
      contentColor = EmeraldPrimary,
      modifier = Modifier.clip(RoundedCornerShape(12.dp))
    ) {
      tabs.forEachIndexed { index, title ->
        Tab(
          selected = selectedTab == index,
          onClick = { selectedTab = index },
          text = {
            Text(
              text = title,
              fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
            )
          }
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    when (selectedTab) {
      0 -> BookmarksSection(bookmarks = bookmarks, onSelect = onSelectBookmark)
      1 -> AdhkarSection()
      2 -> TasbihSection(
        count = tasbihCount,
        selectedPhrase = selectedPhrase,
        phrases = tasbihPhrases,
        onIncrement = onIncrementTasbih,
        onReset = onResetTasbih,
        onSelectPhrase = onSelectPhrase
      )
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
fun AdhkarSection() {
  LazyColumn(
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    items(QuranRepository.dailyAdhkar) { (title, text) ->
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = EmeraldPrimary
            )
            Icon(
              imageVector = Icons.Default.Favorite,
              contentDescription = null,
              tint = IslamicGold,
              modifier = Modifier.size(18.dp)
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
            textAlign = TextAlign.Right
          )
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(80.dp))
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
  Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // Phrase Selector Chips
    Text(
      text = "اختر صيغة الذكر:",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.align(Alignment.Start)
    )
    Spacer(modifier = Modifier.height(6.dp))

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      items(phrases) { phrase ->
        FilterChip(
          selected = selectedPhrase == phrase,
          onClick = { onSelectPhrase(phrase) },
          label = { Text(phrase) }
        )
      }
    }

    Spacer(modifier = Modifier.height(30.dp))

    // Display Active Phrase
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = EmeraldContainer.copy(alpha = 0.5f),
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(
        text = selectedPhrase,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = EmeraldDark,
        modifier = Modifier.padding(14.dp)
      )
    }

    Spacer(modifier = Modifier.height(36.dp))

    // Big Interactive Tasbih Counter Button
    Box(
      modifier = Modifier
        .size(190.dp)
        .clip(CircleShape)
        .background(EmeraldPrimary)
        .border(4.dp, IslamicGold, CircleShape)
        .clickable { onIncrement() }
        .testTag("tasbih_counter_button"),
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
          text = "اضغط للتسبيح",
          style = MaterialTheme.typography.labelMedium,
          color = IslamicGold
        )
      }
    }

    Spacer(modifier = Modifier.height(28.dp))

    // Reset Counter Button
    OutlinedButton(
      onClick = onReset,
      colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
      shape = RoundedCornerShape(10.dp)
    ) {
      Icon(imageVector = Icons.Default.Refresh, contentDescription = "تصفير العداد", modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("تصفير العداد")
    }
  }
}
