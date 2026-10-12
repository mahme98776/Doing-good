package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlayerState
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IslamicGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranTopBar(
  title: String,
  subtitle: String? = null,
  onNavigationClick: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {}
) {
  TopAppBar(
    title = {
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        subtitle?.let {
          Text(
            text = it,
            style = MaterialTheme.typography.bodySmall,
            color = IslamicGold
          )
        }
      }
    },
    navigationIcon = {
      if (onNavigationClick != null) {
        IconButton(
          onClick = onNavigationClick,
          modifier = Modifier.testTag("top_bar_back_button")
        ) {
          Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "الرجوع"
          )
        }
      }
    },
    actions = actions,
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = MaterialTheme.colorScheme.surface,
      titleContentColor = MaterialTheme.colorScheme.onSurface
    )
  )
}

@Composable
fun MiniAudioPlayerBar(
  playerState: AudioPlayerState,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onStop: () -> Unit,
  onBarClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  AnimatedVisibility(
    visible = playerState.isPlaying || playerState.isBuffering || playerState.currentPositionMs > 0,
    enter = slideInVertically(initialOffsetY = { it }),
    exit = slideOutVertically(targetOffsetY = { it }),
    modifier = modifier
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.primaryContainer,
      shadowElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 6.dp)
        .clickable { onBarClick() }
        .testTag("mini_audio_player")
    ) {
      Column {
        val progress = if (playerState.durationMs > 0) {
          playerState.currentPositionMs.toFloat() / playerState.durationMs.toFloat()
        } else 0f

        LinearProgressIndicator(
          progress = { progress.coerceIn(0f, 1f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(3.dp),
          color = IslamicGold,
          trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f),
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          // Surah & Ayah Info
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(EmeraldPrimary),
              contentAlignment = Alignment.Center
            ) {
              if (playerState.isBuffering) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  color = IslamicGold,
                  strokeWidth = 2.dp
                )
              } else {
                Icon(
                  imageVector = Icons.Default.VolumeUp,
                  contentDescription = "تشغيل التلاوة",
                  tint = IslamicGold,
                  modifier = Modifier.size(20.dp)
                )
              }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
              Text(
                text = "سورة ${playerState.currentSurahName} (الآية ${playerState.currentAyahNumber})",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = playerState.selectedReciter.nameArabic,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          // Controls
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onPrevious,
              modifier = Modifier.size(36.dp)
            ) {
              Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = "الآية السابقة",
                modifier = Modifier.size(20.dp)
              )
            }

            IconButton(
              onClick = onTogglePlayPause,
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(IslamicGold)
            ) {
              Icon(
                imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (playerState.isPlaying) "إيقاف مؤقت" else "استئناف",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
              )
            }

            IconButton(
              onClick = onNext,
              modifier = Modifier.size(36.dp)
            ) {
              Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = "الآية التالية",
                modifier = Modifier.size(20.dp)
              )
            }

            IconButton(
              onClick = onStop,
              modifier = Modifier.size(32.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "إيقاف",
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }
    }
  }
}
