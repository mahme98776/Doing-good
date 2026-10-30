package com.example.ai

import android.content.Context
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object OpenRouterApiClient {

  private val httpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .writeTimeout(15, TimeUnit.SECONDS)
    .build()

  private const val PREFS_NAME = "ai_prefs"
  private const val KEY_CUSTOM_OPENROUTER = "custom_openrouter_key"

  private const val FALLBACK_USER_KEY = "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"

  private val SUPPORTED_MODELS = listOf(
    "nvidia/nemotron-3.5-lightning:free",
    "google/gemma-4-26b-a4b-it:free",
    "liquid/lfm-2.5-2.6b:free",
    "nvidia/nemotron-3-nano-omni-30b-a3b-reasoning:free",
    "google/gemini-2.5-flash",
    "google/gemini-flash-1.5"
  )

  fun getApiKey(context: Context? = null): String {
    // 1. SharedPreferences if set by user
    if (context != null) {
      val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      val custom = prefs.getString(KEY_CUSTOM_OPENROUTER, null)
      if (!custom.isNullOrBlank()) return custom.trim()
    }

    // 2. BuildConfig from .env
    val buildKey = runCatching {
      val field = BuildConfig::class.java.getField("OPENROUTER_API_KEY")
      (field.get(null) as? String)?.takeIf { it.isNotBlank() }
    }.getOrNull()
    if (!buildKey.isNullOrBlank()) return buildKey.trim()

    // 3. System Environment
    val envKey = System.getenv("OPENROUTER_API_KEY")
    if (!envKey.isNullOrBlank()) return envKey.trim()

    // 4. Fallback user provided key
    return FALLBACK_USER_KEY
  }

  fun saveCustomApiKey(context: Context, key: String) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putString(KEY_CUSTOM_OPENROUTER, key.trim()).apply()
  }

  suspend fun generateReligiousResponse(userQuestion: String, context: Context? = null): String? = withContext(Dispatchers.IO) {
    val apiKey = getApiKey(context)
    if (apiKey.isBlank()) return@withContext null

    for (model in SUPPORTED_MODELS) {
      try {
        val payload = JSONObject().apply {
          put("model", model)
          put("messages", JSONArray().apply {
            put(JSONObject().apply {
              put("role", "system")
              put("content", GeminiApiClient.ISLAMIC_SHARIA_SYSTEM_PROMPT)
            })
            put(JSONObject().apply {
              put("role", "user")
              put("content", userQuestion)
            })
          })
          put("temperature", 0.3)
          put("max_tokens", 1000)
        }

        val requestBody = payload.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
          .url("https://openrouter.ai/api/v1/chat/completions")
          .header("Authorization", "Bearer $apiKey")
          .header("HTTP-Referer", "https://quran-app.local")
          .header("X-Title", "Quran App")
          .post(requestBody)
          .build()

        val response = httpClient.newCall(request).execute()
        val responseBody = response.body?.string().orEmpty()

        if (response.isSuccessful && responseBody.isNotBlank()) {
          val json = JSONObject(responseBody)
          val choices = json.optJSONArray("choices")
          if (choices != null && choices.length() > 0) {
            val message = choices.getJSONObject(0).optJSONObject("message")
            val content = message?.optString("content")
            if (!content.isNullOrBlank()) {
              return@withContext content.trim()
            }
          }
        }
      } catch (_: Exception) {
        // Try next model if current model failed or rate-limited
      }
    }
    null
  }
}
