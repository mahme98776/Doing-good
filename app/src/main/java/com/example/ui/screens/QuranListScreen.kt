package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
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
import com.example.model.Surah
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen

@Composable
fun QuranListScreen(
  surahs: List<Surah>,
  onSurahClick: (Surah) -> Unit,
  onPlaySurah: (Surah) -> Unit,
  modifier: Modifier = Modifier
) {
  var searchQuery by remember { mutableStateOf("") }

  val filteredSurahs = remember(searchQuery, surahs) {
    if (searchQuery.isBlank()) surahs
    else {
      surahs.filter {
        it.nameArabic.contains(searchQuery.trim()) ||
            it.nameEnglish.contains(searchQuery.trim(), ignoreCase = true) ||
            it.number.toString() == searchQuery.trim()
      }
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
  ) {
    Spacer(modifier = Modifier.height(8.dp))

    // Search bar
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("surah_search_input"),
      placeholder = { Text("ابحث عن سورة (بالاسم أو الرقم)...", fontSize = 14.sp) },
      leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = IslamicGreen) },
      shape = RoundedCornerShape(16.dp),
      singleLine = true,
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = IslamicGreen,
        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
      )
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Surahs Count Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "سور القرآن الكريم (${filteredSurahs.size})",
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = IslamicGreen
      )
      Text(
        text = "الرسم العثماني",
        fontSize = 12.sp,
        color = IslamicGold,
        fontWeight = FontWeight.Medium
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(bottom = 80.dp)
    ) {
      items(filteredSurahs, key = { it.number }) { surah ->
        SurahItemCard(
          surah = surah,
          onClick = { onSurahClick(surah) },
          onPlayClick = { onPlaySurah(surah) }
        )
      }
    }
  }
}

@Composable
fun SurahItemCard(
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
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Surah number in circle
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(IslamicGreen.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "${surah.number}",
          fontWeight = FontWeight.Bold,
          color = IslamicGreen,
          fontSize = 15.sp
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "سورة ${surah.nameArabic}",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "${surah.revelationType} • ${surah.numberOfAyahs} آيات",
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      // Play recitation quick button
      IconButton(
        onClick = onPlayClick,
        modifier = Modifier
          .size(42.dp)
          .clip(CircleShape)
          .background(IslamicGold.copy(alpha = 0.15f))
          .testTag("play_surah_${surah.number}")
      ) {
        Icon(
          imageVector = Icons.Default.PlayArrow,
          contentDescription = "استماع لسورة ${surah.nameArabic}",
          tint = IslamicGreen
        )
      }
    }
  }
}
