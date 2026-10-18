package com.example.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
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

class LocationService(private val context: Context) {

  private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

  private val _currentLocation = MutableStateFlow(UserLocation())
  val currentLocation: StateFlow<UserLocation> = _currentLocation.asStateFlow()

  @SuppressLint("MissingPermission")
  suspend fun requestCurrentCoordinates(onLocationReady: ((UserLocation) -> Unit)? = null) = withContext(Dispatchers.IO) {
    try {
      val cancellationTokenSource = CancellationTokenSource()
      fusedLocationClient.getCurrentLocation(
        Priority.PRIORITY_BALANCED_POWER_ACCURACY,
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
      val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
      val gpsLocation = locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
      val networkLocation = locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
      val best = gpsLocation ?: networkLocation

      if (best != null) {
        updateWithCoordinates(best.latitude, best.longitude, onLocationReady)
      } else {
        // Fallback default: Cairo
        val defaultLoc = UserLocation(30.0444, 31.2357, "القاهرة، مصر", isDetected = false)
        _currentLocation.value = defaultLoc
        onLocationReady?.invoke(defaultLoc)
      }
    } catch (_: Exception) {
      val defaultLoc = UserLocation(30.0444, 31.2357, "القاهرة، مصر", isDetected = false)
      _currentLocation.value = defaultLoc
      onLocationReady?.invoke(defaultLoc)
    }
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
      val geocoder = Geocoder(context, Locale("ar"))
      val addresses = geocoder.getFromLocation(lat, lng, 1)
      if (!addresses.isNullOrEmpty()) {
        val addr = addresses[0]
        val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: ""
        val country = addr.countryName ?: ""
        if (locality.isNotBlank() && country.isNotBlank()) {
          "$locality، $country"
        } else locality.ifBlank { country.ifBlank { "موقعي الحالي" } }
      } else {
        "موقعي الحالي"
      }
    } catch (_: Exception) {
      "موقعي الحالي"
    }
  }
}
