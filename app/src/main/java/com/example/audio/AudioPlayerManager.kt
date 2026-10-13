package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.wifi.WifiManager
import android.os.PowerManager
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

  private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
  private val wakeLock = powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "QuranAudio:PlaybackWakeLock")

  private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
  @Suppress("DEPRECATION")
  private val wifiLock = wifiManager?.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "QuranAudio:WifiLock")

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
      acquireLocks()
      val mp = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()
        )
        setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK)
        setDataSource(audioUrl)
        setOnPreparedListener { player ->
          _playerState.value = _playerState.value.copy(
            isPlaying = true,
            isBuffering = false,
            durationMs = player.duration
          )
          player.start()
          startProgressTracking()
          QuranAudioService.start(context, surahName, ayahNumber, reciter.nameArabic)
        }
        setOnCompletionListener {
          handleAyahComplete()
        }
        setOnErrorListener { _, what, extra ->
          releaseLocks()
          QuranAudioService.stop(context)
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
      releaseLocks()
      QuranAudioService.stop(context)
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
      releaseLocks()
      QuranAudioService.stop(context)
      _playerState.value = current.copy(isPlaying = false, currentPositionMs = 0)
    }
  }

  fun togglePlayPause() {
    val mp = mediaPlayer ?: return
    val current = _playerState.value
    if (mp.isPlaying) {
      mp.pause()
      releaseLocks()
      QuranAudioService.stop(context)
      _playerState.value = current.copy(isPlaying = false)
    } else {
      acquireLocks()
      mp.start()
      QuranAudioService.start(context, current.currentSurahName, current.currentAyahNumber, current.selectedReciter.nameArabic)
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
    releaseLocks()
    QuranAudioService.stop(context)
    _playerState.value = _playerState.value.copy(isPlaying = false, isBuffering = false, currentPositionMs = 0)
  }

  private fun acquireLocks() {
    try {
      if (wakeLock?.isHeld == false) {
        wakeLock.acquire(180 * 60 * 1000L) // 3 hours timeout max
      }
      if (wifiLock?.isHeld == false) {
        wifiLock.acquire()
      }
    } catch (_: Exception) {}
  }

  private fun releaseLocks() {
    try {
      if (wakeLock?.isHeld == true) {
        wakeLock.release()
      }
      if (wifiLock?.isHeld == true) {
        wifiLock.release()
      }
    } catch (_: Exception) {}
  }

  private fun stopInternal() {
    progressJob?.cancel()
    releaseLocks()
    QuranAudioService.stop(context)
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
