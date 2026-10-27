package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "youtube_videos")
data class YouTubeVideoEntity(
  @PrimaryKey
  val id: String,
  val title: String,
  val channelTitle: String,
  val channelAvatarUrl: String = "",
  val thumbnailUrl: String,
  val duration: String = "فيديو",
  val views: String = "مشاهدات",
  val publishedAt: String,
  val category: String,
  val youtubeUrl: String,
  val description: String,
  val directVideoUrl: String = "",
  val isDownloaded: Boolean = false,
  val localFilePath: String? = null,
  val lastUpdatedTimestamp: Long = System.currentTimeMillis()
)
