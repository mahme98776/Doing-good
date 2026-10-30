package com.example.prayer

import com.example.model.CalculationMethod
import com.example.model.PrayerTimes
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.*

object PrayerTimeCalculator {

  fun calculatePrayerTimes(
    latitude: Double,
    longitude: Double,
    method: CalculationMethod = CalculationMethod.EGYPTIAN,
    minuteOffsets: Map<String, Int> = emptyMap(),
    cityName: String = "",
    customTimezoneOffset: Double? = null,
    targetCalendar: Calendar = Calendar.getInstance()
  ): PrayerTimes {
    val year = targetCalendar.get(Calendar.YEAR)
    val month = targetCalendar.get(Calendar.MONTH) + 1
    val day = targetCalendar.get(Calendar.DAY_OF_MONTH)

    val (timezoneOffsetHours, tzLabel) = getAccurateTimezone(
      latitude = latitude,
      longitude = longitude,
      cityName = cityName,
      calendar = targetCalendar,
      customOffset = customTimezoneOffset
    )

    val a = (14 - month) / 12
    val y = year + 4800 - a
    val m = month + 12 * a - 3
    val julianDate = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045.5

    val d = julianDate - 2451545.0
    val g = fixAngle(357.529 + 0.98560028 * d)
    val q = fixAngle(280.459 + 0.98564736 * d)
    val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))

    val e = 23.439 - 0.00000036 * d
    val sinDelta = sin(Math.toRadians(e)) * sin(Math.toRadians(l))
    val delta = Math.toDegrees(asin(sinDelta))

    var ra = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
    ra = fixHour(ra)

    val eqT = (q / 15.0) - ra

    val dhuhrUtc = 12.0 - (longitude / 15.0) - eqT
    val dhuhrLocal = fixHour(dhuhrUtc + timezoneOffsetHours)

    fun hourAngle(altitude: Double): Double? {
      val latRad = Math.toRadians(latitude)
      val decRad = Math.toRadians(delta)
      val altRad = Math.toRadians(altitude)

      val cosHA = (sin(altRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
      if (cosHA < -1.0 || cosHA > 1.0) return null
      return Math.toDegrees(acos(cosHA)) / 15.0
    }

    val sunriseSunsetHA = hourAngle(-0.833) ?: 6.0
    val sunriseLocal = fixHour(dhuhrLocal - sunriseSunsetHA)
    val maghribLocal = fixHour(dhuhrLocal + sunriseSunsetHA)

    val fajrHA = hourAngle(-method.fajrAngle) ?: (sunriseSunsetHA + 1.5)
    val fajrLocal = fixHour(dhuhrLocal - fajrHA)

    val ishaHA = if (method == CalculationMethod.UMM_AL_QURA) {
      null
    } else {
      hourAngle(-method.ishaAngle)
    }

    val ishaLocal = if (ishaHA != null) {
      fixHour(dhuhrLocal + ishaHA)
    } else {
      fixHour(maghribLocal + 1.5)
    }

    val latRad = Math.toRadians(latitude)
    val decRad = Math.toRadians(delta)
    val shadowFactor = 1.0 // Shafi'i/Hanbali/Maliki standard
    val asrAltRad = atan(1.0 / (shadowFactor + tan(abs(latRad - decRad))))
    val asrAlt = Math.toDegrees(asrAltRad)
    val asrHA = hourAngle(asrAlt) ?: 3.0
    val asrLocal = fixHour(dhuhrLocal + asrHA)

    val fajrOffset = minuteOffsets["الفجر"] ?: 0
    val sunriseOffset = minuteOffsets["الشروق"] ?: 0
    val dhuhrOffset = minuteOffsets["الظهر"] ?: 0
    val asrOffset = minuteOffsets["العصر"] ?: 0
    val maghribOffset = minuteOffsets["المغرب"] ?: 0
    val ishaOffset = minuteOffsets["العشاء"] ?: 0

    val fajrTime = formatTimeWithOffset(fajrLocal, fajrOffset)
    val sunriseTime = formatTimeWithOffset(sunriseLocal, sunriseOffset)
    val dhuhrTime = formatTimeWithOffset(dhuhrLocal, dhuhrOffset)
    val asrTime = formatTimeWithOffset(asrLocal, asrOffset)
    val maghribTime = formatTimeWithOffset(maghribLocal, maghribOffset)
    val ishaTime = formatTimeWithOffset(ishaLocal, ishaOffset)

    val (nextName, remaining) = calculateNextPrayer(
      fajr = fajrLocal + (fajrOffset / 60.0),
      sunrise = sunriseLocal + (sunriseOffset / 60.0),
      dhuhr = dhuhrLocal + (dhuhrOffset / 60.0),
      asr = asrLocal + (asrOffset / 60.0),
      maghrib = maghribLocal + (maghribOffset / 60.0),
      isha = ishaLocal + (ishaOffset / 60.0),
      referenceCal = targetCalendar
    )

    return PrayerTimes(
      fajr = fajrTime,
      sunrise = sunriseTime,
      dhuhr = dhuhrTime,
      asr = asrTime,
      maghrib = maghribTime,
      isha = ishaTime,
      nextPrayerName = nextName,
      timeRemainingToNext = remaining,
      locationName = if (cityName.isNotBlank()) cityName else "الموقع المحدد",
      timezoneLabel = tzLabel,
      timezoneOffsetHours = timezoneOffsetHours
    )
  }

  fun getAccurateTimezone(
    latitude: Double,
    longitude: Double,
    cityName: String = "",
    calendar: Calendar = Calendar.getInstance(),
    customOffset: Double? = null
  ): Pair<Double, String> {
    if (customOffset != null) {
      val sign = if (customOffset >= 0) "+" else ""
      return Pair(customOffset, "توقيت مخصص (UTC$sign${customOffset.toInt()})")
    }

    // 1. Egypt check (القاهرة، الجيزة، الإسكندرية، المنيا، الصعيد، بحري، سيناء، مطروح)
    val isEgypt = (cityName.contains("مصر") || cityName.contains("القاهرة") || cityName.contains("الإسكندرية") ||
        cityName.contains("الجيزة") || cityName.contains("المنيا") || cityName.contains("طنطا") ||
        cityName.contains("أسيوط") || cityName.contains("المنصورة") || cityName.contains("Egypt") || cityName.contains("Cairo")) ||
        (latitude in 21.0..32.5 && longitude in 24.5..37.0)

    if (isEgypt) {
      // قانون التوقيت الصيفي والشتوي في جمهورية مصر العربية:
      // يبدأ التوقيت الصيفي (UTC+3) من الجمعة الأخيرة في أبريل.
      // يبدأ التوقيت الشتوي (UTC+2) من منتصف ليل الخميس الأخير من أكتوبر (تأخير الساعة 60 دقيقة).
      val month = calendar.get(Calendar.MONTH) // 0-based: 0=Jan, 3=Apr, 9=Oct
      val day = calendar.get(Calendar.DAY_OF_MONTH)

      val isSummerTime = when {
        month in 4..8 -> true // مايو إلى سبتمبر: صيفي دائماً
        month in 0..2 || month == 11 -> false // يناير وفبراير ومارس وديسمبر: شتوي دائماً
        month == 3 -> {
          // أبريل: فحص آخر جمعة
          val lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
          val testCal = Calendar.getInstance().apply {
            time = calendar.time
            set(Calendar.DAY_OF_MONTH, lastDay)
          }
          val lastFriday = lastDay - ((testCal.get(Calendar.DAY_OF_WEEK) - Calendar.FRIDAY + 7) % 7)
          day >= lastFriday
        }
        month == 9 -> {
          // أكتوبر: فحص آخر خميس/جمعة
          val lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
          val testCal = Calendar.getInstance().apply {
            time = calendar.time
            set(Calendar.DAY_OF_MONTH, lastDay)
          }
          val lastThursday = lastDay - ((testCal.get(Calendar.DAY_OF_WEEK) - Calendar.THURSDAY + 7) % 7)
          day <= lastThursday
        }
        else -> false
      }

      return if (isSummerTime) {
        Pair(3.0, "توقيت مصر (التوقيت الصيفي UTC+3)")
      } else {
        Pair(2.0, "توقيت مصر (التوقيت الشتوي UTC+2)")
      }
    }

    // 2. المملكة العربية السعودية (مكة المكرمة، المدينة، الرياض، جدة): UTC+3 دائماً
    val isSaudi = cityName.contains("السعودية") || cityName.contains("مكة") || cityName.contains("المدينة") ||
        cityName.contains("الرياض") || cityName.contains("جدة") || cityName.contains("Saudi") ||
        (latitude in 16.0..32.5 && longitude in 36.5..55.0 && !isEgypt)
    if (isSaudi) {
      return Pair(3.0, "توقيت أم القرى (UTC+3)")
    }

    // 3. الإمارات العربية المتحدة (دبي، أبوظبي): UTC+4 دائماً
    val isUae = cityName.contains("الإمارات") || cityName.contains("دبي") || cityName.contains("أبوظبي") ||
        (latitude in 22.0..26.5 && longitude in 51.0..57.0)
    if (isUae) {
      return Pair(4.0, "توقيت الإمارات (UTC+4)")
    }

    // 4. الحساب الذكي بناءً على خط الطول الجغرافي ونظام الجهاز
    val systemOffset = TimeZone.getDefault().getOffset(calendar.timeInMillis) / 3600000.0
    val naturalOffset = Math.round(longitude / 15.0).toDouble()

    // إذا كان توقيت الجهاز مطابقاً أو قريباً للمنطقة الجغرافية نأخذه، وإلا نعتمد خط الطول الجغرافي
    val chosenOffset = if (abs(systemOffset - naturalOffset) > 2.0) naturalOffset else systemOffset
    val sign = if (chosenOffset >= 0) "+" else ""
    return Pair(chosenOffset, "التوقيت الجغرافي (UTC$sign${chosenOffset.toInt()})")
  }

  private fun fixAngle(angle: Double): Double {
    var a = angle % 360.0
    if (a < 0.0) a += 360.0
    return a
  }

  private fun fixHour(hour: Double): Double {
    var h = hour % 24.0
    if (h < 0.0) h += 24.0
    return h
  }

  private fun formatTimeWithOffset(decimalHours: Double, offsetMinutes: Int): String {
    val totalSeconds = (decimalHours * 3600.0).roundToInt() + (offsetMinutes * 60)
    var secs = totalSeconds % (24 * 3600)
    if (secs < 0) secs += 24 * 3600

    val hours = secs / 3600
    val minutes = (secs % 3600) / 60
    return String.format(Locale.US, "%02d:%02d", hours, minutes)
  }

  private fun calculateNextPrayer(
    fajr: Double,
    sunrise: Double,
    dhuhr: Double,
    asr: Double,
    maghrib: Double,
    isha: Double,
    referenceCal: Calendar = Calendar.getInstance()
  ): Pair<String, String> {
    val currentHours = referenceCal.get(Calendar.HOUR_OF_DAY) +
        (referenceCal.get(Calendar.MINUTE) / 60.0) +
        (referenceCal.get(Calendar.SECOND) / 3600.0)

    val prayers = listOf(
      "الفجر" to fajr,
      "الشروق" to sunrise,
      "الظهر" to dhuhr,
      "العصر" to asr,
      "المغرب" to maghrib,
      "العشاء" to isha
    )

    var nextPrayer = prayers.firstOrNull { it.second > currentHours }
    var diffHours: Double

    if (nextPrayer != null) {
      diffHours = nextPrayer.second - currentHours
    } else {
      nextPrayer = prayers.first()
      diffHours = (24.0 - currentHours) + nextPrayer.second
    }

    val totalSecs = (diffHours * 3600).toInt()
    val h = totalSecs / 3600
    val m = (totalSecs % 3600) / 60
    val s = totalSecs % 60

    val countdownStr = String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    return Pair(nextPrayer.first, countdownStr)
  }
}
