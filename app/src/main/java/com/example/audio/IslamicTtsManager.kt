package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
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
      val ttsEngine = tts ?: return

      // Prioritize Arabic locale (Saudi Arabia or Egypt for authentic Islamic pronunciation)
      val arSa = Locale("ar", "SA")
      val arEg = Locale("ar", "EG")
      val arGeneric = Locale("ar")

      val langResult = when {
        ttsEngine.isLanguageAvailable(arSa) >= TextToSpeech.LANG_AVAILABLE -> ttsEngine.setLanguage(arSa)
        ttsEngine.isLanguageAvailable(arEg) >= TextToSpeech.LANG_AVAILABLE -> ttsEngine.setLanguage(arEg)
        ttsEngine.isLanguageAvailable(arGeneric) >= TextToSpeech.LANG_AVAILABLE -> ttsEngine.setLanguage(arGeneric)
        else -> ttsEngine.setLanguage(Locale.getDefault())
      }

      // Configure reverent, serene audio characteristics
      // A gentle, dignified pitch (0.91f) provides a deep, warm, reverent baritone tone
      ttsEngine.setPitch(0.91f)
      // A calm, deliberate pace (0.86f) ensures every letter and word is crystal-clear and moving
      ttsEngine.setSpeechRate(0.86f)

      // Set high fidelity speech audio attributes
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        val audioAttributes = AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_MEDIA)
          .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
          .build()
        ttsEngine.setAudioAttributes(audioAttributes)
      }

      // Pick best quality Arabic voice available on device
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        try {
          val voices = ttsEngine.voices
          if (!voices.isNullOrEmpty()) {
            val bestVoice = voices.find { voice ->
              voice.locale.language == "ar" &&
                  !voice.isNetworkConnectionRequired &&
                  voice.quality >= Voice.QUALITY_HIGH
            } ?: voices.find { voice ->
              voice.locale.language == "ar"
            }

            bestVoice?.let { ttsEngine.voice = it }
          }
        } catch (_: Exception) {}
      }

      isInitialized = true

      ttsEngine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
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

    val formattedSacredText = formatTextForReverentSpeech(text)

    val params = android.os.Bundle().apply {
      putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
    }

    tts?.speak(
      formattedSacredText,
      TextToSpeech.QUEUE_FLUSH,
      params,
      "IslamicReverentSpeech_${System.currentTimeMillis()}"
    )
  }

  fun stop() {
    tts?.stop()
    _isSpeaking.value = false
  }

  /**
   * Prepares the text with reverent pauses and clear acoustic spacing
   * to produce a solemn, deeply moving, and sweet recitation.
   */
  private fun formatTextForReverentSpeech(rawText: String): String {
    var formatted = rawText

    // Enhance honorifics and pauses for awe and reverence
    formatted = formatted
      .replace("ﷺ", "، صلى الله عليه وسلم، ")
      .replace("عليه الصلاة والسلام", "، عليه أفضل الصلاة وأتم التسليم، ")
      .replace("رضي الله عنه", "، رضي الله عنه وأرضاه، ")
      .replace("رضي الله عنهم", "، رضي الله عنهم أجمعين، ")
      .replace("رحمه الله", "، رحمه الله تعالى، ")
      .replace("رحمهم الله", "، رحمهم الله تعالى، ")
      .replace("تبارك وتعالى", "، تبارك وتعالى، ")
      .replace("جل وعلا", "، جل جلاله وعلا شأنه، ")
      .replace("عز وجل", "، عز وجل، ")
      .replace("سبحانه وتعالى", "، سبحانه وتعالى، ")

    // Quranic bracket transitions with serene pauses
    formatted = formatted
      .replace("﴿", "، يقول الله تبارك وتعالى: ")
      .replace("﴾", "، صدق الله العظيم. ")

    // Structure headers with deliberate pauses
    formatted = formatted
      .replace("📌 الدليل الشرعي المعتمد أولاً:", "أولاً، الدليل الشرعي المعتمد: ")
      .replace("📌 الدليل الشرعي المعتمد:", "أولاً، الدليل الشرعي المعتمد: ")
      .replace("⚖️ الجواب والفتوى الفقهية:", "ثانياً، الجواب والفتوى الفقهية: ")
      .replace("⚖️ الجواب والفتوى الشرعية:", "ثانياً، الجواب والفتوى الشرعية: ")
      .replace("💡 التوجيه والعمل:", "ثالثاً، التوجيه والنصيحة العملية: ")

    // Clean Markdown and decorative symbols
    formatted = formatted
      .replace("**", "")
      .replace("•", "، ")
      .replace("#", "")
      .replace("*", "")
      .replace("،،", "،")
      .trim()

    return formatted
  }

  fun playNotificationTone() {
    try {
      val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
      tone.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
    } catch (_: Exception) {}
  }

  private fun ensureAudibleVolume() {
    try {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      audioManager?.let { am ->
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (current <= 1 && max > 0) {
          am.setStreamVolume(AudioManager.STREAM_MUSIC, (max * 0.8).toInt().coerceAtLeast(1), 0)
        }
      }
    } catch (_: Exception) {}
  }

  fun shutdown() {
    tts?.stop()
    tts?.shutdown()
  }
}
