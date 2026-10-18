package com.example.model

data class Ayah(
  val numberInSurah: Int,
  val text: String,
  val surahNumber: Int = 1,
  val isBookmarked: Boolean = false
)
