package com.example.prayer

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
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
import java.util.Locale
import java.util.TimeZone
import kotlin.math.*

data class PrayerTimeItem(
  val nameArabic: String,
  val nameEnglish: String,
  val timeString: String,
  val hour: Int,
  val minute: Int,
  var isNotificationEnabled: Boolean = true
)

data class PrayerState(
  val locationName: String = "القاهرة، مصر",
  val latitude: Double = 30.0444,
  val longitude: Double = 31.2357,
  val prayers: List<PrayerTimeItem> = emptyList(),
  val nextPrayerName: String = "الفجر",
  val timeRemaining: String = "00:00:00",
  val isLocationLoading: Boolean = false
)

class PrayerTimesManager(private val context: Context) {
  private val fusedLocationClient: FusedLocationProviderClient =
    LocationServices.getFusedLocationProviderClient(context)

  private val prefs = context.getSharedPreferences("prayer_prefs", Context.MODE_PRIVATE)

  private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
  private var tickerJob: Job? = null

  private val _prayerState = MutableStateFlow(PrayerState())
  val prayerState: StateFlow<PrayerState> = _prayerState.asStateFlow()

  init {
    calculatePrayersForLocation(30.0444, 31.2357, "القاهرة، مصر (افتراضي)")
    fetchCurrentLocation()
    startCountdownTicker()
  }

  fun fetchCurrentLocation() {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
      return
    }
    _prayerState.value = _prayerState.value.copy(isLocationLoading = true)
    try {
      fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
        if (location != null) {
          val cityName = resolveCityName(location.latitude, location.longitude)
          calculatePrayersForLocation(location.latitude, location.longitude, cityName)
        } else {
          _prayerState.value = _prayerState.value.copy(isLocationLoading = false)
        }
      }.addOnFailureListener {
        _prayerState.value = _prayerState.value.copy(isLocationLoading = false)
      }
    } catch (_: Exception) {
      _prayerState.value = _prayerState.value.copy(isLocationLoading = false)
    }
  }

  fun selectCity(name: String, lat: Double, lon: Double) {
    calculatePrayersForLocation(lat, lon, name)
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

  private fun resolveCityName(lat: Double, lon: Double): String {
    return try {
      val geocoder = Geocoder(context, Locale("ar"))
      @Suppress("DEPRECATION")
      val addresses = geocoder.getFromLocation(lat, lon, 1)
      if (!addresses.isNullOrEmpty()) {
        val address = addresses[0]
        val city = address.locality ?: address.subAdminArea ?: address.adminArea ?: "موقعك الحالي"
        val country = address.countryName ?: ""
        if (country.isNotEmpty()) "$city، $country" else city
      } else {
        "موقعك الحالي (GPS)"
      }
    } catch (_: Exception) {
      "موقعك الحالي (GPS)"
    }
  }

  private fun calculatePrayersForLocation(lat: Double, lon: Double, locationName: String) {
    val cal = Calendar.getInstance()
    val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
    val timeZoneOffsetHours = TimeZone.getDefault().rawOffset / 3600000.0

    // Solar calculation
    val b = 2 * Math.PI * (dayOfYear - 81) / 365.0
    val eqOfTimeMinutes = 9.87 * sin(2 * b) - 7.53 * cos(b) - 1.5 * sin(b)
    val solarDeclination = 23.45 * sin(2 * Math.PI * (284 + dayOfYear) / 365.0)

    val latRad = Math.toRadians(lat)
    val decRad = Math.toRadians(solarDeclination)

    fun hourAngle(altitudeAngleDeg: Double): Double {
      val altRad = Math.toRadians(altitudeAngleDeg)
      val cosH = (sin(altRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
      val clamped = cosH.coerceIn(-1.0, 1.0)
      return Math.toDegrees(acos(clamped))
    }

    val solarNoonHours = 12.0 + timeZoneOffsetHours - (lon / 15.0) - (eqOfTimeMinutes / 60.0)

    val sunriseAngle = hourAngle(-0.833) / 15.0
    val fajrAngle = hourAngle(-18.0) / 15.0
    val maghribAngle = sunriseAngle

    // Asr shadow angle (Shafi'i: shadow length = object + noon shadow)
    val noonShadow = tan(abs(latRad - decRad))
    val asrAltRad = atan(1.0 / (1.0 + noonShadow))
    val asrAngle = hourAngle(Math.toDegrees(asrAltRad)) / 15.0

    val ishaAngle = hourAngle(-17.5) / 15.0

    fun toHourMin(timeDec: Double): Pair<Int, Int> {
      val normalized = (timeDec % 24.0 + 24.0) % 24.0
      val h = normalized.toInt()
      val m = ((normalized - h) * 60.0).roundToInt().coerceIn(0, 59)
      return Pair(h, m)
    }

    val (fajrH, fajrM) = toHourMin(solarNoonHours - fajrAngle)
    val (sunH, sunM) = toHourMin(solarNoonHours - sunriseAngle)
    val (dhuhrH, dhuhrM) = toHourMin(solarNoonHours)
    val (asrH, asrM) = toHourMin(solarNoonHours + asrAngle)
    val (maghribH, maghribM) = toHourMin(solarNoonHours + maghribAngle)
    val (ishaH, ishaM) = toHourMin(solarNoonHours + ishaAngle)

    val prayers = listOf(
      PrayerTimeItem("الفجر", "Fajr", String.format("%02d:%02d", fajrH, fajrM), fajrH, fajrM, prefs.getBoolean("notif_fajr", true)),
      PrayerTimeItem("الشروق", "Sunrise", String.format("%02d:%02d", sunH, sunM), sunH, sunM, false),
      PrayerTimeItem("الظهر", "Dhuhr", String.format("%02d:%02d", dhuhrH, dhuhrM), dhuhrH, dhuhrM, prefs.getBoolean("notif_dhuhr", true)),
      PrayerTimeItem("العصر", "Asr", String.format("%02d:%02d", asrH, asrM), asrH, asrM, prefs.getBoolean("notif_asr", true)),
      PrayerTimeItem("المغرب", "Maghrib", String.format("%02d:%02d", maghribH, maghribM), maghribH, maghribM, prefs.getBoolean("notif_maghrib", true)),
      PrayerTimeItem("العشاء", "Isha", String.format("%02d:%02d", ishaH, ishaM), ishaH, ishaM, prefs.getBoolean("notif_isha", true))
    )

    val (nextName, remainingStr) = computeNextPrayerAndCountdown(prayers)

    _prayerState.value = PrayerState(
      locationName = locationName,
      latitude = lat,
      longitude = lon,
      prayers = prayers,
      nextPrayerName = nextName,
      timeRemaining = remainingStr,
      isLocationLoading = false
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

    // Filter out Sunrise ("الشروق") for next prayer designation, only consider the 5 fard prayers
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
      // All prayers today have passed -> Next prayer is tomorrow's Fajr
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
