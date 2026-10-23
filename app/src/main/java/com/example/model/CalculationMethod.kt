package com.example.model

enum class CalculationMethod(
  val displayName: String,
  val fajrAngle: Double,
  val ishaAngle: Double
) {
  EGYPTIAN("الهيئة المصرية العامة للمساحة", 19.5, 17.5),
  UMM_AL_QURA("أم القرى - مكة المكرمة", 18.5, 90.0), // 90 min after Maghrib
  MWL("رابطة العالم الإسلامي", 18.0, 17.0),
  ISNA("أمريكا الشمالية (ISNA)", 15.0, 15.0),
  KARACHI("جامعة العلوم الإسلامية بكراتشي", 18.0, 18.0)
}
