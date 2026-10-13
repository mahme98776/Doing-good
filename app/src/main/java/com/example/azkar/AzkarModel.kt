package com.example.azkar

data class AzkarItem(
  val id: Int,
  val category: AzkarCategory,
  val textArabic: String,
  val countTarget: Int,
  val virtue: String = "",
  val reference: String = "",
  var currentCount: Int = 0
)

enum class AzkarCategory(val titleArabic: String, val subtitleArabic: String) {
  MORNING("أذكار الصباح", "بركة اليوم وحفظ من كل شر وسوء"),
  EVENING("أذكار المساء", "سكينة النفس وحصن المسلم في ليلته"),
  POST_PRAYER("أذكار بعد الصلاة", "الاستغفار والتسبيح بعد الفريضة"),
  SLEEP("أذكار النوم والاستيقاظ", "تحصين النفس عند النوم واليقظة"),
  TASBIH("السبحة والتسابيح الجامعة", "الباقيات الصالحات وذكر الله الدائم")
}

data class AzkarReminderSettings(
  val morningEnabled: Boolean = true,
  val morningHour: Int = 6,
  val morningMinute: Int = 30,
  val eveningEnabled: Boolean = true,
  val eveningHour: Int = 17,
  val eveningMinute: Int = 30
)
