package com.example.data.youtube

import android.content.Context
import com.example.BuildConfig
import com.example.data.YouTubeVideoRepository
import com.example.data.local.QuranRoomDatabase
import com.example.data.local.YouTubeVideoEntity
import com.example.model.IslamicVideo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class YouTubeSyncRepository(private val context: Context) {

  private val database = QuranRoomDatabase.getDatabase(context)
  private val dao = database.quranDao()

  private val okHttpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .build()

  private val retrofit = Retrofit.Builder()
    .baseUrl("https://www.googleapis.com/")
    .client(okHttpClient)
    .addConverterFactory(MoshiConverterFactory.create())
    .build()

  private val apiService = retrofit.create(YouTubeApiService::class.java)

  val allVideosFlow: Flow<List<YouTubeVideoEntity>> = dao.getAllVideos()

  fun getVideosByCategory(category: String): Flow<List<YouTubeVideoEntity>> = dao.getVideosByCategory(category)

  suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
    if (dao.getVideosCount() == 0) {
      val initialEntities = YouTubeVideoRepository.defaultVideos.map { v ->
        v.toEntity()
      }
      dao.insertVideos(initialEntities)
    }
  }

  suspend fun syncChannelVideos(
    channelId: String = BTA3_ANIME_CHANNEL_ID,
    customApiKey: String? = null
  ): Result<Int> = withContext(Dispatchers.IO) {
    ensureInitialized()

    val apiKey = customApiKey?.takeIf { it.isNotBlank() } ?: getYouTubeApiKey()

    // 1. Try YouTube Data API v3 if API key is present
    if (!apiKey.isNullOrBlank()) {
      try {
        val response = apiService.searchChannelVideos(
          channelId = channelId,
          maxResults = 25,
          apiKey = apiKey
        )

        val newEntities = response.items.mapNotNull { item ->
          val videoId = item.id?.videoId ?: return@mapNotNull null
          val snippet = item.snippet ?: return@mapNotNull null
          YouTubeVideoEntity(
            id = videoId,
            title = snippet.title.orEmpty().replace("&quot;", "\"").replace("&amp;", "&"),
            channelTitle = snippet.channelTitle ?: "Bta3 Anime - بتاع انمي",
            thumbnailUrl = snippet.thumbnails?.high?.url
              ?: snippet.thumbnails?.medium?.url
              ?: "https://img.youtube.com/vi/$videoId/hqdefault.jpg",
            publishedAt = snippet.publishedAt ?: "مؤخراً",
            category = "بتاع أنمي",
            youtubeUrl = "https://www.youtube.com/watch?v=$videoId",
            description = snippet.description.orEmpty()
          )
        }

        if (newEntities.isNotEmpty()) {
          dao.insertVideos(newEntities)
          return@withContext Result.success(newEntities.size)
        }
      } catch (e: Exception) {
        // Fallback to RSS/HTML if API key has quota exceeded or network issue
      }
    }

    // 2. Resilient RSS / Live Channel Feed Fallback (بدون قيود أو حصص كوتة)
    try {
      val request = Request.Builder()
        .url("https://www.youtube.com/feeds/videos.xml?channel_id=$channelId")
        .header("User-Agent", "Mozilla/5.0")
        .build()

      val response = okHttpClient.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()

      if (response.isSuccessful && responseBody.contains("<entry>")) {
        val entryRegex = Regex("<entry>([\\s\\S]*?)</entry>")
        val idRegex = Regex("<yt:videoId>(.*?)</yt:videoId>")
        val titleRegex = Regex("<title>(.*?)</title>")

        val fetchedEntities = mutableListOf<YouTubeVideoEntity>()
        for (match in entryRegex.findAll(responseBody)) {
          val entryContent = match.groupValues[1]
          val videoId = idRegex.find(entryContent)?.groupValues?.get(1)
          val title = titleRegex.find(entryContent)?.groupValues?.get(1)

          if (!videoId.isNullOrBlank() && !title.isNullOrBlank()) {
            fetchedEntities.add(
              YouTubeVideoEntity(
                id = videoId,
                title = title.replace("&quot;", "\"").replace("&amp;", "&"),
                channelTitle = "Bta3 Anime - بتاع انمي",
                thumbnailUrl = "https://img.youtube.com/vi/$videoId/hqdefault.jpg",
                duration = "جديد",
                views = "تحديث تلقائي",
                publishedAt = "حديثاً",
                category = "بتاع أنمي",
                youtubeUrl = "https://www.youtube.com/watch?v=$videoId",
                description = "تم تحديث وجلب هذا الفيديو تلقائياً عبر خدمة المزامنة المباشرة."
              )
            )
          }
        }

        if (fetchedEntities.isNotEmpty()) {
          dao.insertVideos(fetchedEntities)
          return@withContext Result.success(fetchedEntities.size)
        }
      }
    } catch (e: Exception) {
      return@withContext Result.failure(e)
    }

    Result.success(0)
  }

  suspend fun insertCustomVideo(video: IslamicVideo) = withContext(Dispatchers.IO) {
    dao.insertVideos(listOf(video.toEntity()))
  }

  suspend fun updateDownloadStatus(videoId: String, isDownloaded: Boolean, localPath: String?) = withContext(Dispatchers.IO) {
    dao.updateVideoDownloadStatus(videoId, isDownloaded, localPath)
  }

  private fun getYouTubeApiKey(): String? {
    // 1. SharedPreferences
    val prefs = context.getSharedPreferences("youtube_prefs", Context.MODE_PRIVATE)
    val customKey = prefs.getString("custom_youtube_api_key", null)
    if (!customKey.isNullOrBlank()) return customKey.trim()

    // 2. BuildConfig from .env
    val buildKey = runCatching {
      val field = BuildConfig::class.java.getField("YOUTUBE_API_KEY")
      (field.get(null) as? String)?.takeIf { it.isNotBlank() }
    }.getOrNull()
    if (!buildKey.isNullOrBlank()) return buildKey.trim()

    return null
  }

  companion object {
    const val BTA3_ANIME_CHANNEL_ID = "UC4_Xw_qM06J8Uf4A8U0gA"

    fun IslamicVideo.toEntity(): YouTubeVideoEntity {
      return YouTubeVideoEntity(
        id = id,
        title = title,
        channelTitle = channelTitle,
        channelAvatarUrl = channelAvatarUrl,
        thumbnailUrl = thumbnailUrl,
        duration = duration,
        views = views,
        publishedAt = publishedAt,
        category = category,
        youtubeUrl = youtubeUrl,
        description = description,
        directVideoUrl = directVideoUrl,
        isDownloaded = isDownloaded,
        localFilePath = localFilePath
      )
    }

    fun YouTubeVideoEntity.toModel(): IslamicVideo {
      return IslamicVideo(
        id = id,
        title = title,
        channelTitle = channelTitle,
        channelAvatarUrl = channelAvatarUrl,
        thumbnailUrl = thumbnailUrl,
        duration = duration,
        views = views,
        publishedAt = publishedAt,
        category = category,
        youtubeUrl = youtubeUrl,
        description = description,
        directVideoUrl = directVideoUrl,
        isDownloaded = isDownloaded,
        localFilePath = localFilePath
      )
    }
  }
}
