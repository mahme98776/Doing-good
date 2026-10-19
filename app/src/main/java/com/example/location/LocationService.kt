package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.Locale

data class UserLocation(
  val latitude: Double = 30.0444, // Default: Cairo, Egypt
  val longitude: Double = 31.2357,
  val cityName: String = "القاهرة، مصر",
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

  private val _currentLocation = MutableStateFlow(UserLocation())
  val currentLocation: StateFlow<UserLocation> = _currentLocation.asStateFlow()

  companion object {
    val POPULAR_CITIES = listOf(
      PredefinedCity("القاهرة", "مصر", 30.0444, 31.2357),
      PredefinedCity("الإسكندرية", "مصر", 31.2001, 29.9187),
      PredefinedCity("مكة المكرمة", "السعودية", 21.4225, 39.8262),
      PredefinedCity("المدينة المنورة", "السعودية", 24.5247, 39.5692),
      PredefinedCity("القدس الشريف", "فلسطين", 31.7683, 35.2137),
      PredefinedCity("الرياض", "السعودية", 24.7136, 46.6753),
      PredefinedCity("دبي", "الإمارات", 25.2048, 55.2708),
      PredefinedCity("المنصورة", "مصر", 31.0409, 31.3785),
      PredefinedCity("طنطا", "مصر", 30.7865, 31.0004),
      PredefinedCity("أسيوط", "مصر", 27.1783, 31.1859),
      PredefinedCity("عمان", "الأردن", 31.9454, 35.9284),
      PredefinedCity("بغداد", "العراق", 33.3152, 44.3661)
    )
  }

  fun hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
  }

  @SuppressLint("MissingPermission")
  suspend fun requestCurrentCoordinates(onLocationReady: ((UserLocation) -> Unit)? = null) = withContext(Dispatchers.IO) {
    if (!hasLocationPermission()) {
      tryFallbackLocationManager(onLocationReady)
      return@withContext
    }

    try {
      val cancellationTokenSource = CancellationTokenSource()
      fusedLocationClient.getCurrentLocation(
        Priority.PRIORITY_HIGH_ACCURACY,
        cancellationTokenSource.token
      ).addOnSuccessListener { location: Location? ->
        if (location != null) {
          updateWithCoordinates(location.latitude, location.longitude, onLocationReady)
        } else {
          tryFallbackLocationManager(onLocationReady)
        }
      }.addOnFailureListener {
        tryFallbackLocationManager(onLocationReady)
      }
    } catch (_: Exception) {
      tryFallbackLocationManager(onLocationReady)
    }
  }

  @SuppressLint("MissingPermission")
  private fun tryFallbackLocationManager(onLocationReady: ((UserLocation) -> Unit)?) {
    try {
      if (!hasLocationPermission()) {
        val defaultLoc = _currentLocation.value
        onLocationReady?.invoke(defaultLoc)
        return
      }

      val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
      val gpsLocation = locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
      val networkLocation = locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
      val best = gpsLocation ?: networkLocation

      if (best != null) {
        updateWithCoordinates(best.latitude, best.longitude, onLocationReady)
      } else {
        val current = _currentLocation.value
        onLocationReady?.invoke(current)
      }
    } catch (_: Exception) {
      val current = _currentLocation.value
      onLocationReady?.invoke(current)
    }
  }

  fun setManualCity(city: PredefinedCity, onLocationReady: ((UserLocation) -> Unit)?) {
    val userLoc = UserLocation(
      latitude = city.latitude,
      longitude = city.longitude,
      cityName = "${city.name}، ${city.country}",
      isDetected = true
    )
    _currentLocation.value = userLoc
    onLocationReady?.invoke(userLoc)
  }

  private fun updateWithCoordinates(lat: Double, lng: Double, onLocationReady: ((UserLocation) -> Unit)?) {
    val city = resolveCityName(lat, lng)
    val userLoc = UserLocation(
      latitude = lat,
      longitude = lng,
      cityName = city,
      isDetected = true
    )
    _currentLocation.value = userLoc
    onLocationReady?.invoke(userLoc)
  }

  private fun resolveCityName(lat: Double, lng: Double): String {
    return try {
      val geocoder = Geocoder(context, Locale.forLanguageTag("ar"))
      val addresses = geocoder.getFromLocation(lat, lng, 1)
      if (!addresses.isNullOrEmpty()) {
        val addr = addresses[0]
        val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: ""
        val country = addr.countryName ?: ""
        if (locality.isNotBlank() && country.isNotBlank()) {
          "$locality، $country"
        } else locality.ifBlank { country.ifBlank { "موقعي الحالي" } }
      } else {
        "موقعي الحالي (${String.format(Locale.US, "%.2f, %.2f", lat, lng)})"
      }
    } catch (_: Exception) {
      "موقعي الحالي"
    }
  }
}
