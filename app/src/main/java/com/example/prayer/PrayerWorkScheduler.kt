package com.example.prayer

import android.content.Context
import androidx.work.*
import com.example.location.UserLocation
import com.example.model.CalculationMethod
import java.util.Calendar
import java.util.concurrent.TimeUnit

object PrayerWorkScheduler {

  private const val PREFS_NAME = "prayer_work_prefs"
  private const val KEY_ENABLED = "prayer_notifications_enabled"
  private const val KEY_PLAY_ADHAN = "play_adhan_sound"
  private const val KEY_LAT = "saved_lat"
  private const val KEY_LON = "saved_lon"
  private const val KEY_CITY = "saved_city"
  private const val KEY_METHOD = "saved_method"

  fun isNotificationsEnabled(context: Context): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getBoolean(KEY_ENABLED, true)
  }

  fun setNotificationsEnabled(context: Context, enabled: Boolean) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    if (enabled) {
      scheduleAllPrayers(context)
    } else {
      cancelAll(context)
    }
  }

  fun isPlayAdhanEnabled(context: Context): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getBoolean(KEY_PLAY_ADHAN, true)
  }

  fun setPlayAdhanEnabled(context: Context, enabled: Boolean) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putBoolean(KEY_PLAY_ADHAN, enabled).apply()
  }

  fun scheduleAllPrayers(
    context: Context,
    userLocation: UserLocation? = null,
    method: CalculationMethod? = null,
    minuteOffsets: Map<String, Int> = emptyMap()
  ) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // Save location/method if provided
    val editor = prefs.edit()
    if (userLocation != null) {
      editor.putFloat(KEY_LAT, userLocation.latitude.toFloat())
      editor.putFloat(KEY_LON, userLocation.longitude.toFloat())
      editor.putString(KEY_CITY, userLocation.cityName)
    }
    if (method != null) {
      editor.putString(KEY_METHOD, method.name)
    }
    editor.apply()

    if (!isNotificationsEnabled(context)) {
      cancelAll(context)
      return
    }

    val lat = (userLocation?.latitude?.toFloat() ?: prefs.getFloat(KEY_LAT, 30.0444f)).toDouble()
    val lon = (userLocation?.longitude?.toFloat() ?: prefs.getFloat(KEY_LON, 31.2357f)).toDouble()
    val city = userLocation?.cityName ?: prefs.getString(KEY_CITY, "القاهرة، جمهورية مصر العربية") ?: "القاهرة"
    val methodEnum = method ?: try {
      val mStr = prefs.getString(KEY_METHOD, CalculationMethod.EGYPTIAN.name)
      CalculationMethod.valueOf(mStr ?: CalculationMethod.EGYPTIAN.name)
    } catch (_: Exception) {
      CalculationMethod.EGYPTIAN
    }

    val now = System.currentTimeMillis()
    val workManager = WorkManager.getInstance(context)

    val todayCal = Calendar.getInstance()
    val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }

    val todayPrayers = PrayerTimeCalculator.calculatePrayerTimes(
      latitude = lat,
      longitude = lon,
      method = methodEnum,
      minuteOffsets = minuteOffsets,
      cityName = city,
      targetCalendar = todayCal
    )

    val tomorrowPrayers = PrayerTimeCalculator.calculatePrayerTimes(
      latitude = lat,
      longitude = lon,
      method = methodEnum,
      minuteOffsets = minuteOffsets,
      cityName = city,
      targetCalendar = tomorrowCal
    )

    val prayerKeys = listOf(
      "fajr" to ("الفجر" to Pair(todayPrayers.fajr, tomorrowPrayers.fajr)),
      "dhuhr" to ("الظهر" to Pair(todayPrayers.dhuhr, tomorrowPrayers.dhuhr)),
      "asr" to ("العصر" to Pair(todayPrayers.asr, tomorrowPrayers.asr)),
      "maghrib" to ("المغرب" to Pair(todayPrayers.maghrib, tomorrowPrayers.maghrib)),
      "isha" to ("العشاء" to Pair(todayPrayers.isha, tomorrowPrayers.isha))
    )

    for ((key, data) in prayerKeys) {
      val (arabicName, timesPair) = data
      val (todayTime, tomorrowTime) = timesPair

      val todayDelay = calculateDelayForToday(todayTime, now)
      val (scheduledTime, delayMillis) = if (todayDelay > 0) {
        Pair(todayTime, todayDelay)
      } else {
        Pair(tomorrowTime, calculateDelayForTomorrow(tomorrowTime, now))
      }

      if (delayMillis > 0) {
        val inputData = workDataOf(
          PrayerNotificationWorker.KEY_PRAYER_NAME to arabicName,
          PrayerNotificationWorker.KEY_LOCATION_NAME to city,
          PrayerNotificationWorker.KEY_PRAYER_TIME to scheduledTime
        )

        val request = OneTimeWorkRequestBuilder<PrayerNotificationWorker>()
          .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
          .setInputData(inputData)
          .addTag("prayer_notification_work")
          .addTag("prayer_$key")
          .build()

        workManager.enqueueUniqueWork(
          "prayer_work_$key",
          ExistingWorkPolicy.REPLACE,
          request
        )
      }
    }

    // Schedule Periodic Worker to refresh prayer schedules every 6 hours
    val periodicReschedule = PeriodicWorkRequestBuilder<DailyPrayerRescheduleWorker>(
      6, TimeUnit.HOURS
    ).build()

    workManager.enqueueUniquePeriodicWork(
      "daily_prayer_reschedule_work",
      ExistingPeriodicWorkPolicy.KEEP,
      periodicReschedule
    )
  }

  private fun calculateDelayForToday(timeStr: String, nowMillis: Long): Long {
    val parts = timeStr.split(":")
    if (parts.size != 2) return 0L
    val hour = parts[0].toIntOrNull() ?: return 0L
    val minute = parts[1].toIntOrNull() ?: return 0L

    val cal = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, hour)
      set(Calendar.MINUTE, minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }

    val delay = cal.timeInMillis - nowMillis
    return if (delay > 0) delay else 0L
  }

  private fun calculateDelayForTomorrow(timeStr: String, nowMillis: Long): Long {
    val parts = timeStr.split(":")
    if (parts.size != 2) return 0L
    val hour = parts[0].toIntOrNull() ?: return 0L
    val minute = parts[1].toIntOrNull() ?: return 0L

    val cal = Calendar.getInstance().apply {
      add(Calendar.DAY_OF_YEAR, 1)
      set(Calendar.HOUR_OF_DAY, hour)
      set(Calendar.MINUTE, minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }

    return cal.timeInMillis - nowMillis
  }

  fun cancelAll(context: Context) {
    val workManager = WorkManager.getInstance(context)
    workManager.cancelAllWorkByTag("prayer_notification_work")
    workManager.cancelUniqueWork("daily_prayer_reschedule_work")
  }

  fun triggerTestNotification(context: Context, prayerName: String = "الظهر") {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val city = prefs.getString(KEY_CITY, "القاهرة") ?: "القاهرة"

    val inputData = workDataOf(
      PrayerNotificationWorker.KEY_PRAYER_NAME to prayerName,
      PrayerNotificationWorker.KEY_LOCATION_NAME to city,
      PrayerNotificationWorker.KEY_PRAYER_TIME to "الآن"
    )

    val request = OneTimeWorkRequestBuilder<PrayerNotificationWorker>()
      .setInitialDelay(500, TimeUnit.MILLISECONDS)
      .setInputData(inputData)
      .addTag("prayer_notification_test")
      .build()

    WorkManager.getInstance(context).enqueue(request)
  }
}
