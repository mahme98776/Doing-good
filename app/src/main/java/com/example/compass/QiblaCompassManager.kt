package com.example.compass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.*

data class QiblaState(
  val azimuth: Float = 0f,
  val qiblaDirection: Float = 136f, // Default for Egypt / Cairo & Minya
  val distanceKm: Double = 1240.0,
  val isAligned: Boolean = false,
  val hasSensor: Boolean = true,
  val isGpsBased: Boolean = false
)

class QiblaCompassManager(private val context: Context) : SensorEventListener {

  private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
  private val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
  private val magneticSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
  private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

  private val _state = MutableStateFlow(QiblaState())
  val state: StateFlow<QiblaState> = _state.asStateFlow()

  private val kaabaLat = 21.4225
  private val kaabaLng = 39.8262

  private val gravity = FloatArray(3)
  private val geomagnetic = FloatArray(3)
  private var hasGravity = false
  private var hasGeomagnetic = false

  fun setCoordinates(latitude: Double, longitude: Double, bearing: Float? = null) {
    val qAngle = calculateQiblaAngle(latitude, longitude)
    val dist = calculateDistanceKm(latitude, longitude, kaabaLat, kaabaLng)
    _state.value = _state.value.copy(
      qiblaDirection = qAngle.toFloat(),
      distanceKm = dist,
      isGpsBased = true
    )
    if (bearing != null && bearing > 0f) {
      updateAzimuth(bearing)
    }
  }

  fun setManualAzimuth(angle: Float) {
    updateAzimuth(angle)
  }

  fun setGpsBearing(bearing: Float) {
    updateAzimuth(bearing)
  }

  private fun updateAzimuth(degree: Float) {
    var deg = degree % 360f
    if (deg < 0) deg += 360f
    val qibla = _state.value.qiblaDirection
    val diff = abs(deg - qibla)
    val isAligned = diff < 4.5f || diff > 355.5f

    _state.value = _state.value.copy(
      azimuth = deg,
      isAligned = isAligned
    )
  }

  fun start() {
    val hasHardware = (rotationSensor != null) || (magneticSensor != null && accelerometer != null)
    _state.value = _state.value.copy(hasSensor = hasHardware)

    if (rotationSensor != null) {
      sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_UI)
    } else {
      magneticSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
      accelerometer?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }
  }

  fun stop() {
    sensorManager.unregisterListener(this)
  }

  override fun onSensorChanged(event: SensorEvent) {
    var degree = 0f

    if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
      val rotationMatrix = FloatArray(9)
      SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
      val orientation = FloatArray(3)
      SensorManager.getOrientation(rotationMatrix, orientation)
      degree = Math.toDegrees(orientation[0].toDouble()).toFloat()
      updateAzimuth(degree)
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
          degree = Math.toDegrees(orientation[0].toDouble()).toFloat()
          updateAzimuth(degree)
        }
      }
    }
  }

  override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

  private fun calculateQiblaAngle(lat: Double, lng: Double): Double {
    val phi1 = Math.toRadians(lat)
    val phi2 = Math.toRadians(kaabaLat)
    val deltaLambda = Math.toRadians(kaabaLng - lng)

    val y = sin(deltaLambda)
    val x = cos(phi1) * tan(phi2) - sin(phi1) * cos(deltaLambda)
    var qiblaRad = atan2(y, x)
    var qiblaDeg = Math.toDegrees(qiblaRad)
    if (qiblaDeg < 0) qiblaDeg += 360.0
    return qiblaDeg
  }

  private fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0 // Earth radius in km
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
  }
}
