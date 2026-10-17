package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class UserLocation(
  val latitude: Double,
  val longitude: Double,
  val locationNameArabic: String,
  val accuracyMeters: Float = 0f,
  val isGpsActive: Boolean = true,
  val timestamp: Long = System.currentTimeMillis()
)

class LocationService(private val context: Context) {

  private val fusedLocationClient: FusedLocationProviderClient =
    LocationServices.getFusedLocationProviderClient(context)

  private val locationManager =
    context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

  private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

  private val _currentLocation = MutableStateFlow(
    UserLocation(
      latitude = 30.0444,
      longitude = 31.2357,
      locationNameArabic = "القاهرة، مصر (افتراضي)"
    )
  )
  val currentLocation: StateFlow<UserLocation> = _currentLocation.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  private val _errorMessage = MutableStateFlow<String?>(null)
  val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

  fun hasLocationPermission(): Boolean {
    val fineGranted = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val coarseGranted = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    return fineGranted || coarseGranted
  }

  @SuppressLint("MissingPermission")
  fun requestFreshLocation(onLocationReceived: ((UserLocation) -> Unit)? = null) {
    if (!hasLocationPermission()) {
      _errorMessage.value = "يرجى منح إذن الموقع الجغرافي لتحديد مواقيت الصلاة والقبلة بدقة"
      return
    }

    _isLoading.value = true
    _errorMessage.value = null

    scope.launch {
      // 1. Try Google Play Services FusedLocationProvider with High Accuracy
      try {
        val cancellationSignal = com.google.android.gms.tasks.CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(
          Priority.PRIORITY_HIGH_ACCURACY,
          cancellationSignal.token
        ).addOnSuccessListener { location: Location? ->
          if (location != null) {
            handleNewLocation(location, onLocationReceived)
          } else {
            // Fallback to lastLocation
            fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc: Location? ->
              if (lastLoc != null) {
                handleNewLocation(lastLoc, onLocationReceived)
              } else {
                // Fallback to system LocationManager (GPS / Network)
                fallbackToSystemLocationManager(onLocationReceived)
              }
            }.addOnFailureListener {
              fallbackToSystemLocationManager(onLocationReceived)
            }
          }
        }.addOnFailureListener {
          fallbackToSystemLocationManager(onLocationReceived)
        }
      } catch (e: Exception) {
        fallbackToSystemLocationManager(onLocationReceived)
      }
    }
  }

  @SuppressLint("MissingPermission")
  private fun fallbackToSystemLocationManager(onLocationReceived: ((UserLocation) -> Unit)? = null) {
    val mgr = locationManager ?: run {
      _isLoading.value = false
      return
    }

    val gpsLocation = try {
      if (mgr.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
        mgr.getLastKnownLocation(LocationManager.GPS_PROVIDER)
      } else null
    } catch (_: Exception) { null }

    val networkLocation = try {
      if (mgr.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
        mgr.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
      } else null
    } catch (_: Exception) { null }

    val bestLocation = when {
      gpsLocation != null && networkLocation != null -> {
        if (gpsLocation.time >= networkLocation.time) gpsLocation else networkLocation
      }
      gpsLocation != null -> gpsLocation
      networkLocation != null -> networkLocation
      else -> null
    }

    if (bestLocation != null) {
      handleNewLocation(bestLocation, onLocationReceived)
    } else {
      // Request a single active GPS update
      try {
        if (mgr.isProviderEnabled(LocationManager.NETWORK_PROVIDER) || mgr.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
          val provider = if (mgr.isProviderEnabled(LocationManager.GPS_PROVIDER)) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
          mgr.requestSingleUpdate(provider, object : LocationListener {
            override fun onLocationChanged(loc: Location) {
              handleNewLocation(loc, onLocationReceived)
            }
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
          }, null)
        } else {
          _isLoading.value = false
          _errorMessage.value = "يرجى تفعيل نظام تحديد الموقع (GPS) في هاتفك"
        }
      } catch (e: Exception) {
        _isLoading.value = false
      }
    }
  }

  private fun handleNewLocation(location: Location, onLocationReceived: ((UserLocation) -> Unit)?) {
    scope.launch {
      val arabicCityName = resolveArabicCityName(location.latitude, location.longitude)
      val userLoc = UserLocation(
        latitude = location.latitude,
        longitude = location.longitude,
        locationNameArabic = arabicCityName,
        accuracyMeters = location.accuracy,
        isGpsActive = true,
        timestamp = System.currentTimeMillis()
      )

      _currentLocation.value = userLoc
      _isLoading.value = false
      _errorMessage.value = null

      withContext(Dispatchers.Main) {
        onLocationReceived?.invoke(userLoc)
      }
    }
  }

  suspend fun resolveArabicCityName(latitude: Double, longitude: Double): String = withContext(Dispatchers.IO) {
    try {
      val geocoder = Geocoder(context, Locale("ar"))
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        var resultCity = "موقعك الحالي (GPS)"
        val latch = java.util.concurrent.CountDownLatch(1)
        geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
          if (addresses.isNotEmpty()) {
            val addr = addresses[0]
            val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea
            val country = addr.countryName
            resultCity = when {
              city != null && country != null -> "$city، $country"
              city != null -> city
              country != null -> country
              else -> "موقعك الحالي (GPS)"
            }
          }
          latch.countDown()
        }
        latch.await(3, java.util.concurrent.TimeUnit.SECONDS)
        return@withContext resultCity
      } else {
        @Suppress("DEPRECATION")
        val addresses = geocoder.getFromLocation(latitude, longitude, 1)
        if (!addresses.isNullOrEmpty()) {
          val addr = addresses[0]
          val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea
          val country = addr.countryName
          return@withContext when {
            city != null && country != null -> "$city، $country"
            city != null -> city
            country != null -> country
            else -> "موقعك الحالي (GPS)"
          }
        }
      }
    } catch (_: Exception) {}

    // Fallback based on coordinate proximity to major Islamic cities
    return@withContext getClosestIslamicCity(latitude, longitude)
  }

  private fun getClosestIslamicCity(lat: Double, lon: Double): String {
    val knownCities = listOf(
      Triple("القاهرة، مصر", 30.0444, 31.2357),
      Triple("الإسكندرية، مصر", 31.2001, 29.9187),
      Triple("مكة المكرمة، السعودية", 21.3891, 39.8579),
      Triple("المدينة المنورة، السعودية", 24.5247, 39.5692),
      Triple("الرياض، السعودية", 24.7136, 46.6753),
      Triple("القدس الشريف، فلسطين", 31.7683, 35.2137),
      Triple("دمشق، سوريا", 33.5138, 36.2765),
      Triple("عمان، الأردن", 31.9454, 35.9284),
      Triple("بغداد، العراق", 33.3152, 44.3661),
      Triple("دبي، الإمارات", 25.2048, 55.2708),
      Triple("الدوحة، قطر", 25.2854, 51.5310),
      Triple("الكويت", 29.3759, 47.9774),
      Triple("المنامة، البحرين", 26.2285, 50.5860),
      Triple("مسقط، عمان", 23.5880, 58.3829),
      Triple("صنعاء، اليمن", 15.3694, 44.1910),
      Triple("طرابلس، ليبيا", 32.8872, 13.1913),
      Triple("تونس العاصمة", 36.8065, 10.1815),
      Triple("الجزائر العاصمة", 36.7538, 3.0588),
      Triple("الرباط، المغرب", 34.0209, -6.8416),
      Triple("الخرطوم، السودان", 15.5007, 32.5599),
      Triple("إسطنبول، تركيا", 41.0082, 28.9784)
    )

    var closestName = "موقعك الحالي (GPS)"
    var minDistanceKm = Double.MAX_VALUE

    for ((name, cLat, cLon) in knownCities) {
      val d = distanceKm(lat, lon, cLat, cLon)
      if (d < minDistanceKm) {
        minDistanceKm = d
        if (d < 120.0) { // within 120 km
          closestName = name
        }
      }
    }
    return closestName
  }

  private fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = kotlin.math.sin(dLat / 2).let { it * it } +
        kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
        kotlin.math.sin(dLon / 2).let { it * it }
    val c = 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
    return r * c
  }
}
