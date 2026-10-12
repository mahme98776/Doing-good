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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlayerManager
import com.example.audio.AudioPlayerState
import com.example.data.QuranRepository
import com.example.model.Reciter
import com.example.model.Surah
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IslamicGold

@Composable
fun AudioScreen(
  playerState: AudioPlayerState,
  audioManager: AudioPlayerManager,
  onOpenSurahReader: (Surah) -> Unit,
  modifier: Modifier = Modifier
) {
  var showReciterModal by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(6.dp))
      // Main Active Player Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmeraldDark,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("audio_player_main_card")
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          // Reciter name badge
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(20.dp))
              .background(Color.White.copy(alpha = 0.12f))
              .clickable { showReciterModal = true }
              .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.RecordVoiceOver,
              contentDescription = "القارئ",
              tint = IslamicGold,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = playerState.selectedReciter.nameArabic,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Default.ArrowDropDown,
              contentDescription = "تبديل القارئ",
              tint = Color.White,
              modifier = Modifier.size(16.dp)
            )
          }

          Spacer(modifier = Modifier.height(18.dp))

          // Big Graphic Circle
          Box(
            modifier = Modifier
              .size(100.dp)
              .clip(CircleShape)
              .background(IslamicGold.copy(alpha = 0.2f))
              .border(2.dp, IslamicGold, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            if (playerState.isBuffering) {
              CircularProgressIndicator(color = IslamicGold)
            } else {
              Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = "موجات الصوت",
                tint = IslamicGold,
                modifier = Modifier.size(54.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = "سورة ${playerState.currentSurahName}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Text(
            text = "الآية الكريمة رقم ${playerState.currentAyahNumber} من ${playerState.totalVersesInSurah}",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f)
          )

          Spacer(modifier = Modifier.height(18.dp))

          // Timeline Slider
          val progress = if (playerState.durationMs > 0) {
            (playerState.currentPositionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
          } else 0f

          Slider(
            value = progress,
            onValueChange = { newProg ->
              val newMs = (newProg * playerState.durationMs).toInt()
              audioManager.seekTo(newMs)
            },
            colors = SliderDefaults.colors(
              thumbColor = IslamicGold,
              activeTrackColor = IslamicGold,
              inactiveTrackColor = Color.White.copy(alpha = 0.25f)
            ),
            modifier = Modifier.fillMaxWidth()
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = formatTime(playerState.currentPositionMs),
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.7f)
            )
            Text(
              text = formatTime(playerState.durationMs),
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.7f)
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Control buttons: Prev, Play/Pause, Next
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
          ) {
            IconButton(
              onClick = { audioManager.previousAyah() },
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
            ) {
              Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = "الآية السابقة",
                tint = Color.White
              )
            }

            IconButton(
              onClick = {
                if (playerState.currentPositionMs == 0 && !playerState.isPlaying) {
                  audioManager.playAyah(
                    playerState.currentSurahNumber,
                    playerState.currentAyahNumber,
                    playerState.currentSurahName,
                    playerState.totalVersesInSurah
                  )
                } else {
                  audioManager.togglePlayPause()
                }
              },
              modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(IslamicGold)
                .testTag("audio_main_play_button")
            ) {
              Icon(
                imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (playerState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                tint = Color.White,
                modifier = Modifier.size(36.dp)
              )
            }

            IconButton(
              onClick = { audioManager.nextAyah() },
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
            ) {
              Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = "الآية التالية",
                tint = Color.White
              )
            }
          }
        }
      }
    }

    // Section title: قائمة القراء المعتمدين
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "مشاهير القراء المعتمدين",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
        Text(
          text = "${QuranRepository.reciters.size} قراء",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    items(QuranRepository.reciters) { reciter ->
      val isSelected = playerState.selectedReciter.id == reciter.id
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) EmeraldContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            shape = RoundedCornerShape(14.dp)
          )
          .clickable { audioManager.setReciter(reciter) }
          .testTag("reciter_card_${reciter.id}")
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
                .background(if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "قارئ",
                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = reciter.nameArabic,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = reciter.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          if (isSelected) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = "تم الاختيار",
              tint = EmeraldPrimary
            )
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(80.dp))
    }
  }

  // Reciter Selector Sheet
  if (showReciterModal) {
    AlertDialog(
      onDismissRequest = { showReciterModal = false },
      title = { Text("اختر القارئ المفضل", fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          QuranRepository.reciters.forEach { reciter ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  audioManager.setReciter(reciter)
                  showReciterModal = false
                }
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = playerState.selectedReciter.id == reciter.id,
                onClick = {
                  audioManager.setReciter(reciter)
                  showReciterModal = false
                }
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = reciter.nameArabic, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showReciterModal = false }) {
          Text("إغلاق")
        }
      }
    )
  }
}

private fun formatTime(millis: Int): String {
  val totalSec = millis / 1000
  val minutes = totalSec / 60
  val seconds = totalSec % 60
  return "%d:%02d".format(minutes, seconds)
}
