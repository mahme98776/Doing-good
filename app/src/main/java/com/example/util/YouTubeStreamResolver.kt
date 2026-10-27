package com.example.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object YouTubeStreamResolver {

  private val client = OkHttpClient.Builder()
    .connectTimeout(8, TimeUnit.SECONDS)
    .readTimeout(10, TimeUnit.SECONDS)
    .build()

  private val API_MIRRORS = listOf(
    "https://inv.tux.pizza/api/v1/videos/",
    "https://invidious.nerdvpn.de/api/v1/videos/",
    "https://vid.puffyan.us/api/v1/videos/",
    "https://invidious.jing.rocks/api/v1/videos/"
  )

  suspend fun resolveDirectMp4Url(videoId: String): String? = withContext(Dispatchers.IO) {
    for (mirror in API_MIRRORS) {
      try {
        val request = Request.Builder()
          .url("$mirror$videoId")
          .header("User-Agent", "Mozilla/5.0")
          .build()

        val response = client.newCall(request).execute()
        val body = response.body?.string().orEmpty()
        if (response.isSuccessful && body.contains("formatStreams")) {
          val json = JSONObject(body)
          val formatStreams = json.optJSONArray("formatStreams")
          if (formatStreams != null && formatStreams.length() > 0) {
            for (i in 0 until formatStreams.length()) {
              val stream = formatStreams.getJSONObject(i)
              val container = stream.optString("container")
              val url = stream.optString("url")
              if (container.equals("mp4", ignoreCase = true) && url.isNotBlank()) {
                return@withContext url
              }
            }
            val firstUrl = formatStreams.getJSONObject(0).optString("url")
            if (firstUrl.isNotBlank()) return@withContext firstUrl
          }
        }
      } catch (_: Exception) {
      }
    }
    null
  }
}
