package com.example.prayer

import com.example.model.CalculationMethod
import com.example.model.PrayerTimes
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.*

object PrayerTimeCalculator {

  /**
   * High-precision astronomical prayer time calculator based on the
   * Jean Meeus & NOAA solar positioning algorithms.
   */
  fun calculatePrayerTimes(
    latitude: Double,
    longitude: Double,
    date: Date = Date(),
    method: CalculationMethod = CalculationMethod.EGYPTIAN,
    minuteOffsets: Map<String, Int> = emptyMap()
  ): PrayerTimes {
    val calendar = Calendar.getInstance().apply { time = date }
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH) + 1 // 1-12
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val tzOffsetHours = determineTimezoneOffset(latitude, longitude, calendar)

    // Julian Date calculation at 12:00 UTC
    var y = year
    var m = month
    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = floor(y / 100.0)
    val b = 2 - a + floor(a / 4.0)
    val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5 + 12.0 / 24.0

    // Julian centuries from J2000.0
    val t = (jd - 2451545.0) / 36525.0

    // Geometric mean longitude of the Sun (degrees)
    val l0 = (280.46646 + t * (36000.76983 + 0.0003032 * t)) % 360.0

    // Mean anomaly of the Sun (degrees)
    val meanAnomaly = (357.52911 + t * (35999.05029 - 0.0001537 * t)) % 360.0
    val mRad = Math.toRadians(meanAnomaly)

    // Equation of Center
    val c = sin(mRad) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
        sin(2 * mRad) * (0.019993 - 0.000101 * t) +
        sin(3 * mRad) * 0.000289

    // Sun True Longitude & Apparent Longitude
    val trueLong = (l0 + c) % 360.0
    val omega = 125.04 - 1934.136 * t
    val appLong = trueLong - 0.00569 - 0.00478 * sin(Math.toRadians(omega))

    // Mean & Apparent Obliquity of the Ecliptic
    val u = t / 100.0
    val eps0 = 23.0 + (26.0 + (21.448 - u * (46.8150 + u * (0.00059 - u * 0.001813))) / 60.0) / 60.0
    val eps = eps0 + 0.00256 * cos(Math.toRadians(omega))
    val epsRad = Math.toRadians(eps)
    val appLongRad = Math.toRadians(appLong)

    // Sun Declination
    val declination = asin(sin(epsRad) * sin(appLongRad))

    // Right Ascension & Equation of Time (EoT in minutes)
    val alphaRad = atan2(cos(epsRad) * sin(appLongRad), cos(appLongRad))
    val alphaDeg = (Math.toDegrees(alphaRad) + 360.0) % 360.0

    var diffDeg = l0 - 0.0057183 - alphaDeg
    while (diffDeg < -180.0) diffDeg += 360.0
    while (diffDeg > 180.0) diffDeg -= 360.0
    val eotMinutes = diffDeg * 4.0

    // Solar noon (Dhuhr) in local minutes
    val solarNoonUtcMinutes = 720.0 - (4.0 * longitude) - eotMinutes
    val dhuhrMinutes = solarNoonUtcMinutes + (tzOffsetHours * 60.0)

    val latRad = Math.toRadians(latitude)

    // Helper to calculate hour angle for a given solar zenith
    fun calculateHourAngle(zenithDeg: Double): Double {
      val zenRad = Math.toRadians(zenithDeg)
      val cosVal = (cos(zenRad) - sin(latRad) * sin(declination)) / (cos(latRad) * cos(declination))
      val clamped = cosVal.coerceIn(-1.0, 1.0)
      return Math.toDegrees(acos(clamped))
    }

    // Sunrise & Sunset: Standard astronomical zenith = 90.8333° (accounting for refraction & sun radius)
    val haSun = calculateHourAngle(90.8333)
    val sunriseMinutes = dhuhrMinutes - (haSun * 4.0)
    val maghribMinutes = dhuhrMinutes + (haSun * 4.0)

    // Fajr and Isha parameters based on calculation authority
    val (fajrAngle, ishaAngle) = when (method) {
      CalculationMethod.EGYPTIAN -> Pair(19.5, 17.5) // Egyptian General Survey
      CalculationMethod.UMM_AL_QURA -> Pair(18.5, 0.0) // Umm Al-Qura: Fajr 18.5°, Isha = Maghrib + 90min
      CalculationMethod.MUSLIM_WORLD_LEAGUE -> Pair(18.0, 17.0) // MWL
      CalculationMethod.KARACHI -> Pair(18.0, 18.0) // University of Islamic Sciences, Karachi
      CalculationMethod.NORTH_AMERICA -> Pair(15.0, 15.0) // ISNA
    }

    val haFajr = calculateHourAngle(90.0 + fajrAngle)
    val fajrRawMinutes = dhuhrMinutes - (haFajr * 4.0)

    val ishaRawMinutes = if (method == CalculationMethod.UMM_AL_QURA) {
      maghribMinutes + 90.0
    } else {
      val haIsha = calculateHourAngle(90.0 + ishaAngle)
      dhuhrMinutes + (haIsha * 4.0)
    }

