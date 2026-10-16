package com.example.prayer

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.PowerManager
import com.example.audio.IslamicTtsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdhanPlayerManager(
  private val context: Context,
  private val ttsManager: IslamicTtsManager
) {

  private var mediaPlayer: MediaPlayer? = null
  private val scope = CoroutineScope(Dispatchers.Main)

  private val _isPlayingAdhan = MutableStateFlow(false)
  val isPlayingAdhan: StateFlow<Boolean> = _isPlayingAdhan.asStateFlow()

  private val _playingPrayerName = MutableStateFlow<String?>(null)
  val playingPrayerName: StateFlow<String?> = _playingPrayerName.asStateFlow()

  // High-reliability Islamic Adhan CDNs
  private val adhanUrls = listOf(
    "https://cdn.islamic.network/prayer-times/audio/adhan.mp3",
    "https://download.quranicaudio.com/adhan/makkah.mp3"
  )

  fun playAdhan(prayerName: String) {
    stopAdhan()

    _isPlayingAdhan.value = true
    _playingPrayerName.value = prayerName

    scope.launch {
      var playbackStarted = false

      // Try streaming online authentic Makkah Adhan
      for (url in adhanUrls) {
        try {
          val mp = MediaPlayer().apply {
            setAudioAttributes(
              AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .build()
            )
            setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK)
            setDataSource(url)
            setOnPreparedListener { player ->
              player.start()
            }
            setOnCompletionListener {
              stopAdhan()
            }
            setOnErrorListener { _, _, _ ->
              stopAdhan()
              fallbackToTtsAdhan(prayerName)
              true
            }
          }
          mp.prepareAsync()
          mediaPlayer = mp
          playbackStarted = true
          break
        } catch (_: Exception) {
          // Try next URL or fallback
        }
      }

      if (!playbackStarted) {
        fallbackToTtsAdhan(prayerName)
      }
    }
  }

  private fun fallbackToTtsAdhan(prayerName: String) {
    val fullAdhanArabic = """الله أكبر، الله أكبر. الله أكبر، الله أكبر.
أشهد أن لا إله إلا الله. أشهد أن لا إله إلا الله.
أشهد أن محمداً رسول الله. أشهد أن محمداً رسول الله.
حي على الصلاة، حي على الصلاة.
حي على الفلاح، حي على الفلاح.
الله أكبر، الله أكبر.
لا إله إلا الله.
حان الآن موعد أذان صلاة $prayerName المباركة."""

    ttsManager.speak(fullAdhanArabic)
  }

  fun stopAdhan() {
    try {
      mediaPlayer?.stop()
      mediaPlayer?.release()
    } catch (_: Exception) {}
    mediaPlayer = null
    ttsManager.stop()
    _isPlayingAdhan.value = false
    _playingPrayerName.value = null
  }
}
