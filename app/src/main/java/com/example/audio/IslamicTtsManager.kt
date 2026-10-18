package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class IslamicTtsManager(private val context: Context) : TextToSpeech.OnInitListener {

  private var tts: TextToSpeech? = null
  private var isInitialized = false

  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  init {
    tts = TextToSpeech(context, this)
  }

  override fun onInit(status: Int) {
    if (status == TextToSpeech.SUCCESS) {
      val result = tts?.setLanguage(Locale("ar"))
      if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
        tts?.language = Locale.getDefault()
      }
      isInitialized = true

      tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
          _isSpeaking.value = true
        }

        override fun onDone(utteranceId: String?) {
          _isSpeaking.value = false
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
          _isSpeaking.value = false
        }
      })
    }
  }

  fun speak(text: String) {
    playNotificationTone()
    if (!isInitialized) return
    ensureAudibleVolume()

    val cleanText = text
      .replace(Regex("[\\u064B-\\u065F\\u0670]"), "") // Remove diacritics for clearer TTS
      .replace("﴿", "")
      .replace("﴾", "")
      .replace("•", "")
      .replace("📌", "")
      .replace("⚖️", "")
      .replace("💡", "")

    tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "IslamicAssistantSpeech")
  }

  fun stop() {
    tts?.stop()
    _isSpeaking.value = false
  }

  fun playNotificationTone() {
    try {
      val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
      tone.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
    } catch (_: Exception) {}
  }

  private fun ensureAudibleVolume() {
    try {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      audioManager?.let { am ->
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (current <= 1 && max > 0) {
          am.setStreamVolume(AudioManager.STREAM_MUSIC, (max * 0.7).toInt().coerceAtLeast(1), 0)
        }
      }
    } catch (_: Exception) {}
  }

  fun shutdown() {
    tts?.stop()
    tts?.shutdown()
  }
}
