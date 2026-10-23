package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.theme.IslamicGreenDark

@Composable
fun AudioScreen(
  playerState: QuranPlayerState,
  surahs: List<Surah>,
  onPlaySurah: (Surah) -> Unit,
  onTogglePlayPause: () -> Unit,
  onNextAyah: () -> Unit,
  onPreviousAyah: () -> Unit,
  onSelectReciter: (Reciter) -> Unit,
  modifier: Modifier = Modifier
) {
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    contentPadding = PaddingValues(top = 12.dp, bottom = 85.dp)
  ) {
    // 1. Reciter Selection Row
    item {
      Column {
        Text(
          text = "اختر القارئ المفضل:",
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = IslamicGreen
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(availableReciters) { reciter ->
            val isSelected = playerState.selectedReciter.id == reciter.id
            FilterChip(
              selected = isSelected,
              onClick = { onSelectReciter(reciter) },
              label = { Text(reciter.nameArabic, fontSize = 12.sp) },
              leadingIcon = if (isSelected) {
                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
              } else null,
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = IslamicGreen,
                selectedLabelColor = Color.White
              )
            )
          }
        }
      }
    }

    // 2. Active Now Playing Card
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                listOf(IslamicGreen, IslamicGreenDark)
              )
            )
            .padding(20.dp)
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = playerState.selectedReciter.nameArabic,
              color = IslamicGold,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = if (playerState.currentSurah != null) "سورة ${playerState.currentSurah.nameArabic}" else "اختر سورة لبدء الاستماع",
              color = Color.White,
              fontSize = 24.sp,
              fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (playerState.currentSurah != null) {
              Text(
                text = "الآية الكريمة ${playerState.currentAyahNumber} من ${playerState.totalAyahsInSurah}",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Player Controls Row
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              IconButton(onClick = onPreviousAyah, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Default.SkipPrevious, contentDescription = "الآية السابقة", tint = Color.White)
              }
              Spacer(modifier = Modifier.width(16.dp))
              FilledIconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier
                  .size(56.dp)
                  .testTag("audio_play_pause_btn"),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = IslamicGold)
              ) {
                if (playerState.isBuffering) {
                  CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                  Icon(
                    imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (playerState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.width(16.dp))
              IconButton(onClick = onNextAyah, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Default.SkipNext, contentDescription = "الآية التالية", tint = Color.White)
              }
            }
          }
        }
      }
    }

    // 3. Surahs Audio List
    item {
      Text(
        text = "قائمة السور للتلاوة المباشرة",
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = IslamicGreen
      )
    }

    items(surahs) { surah ->
      val isThisSurah = playerState.currentSurah?.number == surah.number
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onPlaySurah(surah) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (isThisSurah) IslamicGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        )
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(IslamicGreen.copy(alpha = 0.1f)),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "${surah.number}",
                color = IslamicGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "سورة ${surah.nameArabic}",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "${surah.revelationType} • ${surah.numberOfAyahs} آيات",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Icon(
            imageVector = if (isThisSurah && playerState.isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
            contentDescription = "استماع",
            tint = if (isThisSurah) IslamicGold else IslamicGreen,
            modifier = Modifier.size(30.dp)
          )
        }
      }
    }
  }
}
