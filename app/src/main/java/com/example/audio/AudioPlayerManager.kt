package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import com.example.R
import com.example.model.Ayah
import com.example.model.Surah
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class Reciter(
  val id: String,
  val nameArabic: String,
  val subfolder: String
)

val availableReciters = listOf(
  Reciter("alafasy", "مشاري راشد العفاسي", "Alafasy_128kbps"),
  Reciter("abdulbasit", "عبد الباسط عبد الصمد (مرتل)", "Abdul_Basit_Murattal_192kbps"),
  Reciter("minshawy", "محمد صديق المنشاوي (مرتل)", "Minshawy_Murattal_128kbps"),
  Reciter("husary", "محمود خليل الحصري", "Husary_128kbps"),
  Reciter("sudais", "عبد الرحمن السديس", "Abdurrahmaan_As-Sudais_192kbps")
)

enum class PlaybackMode(val title: String) {
  SINGLE_AYAH("آية واحدة"),
  FULL_SURAH("السورة كاملة"),
  CONTINUOUS("تلاوة مستمرة")
}

data class QuranPlayerState(
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val currentSurah: Surah? = null,
  val currentAyahNumber: Int = 1,
  val totalAyahsInSurah: Int = 7,
  val selectedReciter: Reciter = availableReciters[0],
  val playbackMode: PlaybackMode = PlaybackMode.FULL_SURAH,
  val currentPositionMs: Int = 0,
  val durationMs: Int = 0,
  val errorMessage: String? = null
)

class AudioPlayerManager(private val context: Context) {

  private var mediaPlayer: MediaPlayer? = null
  private val scope = CoroutineScope(Dispatchers.Main + Job())
  private var progressJob: Job? = null

  private val _state = MutableStateFlow(QuranPlayerState())
  val state: StateFlow<QuranPlayerState> = _state.asStateFlow()

  var onSurahCompleted: ((Surah) -> Unit)? = null

  fun setPlaybackMode(mode: PlaybackMode) {
    _state.value = _state.value.copy(playbackMode = mode)
  }

  fun setReciter(reciter: Reciter) {
    _state.value = _state.value.copy(selectedReciter = reciter)
    if (_state.value.isPlaying && _state.value.currentSurah != null) {
      playAyah(_state.value.currentSurah!!, _state.value.currentAyahNumber)
    }
  }

  fun playAyah(surah: Surah, ayahNumber: Int) {
    ensureAudibleVolume()
    stopAudio()

    _state.value = _state.value.copy(
      currentSurah = surah,
      currentAyahNumber = ayahNumber,
      totalAyahsInSurah = surah.numberOfAyahs,
      isBuffering = true,
      errorMessage = null
    )

    val sStr = String.format("%03d", surah.number)
    val aStr = String.format("%03d", ayahNumber)
    val reciterFolder = _state.value.selectedReciter.subfolder

    val primaryUrl = "https://everyayah.com/data/$reciterFolder/$sStr$aStr.mp3"
    val fallbackUrl = "https://everyayah.com/data/Alafasy_128kbps/$sStr$aStr.mp3"

    startPlaybackWithFallback(primaryUrl, fallbackUrl, surah, ayahNumber)
  }

  private fun startPlaybackWithFallback(
    primaryUrl: String,
    fallbackUrl: String,
    surah: Surah,
    ayahNumber: Int
  ) {
    val player = MediaPlayer().apply {
      setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_MEDIA)
          .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
          .build()
      )
    }

    try {
      player.setDataSource(primaryUrl)
      player.setOnPreparedListener { mp ->
        _state.value = _state.value.copy(
          isPlaying = true,
          isBuffering = false,
          durationMs = mp.duration
        )
        mp.start()
        startProgressTracking()
      }

      player.setOnCompletionListener {
        onAyahCompleted(surah, ayahNumber)
      }

      player.setOnErrorListener { _, _, _ ->
        if (primaryUrl != fallbackUrl) {
          startPlaybackWithFallback(fallbackUrl, fallbackUrl, surah, ayahNumber)
        } else {
          fallbackOfflineAyah(surah, ayahNumber)
        }
        true
      }

      player.prepareAsync()
      mediaPlayer = player
    } catch (_: Exception) {
      fallbackOfflineAyah(surah, ayahNumber)
    }
  }

  private fun fallbackOfflineAyah(surah: Surah, ayahNumber: Int) {
    if (surah.number == 1 && ayahNumber == 1) {
      try {
        val player = MediaPlayer.create(context, R.raw.ayah_fatihah_1)
        mediaPlayer = player
        _state.value = _state.value.copy(
          isPlaying = true,
          isBuffering = false,
          durationMs = player.duration
        )
        player.start()
        startProgressTracking()
        player.setOnCompletionListener { onAyahCompleted(surah, ayahNumber) }
        return
      } catch (_: Exception) {}
    }

    _state.value = _state.value.copy(
      isPlaying = false,
      isBuffering = false,
      errorMessage = "تعذر تشغيل تلاوة الآية رقم $ayahNumber"
    )
  }

  private fun onAyahCompleted(surah: Surah, ayahNumber: Int) {
    when (_state.value.playbackMode) {
      PlaybackMode.SINGLE_AYAH -> {
        stopAudio()
      }
      PlaybackMode.FULL_SURAH -> {
        if (ayahNumber < surah.numberOfAyahs) {
          playAyah(surah, ayahNumber + 1)
        } else {
          stopAudio()
        }
      }
      PlaybackMode.CONTINUOUS -> {
        if (ayahNumber < surah.numberOfAyahs) {
          playAyah(surah, ayahNumber + 1)
        } else {
          onSurahCompleted?.invoke(surah)
        }
      }
    }
  }

  fun togglePlayPause() {
    val player = mediaPlayer
    val currentSurah = _state.value.currentSurah
    if (player == null) {
      if (currentSurah != null) {
        playAyah(currentSurah, _state.value.currentAyahNumber)
      }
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

  fun nextAyah() {
    val surah = _state.value.currentSurah ?: return
    if (_state.value.currentAyahNumber < surah.numberOfAyahs) {
      playAyah(surah, _state.value.currentAyahNumber + 1)
    }
  }

  fun previousAyah() {
    val surah = _state.value.currentSurah ?: return
    if (_state.value.currentAyahNumber > 1) {
      playAyah(surah, _state.value.currentAyahNumber - 1)
    }
  }

  fun stopAudio() {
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
