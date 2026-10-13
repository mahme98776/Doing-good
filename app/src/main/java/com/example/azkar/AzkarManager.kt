package com.example.azkar

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

class AzkarManager(private val context: Context) {

  private val prefs = context.getSharedPreferences("azkar_prefs", Context.MODE_PRIVATE)

  private val _selectedCategory = MutableStateFlow(AzkarCategory.MORNING)
  val selectedCategory: StateFlow<AzkarCategory> = _selectedCategory.asStateFlow()

  private val _azkarItems = MutableStateFlow<List<AzkarItem>>(loadCategoryItems(AzkarCategory.MORNING))
  val azkarItems: StateFlow<List<AzkarItem>> = _azkarItems.asStateFlow()

  private val _reminderSettings = MutableStateFlow(loadReminderSettings())
  val reminderSettings: StateFlow<AzkarReminderSettings> = _reminderSettings.asStateFlow()

  private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
    vibratorManager?.defaultVibrator
  } else {
    @Suppress("DEPRECATION")
    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
  }

  fun selectCategory(category: AzkarCategory) {
    _selectedCategory.value = category
    _azkarItems.value = loadCategoryItems(category)
  }

  fun incrementCount(item: AzkarItem) {
    val currentSaved = getSavedCount(item.id)
    val nextCount = currentSaved + 1

    saveCount(item.id, nextCount)

    // Haptic feedback
    if (nextCount >= item.countTarget) {
      vibrateCompletion()
    } else {
      vibrateTick()
    }

    // Refresh state
    _azkarItems.value = loadCategoryItems(_selectedCategory.value)
  }

  fun resetCategoryCounts(category: AzkarCategory) {
    val items = getItemsForCategory(category)
    val editor = prefs.edit()
    items.forEach { editor.remove("count_${it.id}") }
    editor.apply()
    _azkarItems.value = loadCategoryItems(category)
  }

  fun updateReminderSettings(settings: AzkarReminderSettings) {
    _reminderSettings.value = settings
    prefs.edit()
      .putBoolean("rem_morning_enabled", settings.morningEnabled)
      .putInt("rem_morning_hour", settings.morningHour)
      .putInt("rem_morning_min", settings.morningMinute)
      .putBoolean("rem_evening_enabled", settings.eveningEnabled)
      .putInt("rem_evening_hour", settings.eveningHour)
      .putInt("rem_evening_min", settings.eveningMinute)
      .apply()

    scheduleReminders(settings)
  }

  fun scheduleReminders(settings: AzkarReminderSettings) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

    // Morning Reminder
    val morningIntent = Intent(context, AzkarReminderReceiver::class.java).apply {
      putExtra("REMINDER_TYPE", "MORNING")
    }
    val morningPendingIntent = PendingIntent.getBroadcast(
      context,
      2001,
      morningIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    if (settings.morningEnabled) {
      val cal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, settings.morningHour)
        set(Calendar.MINUTE, settings.morningMinute)
        set(Calendar.SECOND, 0)
        if (before(Calendar.getInstance())) {
          add(Calendar.DAY_OF_YEAR, 1)
        }
      }
      try {
        alarmManager.setInexactRepeating(
          AlarmManager.RTC_WAKEUP,
          cal.timeInMillis,
          AlarmManager.INTERVAL_DAY,
          morningPendingIntent
        )
      } catch (_: Exception) {}
    } else {
      alarmManager.cancel(morningPendingIntent)
    }

    // Evening Reminder
    val eveningIntent = Intent(context, AzkarReminderReceiver::class.java).apply {
      putExtra("REMINDER_TYPE", "EVENING")
    }
    val eveningPendingIntent = PendingIntent.getBroadcast(
      context,
      2002,
      eveningIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    if (settings.eveningEnabled) {
      val cal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, settings.eveningHour)
        set(Calendar.MINUTE, settings.eveningMinute)
        set(Calendar.SECOND, 0)
        if (before(Calendar.getInstance())) {
          add(Calendar.DAY_OF_YEAR, 1)
        }
      }
      try {
        alarmManager.setInexactRepeating(
          AlarmManager.RTC_WAKEUP,
          cal.timeInMillis,
          AlarmManager.INTERVAL_DAY,
          eveningPendingIntent
        )
      } catch (_: Exception) {}
    } else {
      alarmManager.cancel(eveningPendingIntent)
    }
  }

  private fun loadCategoryItems(category: AzkarCategory): List<AzkarItem> {
    return getItemsForCategory(category).map {
      it.copy(currentCount = getSavedCount(it.id))
    }
  }

  private fun getItemsForCategory(category: AzkarCategory): List<AzkarItem> {
    return when (category) {
      AzkarCategory.MORNING -> AzkarRepository.morningAzkar
      AzkarCategory.EVENING -> AzkarRepository.eveningAzkar
      AzkarCategory.POST_PRAYER -> AzkarRepository.postPrayerAzkar
      AzkarCategory.SLEEP -> AzkarRepository.sleepAzkar
      AzkarCategory.TASBIH -> AzkarRepository.postPrayerAzkar.filter { it.countTarget > 1 }
    }
  }

  private fun getSavedCount(id: Int): Int {
    return prefs.getInt("count_$id", 0)
  }

  private fun saveCount(id: Int, count: Int) {
    prefs.edit().putInt("count_$id", count).apply()
  }

  private fun loadReminderSettings(): AzkarReminderSettings {
    return AzkarReminderSettings(
      morningEnabled = prefs.getBoolean("rem_morning_enabled", true),
      morningHour = prefs.getInt("rem_morning_hour", 6),
      morningMinute = prefs.getInt("rem_morning_min", 30),
      eveningEnabled = prefs.getBoolean("rem_evening_enabled", true),
      eveningHour = prefs.getInt("rem_evening_hour", 17),
      eveningMinute = prefs.getInt("rem_evening_min", 30)
    )
  }

  private fun vibrateTick() {
    vibrator?.let {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        it.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        @Suppress("DEPRECATION")
        it.vibrate(25)
      }
    }
  }

  private fun vibrateCompletion() {
    vibrator?.let {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val pattern = longArrayOf(0, 70, 50, 100)
        it.vibrate(VibrationEffect.createWaveform(pattern, -1))
      } else {
        @Suppress("DEPRECATION")
        it.vibrate(150)
      }
    }
  }
}
