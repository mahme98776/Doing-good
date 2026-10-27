package com.example.data.youtube

import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeApiService {

  @GET("youtube/v3/search")
  suspend fun searchChannelVideos(
    @Query("part") part: String = "snippet",
    @Query("channelId") channelId: String,
    @Query("maxResults") maxResults: Int = 30,
    @Query("order") order: String = "date",
    @Query("type") type: String = "video",
    @Query("key") apiKey: String
  ): YouTubeSearchResponse

  @GET("youtube/v3/playlistItems")
  suspend fun getPlaylistVideos(
    @Query("part") part: String = "snippet",
    @Query("playlistId") playlistId: String,
    @Query("maxResults") maxResults: Int = 30,
    @Query("key") apiKey: String
  ): YouTubePlaylistResponse
}

data class YouTubeSearchResponse(
  val items: List<YouTubeSearchItem> = emptyList()
)

data class YouTubeSearchItem(
  val id: YouTubeResourceId? = null,
  val snippet: YouTubeSnippet? = null
)

data class YouTubeResourceId(
  val videoId: String? = null
)

data class YouTubeSnippet(
  val title: String? = null,
  val description: String? = null,
  val channelTitle: String? = null,
  val publishedAt: String? = null,
  val thumbnails: YouTubeThumbnails? = null
)

data class YouTubeThumbnails(
  val high: YouTubeThumbnailItem? = null,
  val medium: YouTubeThumbnailItem? = null,
  val default: YouTubeThumbnailItem? = null
)

data class YouTubeThumbnailItem(
  val url: String? = null
)

data class YouTubePlaylistResponse(
  val items: List<YouTubePlaylistItem> = emptyList()
)

data class YouTubePlaylistItem(
  val snippet: YouTubePlaylistSnippet? = null
)

data class YouTubePlaylistSnippet(
  val title: String? = null,
  val description: String? = null,
  val channelTitle: String? = null,
  val publishedAt: String? = null,
  val resourceId: YouTubeResourceId? = null,
  val thumbnails: YouTubeThumbnails? = null
)
