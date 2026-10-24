package com.example.model

data class IslamicVideo(
  val id: String,
  val title: String,
  val channelTitle: String,
  val channelAvatarUrl: String = "",
  val thumbnailUrl: String = "https://img.youtube.com/vi/$id/hqdefault.jpg",
  val duration: String = "10:00",
  val views: String = "مشاهدات عالية",
  val publishedAt: String = "مؤخراً",
  val category: String = "تلاوات خاشعة",
  val youtubeUrl: String = "https://www.youtube.com/watch?v=$id",
  val description: String = "",
  val directVideoUrl: String = "",
  val isDownloaded: Boolean = false,
  val localFilePath: String? = null
)
