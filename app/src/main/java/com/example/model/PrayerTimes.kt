package com.example.model

data class PrayerTimes(
  val fajr: String,
  val sunrise: String,
  val dhuhr: String,
  val asr: String,
  val maghrib: String,
  val isha: String,
  val locationName: String = "القاهرة، مصر",
  val nextPrayerName: String = "الظهر",
  val timeRemainingToNext: String = "01:45:20"
)

enum class CalculationMethod(val displayName: String) {
  EGYPTIAN("الهيئة المصرية العامة للمساحة"),
  UMM_AL_QURA("أم القرى (مكة المكرمة)"),
  MUSLIM_WORLD_LEAGUE("رابطة العالم الإسلامي"),
  KARACHI("جامعة العلوم الإسلامية بكراتشي"),
  NORTH_AMERICA("الجمعية الإسلامية لأمريكا الشمالية (ISNA)")
}
