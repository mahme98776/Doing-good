package com.example.prayer

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.location.LocationService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DailyPrayerRescheduleWorker(
  private val context: Context,
  workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

  override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
    val prefs = context.getSharedPreferences("prayer_work_prefs", Context.MODE_PRIVATE)
    val enabled = prefs.getBoolean("prayer_notifications_enabled", true)
    if (enabled) {
      val locationService = LocationService(context)
      if (locationService.hasLocationPermission()) {
        locationService.requestCurrentCoordinates { userLocation ->
          PrayerWorkScheduler.scheduleAllPrayers(context, userLocation)
        }
      } else {
        PrayerWorkScheduler.scheduleAllPrayers(context)
      }
    }
    Result.success()
  }
}
