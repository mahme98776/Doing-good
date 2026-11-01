package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class UserLocation(
  val latitude: Double = 30.0444,
  val longitude: Double = 31.2357,
  val cityName: String = "القاهرة، جمهورية مصر العربية",
  val isDetected: Boolean = false,
  val bearing: Float? = null
)

data class PredefinedCity(
  val name: String,
  val country: String,
  val latitude: Double,
  val longitude: Double
)

class LocationService(private val context: Context) {

  private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
  private val prefs = context.getSharedPreferences("user_location_prefs", Context.MODE_PRIVATE)

  companion object {
    val POPULAR_CITIES = listOf(
      PredefinedCity("القاهرة", "مصر", 30.0444, 31.2357),
      PredefinedCity("المنيا (فكرية)", "مصر", 28.1099, 30.7503),
      PredefinedCity("مكة المكرمة", "المملكة العربية السعودية", 21.4225, 39.8262),
      PredefinedCity("المدينة المنورة", "المملكة العربية السعودية", 24.4672, 39.6111),
      PredefinedCity("الرياض", "المملكة العربية السعودية", 24.7136, 46.6753),
      PredefinedCity("الإسكندرية", "مصر", 31.2001, 29.9187),
      PredefinedCity("الجيزة", "مصر", 30.0131, 31.2089),
      PredefinedCity("القدس الشريف", "فلسطين", 31.7683, 35.2137),
      PredefinedCity("دبي", "الإمارات العربية المتحدة", 25.2048, 55.2708),
      PredefinedCity("إسطنبول", "تركيا", 41.0082, 28.9784)
    )
  }

  fun getSavedLocation(): UserLocation {
    val lat = prefs.getFloat("saved_lat", 30.0444f).toDouble()
    val lng = prefs.getFloat("saved_lng", 31.2357f).toDouble()
    val name = prefs.getString("saved_city", "القاهرة، مصر") ?: "القاهرة، مصر"
    val isDet = prefs.getBoolean("saved_is_detected", false)
    return UserLocation(latitude = lat, longitude = lng, cityName = name, isDetected = isDet)
  }

  fun hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  @SuppressLint("MissingPermission")
  fun requestCurrentCoordinates(onLocationReady: (UserLocation) -> Unit) {
    if (!hasLocationPermission()) {
      onLocationReady(getSavedLocation())
      return
    }

    try {
      fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { loc ->
          if (loc != null) {
            handleNewLocation(loc, onLocationReady)
          } else {
            fallbackToLastLocationOrHardwareGps(onLocationReady)
          }
        }
        .addOnFailureListener {
          fallbackToLastLocationOrHardwareGps(onLocationReady)
        }
    } catch (_: Exception) {
      fallbackToLastLocationOrHardwareGps(onLocationReady)
    }
  }

  @SuppressLint("MissingPermission")
  private fun fallbackToLastLocationOrHardwareGps(onLocationReady: (UserLocation) -> Unit) {
    try {
      fusedLocationClient.lastLocation.addOnSuccessListener { last ->
        if (last != null) {
          handleNewLocation(last, onLocationReady)
        } else {
          querySystemLocationManager(onLocationReady)
        }
      }.addOnFailureListener {
        querySystemLocationManager(onLocationReady)
      }
    } catch (_: Exception) {
      querySystemLocationManager(onLocationReady)
    }
  }

  @SuppressLint("MissingPermission")
  private fun querySystemLocationManager(onLocationReady: (UserLocation) -> Unit) {
    try {
      val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
      val gpsLoc = lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
      val netLoc = lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
      val best = gpsLoc ?: netLoc

      if (best != null) {
        handleNewLocation(best, onLocationReady)
      } else {
        onLocationReady(getSavedLocation())
      }
    } catch (_: Exception) {
      onLocationReady(getSavedLocation())
    }
  }

  private fun handleNewLocation(loc: Location, onLocationReady: (UserLocation) -> Unit) {
    val name = resolveCityName(loc.latitude, loc.longitude)
    val bearing = if (loc.hasBearing()) loc.bearing else null

    prefs.edit()
      .putFloat("saved_lat", loc.latitude.toFloat())
      .putFloat("saved_lng", loc.longitude.toFloat())
      .putString("saved_city", name)
      .putBoolean("saved_is_detected", true)
      .apply()

    onLocationReady(
      UserLocation(
        latitude = loc.latitude,
        longitude = loc.longitude,
        cityName = name,
        isDetected = true,
        bearing = bearing
      )
    )
  }

  fun setManualCity(city: PredefinedCity, onLocationReady: (UserLocation) -> Unit) {
    val cityName = "${city.name}، ${city.country}"
    prefs.edit()
      .putFloat("saved_lat", city.latitude.toFloat())
      .putFloat("saved_lng", city.longitude.toFloat())
      .putString("saved_city", cityName)
      .putBoolean("saved_is_detected", false)
      .apply()

    onLocationReady(
      UserLocation(
        latitude = city.latitude,
        longitude = city.longitude,
        cityName = cityName,
        isDetected = false
      )
    )
  }

  private fun resolveCityName(lat: Double, lng: Double): String {
    // 1. Try offline distance match to POPULAR_CITIES first
    for (city in POPULAR_CITIES) {
      val distKm = distanceBetween(lat, lng, city.latitude, city.longitude)
      if (distKm <= 45.0) {
        return "${city.name}، ${city.country}"
      }
    }

    // 2. Try Geocoder if online
    try {
      val geocoder = Geocoder(context, Locale("ar"))
      val list = geocoder.getFromLocation(lat, lng, 1)
      if (!list.isNullOrEmpty()) {
        val addr = list[0]
        val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea
        val country = addr.countryName
        if (!locality.isNullOrBlank() && !country.isNullOrBlank()) {
          return "$locality، $country"
        }
      }
    } catch (_: Exception) {}

    return "موقعك عبر الـ GPS (${String.format(Locale.US, "%.2f", lat)}°N, ${String.format(Locale.US, "%.2f", lng)}°E)"
  }

  private fun distanceBetween(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    return r * 2 * atan2(sqrt(a), sqrt(1 - a))
  }
}
