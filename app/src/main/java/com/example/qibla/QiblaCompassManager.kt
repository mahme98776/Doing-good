package com.example.qibla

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
  val compassHeading: Float = 0f,
  val qiblaBearing: Float = 135f, // Direction of Kaaba from user
  val isAlignedWithQibla: Boolean = false,
  val accuracy: Int = SensorManager.SENSOR_STATUS_ACCURACY_HIGH
)

class QiblaCompassManager(private val context: Context) : SensorEventListener {

  private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
  private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
  private val magnetometer = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

  private val gravity = FloatArray(3)
  private val geomagnetic = FloatArray(3)
  private var hasGravity = false
  private var hasGeomagnetic = false

  private val _state = MutableStateFlow(QiblaState())
  val state: StateFlow<QiblaState> = _state.asStateFlow()

  private var userLat: Double = 30.0444 // Default Cairo
  private var userLng: Double = 31.2357

  fun setCoordinates(lat: Double, lng: Double) {
    userLat = lat
    userLng = lng
    val qBearing = calculateQiblaDirection(lat, lng)
    _state.value = _state.value.copy(qiblaBearing = qBearing)
  }

  fun start() {
    accelerometer?.let {
      sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
    }
    magnetometer?.let {
      sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
    }
  }

  fun stop() {
    sensorManager?.unregisterListener(this)
  }

  override fun onSensorChanged(event: SensorEvent?) {
    if (event == null) return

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
        val azimuthRad = orientation[0]
        var azimuthDeg = Math.toDegrees(azimuthRad.toDouble()).toFloat()
        azimuthDeg = (azimuthDeg + 360) % 360

        val qiblaBearing = _state.value.qiblaBearing
        val angleDiff = abs(azimuthDeg - qiblaBearing)
        val isAligned = angleDiff < 3.5 || angleDiff > 356.5

        _state.value = _state.value.copy(
          compassHeading = azimuthDeg,
          isAlignedWithQibla = isAligned
        )
      }
    }
  }

  override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    _state.value = _state.value.copy(accuracy = accuracy)
  }

  // Great-circle calculation for Kaaba (21.4225° N, 39.8262° E)
  private fun calculateQiblaDirection(lat: Double, lng: Double): Float {
    val kaabaLat = Math.toRadians(21.4225)
    val kaabaLng = Math.toRadians(39.8262)
    val userLatRad = Math.toRadians(lat)
    val userLngRad = Math.toRadians(lng)

    val deltaLng = kaabaLng - userLngRad
    val y = sin(deltaLng) * cos(kaabaLat)
    val x = cos(userLatRad) * sin(kaabaLat) - sin(userLatRad) * cos(kaabaLat) * cos(deltaLng)

    val bearingRad = atan2(y, x)
    var bearingDeg = Math.toDegrees(bearingRad).toFloat()
    bearingDeg = (bearingDeg + 360) % 360
    return bearingDeg
  }
}
