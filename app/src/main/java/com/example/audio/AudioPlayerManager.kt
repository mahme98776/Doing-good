package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import com.example.R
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
import java.util.Locale

data class Reciter(
  val id: String,
  val nameArabic: String,
  val subfolder: String,
  val quranComSlug: String = "Alafasy"
)

val availableReciters = listOf(
  Reciter("alafasy", "مشاري راشد العفاسي", "Alafasy_128kbps", "Alafasy"),
  Reciter("abdulbasit", "عبد الباسط عبد الصمد (مرتل)", "Abdul_Basit_Murattal_192kbps", "AbdulBaset/Murattal"),
  Reciter("minshawy", "محمد صديق المنشاوي (مرتل)", "Minshawy_Murattal_128kbps", "Minshawi/Murattal"),
  Reciter("husary", "محمود خليل الحصري", "Husary_128kbps", "Husary"),
  Reciter("sudais", "عبد الرحمن السديس", "Abdurrahmaan_As-Sudais_192kbps", "Sudais")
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
  var onAyahCompletedCallback: ((Surah, Int) -> Unit)? = null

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

    // MUST use Locale.US to ensure ASCII digits (001001.mp3) instead of Arabic-Indic numerals (٠٠١٠٠١.mp3)
    val sStr = String.format(Locale.US, "%03d", surah.number)
    val aStr = String.format(Locale.US, "%03d", ayahNumber)
    val reciterFolder = _state.value.selectedReciter.subfolder
    val reciterSlug = _state.value.selectedReciter.quranComSlug

    val candidateUrls = listOf(
      "https://everyayah.com/data/$reciterFolder/$sStr$aStr.mp3",
      "https://verses.quran.com/$reciterSlug/mp3/$sStr$aStr.mp3",
      "https://everyayah.com/data/Alafasy_128kbps/$sStr$aStr.mp3"
    )

    startPlaybackWithUrls(candidateUrls, 0, surah, ayahNumber)
  }

  private fun startPlaybackWithUrls(
    urls: List<String>,
    index: Int,
    surah: Surah,
    ayahNumber: Int
  ) {
    if (index >= urls.size) {
      fallbackOfflineAyah(surah, ayahNumber)
      return
    }

    val targetUrl = urls[index]
    val player = MediaPlayer().apply {
      setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_MEDIA)
          .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
          .build()
      )
    }

    try {
      val headers = mapOf("User-Agent" to "Mozilla/5.0 (Linux; Android; QuranApp)")
      player.setDataSource(context, Uri.parse(targetUrl), headers)

      player.setOnPreparedListener { mp ->
        if (mediaPlayer !== player) {
          try {
            mp.setOnPreparedListener(null)
            mp.setOnCompletionListener(null)
            mp.setOnErrorListener(null)
            mp.reset()
            mp.release()
          } catch (_: Exception) {}
          return@setOnPreparedListener
        }
        _state.value = _state.value.copy(
          isPlaying = true,
          isBuffering = false,
          durationMs = mp.duration,
          errorMessage = null
        )
        try {
          mp.start()
          startProgressTracking()
        } catch (_: Exception) {}
      }

      player.setOnCompletionListener {
        if (mediaPlayer === player) {
          onAyahCompleted(surah, ayahNumber)
        }
      }

      player.setOnErrorListener { mp, _, _ ->
        try {
          mp.setOnPreparedListener(null)
          mp.setOnCompletionListener(null)
          mp.setOnErrorListener(null)
          mp.reset()
          mp.release()
        } catch (_: Exception) {}
        if (mediaPlayer === player) {
          startPlaybackWithUrls(urls, index + 1, surah, ayahNumber)
        }
        true
      }

      mediaPlayer = player
      player.prepareAsync()
    } catch (_: Exception) {
      try {
        player.setOnPreparedListener(null)
        player.setOnCompletionListener(null)
        player.setOnErrorListener(null)
        player.reset()
        player.release()
      } catch (_: Exception) {}
      if (mediaPlayer === player) {
        mediaPlayer = null
      }
      startPlaybackWithUrls(urls, index + 1, surah, ayahNumber)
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
          durationMs = player.duration,
          errorMessage = null
        )
        player.setOnCompletionListener {
          if (mediaPlayer === player) {
            onAyahCompleted(surah, ayahNumber)
          }
        }
        player.start()
        startProgressTracking()
        return
      } catch (_: Exception) {}
    }

    _state.value = _state.value.copy(
      isPlaying = false,
      isBuffering = false,
      errorMessage = "تعذر تشغيل تلاوة الآية رقم $ayahNumber، يُرجى التأكد من الاتصال بالإنترنت."
    )
  }

  private fun onAyahCompleted(surah: Surah, ayahNumber: Int) {
    onAyahCompletedCallback?.invoke(surah, ayahNumber)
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

    try {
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
    } catch (_: Exception) {
      if (currentSurah != null) {
        playAyah(currentSurah, _state.value.currentAyahNumber)
      }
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
    val player = mediaPlayer
    mediaPlayer = null
    if (player != null) {
      try {
        player.setOnPreparedListener(null)
        player.setOnCompletionListener(null)
        player.setOnErrorListener(null)
      } catch (_: Exception) {}

      try {
        if (player.isPlaying) {
          player.pause()
        }
      } catch (_: Exception) {}

      try {
        player.reset()
      } catch (_: Exception) {}

      try {
        player.release()
      } catch (_: Exception) {}
    }
    _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
  }

  private fun startProgressTracking() {
    progressJob?.cancel()
    progressJob = scope.launch {
      while (isActive && mediaPlayer != null && _state.value.isPlaying) {
        try {
          val pos = mediaPlayer?.currentPosition ?: 0
          _state.value = _state.value.copy(currentPositionMs = pos)
        } catch (_: Exception) {}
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
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
      val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
      val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
      if (current < (max * 0.3)) {
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (max * 0.6).toInt(), 0)
      }
    } catch (_: Exception) {}
  }
}
