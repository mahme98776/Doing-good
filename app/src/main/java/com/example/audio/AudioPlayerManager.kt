package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.QuranRepository
import com.example.model.Reciter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AudioPlayerState(
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val currentSurahNumber: Int = 1,
  val currentAyahNumber: Int = 1,
  val currentSurahName: String = "الفاتحة",
  val totalVersesInSurah: Int = 7,
  val selectedReciter: Reciter = QuranRepository.reciters[0],
  val currentPositionMs: Int = 0,
  val durationMs: Int = 0,
  val errorMessage: String? = null
)

class AudioPlayerManager(private val context: Context) {

  private var mediaPlayer: MediaPlayer? = null
  private val scope = CoroutineScope(Dispatchers.Main + Job())
  private var progressJob: Job? = null

  private val _playerState = MutableStateFlow(AudioPlayerState())
  val playerState: StateFlow<AudioPlayerState> = _playerState.asStateFlow()

  fun setReciter(reciter: Reciter) {
    val currentState = _playerState.value
    _playerState.value = currentState.copy(selectedReciter = reciter)
    if (currentState.isPlaying) {
      playAyah(currentState.currentSurahNumber, currentState.currentAyahNumber, currentState.currentSurahName, currentState.totalVersesInSurah)
    }
  }

  fun playAyah(surahNumber: Int, ayahNumber: Int, surahName: String, totalVerses: Int) {
    val reciter = _playerState.value.selectedReciter
    val audioUrl = QuranRepository.getAudioUrl(reciter.serverFolder, surahNumber, ayahNumber)

    stopInternal()

    _playerState.value = _playerState.value.copy(
      isPlaying = false,
      isBuffering = true,
      currentSurahNumber = surahNumber,
      currentAyahNumber = ayahNumber,
      currentSurahName = surahName,
      totalVersesInSurah = totalVerses,
      errorMessage = null
    )

    try {
      val mp = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()
        )
        setDataSource(audioUrl)
        setOnPreparedListener { player ->
          _playerState.value = _playerState.value.copy(
            isPlaying = true,
            isBuffering = false,
            durationMs = player.duration
          )
          player.start()
          startProgressTracking()
        }
        setOnCompletionListener {
          handleAyahComplete()
        }
        setOnErrorListener { _, what, extra ->
          _playerState.value = _playerState.value.copy(
            isPlaying = false,
            isBuffering = false,
            errorMessage = "تعذر تشغيل التلاوة (يرجى التحقق من الاتصال بالإنترنت)"
          )
          true
        }
        prepareAsync()
      }
      mediaPlayer = mp
    } catch (e: Exception) {
      _playerState.value = _playerState.value.copy(
        isPlaying = false,
        isBuffering = false,
        errorMessage = "خطأ في تهيئة المشغل: ${e.localizedMessage}"
      )
    }
  }

  private fun handleAyahComplete() {
    val current = _playerState.value
    if (current.currentAyahNumber < current.totalVersesInSurah) {
      // Automatically advance to the next Ayah
      val nextAyah = current.currentAyahNumber + 1
      playAyah(current.currentSurahNumber, nextAyah, current.currentSurahName, current.totalVersesInSurah)
    } else {
      _playerState.value = current.copy(isPlaying = false, currentPositionMs = 0)
    }
  }

  fun togglePlayPause() {
    val mp = mediaPlayer ?: return
    val current = _playerState.value
    if (mp.isPlaying) {
      mp.pause()
      _playerState.value = current.copy(isPlaying = false)
    } else {
      mp.start()
      _playerState.value = current.copy(isPlaying = true)
      startProgressTracking()
    }
  }

  fun nextAyah() {
    val current = _playerState.value
    if (current.currentAyahNumber < current.totalVersesInSurah) {
      playAyah(current.currentSurahNumber, current.currentAyahNumber + 1, current.currentSurahName, current.totalVersesInSurah)
    }
  }

  fun previousAyah() {
    val current = _playerState.value
    if (current.currentAyahNumber > 1) {
      playAyah(current.currentSurahNumber, current.currentAyahNumber - 1, current.currentSurahName, current.totalVersesInSurah)
    }
  }

  fun seekTo(positionMs: Int) {
    mediaPlayer?.seekTo(positionMs)
    _playerState.value = _playerState.value.copy(currentPositionMs = positionMs)
  }

  fun stop() {
    stopInternal()
    _playerState.value = _playerState.value.copy(isPlaying = false, isBuffering = false, currentPositionMs = 0)
  }

  private fun stopInternal() {
    progressJob?.cancel()
    try {
      mediaPlayer?.stop()
      mediaPlayer?.release()
    } catch (_: Exception) {}
    mediaPlayer = null
  }

  private fun startProgressTracking() {
    progressJob?.cancel()
    progressJob = scope.launch {
      while (isActive && mediaPlayer?.isPlaying == true) {
        val current = mediaPlayer?.currentPosition ?: 0
        val dur = mediaPlayer?.duration ?: 1
        _playerState.value = _playerState.value.copy(
          currentPositionMs = current,
          durationMs = dur
        )
        delay(500L)
      }
    }
  }

  fun release() {
    stopInternal()
  }
}
