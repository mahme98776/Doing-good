package com.example.prayer

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.location.LocationService
import com.example.location.UserLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

class DailyPrayerRescheduleWorker(
  private val context: Context,
  workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

  override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
    val prefs = context.getSharedPreferences("prayer_work_prefs", Context.MODE_PRIVATE)
    val enabled = prefs.getBoolean("prayer_notifications_enabled", true)
    if (enabled) {
      val locationService = LocationService(context)
      val userLocation = if (locationService.hasLocationPermission()) {
        try {
          suspendCancellableCoroutine<UserLocation> { cont ->
            locationService.requestCurrentCoordinates { loc ->
              if (cont.isActive) cont.resume(loc)
            }
          }
        } catch (_: Exception) {
          null
        }
      } else null

      PrayerWorkScheduler.scheduleAllPrayers(context, userLocation)
    }
    Result.success()
  }
}
