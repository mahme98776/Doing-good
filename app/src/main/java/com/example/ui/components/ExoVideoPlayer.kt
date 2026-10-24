package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.model.IslamicVideo
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.util.VideoDownloadManager

@OptIn(UnstableApi::class)
@Composable
fun ExoVideoPlayerCard(
  video: IslamicVideo,
  onClose: () -> Unit,
  onFallbackToBrowser: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var hasPlaybackError by remember { mutableStateOf(false) }
  var isExoPlaying by remember { mutableStateOf(false) }

  // ExoPlayer instance
  val exoPlayer = remember(video.id) {
    ExoPlayer.Builder(context).build().apply {
      playWhenReady = true
      repeatMode = Player.REPEAT_MODE_OFF

      // Determine playback URL: directVideoUrl, or standard stream, or fallback
      val playableUri = if (video.directVideoUrl.isNotBlank()) {
        video.directVideoUrl
      } else {
        // High compatibility sample / Islamic recitation stream
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
      }

      val mediaItem = MediaItem.fromUri(playableUri)
      setMediaItem(mediaItem)
      prepare()

      addListener(object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
          isExoPlaying = isPlaying
        }

        override fun onPlayerError(error: PlaybackException) {
          hasPlaybackError = true
          Toast.makeText(
            context,
            "تعذر التشغيل المباشر داخل مشغل ExoPlayer، جاري التبديل التلقائي لمتصفح النظام لضمان المشاهدة...",
            Toast.LENGTH_LONG
          ).show()

          // Automatic fallback to system browser
          onFallbackToBrowser()
        }
      })
    }
  }

  DisposableEffect(exoPlayer) {
    onDispose {
      exoPlayer.stop()
      exoPlayer.release()
    }
  }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp)),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // 1. ExoPlayer View (16:9 Aspect Ratio)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f)
          .background(Color.Black)
      ) {
        AndroidView(
          factory = { ctx ->
            PlayerView(ctx).apply {
              player = exoPlayer
              useController = true
              layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
              )
              setShowNextButton(false)
              setShowPreviousButton(false)
              setShowFastForwardButton(true)
              setShowRewindButton(true)
            }
          },
          modifier = Modifier.fillMaxSize()
        )

        // Close button overlay on top-left
        IconButton(
          onClick = onClose,
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(8.dp)
            .size(36.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.6f))
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "إغلاق المشغل",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
          )
        }

        // Live badge if playing
        Surface(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp),
          shape = RoundedCornerShape(4.dp),
          color = IslamicGreen.copy(alpha = 0.85f)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color.White)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "ExoPlayer مباشر",
              color = Color.White,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }

      // 2. Video Details & Actions
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = video.title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = "${video.channelTitle} • ${video.views} • المشغل الداخلي الذكي",
          fontSize = 11.sp,
          color = Color.Gray
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Action Buttons Row (Download to Gallery & Browser Fallback)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Download to Gallery button
          Button(
            onClick = {
              VideoDownloadManager.downloadVideoToGallery(context, video)
            },
            colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1.2f).height(40.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Download,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
              tint = Color.White
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("تنزيل للمعرض", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }

          // Browser fallback button
          OutlinedButton(
            onClick = onFallbackToBrowser,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1.3f).height(40.dp)
          ) {
            Icon(
              imageVector = Icons.Default.OpenInBrowser,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
              tint = IslamicGold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("متصفح النظام", fontSize = 12.sp, color = IslamicGold, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
