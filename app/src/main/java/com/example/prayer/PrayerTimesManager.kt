package com.example.prayer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.location.LocationService
import com.example.location.UserLocation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

enum class CalculationMethod(
  val titleArabic: String,
  val fajrAngle: Double,
  val ishaAngle: Double,
  val ishaMinutesAfterMaghrib: Int? = null
) {
  EGYPTIAN("الهيئة المصرية العامة للمساحة", 19.5, 17.5),
  UMM_AL_QURA("أم القرى (مكة المكرمة)", 18.5, 0.0, ishaMinutesAfterMaghrib = 90),
  MUSLIM_WORLD_LEAGUE("رابطة العالم الإسلامي", 18.0, 17.0),
  ISNA("الجمعية الإسلامية لأمريكا الشمالية", 15.0, 15.0),
  KARACHI("جامعة العلوم الإسلامية بكراتشي", 18.0, 18.0)
}

enum class JuristicMethod(val titleArabic: String, val shadowFactor: Double) {
  STANDARD("الجمهور (الشافعي، المالكي، الحنبلي)", 1.0),
  HANAFI("المذهب الحنفي", 2.0)
}

data class PrayerTimeItem(
  val nameArabic: String,
  val nameEnglish: String,
  val timeString: String,
  val hour: Int,
  val minute: Int,
  var isNotificationEnabled: Boolean = true
)

data class PrayerState(
  val locationName: String = "القاهرة، مصر (افتراضي)",
  val latitude: Double = 30.0444,
  val longitude: Double = 31.2357,
  val prayers: List<PrayerTimeItem> = emptyList(),
  val nextPrayerName: String = "الفجر",
  val timeRemaining: String = "00:00:00",
  val isLocationLoading: Boolean = false,
  val calculationMethod: CalculationMethod = CalculationMethod.EGYPTIAN,
  val juristicMethod: JuristicMethod = JuristicMethod.STANDARD,
  val accuracyMeters: Float = 0f
)

class PrayerTimesManager(private val context: Context) {

  val locationService = LocationService(context)
  private val prefs = context.getSharedPreferences("prayer_prefs", Context.MODE_PRIVATE)

  private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
  private var tickerJob: Job? = null

  private val _prayerState = MutableStateFlow(
    PrayerState(
      calculationMethod = CalculationMethod.entries.getOrElse(prefs.getInt("calc_method", 0)) { CalculationMethod.EGYPTIAN },
      juristicMethod = JuristicMethod.entries.getOrElse(prefs.getInt("juristic_method", 0)) { JuristicMethod.STANDARD }
    )
  )
  val prayerState: StateFlow<PrayerState> = _prayerState.asStateFlow()

  init {
    // Initial calculation with default coordinates
    val savedLat = prefs.getFloat("last_lat", 30.0444f).toDouble()
    val savedLon = prefs.getFloat("last_lon", 31.2357f).toDouble()
    val savedName = prefs.getString("last_city", "القاهرة، مصر (افتراضي)") ?: "القاهرة، مصر"

    calculatePrayersForLocation(savedLat, savedLon, savedName)

    // Request fresh GPS location if permission is granted
    if (locationService.hasLocationPermission()) {
      fetchCurrentLocation()
    }

    startCountdownTicker()
  }

  fun fetchCurrentLocation() {
    _prayerState.value = _prayerState.value.copy(isLocationLoading = true)

    locationService.requestFreshLocation { userLoc: UserLocation ->
      prefs.edit()
        .putFloat("last_lat", userLoc.latitude.toFloat())
        .putFloat("last_lon", userLoc.longitude.toFloat())
        .putString("last_city", userLoc.locationNameArabic)
        .apply()

      calculatePrayersForLocation(
        lat = userLoc.latitude,
        lon = userLoc.longitude,
        locationName = userLoc.locationNameArabic,
        accuracy = userLoc.accuracyMeters
      )
    }
  }

  fun selectCity(name: String, lat: Double, lon: Double) {
    prefs.edit()
      .putFloat("last_lat", lat.toFloat())
      .putFloat("last_lon", lon.toFloat())
      .putString("last_city", name)
      .apply()

    calculatePrayersForLocation(lat, lon, name)
  }

  fun setCalculationMethod(method: CalculationMethod) {
    prefs.edit().putInt("calc_method", method.ordinal).apply()
    _prayerState.value = _prayerState.value.copy(calculationMethod = method)
    val cur = _prayerState.value
    calculatePrayersForLocation(cur.latitude, cur.longitude, cur.locationName, cur.accuracyMeters)
  }

