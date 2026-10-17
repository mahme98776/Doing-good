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

data class AdhanOption(
  val id: String,
  val nameArabic: String,
  val muadhinArabic: String,
  val locationArabic: String,
  val rawResId: Int? = null,
  val onlineUrl: String? = null
)

data class AdhanPlayerState(
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val selectedAdhan: AdhanOption = AdhanPlayerManager.availableAdhans[0],
  val currentPositionMs: Int = 0,
  val durationMs: Int = 0,
  val errorMessage: String? = null
)

class AdhanPlayerManager(private val context: Context) {

  companion object {
    val availableAdhans = listOf(
      AdhanOption(
        id = "makkah_ali_mulla",
        nameArabic = "أذان المسجد الحرام بمكة المكرمة",
        muadhinArabic = "الشيخ علي أحمد ملا (شيخ المؤذنين)",
        locationArabic = "مكة المكرمة",
        rawResId = R.raw.adhan_makkah,
        onlineUrl = "https://cdn.mp3quran.net/audio/adhan/ali-mulla.mp3"
      ),
      AdhanOption(
        id = "madinah",
        nameArabic = "أذان المسجد النبوي الشريف",
        muadhinArabic = "مؤذنو الحرم النبوي الشريف",
        locationArabic = "المدينة المنورة",
        rawResId = R.raw.adhan_makkah
      ),
      AdhanOption(
        id = "cairo",
        nameArabic = "أذان جمهورية مصر العربية",
        muadhinArabic = "الشيخ عبد الباسط عبد الصمد",
        locationArabic = "القاهرة",
        rawResId = R.raw.adhan_makkah
      )
    )
  }

  private var mediaPlayer: MediaPlayer? = null
  private val scope = CoroutineScope(Dispatchers.Main + Job())
  private var progressJob: Job? = null

  private val _state = MutableStateFlow(AdhanPlayerState())
  val state: StateFlow<AdhanPlayerState> = _state.asStateFlow()

  fun selectAdhan(option: AdhanOption) {
    _state.value = _state.value.copy(selectedAdhan = option)
    if (_state.value.isPlaying) {
      playCurrentAdhan()
    }
  }

  fun playCurrentAdhan() {
    val option = _state.value.selectedAdhan
    stopInternal()

    _state.value = _state.value.copy(
      isPlaying = false,
      isBuffering = true,
      errorMessage = null
    )

    ensureAudibleVolume()

    try {
      val mp: MediaPlayer = if (option.rawResId != null) {
        MediaPlayer.create(context, option.rawResId).apply {
          setAudioAttributes(
            AudioAttributes.Builder()
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .setUsage(AudioAttributes.USAGE_ALARM)
              .build()
          )
        }
      } else if (!option.onlineUrl.isNullOrBlank()) {
        MediaPlayer().apply {
          setAudioAttributes(
            AudioAttributes.Builder()
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .setUsage(AudioAttributes.USAGE_ALARM)
              .build()
          )
          setDataSource(option.onlineUrl)
          prepareAsync()
        }
      } else {
        MediaPlayer.create(context, R.raw.adhan_makkah)
      }

      mediaPlayer = mp

      mp.setOnPreparedListener { player ->
        _state.value = _state.value.copy(
          isPlaying = true,
          isBuffering = false,
          durationMs = player.duration
        )
        player.start()
        startTracking()
      }

      mp.setOnCompletionListener {
        stop()
      }

      mp.setOnErrorListener { _, _, _ ->
        stopInternal()
        _state.value = _state.value.copy(
          isPlaying = false,
          isBuffering = false,
          errorMessage = "تعذر تشغيل الأذان، يرجى المحاولة مرة أخرى."
        )
        true
      }

      if (option.rawResId != null) {
        _state.value = _state.value.copy(
          isPlaying = true,
          isBuffering = false,
          durationMs = mp.duration
        )
        mp.start()
        startTracking()
      }
    } catch (e: Exception) {
      stopInternal()
      _state.value = _state.value.copy(
        isPlaying = false,
        isBuffering = false,
        errorMessage = "خطأ في تشغيل الأذان: ${e.localizedMessage}"
      )
    }
  }

  fun togglePlay() {
    if (_state.value.isPlaying) {
      stop()
    } else {
      playCurrentAdhan()
    }
  }

  fun stop() {
    stopInternal()
    _state.value = _state.value.copy(
      isPlaying = false,
      isBuffering = false,
      currentPositionMs = 0
    )
  }

  private fun stopInternal() {
    progressJob?.cancel()
    try {
      mediaPlayer?.stop()
      mediaPlayer?.release()
    } catch (_: Exception) {}
    mediaPlayer = null
  }

  private fun startTracking() {
    progressJob?.cancel()
    progressJob = scope.launch {
      while (isActive && mediaPlayer?.isPlaying == true) {
        val cur = mediaPlayer?.currentPosition ?: 0
        val dur = mediaPlayer?.duration ?: 1
        _state.value = _state.value.copy(
          currentPositionMs = cur,
          durationMs = dur
        )
        delay(500L)
      }
    }
  }

  private fun ensureAudibleVolume() {
    try {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      audioManager?.let { am ->
        val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val curVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (curVol < (maxVol * 0.4f)) {
          am.setStreamVolume(AudioManager.STREAM_MUSIC, (maxVol * 0.85f).toInt(), 0)
        }
      }
    } catch (_: Exception) {}
  }

  fun release() {
    stopInternal()
  }
}
