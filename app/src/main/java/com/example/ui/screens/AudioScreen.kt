package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranPlayerState
import com.example.audio.Reciter
import com.example.audio.availableReciters
import com.example.model.Surah
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen

@Composable
fun AudioScreen(
  playerState: QuranPlayerState,
  surahs: List<Surah>,
  onReciterSelected: (Reciter) -> Unit,
  onPlaySurah: (Surah, Int) -> Unit,
  onTogglePlayPause: () -> Unit,
  onNextAyah: () -> Unit,
  onPreviousAyah: () -> Unit,
  modifier: Modifier = Modifier
) {
  var showReciterMenu by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    // Reciter Selector Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clickable { showReciterMenu = true },
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "القارئ الحالي",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = playerState.selectedReciter.nameArabic,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = IslamicGreen
          )
        }
        Text(
          text = "تغيير القارئ",
          fontSize = 13.sp,
          color = IslamicGold,
          fontWeight = FontWeight.Bold
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Active Now Playing Player Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = IslamicGreen.copy(alpha = 0.08f)),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        val surahName = playerState.currentSurah?.nameArabic ?: "اختر سورة للاستماع"
        val ayahText = if (playerState.currentSurah != null) {
          "الآية رقم ${playerState.currentAyahNumber} من ${playerState.totalAyahsInSurah}"
        } else {
          "اضغط على أي سورة بالأسفل للبدء"
        }

        Text(
          text = if (playerState.currentSurah != null) "سورة $surahName" else surahName,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = IslamicGreen
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = ayahText,
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Playback Controls
        Row(
          horizontalArrangement = Arrangement.spacedBy(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = onPreviousAyah) {
            Icon(Icons.Default.SkipPrevious, contentDescription = "الآية السابقة", tint = IslamicGreen)
          }

          FilledIconButton(
            onClick = onTogglePlayPause,
            modifier = Modifier
              .size(52.dp)
              .testTag("audio_play_pause_btn"),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = IslamicGreen)
          ) {
            if (playerState.isBuffering) {
              CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
              Icon(
                imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (playerState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                tint = Color.White
              )
            }
          }

          IconButton(onClick = onNextAyah) {
            Icon(Icons.Default.SkipNext, contentDescription = "الآية التالية", tint = IslamicGreen)
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "قائمة السور للتلاوة الصوتية",
      fontSize = 16.sp,
      fontWeight = FontWeight.Bold,
      color = IslamicGreen
    )

    Spacer(modifier = Modifier.height(8.dp))

    // List of Surahs to Play
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(bottom = 80.dp)
    ) {
      items(surahs, key = { it.number }) { surah ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlaySurah(surah, 1) },
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(IslamicGreen.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "${surah.number}",
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = IslamicGreen
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "سورة ${surah.nameArabic}",
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "${surah.numberOfAyahs} آيات • ${surah.revelationType}",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = "تشغيل السورة",
              tint = IslamicGreen
            )
          }
        }
      }
    }
  }

  // Reciter Selection Dialog
  if (showReciterMenu) {
    AlertDialog(
      onDismissRequest = { showReciterMenu = false },
      title = { Text("اختر القارئ المفضل", fontWeight = FontWeight.Bold, color = IslamicGreen) },
      text = {
        Column {
          availableReciters.forEach { reciter ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = (reciter.id == playerState.selectedReciter.id),
                onClick = {
                  onReciterSelected(reciter)
                  showReciterMenu = false
                }
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = reciter.nameArabic, fontSize = 15.sp)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showReciterMenu = false }) {
          Text("إلغاء", color = IslamicGreen)
        }
      }
    )
  }
}
