package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.util.Locale

class IslamicTtsManager(private val context: Context) : TextToSpeech.OnInitListener {

  private var tts: TextToSpeech? = null
  private var isTtsInitialized = false
  private var humanMediaPlayer: MediaPlayer? = null
  private val scope = CoroutineScope(Dispatchers.Main + Job())

  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  init {
    tts = TextToSpeech(context, this)
  }

  override fun onInit(status: Int) {
    if (status == TextToSpeech.SUCCESS) {
      val ttsEngine = tts ?: return
      val arSa = Locale("ar", "SA")
      val arEg = Locale("ar", "EG")
      val arGeneric = Locale("ar")

      when {
        ttsEngine.isLanguageAvailable(arSa) >= TextToSpeech.LANG_AVAILABLE -> ttsEngine.setLanguage(arSa)
        ttsEngine.isLanguageAvailable(arEg) >= TextToSpeech.LANG_AVAILABLE -> ttsEngine.setLanguage(arEg)
        ttsEngine.isLanguageAvailable(arGeneric) >= TextToSpeech.LANG_AVAILABLE -> ttsEngine.setLanguage(arGeneric)
        else -> ttsEngine.setLanguage(Locale.getDefault())
      }

      ttsEngine.setPitch(1.0f)
      ttsEngine.setSpeechRate(0.92f)

      isTtsInitialized = true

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
    stop()
    ensureAudibleVolume()

    val cleanText = text.replace("*", "").replace("#", "").trim()
    if (cleanText.isBlank()) return

    scope.launch {
      try {
        val encoded = URLEncoder.encode(cleanText.take(180), "UTF-8")
        val streamUrl = "https://translate.google.com/translate_tts?ie=UTF-8&q=$encoded&tl=ar&client=tw-ob"

        val player = MediaPlayer().apply {
          setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .build()
          )
          setDataSource(context, Uri.parse(streamUrl))
        }

        player.setOnPreparedListener { mp ->
          if (humanMediaPlayer !== player) {
            try {
              mp.setOnPreparedListener(null)
              mp.setOnCompletionListener(null)
              mp.setOnErrorListener(null)
              mp.reset()
              mp.release()
            } catch (_: Exception) {}
            return@setOnPreparedListener
          }
          _isSpeaking.value = true
          try {
            mp.start()
          } catch (_: Exception) {}
        }

        player.setOnCompletionListener {
          if (humanMediaPlayer === player) {
            _isSpeaking.value = false
            stop()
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
          if (humanMediaPlayer === player) {
            humanMediaPlayer = null
            speakWithLocalEngine(cleanText)
          }
          true
        }

        humanMediaPlayer = player
        player.prepareAsync()
      } catch (_: Exception) {
        speakWithLocalEngine(cleanText)
      }
    }
  }

  private fun speakWithLocalEngine(text: String) {
    if (isTtsInitialized && tts != null) {
      _isSpeaking.value = true
      tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "islamic_tts_${System.currentTimeMillis()}")
    } else {
      _isSpeaking.value = false
    }
  }

  fun stop() {
    val player = humanMediaPlayer
    humanMediaPlayer = null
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

    try {
      tts?.stop()
    } catch (_: Exception) {}

    _isSpeaking.value = false
  }

  fun shutdown() {
    stop()
    try {
      tts?.shutdown()
    } catch (_: Exception) {}
    tts = null
  }

  private fun ensureAudibleVolume() {
    try {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
      val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
      val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
      if (current < (max * 0.4)) {
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (max * 0.75).toInt(), 0)
      }
    } catch (_: Exception) {}
  }
}
