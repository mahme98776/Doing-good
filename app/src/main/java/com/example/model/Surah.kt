package com.example.model

data class Surah(
  val number: Int,
  val nameArabic: String,
  val nameEnglish: String,
  val revelationType: String, // "مكية" or "مدنية"
  val numberOfAyahs: Int,
  val pageNumber: Int = 1
)
