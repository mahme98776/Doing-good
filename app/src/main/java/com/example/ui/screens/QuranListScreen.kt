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
import com.example.data.QuranRepository
import com.example.model.Surah
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen

@Composable
fun QuranListScreen(
  surahs: List<Surah>,
  onSurahClick: (Surah) -> Unit,
  onPlaySurah: (Surah) -> Unit,
  onAyahClick: (Int, Int) -> Unit,
  onSearchAyahs: (String) -> List<QuranRepository.AyahSearchResult>,
  modifier: Modifier = Modifier
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedFilterTab by remember { mutableIntStateOf(0) } // 0: All, 1: Surahs, 2: Ayahs

  val cleanQuery = remember(searchQuery) {
    QuranRepository.normalizeArabic(searchQuery)
  }

  val matchingSurahs = remember(cleanQuery, surahs) {
    if (cleanQuery.isBlank()) surahs
    else {
      surahs.filter {
        QuranRepository.normalizeArabic(it.nameArabic).contains(cleanQuery) ||
            it.nameEnglish.contains(cleanQuery, ignoreCase = true) ||
            it.number.toString() == cleanQuery
      }
    }
  }

  val matchingAyahs = remember(searchQuery) {
    if (searchQuery.trim().length >= 2) {
      onSearchAyahs(searchQuery.trim())
    } else {
      emptyList()
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    // 1. Unified Search Bar
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("surah_search_input"),
      placeholder = { Text("ابحث باسم السورة، رقمها، أو أي كلمة من أي آية...", fontSize = 13.sp) },
      leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = IslamicGreen) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Default.Clear, contentDescription = "مسح البحث", tint = Color.Gray)
          }
        }
      },
      shape = RoundedCornerShape(16.dp),
      singleLine = true,
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = IslamicGreen,
        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.6f)
      )
    )

    Spacer(modifier = Modifier.height(10.dp))

    // 2. Filter chips when searching
    if (searchQuery.isNotBlank()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        FilterChip(
          selected = selectedFilterTab == 0,
          onClick = { selectedFilterTab = 0 },
          label = { Text("الكل (${matchingSurahs.size + matchingAyahs.size})", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = IslamicGreen,
            selectedLabelColor = Color.White
          )
        )
        FilterChip(
          selected = selectedFilterTab == 1,
          onClick = { selectedFilterTab = 1 },
          label = { Text("السور (${matchingSurahs.size})", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = IslamicGreen,
            selectedLabelColor = Color.White
          )
        )
        FilterChip(
          selected = selectedFilterTab == 2,
          onClick = { selectedFilterTab = 2 },
          label = { Text("الآيات الكريمة (${matchingAyahs.size})", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = IslamicGreen,
            selectedLabelColor = Color.White
          )
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
    } else {
      // Index Header in normal state
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "سور القرآن الكريم (${surahs.size} سورة)",
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = IslamicGreen
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = IslamicGold.copy(alpha = 0.15f)
        ) {
          Text(
            text = "مرتبة حسب ترتيب المصحف",
            fontSize = 11.sp,
            color = Color(0xFF6D4C41),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
    }

    // 3. Main Results List
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 85.dp)
    ) {
      if (searchQuery.isBlank()) {
        // Show all 114 Surahs ordered by Mushaf sequence
        items(surahs, key = { it.number }) { surah ->
          SurahCardItem(
            surah = surah,
            onClick = { onSurahClick(surah) },
            onPlayClick = { onPlaySurah(surah) }
          )
        }
      } else {
        val showSurahs = selectedFilterTab == 0 || selectedFilterTab == 1
        val showAyahs = selectedFilterTab == 0 || selectedFilterTab == 2

        if (showSurahs && matchingSurahs.isNotEmpty()) {
          item {
            Text(
              text = "السور المطابقة (${matchingSurahs.size})",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGreen,
              modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
            )
          }
          items(matchingSurahs, key = { "surah_${it.number}" }) { surah ->
            SurahCardItem(
              surah = surah,
              onClick = { onSurahClick(surah) },
              onPlayClick = { onPlaySurah(surah) }
            )
          }
        }

        if (showAyahs && matchingAyahs.isNotEmpty()) {
          item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "الآيات الكريمة التي تحتوي على '${searchQuery.trim()}' (${matchingAyahs.size} آية)",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGold,
              modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
            )
          }
          items(matchingAyahs, key = { "ayah_${it.surahNumber}_${it.ayahNumber}" }) { result ->
            AyahSearchResultCard(
              result = result,
              onClick = { onAyahClick(result.surahNumber, result.ayahNumber) }
            )
          }
        }

        if ((showSurahs && matchingSurahs.isEmpty()) && (showAyahs && matchingAyahs.isEmpty())) {
          item {
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Icon(
                  imageVector = Icons.Default.SearchOff,
                  contentDescription = null,
                  tint = Color.Gray,
                  modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = "لم يتم العثور على نتائج تطابق '$searchQuery'",
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "تأكد من كتابة الكلمة بشكل صحيح، أو ابحث باسم السورة أو رقمها.",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun SurahCardItem(
  surah: Surah,
  onClick: () -> Unit,
  onPlayClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("surah_item_${surah.number}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        // Surah Order Badge
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(IslamicGreen.copy(alpha = 0.1f))
            .border(1.dp, IslamicGreen.copy(alpha = 0.3f), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "${surah.number}",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = IslamicGreen
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "سورة ${surah.nameArabic}",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = if (surah.revelationType == "مكية") IslamicGreen.copy(alpha = 0.12f) else IslamicGold.copy(alpha = 0.2f)
            ) {
              Text(
                text = surah.revelationType,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (surah.revelationType == "مكية") IslamicGreen else Color(0xFF8D6E63),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${surah.nameEnglish} • ${surah.numberOfAyahs} آيات • صفحة ${surah.pageNumber}",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onPlayClick,
          modifier = Modifier.size(36.dp)
        ) {
          Icon(
            imageVector = Icons.Default.PlayCircleOutline,
            contentDescription = "استماع للسورة",
            tint = IslamicGreen,
            modifier = Modifier.size(24.dp)
          )
        }
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}

@Composable
fun AyahSearchResultCard(
  result: QuranRepository.AyahSearchResult,
  onClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("ayah_result_${result.surahNumber}_${result.ayahNumber}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp)
    ) {
      // Header: Surah Name and Ayah Number
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = IslamicGreen.copy(alpha = 0.12f)
          ) {
            Text(
              text = "سورة ${result.surahNameArabic}",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGreen,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "الآية رقم ${result.ayahNumber}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "عرض الآية",
            fontSize = 11.sp,
            color = IslamicGold,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.width(2.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = IslamicGold,
            modifier = Modifier.size(14.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Ayah Text
      Text(
        text = result.ayahText,
        fontSize = 17.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Normal,
        textAlign = TextAlign.Right,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth()
      )
    }
  }
}
