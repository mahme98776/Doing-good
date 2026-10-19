package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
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
import com.example.model.Ayah
import com.example.model.Surah
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.QuranPageBgLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
  surah: Surah,
  verses: List<Ayah>,
  isLoading: Boolean,
  bookmarkedAyahs: Set<String>,
  onBack: () -> Unit,
  onPlayAyah: (Surah, Int) -> Unit,
  onToggleBookmark: (Int, Int) -> Unit,
  targetAyah: Int? = null,
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val listState = rememberLazyListState()

  LaunchedEffect(targetAyah, verses) {
    if (targetAyah != null && verses.isNotEmpty()) {
      val targetIndex = verses.indexOfFirst { it.numberInSurah == targetAyah }
      if (targetIndex >= 0) {
        // +1 to account for the Surah decorative header card at index 0
        listState.animateScrollToItem(targetIndex + 1)
      }
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "سورة ${surah.nameArabic}",
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              color = Color.White
            )
            Text(
              text = "${surah.revelationType} • ${surah.numberOfAyahs} آيات • صفحة ${surah.pageNumber}",
              fontSize = 12.sp,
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
        colors = TopAppBarDefaults.topAppBarColors(containerColor = IslamicGreen)
      )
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
          contentPadding = PaddingValues(16.dp),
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
                  fontSize = 26.sp,
                  fontWeight = FontWeight.Bold,
                  color = IslamicGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "آياتها ${surah.numberOfAyahs} • نزلت بـ ${if (surah.revelationType == "مكية") "مكة المكرمة" else "المدينة المنورة"}",
                  fontSize = 13.sp,
                  color = Color.Gray
                )

                if (surah.number != 1 && surah.number != 9) {
                  Spacer(modifier = Modifier.height(12.dp))
                  Text(
                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
                    fontSize = 22.sp,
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
            AyahCard(
              ayah = ayah,
              isBookmarked = isBookmarked,
              isHighlighted = isTarget,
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
  isBookmarked: Boolean,
  isHighlighted: Boolean = false,
  onPlayClick: () -> Unit,
  onBookmarkClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .then(
        if (isHighlighted) Modifier.border(2.dp, IslamicGold, RoundedCornerShape(12.dp))
        else Modifier
      )
      .testTag("ayah_card_${ayah.numberInSurah}"),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isHighlighted) IslamicGold.copy(alpha = 0.08f) else Color.White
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
        fontSize = 21.sp,
        lineHeight = 38.sp,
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
          color = if (isHighlighted) IslamicGold else IslamicGreen.copy(alpha = 0.1f),
          modifier = Modifier.size(34.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = "${ayah.numberInSurah}",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = if (isHighlighted) Color.White else IslamicGreen
            )
          }
        }

        Row {
          // Play Audio Button
          IconButton(onClick = onPlayClick) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = "استماع للآية",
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
