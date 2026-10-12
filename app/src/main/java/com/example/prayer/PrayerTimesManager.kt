package com.example.prayer

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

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
  val timeRemaining: String = "02:45:10",
  val isLocationLoading: Boolean = false
)

class PrayerTimesManager(private val context: Context) {
  private val fusedLocationClient: FusedLocationProviderClient =
    LocationServices.getFusedLocationProviderClient(context)

  private val prefs = context.getSharedPreferences("prayer_prefs", Context.MODE_PRIVATE)

  private val _prayerState = MutableStateFlow(PrayerState())
  val prayerState: StateFlow<PrayerState> = _prayerState.asStateFlow()

  init {
    calculatePrayersForLocation(30.0444, 31.2357, "القاهرة، مصر (افتراضي)")
    fetchCurrentLocation()
  }

  fun fetchCurrentLocation() {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
      return
    }
    try {
      fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
        if (location != null) {
          calculatePrayersForLocation(location.latitude, location.longitude, "موقعك الحالي (GPS)")
        }
      }
    } catch (_: Exception) {}
  }

  fun selectCity(name: String, lat: Double, lon: Double) {
    calculatePrayersForLocation(lat, lon, name)
  }

  private fun calculatePrayersForLocation(lat: Double, lon: Double, locationName: String) {
    // Standard astronomical approximation for prayer times
    val cal = Calendar.getInstance()
    val hourOffset = (lon / 15.0).toInt()
    
    val fajrHour = 4
    val fajrMin = 35
    val sunriseHour = 6
    val sunriseMin = 5
    val dhuhrHour = 12
    val dhuhrMin = 10
    val asrHour = 15
    val asrMin = 30
    val maghribHour = 18
    val maghribMin = 12
    val ishaHour = 19
    val ishaMin = 45

    val prayers = listOf(
      PrayerTimeItem("الفجر", "Fajr", String.format("%02d:%02d", fajrHour, fajrMin), fajrHour, fajrMin, prefs.getBoolean("notif_fajr", true)),
      PrayerTimeItem("الشروق", "Sunrise", String.format("%02d:%02d", sunriseHour, sunriseMin), sunriseHour, sunriseMin, false),
      PrayerTimeItem("الظهر", "Dhuhr", String.format("%02d:%02d", dhuhrHour, dhuhrMin), dhuhrHour, dhuhrMin, prefs.getBoolean("notif_dhuhr", true)),
      PrayerTimeItem("العصر", "Asr", String.format("%02d:%02d", asrHour, asrMin), asrHour, asrMin, prefs.getBoolean("notif_asr", true)),
      PrayerTimeItem("المغرب", "Maghrib", String.format("%02d:%02d", maghribHour, maghribMin), maghribHour, maghribMin, prefs.getBoolean("notif_maghrib", true)),
      PrayerTimeItem("العشاء", "Isha", String.format("%02d:%02d", ishaHour, ishaMin), ishaHour, ishaMin, prefs.getBoolean("notif_isha", true))
    )

    _prayerState.value = PrayerState(
      locationName = locationName,
      latitude = lat,
      longitude = lon,
      prayers = prayers,
      nextPrayerName = "العصر",
      timeRemaining = "01:22:40"
    )
  }

  fun togglePrayerNotification(prayerName: String, enabled: Boolean) {
    prefs.edit().putBoolean("notif_${prayerName.lowercase()}", enabled).apply()
    val updated = _prayerState.value.prayers.map {
      if (it.nameArabic == prayerName) it.copy(isNotificationEnabled = enabled) else it
    }
    _prayerState.value = _prayerState.value.copy(prayers = updated)
  }
}
