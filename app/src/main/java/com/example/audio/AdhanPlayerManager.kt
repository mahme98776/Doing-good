package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AdhanPlayerState(
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val muadhinName: String = "الشيخ علي ملا (مؤذن الحرم المكي)",
  val currentPositionMs: Int = 0,
  val durationMs: Int = 0,
  val errorMessage: String? = null
)

class AdhanPlayerManager(private val context: Context) {

  private var mediaPlayer: MediaPlayer? = null
  private val scope = CoroutineScope(Dispatchers.Main + Job())
  private var progressJob: Job? = null

  private val _state = MutableStateFlow(AdhanPlayerState())
  val state: StateFlow<AdhanPlayerState> = _state.asStateFlow()

  fun playAdhan(onlineUrl: String? = null, muadhin: String = "الشيخ علي ملا (مؤذن الحرم المكي)") {
    try {
      ensureAudibleVolume()
      stopAdhan()

      _state.value = _state.value.copy(
        isBuffering = true,
        muadhinName = muadhin,
        errorMessage = null
      )

      val player = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        )
      }

      if (!onlineUrl.isNullOrBlank()) {
        player.setDataSource(onlineUrl)
        player.setOnPreparedListener { mp ->
          _state.value = _state.value.copy(
            isPlaying = true,
            isBuffering = false,
            durationMs = mp.duration
          )
          mp.start()
          startProgressTracking()
        }
        player.setOnErrorListener { _, _, _ ->
          playOfflineMakkahAdhan()
          true
        }
        player.prepareAsync()
      } else {
        playOfflineMakkahAdhan()
      }

      mediaPlayer = player
    } catch (_: Exception) {
      playOfflineMakkahAdhan()
    }
  }

  private fun playOfflineMakkahAdhan() {
    try {
      stopAdhan()
      val player = MediaPlayer.create(context, R.raw.adhan_makkah).apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        )
      }

      mediaPlayer = player
      _state.value = _state.value.copy(
        isPlaying = true,
        isBuffering = false,
        durationMs = player.duration,
        muadhinName = "الشيخ علي ملا (مؤذن الحرم المكي)"
      )
      player.start()
      startProgressTracking()

      player.setOnCompletionListener {
        stopAdhan()
      }
    } catch (e: Exception) {
      _state.value = _state.value.copy(
        isPlaying = false,
        isBuffering = false,
        errorMessage = "تعذر تشغيل صوت الأذان: ${e.localizedMessage}"
      )
    }
  }

  fun togglePlayPause() {
    val player = mediaPlayer
    if (player == null) {
      playOfflineMakkahAdhan()
      return
    }

    if (player.isPlaying) {
      player.pause()
      _state.value = _state.value.copy(isPlaying = false)
      stopProgressTracking()
    } else {
      ensureAudibleVolume()
      player.start()
      _state.value = _state.value.copy(isPlaying = true)
      startProgressTracking()
    }
  }

  fun stopAdhan() {
    stopProgressTracking()
    try {
      mediaPlayer?.apply {
        if (isPlaying) stop()
        reset()
        release()
      }
    } catch (_: Exception) {}
    mediaPlayer = null
    _state.value = _state.value.copy(
      isPlaying = false,
      isBuffering = false,
      currentPositionMs = 0
    )
  }

  private fun startProgressTracking() {
    stopProgressTracking()
    progressJob = scope.launch {
      while (isActive) {
        val player = mediaPlayer
        if (player != null && player.isPlaying) {
          _state.value = _state.value.copy(
            currentPositionMs = player.currentPosition,
            durationMs = player.duration
          )
        }
        delay(500)
      }
    }
  }

  private fun stopProgressTracking() {
    progressJob?.cancel()
    progressJob = null
  }

  private fun ensureAudibleVolume() {
    try {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      audioManager?.let { am ->
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (current <= 1 && max > 0) {
          am.setStreamVolume(AudioManager.STREAM_MUSIC, (max * 0.75).toInt().coerceAtLeast(1), 0)
        }
      }
    } catch (_: Exception) {}
  }
}
