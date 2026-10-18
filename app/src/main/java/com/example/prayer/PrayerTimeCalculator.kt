package com.example.prayer

import com.example.model.CalculationMethod
import com.example.model.PrayerTimes
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.*

object PrayerTimeCalculator {

  fun calculatePrayerTimes(
    latitude: Double,
    longitude: Double,
    date: Date = Date(),
    method: CalculationMethod = CalculationMethod.EGYPTIAN
  ): PrayerTimes {
    val calendar = Calendar.getInstance().apply { time = date }
    val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)

    // Solar calculation parameters
    val b = 2 * Math.PI * (dayOfYear - 81) / 365
    val eot = 9.87 * sin(2 * b) - 7.53 * cos(b) - 1.5 * sin(b) // Equation of time in minutes
    val declination = 23.45 * sin(2 * Math.PI * (284 + dayOfYear) / 365.0) * (Math.PI / 180.0) // in radians

    val latRad = latitude * (Math.PI / 180.0)
    val timezoneOffsetHours = (calendar.timeZone.getOffset(date.time) / (1000.0 * 60.0 * 60.0))

    // Solar noon (Dhuhr)
    val solarNoonUtcMinutes = 720 - (4 * longitude) - eot
    val dhuhrMinutes = solarNoonUtcMinutes + (timezoneOffsetHours * 60)

    // Fajr & Isha angle parameters based on CalculationMethod
    val (fajrAngle, ishaAngle) = when (method) {
      CalculationMethod.EGYPTIAN -> Pair(19.5, 17.5) // Egyptian General Survey
      CalculationMethod.UMM_AL_QURA -> Pair(18.5, 18.5) // Umm Al-Qura
      CalculationMethod.MUSLIM_WORLD_LEAGUE -> Pair(18.0, 17.0) // MWL
      CalculationMethod.KARACHI -> Pair(18.0, 18.0) // Karachi
      CalculationMethod.NORTH_AMERICA -> Pair(15.0, 15.0) // ISNA
    }

    // Sunrise & Sunset: sun zenith = 90.833 degrees
    val sunriseSunsetHourAngle = calculateHourAngle(latRad, declination, 90.833)
    val sunriseMinutes = dhuhrMinutes - (sunriseSunsetHourAngle * 4)
    val maghribMinutes = dhuhrMinutes + (sunriseSunsetHourAngle * 4)

    // Fajr
    val fajrHourAngle = calculateHourAngle(latRad, declination, 90.0 + fajrAngle)
    val fajrMinutes = dhuhrMinutes - (fajrHourAngle * 4)

    // Isha
    val ishaHourAngle = calculateHourAngle(latRad, declination, 90.0 + ishaAngle)
    val ishaMinutes = dhuhrMinutes + (ishaHourAngle * 4)

    // Asr (Shafi'i/Maliki/Hanbali standard: shadow length = 1)
    val asrAngle = atan(1.0 + tan(abs(latRad - declination)))
    val asrHourAngle = acos((sin(asrAngle) - sin(latRad) * sin(declination)) / (cos(latRad) * cos(declination))) * (180.0 / Math.PI)
    val asrMinutes = dhuhrMinutes + (asrHourAngle * 4)

    val fajrTime = formatMinutes(fajrMinutes)
    val sunriseTime = formatMinutes(sunriseMinutes)
    val dhuhrTime = formatMinutes(dhuhrMinutes)
    val asrTime = formatMinutes(asrMinutes)
    val maghribTime = formatMinutes(maghribMinutes)
    val ishaTime = formatMinutes(ishaMinutes)

    val (nextName, remaining) = calculateNextPrayerAndRemaining(
      listOf(
        "الفجر" to fajrMinutes,
        "الشروق" to sunriseMinutes,
        "الظهر" to dhuhrMinutes,
        "العصر" to asrMinutes,
        "المغرب" to maghribMinutes,
        "العشاء" to ishaMinutes
      ),
      calendar
    )

    return PrayerTimes(
      fajr = fajrTime,
      sunrise = sunriseTime,
      dhuhr = dhuhrTime,
      asr = asrTime,
      maghrib = maghribTime,
      isha = ishaTime,
      nextPrayerName = nextName,
      timeRemainingToNext = remaining
    )
  }

  private fun calculateHourAngle(latRad: Double, declination: Double, zenithDegrees: Double): Double {
    val zenithRad = zenithDegrees * (Math.PI / 180.0)
    val cosHourAngle = (cos(zenithRad) - sin(latRad) * sin(declination)) / (cos(latRad) * cos(declination))
    val clamped = cosHourAngle.coerceIn(-1.0, 1.0)
    return acos(clamped) * (180.0 / Math.PI)
  }

  private fun formatMinutes(totalMinutes: Double): String {
    val normalized = ((totalMinutes % 1440) + 1440) % 1440
    val hours = (normalized / 60).toInt()
    val minutes = (normalized % 60).toInt()
    return String.format(Locale.getDefault(), "%02d:%02d", hours, minutes)
  }

  private fun calculateNextPrayerAndRemaining(
    prayers: List<Pair<String, Double>>,
    nowCal: Calendar
  ): Pair<String, String> {
    val currentMinuteOfDay = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)
    val currentSecondOfMinute = nowCal.get(Calendar.SECOND)

    for ((name, pMin) in prayers) {
      if (pMin > currentMinuteOfDay) {
        val diffTotalSecs = ((pMin - currentMinuteOfDay) * 60 - currentSecondOfMinute).toInt().coerceAtLeast(0)
        val h = diffTotalSecs / 3600
        val m = (diffTotalSecs % 3600) / 60
        val s = diffTotalSecs % 60
        return Pair(name, String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s))
      }
    }

    // After Isha: next is Fajr tomorrow
    val fajrMin = prayers.first().second
    val diffTotalSecs = (((1440 - currentMinuteOfDay) + fajrMin) * 60 - currentSecondOfMinute).toInt().coerceAtLeast(0)
    val h = diffTotalSecs / 3600
    val m = (diffTotalSecs % 3600) / 60
    val s = diffTotalSecs % 60
    return Pair("الفجر", String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s))
  }
}
