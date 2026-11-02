package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AdhanVoice(
  val id: String,
  val title: String,
  val muadhin: String,
  val streamUrl: String
) {
  MAKKAH(
    id = "makkah",
    title = "أذان الحرم المكي الشريف",
    muadhin = "الشيخ علي أحمد ملا",
    streamUrl = "local"
  ),
  MADINAH(
    id = "madinah",
    title = "أذان المسجد النبوي الشريف",
    muadhin = "الشيخ عصام بخاري",
    streamUrl = "https://server8.mp3quran.net/athan/02.mp3"
  ),
  EGYPT_REFAAT(
    id = "egypt_refaat",
    title = "الأذان المصري العذب (تراثي)",
    muadhin = "الشيخ محمد رفعت",
    streamUrl = "https://server8.mp3quran.net/athan/01.mp3"
  ),
  ABDULBASIT(
    id = "abdulbasit",
    title = "أذان بصوت الشيخ عبد الباسط",
    muadhin = "الشيخ عبد الباسط عبد الصمد",
    streamUrl = "https://server8.mp3quran.net/athan/03.mp3"
  ),
  CALM_FAJR(
    id = "calm_fajr",
    title = "أذان هادئ ومريح للأذن",
    muadhin = "الشيخ مشاري راشد العفاسي",
    streamUrl = "https://server8.mp3quran.net/athan/04.mp3"
  )
}

data class AdhanPlayerState(
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val selectedVoice: AdhanVoice = AdhanVoice.MAKKAH,
  val muadhinName: String = AdhanVoice.MAKKAH.muadhin,
  val prayerName: String = "الفجر"
)

class AdhanPlayerManager(private val context: Context) {

  private var mediaPlayer: MediaPlayer? = null
  private val _state = MutableStateFlow(AdhanPlayerState())
  val state: StateFlow<AdhanPlayerState> = _state.asStateFlow()

  fun setVoice(voice: AdhanVoice) {
    _state.value = _state.value.copy(
      selectedVoice = voice,
      muadhinName = voice.muadhin
    )
  }

  fun playAdhan(prayerName: String = "الصلاة") {
    ensureAudibleVolume()
    stopAdhan()

    val currentVoice = _state.value.selectedVoice

    _state.value = _state.value.copy(
      isPlaying = true,
      isBuffering = currentVoice.streamUrl != "local",
      prayerName = prayerName,
      muadhinName = currentVoice.muadhin
    )

    if (currentVoice.streamUrl == "local") {
      playLocalAdhan()
    } else {
      try {
        val player = MediaPlayer().apply {
          setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ALARM)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
          setDataSource(currentVoice.streamUrl)
        }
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
          _state.value = _state.value.copy(isBuffering = false)
          try {
            mp.start()
          } catch (_: Exception) {}
        }
        player.setOnCompletionListener {
          if (mediaPlayer === player) {
            _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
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
            playLocalAdhan()
          }
          true
        }
        mediaPlayer = player
        player.prepareAsync()
      } catch (_: Exception) {
        playLocalAdhan()
      }
    }
  }

  private fun playLocalAdhan() {
    try {
      val afd = context.resources.openRawResourceFd(R.raw.adhan_makkah)
      val player = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        )
        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        afd.close()
        prepare()
      }
      player.setOnCompletionListener {
        if (mediaPlayer === player) {
          _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
        }
      }
      player.setOnErrorListener { mp, _, _ ->
        try {
          mp.reset()
          mp.release()
        } catch (_: Exception) {}
        if (mediaPlayer === player) {
          _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
        }
        true
      }
      mediaPlayer = player
      player.start()
      _state.value = _state.value.copy(isBuffering = false, isPlaying = true)
    } catch (_: Exception) {
      // Direct fallback using MediaPlayer.create without post-create setAudioAttributes
      try {
        val player = MediaPlayer.create(context, R.raw.adhan_makkah)
        player?.setOnCompletionListener {
          if (mediaPlayer === player) {
            _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
          }
        }
        mediaPlayer = player
        player?.start()
        _state.value = _state.value.copy(isBuffering = false, isPlaying = true)
      } catch (_: Exception) {
        _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
      }
    }
  }

  fun stopAdhan() {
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

  fun togglePlayPause() {
    val isCurrentlyPlaying = try {
      mediaPlayer?.isPlaying == true || _state.value.isPlaying
    } catch (_: Exception) {
      _state.value.isPlaying
    }
    if (isCurrentlyPlaying) {
      stopAdhan()
    } else {
      playAdhan("الصلاة")
    }
  }

  private fun ensureAudibleVolume() {
    try {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
      val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
      val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
      if (current < (max * 0.4)) {
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (max * 0.7).toInt(), 0)
      }
    } catch (_: Exception) {}
  }
}