    // Asr (Standard Jumhur: shadow ratio = 1)
    val asrAlt = atan(1.0 / (1.0 + tan(abs(latRad - declination))))
    val cosAsr = (sin(asrAlt) - sin(latRad) * sin(declination)) / (cos(latRad) * cos(declination))
    val haAsr = Math.toDegrees(acos(cosAsr.coerceIn(-1.0, 1.0)))
    val asrMinutes = dhuhrMinutes + (haAsr * 4.0)

    // Apply any fine-tuning manual offsets
    val fajrFinal = fajrRawMinutes + (minuteOffsets["الفجر"] ?: 0)
    val sunriseFinal = sunriseMinutes + (minuteOffsets["الشروق"] ?: 0)
    val dhuhrFinal = dhuhrMinutes + (minuteOffsets["الظهر"] ?: 0)
    val asrFinal = asrMinutes + (minuteOffsets["العصر"] ?: 0)
    val maghribFinal = maghribMinutes + (minuteOffsets["المغرب"] ?: 0)
    val ishaFinal = ishaRawMinutes + (minuteOffsets["العشاء"] ?: 0)

    val (nextName, remaining) = calculateNextPrayerAndRemaining(
      listOf(
        "الفجر" to fajrFinal,
        "الشروق" to sunriseFinal,
        "الظهر" to dhuhrFinal,
        "العصر" to asrFinal,
        "المغرب" to maghribFinal,
        "العشاء" to ishaFinal
      ),
      calendar
    )

    return PrayerTimes(
      fajr = formatMinutes(fajrFinal),
      sunrise = formatMinutes(sunriseFinal),
      dhuhr = formatMinutes(dhuhrFinal),
      asr = formatMinutes(asrFinal),
      maghrib = formatMinutes(maghribFinal),
      isha = formatMinutes(ishaFinal),
      nextPrayerName = nextName,
      timeRemainingToNext = remaining
    )
  }

  private fun determineTimezoneOffset(latitude: Double, longitude: Double, calendar: Calendar): Double {
    val deviceOffsetHours = calendar.timeZone.getOffset(calendar.timeInMillis) / (1000.0 * 60.0 * 60.0)
    val geoOffset = (longitude / 15.0).roundToInt().toDouble()

    // If device timezone is set and aligns reasonably with location, trust device:
    if (abs(deviceOffsetHours) > 0.01 && abs(deviceOffsetHours - geoOffset) <= 2.5) {
      return deviceOffsetHours
    }

    // Egypt (lat: 21.5..32.0, lng: 24.5..37.0)
    if (latitude in 21.5..32.0 && longitude in 24.5..37.0) {
      val month = calendar.get(Calendar.MONTH) // 0-based
      val day = calendar.get(Calendar.DAY_OF_MONTH)
      val isSummer = when {
        month in 4..8 -> true // May to September
        month == 3 -> day >= 25 // Late April
        month == 9 -> day <= 28 // Through late October
        else -> false
      }
      return if (isSummer) 3.0 else 2.0
    }

    // Saudi Arabia & Gulf
    if (latitude in 16.0..32.5 && longitude in 36.5..51.0) {
      return 3.0
    }

    // UAE & Oman
    if (latitude in 22.0..26.5 && longitude in 51.5..60.0) {
      return 4.0
    }

    // General geographical timezone
    return geoOffset
  }

  private fun formatMinutes(totalMinutes: Double): String {
    val normalized = ((totalMinutes % 1440.0) + 1440.0) % 1440.0
    var hours = (normalized / 60.0).toInt() % 24
    var minutes = (normalized % 60.0).roundToInt()
    if (minutes == 60) {
      hours = (hours + 1) % 24
      minutes = 0
    }
    return String.format(Locale.getDefault(), "%02d:%02d", hours, minutes)
  }

  private fun calculateNextPrayerAndRemaining(
    prayers: List<Pair<String, Double>>,
    nowCal: Calendar
  ): Pair<String, String> {
    val currentMinuteOfDay = nowCal.get(Calendar.HOUR_OF_DAY) * 60.0 + nowCal.get(Calendar.MINUTE)
    val currentSecondOfMinute = nowCal.get(Calendar.SECOND)

    for ((name, pMin) in prayers) {
      if (pMin > currentMinuteOfDay) {
        val diffTotalSecs = ((pMin - currentMinuteOfDay) * 60 - currentSecondOfMinute).roundToInt().coerceAtLeast(0)
        val h = diffTotalSecs / 3600
        val m = (diffTotalSecs % 3600) / 60
        val s = diffTotalSecs % 60
        return Pair(name, String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s))
      }
    }

    // After Isha: next prayer is Fajr tomorrow morning
    val fajrMin = prayers.first().second
    val diffTotalSecs = (((1440.0 - currentMinuteOfDay) + fajrMin) * 60 - currentSecondOfMinute).roundToInt().coerceAtLeast(0)
    val h = diffTotalSecs / 3600
    val m = (diffTotalSecs % 3600) / 60
    val s = diffTotalSecs % 60
    return Pair("الفجر", String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s))
  }
}
