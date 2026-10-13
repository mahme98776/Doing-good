package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class IslamicTtsManager(context: Context) : TextToSpeech.OnInitListener {

  private var tts: TextToSpeech? = null
  private var isInitialized = false

  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  private val _currentlySpokenText = MutableStateFlow<String?>(null)
  val currentlySpokenText: StateFlow<String?> = _currentlySpokenText.asStateFlow()

  init {
    tts = TextToSpeech(context.applicationContext, this)
  }

  override fun onInit(status: Int) {
    if (status == TextToSpeech.SUCCESS) {
      val arLocale = Locale("ar")
      val result = tts?.setLanguage(arLocale)
      if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
        isInitialized = true
        tts?.setSpeechRate(0.92f)
        tts?.setPitch(1.0f)
      } else {
        // Fallback to default locale if Arabic is not available
        tts?.language = Locale.getDefault()
        isInitialized = true
      }

      tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
          _isSpeaking.value = true
        }

        override fun onDone(utteranceId: String?) {
          _isSpeaking.value = false
          _currentlySpokenText.value = null
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
          _isSpeaking.value = false
          _currentlySpokenText.value = null
        }
      })
    }
  }

  fun speak(text: String) {
    if (!isInitialized || text.isBlank()) return

    // Stop current speech if any
    stop()

    // Clean markdown and non-phonetic characters for smooth Arabic recitation
    val cleanedText = cleanForSpeech(text)
    _currentlySpokenText.value = text
    _isSpeaking.value = true

    tts?.speak(cleanedText, TextToSpeech.QUEUE_FLUSH, null, "ISLAMIC_AI_${System.currentTimeMillis()}")
  }

  fun stop() {
    tts?.stop()
    _isSpeaking.value = false
    _currentlySpokenText.value = null
  }

  fun toggleSpeech(text: String) {
    if (_isSpeaking.value && _currentlySpokenText.value == text) {
      stop()
    } else {
      speak(text)
    }
  }

  fun shutdown() {
    stop()
    tts?.shutdown()
    tts = null
  }

  private fun cleanForSpeech(input: String): String {
    return input
      .replace(Regex("[#*_`~>•]"), " ")
      .replace("﴿", "")
      .replace("﴾", "")
      .replace(Regex("[\\[\\](){}]"), " ")
      .replace(Regex("\\s+"), " ")
      .trim()
  }
}
