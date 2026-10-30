package com.example.model

data class PrayerTimes(
  val fajr: String = "04:35",
  val sunrise: String = "06:01",
  val dhuhr: String = "11:47",
  val asr: String = "14:58",
  val maghrib: String = "17:32",
  val isha: String = "18:49",
  val nextPrayerName: String = "الفجر",
  val timeRemainingToNext: String = "00:00:00",
  val locationName: String = "القاهرة، جمهورية مصر العربية",
  val timezoneLabel: String = "توقيت مصر (التوقيت الشتوي UTC+2)",
  val timezoneOffsetHours: Double = 2.0
)