  fun setJuristicMethod(method: JuristicMethod) {
    prefs.edit().putInt("juristic_method", method.ordinal).apply()
    _prayerState.value = _prayerState.value.copy(juristicMethod = method)
    val cur = _prayerState.value
    calculatePrayersForLocation(cur.latitude, cur.longitude, cur.locationName, cur.accuracyMeters)
  }

  fun togglePrayerNotification(prayerName: String, enabled: Boolean) {
    prefs.edit().putBoolean("notif_${prayerName.lowercase()}", enabled).apply()
    val updated = _prayerState.value.prayers.map {
      if (it.nameArabic == prayerName) it.copy(isNotificationEnabled = enabled) else it
    }
    _prayerState.value = _prayerState.value.copy(prayers = updated)
    schedulePrayerAlarms(updated)
  }

  fun schedulePrayerAlarms(prayers: List<PrayerTimeItem>) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val now = Calendar.getInstance()

    for (p in prayers) {
      if (p.nameArabic == "الشروق") continue

      val prayerCal = (now.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, p.hour)
        set(Calendar.MINUTE, p.minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (before(now)) {
          add(Calendar.DAY_OF_YEAR, 1)
        }
      }

      val exactIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
        putExtra("PRAYER_NAME", p.nameArabic)
        putExtra("IS_PRE_ALERT", false)
      }
      val exactPendingIntent = PendingIntent.getBroadcast(
        context,
        p.nameArabic.hashCode(),
        exactIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
      )

