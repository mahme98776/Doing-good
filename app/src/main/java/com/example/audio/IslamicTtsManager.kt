package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

class IslamicTtsManager(private val context: Context) : TextToSpeech.OnInitListener {

  private var tts: TextToSpeech? = null
  private var isTtsInitialized = false
  private var humanMediaPlayer: MediaPlayer? = null
  private val scope = CoroutineScope(Dispatchers.Main + Job())
  private var currentPlayJob: Job? = null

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

      // Natural, sweet human pitch and calm reverent cadence
      ttsEngine.setPitch(1.0f)
      ttsEngine.setSpeechRate(0.92f)

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        val audioAttributes = AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_MEDIA)
          .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
          .build()
        ttsEngine.setAudioAttributes(audioAttributes)

        try {
          val voices = ttsEngine.voices
          if (!voices.isNullOrEmpty()) {
            val naturalVoice = voices.find { voice ->
              voice.locale.language == "ar" &&
                  (voice.name.contains("network", ignoreCase = true) ||
                      voice.name.contains("natural", ignoreCase = true) ||
                      voice.name.contains("neural", ignoreCase = true) ||
                      voice.quality >= Voice.QUALITY_HIGH)
            } ?: voices.find { voice -> voice.locale.language == "ar" }

            naturalVoice?.let { ttsEngine.voice = it }
          }
        } catch (_: Exception) {}
      }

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

  /**
   * Plays the sacred text using authentic, sweet natural human voice speech.
   * If offline or in case of network interruption, seamlessly falls back to the tuned neural engine.
   */
  fun speak(text: String) {
    stop()
    playNotificationTone()
    ensureAudibleVolume()

    val formattedText = formatTextForHumanSpeech(text)

    currentPlayJob = scope.launch {
      _isSpeaking.value = true
      val chunks = splitIntoNaturalPhrases(formattedText)

      var humanPlaybackSucceeded = false
      if (chunks.isNotEmpty()) {
        humanPlaybackSucceeded = tryPlayHumanAudioSequence(chunks)
      }

      if (!humanPlaybackSucceeded) {
        playWithOfflineTts(formattedText)
      }
    }
  }

  fun stop() {
    currentPlayJob?.cancel()
    currentPlayJob = null

    try {
      humanMediaPlayer?.apply {
        if (isPlaying) stop()
        reset()
        release()
      }
    } catch (_: Exception) {}
    humanMediaPlayer = null

    try {
      tts?.stop()
    } catch (_: Exception) {}

    _isSpeaking.value = false
  }

  private suspend fun tryPlayHumanAudioSequence(phrases: List<String>): Boolean = withContext(Dispatchers.IO) {
    try {
      val cacheDir = File(context.cacheDir, "human_tts_cache").apply { mkdirs() }

      for ((index, phrase) in phrases.withIndex()) {
        if (!scope.isActive) return@withContext false
        val cleanPhrase = phrase.trim()
        if (cleanPhrase.isBlank()) continue

        val encoded = URLEncoder.encode(cleanPhrase, "UTF-8")
        val audioUrl = "https://translate.google.com/translate_tts?ie=UTF-8&tl=ar&client=tw-ob&q=$encoded"

        val tempAudioFile = File(cacheDir, "phrase_${index}_${System.currentTimeMillis()}.mp3")
        val downloaded = downloadAudioChunk(audioUrl, tempAudioFile)
        if (!downloaded || tempAudioFile.length() < 200) {
          return@withContext false
        }

        val completed = playSingleAudioFile(tempAudioFile)
        try { tempAudioFile.delete() } catch (_: Exception) {}
        if (!completed) return@withContext false
      }
      return@withContext true
    } catch (_: Exception) {
      return@withContext false
    } finally {
      if (currentPlayJob?.isCompleted == true) {
        _isSpeaking.value = false
      }
    }
  }

  private fun downloadAudioChunk(urlString: String, destination: File): Boolean {
    return try {
      val url = URL(urlString)
      val connection = (url.openConnection() as HttpURLConnection).apply {
        connectTimeout = 6000
        readTimeout = 8000
        setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
      }
      if (connection.responseCode == HttpURLConnection.HTTP_OK) {
        connection.inputStream.use { input ->
          FileOutputStream(destination).use { output ->
            input.copyTo(output)
          }
        }
        true
      } else false
    } catch (_: Exception) {
      false
    }
  }

  private suspend fun playSingleAudioFile(file: File): Boolean = withContext(Dispatchers.Main) {
    var isDone = false
    var isError = false

    try {
      val player = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        )
        setDataSource(context, Uri.fromFile(file))
        setOnCompletionListener {
          isDone = true
        }
        setOnErrorListener { _, _, _ ->
          isError = true
          true
        }
        prepare()
        start()
      }
      humanMediaPlayer = player

      while (!isDone && !isError && scope.isActive) {
        delay(100)
      }

      try {
        player.reset()
        player.release()
      } catch (_: Exception) {}
      humanMediaPlayer = null

      return@withContext (isDone && !isError)
    } catch (_: Exception) {
      return@withContext false
    }
  }

  private fun playWithOfflineTts(text: String) {
    if (!isTtsInitialized) {
      _isSpeaking.value = false
      return
    }

    val params = android.os.Bundle().apply {
      putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
    }

    tts?.speak(
      text,
      TextToSpeech.QUEUE_FLUSH,
      params,
      "IslamicNaturalSpeech_${System.currentTimeMillis()}"
    )
  }

  private fun splitIntoNaturalPhrases(text: String): List<String> {
    val result = mutableListOf<String>()
    val lines = text.split(Regex("[\n\r]+"))

    for (line in lines) {
      val cleanLine = line.trim()
      if (cleanLine.isBlank()) continue

      val sentences = cleanLine.split(Regex("(?<=[،.؛:؟!])\\s+"))
      for (s in sentences) {
        val trimmed = s.trim()
        if (trimmed.length > 140) {
          val words = trimmed.split(" ")
          var currentChunk = StringBuilder()
          for (word in words) {
            if (currentChunk.length + word.length + 1 > 130) {
              result.add(currentChunk.toString().trim())
              currentChunk = StringBuilder()
            }
            currentChunk.append(word).append(" ")
          }
          if (currentChunk.isNotBlank()) {
            result.add(currentChunk.toString().trim())
          }
        } else if (trimmed.isNotBlank()) {
          result.add(trimmed)
        }
      }
    }
    return result
  }

  private fun formatTextForHumanSpeech(rawText: String): String {
    var formatted = rawText

    formatted = formatted
      .replace("ﷺ", " صلى الله عليه وسلم، ")
      .replace("عليه الصلاة والسلام", " عليه أفضل الصلاة وأتم التسليم، ")
      .replace("رضي الله عنه", " رضي الله عنه، ")
      .replace("رضي الله عنهم", " رضي الله عنهم، ")
      .replace("رحمه الله", " رحمه الله، ")
      .replace("رحمهم الله", " رحمهم الله، ")
      .replace("تبارك وتعالى", " تبارك وتعالى، ")
      .replace("جل وعلا", " جل وعلا، ")
      .replace("عز وجل", " عز وجل، ")
      .replace("سبحانه وتعالى", " سبحانه وتعالى، ")

    formatted = formatted
      .replace("﴿", " يقول الله تعالى: ")
      .replace("﴾", " ")

    formatted = formatted
      .replace("📌 الدليل الشرعي المعتمد أولاً:", "أولاً، الدليل الشرعي المعتمد: ")
      .replace("📌 الدليل الشرعي المعتمد:", "أولاً، الدليل الشرعي المعتمد: ")
      .replace("⚖️ الجواب والفتوى الفقهية:", "ثانياً، الجواب والفتوى الفقهية: ")
      .replace("⚖️ الجواب والفتوى الشرعية:", "ثانياً، الجواب والفتوى الشرعية: ")
      .replace("💡 التوجيه والعمل:", "ثالثاً، التوجيه والنصيحة العملية: ")

    formatted = formatted
      .replace("**", "")
      .replace("•", " ")
      .replace("#", "")
      .replace("*", "")
      .replace(Regex("\\s+"), " ")
      .trim()

    return formatted
  }

  fun playNotificationTone() {
    try {
      val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
      tone.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
    } catch (_: Exception) {}
  }

  private fun ensureAudibleVolume() {
    try {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      audioManager?.let { am ->
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (current <= 1 && max > 0) {
          am.setStreamVolume(AudioManager.STREAM_MUSIC, (max * 0.85).toInt().coerceAtLeast(1), 0)
        }
      }
    } catch (_: Exception) {}
  }

  fun shutdown() {
    stop()
    tts?.shutdown()
  }
}
