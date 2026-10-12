package com.example.qibla

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.QuranRepository
import com.example.model.CityLocation
import com.example.model.QiblaFavorite
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.*

data class QiblaState(
  val azimuthDegrees: Float = 0f,
  val qiblaBearingDegrees: Float = 135f,
  val relativeAngleDegrees: Float = 0f,
  val isFacingQibla: Boolean = false,
  val distanceToKaabaKm: Int = 1200,
  val currentCityName: String = "القاهرة",
  val latitude: Double = 30.0444,
  val longitude: Double = 31.2357
)

class QiblaManager(private val context: Context) : SensorEventListener {

  private val prefs = context.getSharedPreferences("qibla_prefs", Context.MODE_PRIVATE)

  private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
  private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
    vibratorManager?.defaultVibrator
  } else {
    @Suppress("DEPRECATION")
    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
  }

  private val _qiblaState = MutableStateFlow(QiblaState())
  val qiblaState: StateFlow<QiblaState> = _qiblaState.asStateFlow()

  private val _favoriteLocations = MutableStateFlow<List<QiblaFavorite>>(loadFavorites())
  val favoriteLocations: StateFlow<List<QiblaFavorite>> = _favoriteLocations.asStateFlow()

  private var rotationSensor: Sensor? = null
  private var accelerometer: Sensor? = null
  private var magnetometer: Sensor? = null

  private val gravity = FloatArray(3)
  private val geomagnetic = FloatArray(3)
  private var hasGravity = false
  private var hasGeomagnetic = false

  private var lastVibrateTime = 0L

  companion object {
    const val KAABA_LAT = 21.422487
    const val KAABA_LON = 39.826206
  }

  init {
    rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    if (rotationSensor == null) {
      accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
      magnetometer = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    }
    // Default to first popular city (Cairo or Makkah)
    val defaultCity = QuranRepository.popularCities.firstOrNull { it.nameArabic == "القاهرة" }
      ?: QuranRepository.popularCities[0]
    updateLocation(defaultCity.latitude, defaultCity.longitude, defaultCity.nameArabic)
  }

  fun startListening() {
    rotationSensor?.let {
      sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
    } ?: run {
      accelerometer?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
      magnetometer?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }
  }

  fun stopListening() {
    sensorManager?.unregisterListener(this)
  }

  fun updateLocation(lat: Double, lon: Double, cityName: String) {
    val bearing = calculateQiblaBearing(lat, lon)
    val distance = calculateDistanceKm(lat, lon, KAABA_LAT, KAABA_LON)
    val current = _qiblaState.value
    val relative = normalizeDegrees(bearing - current.azimuthDegrees)
    val isFacing = abs(relative) <= 4f || abs(relative - 360f) <= 4f

    _qiblaState.value = current.copy(
      qiblaBearingDegrees = bearing,
      distanceToKaabaKm = distance,
      currentCityName = cityName,
      latitude = lat,
      longitude = lon,
      relativeAngleDegrees = relative,
      isFacingQibla = isFacing
    )
  }

  fun selectCity(city: CityLocation) {
    updateLocation(city.latitude, city.longitude, city.nameArabic)
  }

  override fun onSensorChanged(event: SensorEvent?) {
    if (event == null) return

    var azimuth = 0f

    if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
      val rotationMatrix = FloatArray(9)
      SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
      val orientation = FloatArray(3)
      SensorManager.getOrientation(rotationMatrix, orientation)
      azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
      azimuth = (azimuth + 360f) % 360f
    } else {
      if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
        System.arraycopy(event.values, 0, gravity, 0, 3)
        hasGravity = true
      } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
        hasGeomagnetic = true
      }

      if (hasGravity && hasGeomagnetic) {
        val r = FloatArray(9)
        val i = FloatArray(9)
        if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
          val orientation = FloatArray(3)
          SensorManager.getOrientation(r, orientation)
          azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
          azimuth = (azimuth + 360f) % 360f
        }
      }
    }

    val current = _qiblaState.value
    // Exponential smoothing for steady needle
    val smoothedAzimuth = smoothAzimuth(current.azimuthDegrees, azimuth)
    val relative = normalizeDegrees(current.qiblaBearingDegrees - smoothedAzimuth)
    val isFacing = abs(relative) <= 4f || abs(relative - 360f) <= 4f

    if (isFacing && !current.isFacingQibla) {
      val now = System.currentTimeMillis()
      if (now - lastVibrateTime > 2000L) {
        lastVibrateTime = now
        vibrateAlignment()
      }
    }

    _qiblaState.value = current.copy(
      azimuthDegrees = smoothedAzimuth,
      relativeAngleDegrees = relative,
      isFacingQibla = isFacing
    )
  }

  override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

  private fun smoothAzimuth(oldVal: Float, newVal: Float): Float {
    var diff = newVal - oldVal
    while (diff < -180f) diff += 360f
    while (diff > 180f) diff -= 360f
    return (oldVal + 0.15f * diff + 360f) % 360f
  }

  private fun normalizeDegrees(deg: Float): Float {
    var d = deg % 360f
    if (d < 0f) d += 360f
    return d
  }

  private fun vibrateAlignment() {
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator?.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        @Suppress("DEPRECATION")
        vibrator?.vibrate(120)
      }
    } catch (_: Exception) {}
  }

  // Calculate Great Circle Qibla bearing from (lat, lon) to Kaaba
  private fun calculateQiblaBearing(lat: Double, lon: Double): Float {
    val phi1 = Math.toRadians(lat)
    val phi2 = Math.toRadians(KAABA_LAT)
    val deltaLambda = Math.toRadians(KAABA_LON - lon)

    val y = sin(deltaLambda) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
    var bearing = Math.toDegrees(atan2(y, x))
    bearing = (bearing + 360.0) % 360.0
    return bearing.toFloat()
  }

  // Calculate distance on Earth sphere
  private fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
    val r = 6371.0 // Earth radius in km
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return (r * c).roundToInt()
  }

  private fun loadFavorites(): List<QiblaFavorite> {
    val defaultList = listOf(
      QiblaFavorite("home", "المنزل", 30.0444, 31.2357, "القاهرة"),
      QiblaFavorite("work", "العمل", 30.0500, 31.2400, "القاهرة"),
      QiblaFavorite("makkah", "المسجد الحرام", 21.422487, 39.826206, "مكة المكرمة"),
      QiblaFavorite("madinah", "المسجد النبوي", 24.4672, 39.6112, "المدينة المنورة")
    )
    val saved = prefs.getString("favorites_json", null)
    if (saved.isNullOrEmpty()) return defaultList
    try {
      val parts = saved.split(";;;")
      val list = mutableListOf<QiblaFavorite>()
      for (part in parts) {
        val fields = part.split(":::")
        if (fields.size >= 5) {
          list.add(QiblaFavorite(fields[0], fields[1], fields[2].toDouble(), fields[3].toDouble(), fields[4]))
        }
      }
      return if (list.isNotEmpty()) list else defaultList
    } catch (_: Exception) {
      return defaultList
    }
  }

  private fun saveFavoritesToPrefs(list: List<QiblaFavorite>) {
    try {
      val sb = StringBuilder()
      for ((index, fav) in list.withIndex()) {
        if (index > 0) sb.append(";;;")
        sb.append("${fav.id}:::${fav.name}:::${fav.latitude}:::${fav.longitude}:::${fav.cityName}")
      }
      prefs.edit().putString("favorites_json", sb.toString()).apply()
    } catch (_: Exception) {}
  }

  fun addFavorite(name: String, lat: Double, lon: Double, cityName: String) {
    val newFav = QiblaFavorite(
      id = System.currentTimeMillis().toString(),
      name = name,
      latitude = lat,
      longitude = lon,
      cityName = cityName
    )
    val updated = _favoriteLocations.value + newFav
    _favoriteLocations.value = updated
    saveFavoritesToPrefs(updated)
  }

  fun removeFavorite(id: String) {
    val updated = _favoriteLocations.value.filter { it.id != id }
    _favoriteLocations.value = updated
    saveFavoritesToPrefs(updated)
  }
}