      val preCal = (prayerCal.clone() as Calendar).apply {
        add(Calendar.MINUTE, -15)
      }
      val preIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
        putExtra("PRAYER_NAME", p.nameArabic)
        putExtra("IS_PRE_ALERT", true)
      }
      val prePendingIntent = PendingIntent.getBroadcast(
        context,
        p.nameArabic.hashCode() + 5000,
        preIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
      )

      if (p.isNotificationEnabled) {
        try {
          alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            prayerCal.timeInMillis,
            exactPendingIntent
          )
          if (preCal.after(now)) {
            alarmManager.setExactAndAllowWhileIdle(
              AlarmManager.RTC_WAKEUP,
              preCal.timeInMillis,
              prePendingIntent
            )
          }
        } catch (_: Exception) {
          try {
            alarmManager.set(AlarmManager.RTC_WAKEUP, prayerCal.timeInMillis, exactPendingIntent)
          } catch (_: Exception) {}
        }
      } else {
        alarmManager.cancel(exactPendingIntent)
        alarmManager.cancel(prePendingIntent)
      }
    }
  }

  /**
   * High-precision Islamic Astronomical Prayer Times Calculation Algorithm
   */
  fun calculatePrayersForLocation(
    lat: Double,
    lon: Double,
    locationName: String,
    accuracy: Float = 0f
  ) {
    val cal = Calendar.getInstance()
    val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
    val timeZoneOffsetHours = TimeZone.getDefault().rawOffset / 3600000.0

    val calcMethod = _prayerState.value.calculationMethod
    val juristic = _prayerState.value.juristicMethod

    // 1. Solar coordinates calculation
    val b = 2 * Math.PI * (dayOfYear - 81) / 365.0
    val eqOfTimeMinutes = 9.87 * sin(2 * b) - 7.53 * cos(b) - 1.5 * sin(b)
    val solarDeclinationDeg = 23.45 * sin(2 * Math.PI * (284 + dayOfYear) / 365.0)

    val latRad = Math.toRadians(lat)
    val decRad = Math.toRadians(solarDeclinationDeg)

    fun hourAngle(altitudeAngleDeg: Double): Double {
      val altRad = Math.toRadians(altitudeAngleDeg)
      val cosH = (sin(altRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
      val clamped = cosH.coerceIn(-1.0, 1.0)
      return Math.toDegrees(acos(clamped))
    }

    // Solar noon (Dhuhr): with 1 minute precautionary offset (احتياط زوال الشمس)
    val solarNoonHours = 12.0 + timeZoneOffsetHours - (lon / 15.0) - (eqOfTimeMinutes / 60.0) + (1.0 / 60.0)

    // Sunrise and Maghrib (altitude angle = -0.833° for refraction and solar disc)
    val sunriseHourAngle = hourAngle(-0.833) / 15.0
    val fajrHourAngle = hourAngle(-calcMethod.fajrAngle) / 15.0
    val maghribHourAngle = sunriseHourAngle

    // Asr shadow angle based on selected juristic method
    val noonShadow = abs(tan(latRad - decRad))
    val asrAltRad = atan(1.0 / (juristic.shadowFactor + noonShadow))
    val asrHourAngle = hourAngle(Math.toDegrees(asrAltRad)) / 15.0

    // Isha calculation
    val ishaHourAngle = if (calcMethod.ishaMinutesAfterMaghrib != null) {
      null // Fixed interval after Maghrib
    } else {
      hourAngle(-calcMethod.ishaAngle) / 15.0
    }

    fun toHourMin(timeDec: Double): Pair<Int, Int> {
      val normalized = (timeDec % 24.0 + 24.0) % 24.0
      val h = normalized.toInt()
      val m = ((normalized - h) * 60.0).roundToInt().coerceIn(0, 59)
      return Pair(h, m)
    }

    val (fajrH, fajrM) = toHourMin(solarNoonHours - fajrHourAngle)
    val (sunH, sunM) = toHourMin(solarNoonHours - sunriseHourAngle)
    val (dhuhrH, dhuhrM) = toHourMin(solarNoonHours)
    val (asrH, asrM) = toHourMin(solarNoonHours + asrHourAngle)
    val (maghribH, maghribM) = toHourMin(solarNoonHours + maghribHourAngle)

    val (ishaH, ishaM) = if (calcMethod.ishaMinutesAfterMaghrib != null) {
      toHourMin(solarNoonHours + maghribHourAngle + (calcMethod.ishaMinutesAfterMaghrib / 60.0))
    } else {
      toHourMin(solarNoonHours + (ishaHourAngle ?: (hourAngle(-17.5) / 15.0)))
    }

    val prayers = listOf(
      PrayerTimeItem("الفجر", "Fajr", String.format("%02d:%02d", fajrH, fajrM), fajrH, fajrM, prefs.getBoolean("notif_fajr", true)),
      PrayerTimeItem("الشروق", "Sunrise", String.format("%02d:%02d", sunH, sunM), sunH, sunM, false),
      PrayerTimeItem("الظهر", "Dhuhr", String.format("%02d:%02d", dhuhrH, dhuhrM), dhuhrH, dhuhrM, prefs.getBoolean("notif_dhuhr", true)),
      PrayerTimeItem("العصر", "Asr", String.format("%02d:%02d", asrH, asrM), asrH, asrM, prefs.getBoolean("notif_asr", true)),
      PrayerTimeItem("المغرب", "Maghrib", String.format("%02d:%02d", maghribH, maghribM), maghribH, maghribM, prefs.getBoolean("notif_maghrib", true)),
      PrayerTimeItem("العشاء", "Isha", String.format("%02d:%02d", ishaH, ishaM), ishaH, ishaM, prefs.getBoolean("notif_isha", true))
    )

    val (nextName, remainingStr) = computeNextPrayerAndCountdown(prayers)

    _prayerState.value = _prayerState.value.copy(
      locationName = locationName,
      latitude = lat,
      longitude = lon,
      prayers = prayers,
      nextPrayerName = nextName,
      timeRemaining = remainingStr,
      isLocationLoading = false,
      accuracyMeters = accuracy
    )

    schedulePrayerAlarms(prayers)
  }

  private fun startCountdownTicker() {
    tickerJob?.cancel()
    tickerJob = scope.launch {
      while (isActive) {
        val currentPrayers = _prayerState.value.prayers
        if (currentPrayers.isNotEmpty()) {
          val (nextName, remainingStr) = computeNextPrayerAndCountdown(currentPrayers)
          _prayerState.value = _prayerState.value.copy(
            nextPrayerName = nextName,
            timeRemaining = remainingStr
          )
        }
        delay(1000)
      }
    }
  }

  private fun computeNextPrayerAndCountdown(prayers: List<PrayerTimeItem>): Pair<String, String> {
    val now = Calendar.getInstance()
    val nowMillis = now.timeInMillis

    val actualPrayers = prayers.filter { it.nameArabic != "الشروق" }
    if (actualPrayers.isEmpty()) return Pair("الفجر", "00:00:00")

    var nextPrayer: PrayerTimeItem? = null
    var nextPrayerCal: Calendar? = null

    for (p in actualPrayers) {
      val pCal = (now.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, p.hour)
        set(Calendar.MINUTE, p.minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      if (pCal.timeInMillis > nowMillis) {
        nextPrayer = p
        nextPrayerCal = pCal
        break
      }
    }

    if (nextPrayer == null || nextPrayerCal == null) {
      val fajr = actualPrayers.first()
      nextPrayer = fajr
      nextPrayerCal = (now.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, fajr.hour)
        set(Calendar.MINUTE, fajr.minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    }

    val diffMillis = maxOf(0L, nextPrayerCal.timeInMillis - nowMillis)
    val totalSeconds = diffMillis / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    val timeRemainingStr = String.format("%02d:%02d:%02d", hours, minutes, seconds)
    return Pair(nextPrayer.nameArabic, timeRemainingStr)
  }
}
