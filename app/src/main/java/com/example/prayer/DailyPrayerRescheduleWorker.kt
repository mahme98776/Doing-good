package com.example.prayer

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class DailyPrayerRescheduleWorker(
  private val context: Context,
  workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

  override suspend fun doWork(): Result {
    val prefs = context.getSharedPreferences("prayer_work_prefs", Context.MODE_PRIVATE)
    val enabled = prefs.getBoolean("prayer_notifications_enabled", true)
    if (enabled) {
      PrayerWorkScheduler.scheduleAllPrayers(context)
    }
    return Result.success()
  }
}
