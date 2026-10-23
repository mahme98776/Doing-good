package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.util.Locale

data class UserLocation(
  val latitude: Double = 30.0444,
  val longitude: Double = 31.2357,
  val cityName: String = "القاهرة، جمهورية مصر العربية",
  val isDetected: Boolean = false
)

data class PredefinedCity(
  val name: String,
  val country: String,
  val latitude: Double,
  val longitude: Double
)

class LocationService(private val context: Context) {

  private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

  companion object {
    val POPULAR_CITIES = listOf(
      PredefinedCity("القاهرة", "مصر", 30.0444, 31.2357),
      PredefinedCity("مكة المكرمة", "المملكة العربية السعودية", 21.4225, 39.8262),
      PredefinedCity("المدينة المنورة", "المملكة العربية السعودية", 24.4672, 39.6111),
      PredefinedCity("الرياض", "المملكة العربية السعودية", 24.7136, 46.6753),
      PredefinedCity("الإسكندرية", "مصر", 31.2001, 29.9187),
      PredefinedCity("الجيزة", "مصر", 30.0131, 31.2089),
      PredefinedCity("المنيا (فكرية)", "مصر", 28.1099, 30.7503),
      PredefinedCity("القدس الشريف", "فلسطين", 31.7683, 35.2137),
      PredefinedCity("دبي", "الإمارات العربية المتحدة", 25.2048, 55.2708),
      PredefinedCity("إسطنبول", "تركيا", 41.0082, 28.9784)
    )
  }

  fun hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  @SuppressLint("MissingPermission")
  fun requestCurrentCoordinates(onLocationReady: (UserLocation) -> Unit) {
    if (!hasLocationPermission()) {
      onLocationReady(UserLocation(latitude = 30.0444, longitude = 31.2357, cityName = "القاهرة (افتراضي)", isDetected = false))
      return
    }

    try {
      fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { loc ->
          if (loc != null) {
            val name = resolveCityName(loc.latitude, loc.longitude)
            onLocationReady(
              UserLocation(
                latitude = loc.latitude,
                longitude = loc.longitude,
                cityName = name,
                isDetected = true
              )
            )
          } else {
            fusedLocationClient.lastLocation.addOnSuccessListener { last ->
              if (last != null) {
                val name = resolveCityName(last.latitude, last.longitude)
                onLocationReady(
                  UserLocation(
                    latitude = last.latitude,
                    longitude = last.longitude,
                    cityName = name,
                    isDetected = true
                  )
                )
              } else {
                onLocationReady(UserLocation(latitude = 30.0444, longitude = 31.2357, cityName = "القاهرة", isDetected = false))
              }
            }
          }
        }
        .addOnFailureListener {
          onLocationReady(UserLocation(latitude = 30.0444, longitude = 31.2357, cityName = "القاهرة", isDetected = false))
        }
    } catch (_: Exception) {
      onLocationReady(UserLocation(latitude = 30.0444, longitude = 31.2357, cityName = "القاهرة", isDetected = false))
    }
  }

  fun setManualCity(city: PredefinedCity, onLocationReady: (UserLocation) -> Unit) {
    onLocationReady(
      UserLocation(
        latitude = city.latitude,
        longitude = city.longitude,
        cityName = "${city.name}، ${city.country}",
        isDetected = false
      )
    )
  }

  private fun resolveCityName(lat: Double, lng: Double): String {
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
    return "موقعك الحالي (${String.format(Locale.US, "%.2f", lat)}, ${String.format(Locale.US, "%.2f", lng)})"
  }
}
