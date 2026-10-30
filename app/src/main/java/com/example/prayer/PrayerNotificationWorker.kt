package com.example.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.audio.AdhanPlayerManager

class PrayerNotificationWorker(
  private val context: Context,
  workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

  companion object {
    const val KEY_PRAYER_NAME = "key_prayer_name"
    const val KEY_LOCATION_NAME = "key_location_name"
    const val KEY_PRAYER_TIME = "key_prayer_time"
    const val CHANNEL_ID = "prayer_adhan_channel"
    const val CHANNEL_NAME = "مواقيت الصلاة والأذان"
  }

  override suspend fun doWork(): Result {
    val prayerName = inputData.getString(KEY_PRAYER_NAME) ?: "الصلاة"
    val locationName = inputData.getString(KEY_LOCATION_NAME) ?: "موقعك الحالي"
    val prayerTime = inputData.getString(KEY_PRAYER_TIME) ?: ""

    // Check notification permission on Android 13+
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
      ) {
        return Result.success()
      }
    }

    createNotificationChannel()

    // Intent to open app when notification is clicked
    val intent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra("OPEN_TAB", "PRAYERS")
    }

    val pendingIntent = PendingIntent.getActivity(
      context,
      prayerName.hashCode(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
    )

    val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_launcher_foreground)
      .setContentTitle("🕌 حان الآن موعد أذان $prayerName")
      .setContentText("حي على الصلاة، حي على الفلاح • $locationName")
      .setStyle(
        NotificationCompat.BigTextStyle().bigText(
          "﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا﴾\n" +
              "حان الآن وقت أذان $prayerName" +
              (if (prayerTime.isNotBlank()) " في تمام الساعة $prayerTime" else "") +
              " بحسب توقيت $locationName. تقبل الله طاعتكم."
        )
      )
      .setPriority(NotificationCompat.PRIORITY_MAX)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
      .setSound(defaultSoundUri)
      .setVibrate(longArrayOf(0, 500, 250, 500))
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .addAction(
        R.drawable.ic_launcher_foreground,
        "فتح المصحف والمواقيت",
        pendingIntent
      )
      .build()

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    notificationManager.notify(prayerName.hashCode(), notification)

    // Trigger automatic adhan audio playback upon entering prayer time
    try {
      val prefs = context.getSharedPreferences("prayer_work_prefs", Context.MODE_PRIVATE)
      val playAdhanSound = prefs.getBoolean("play_adhan_sound", true)
      if (playAdhanSound) {
        val adhanPlayer = AdhanPlayerManager(context)
        adhanPlayer.playAdhan(prayerName)
      }
    } catch (_: Exception) {}

    // Automatically refresh and schedule the upcoming prayers for the next days
    try {
      PrayerWorkScheduler.scheduleAllPrayers(context)
    } catch (_: Exception) {}

    return Result.success()
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val channel = NotificationChannel(
        CHANNEL_ID,
        CHANNEL_NAME,
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "تنبيهات دخول وقت الصلاة الشريفة بدقة مع التذكير والذكر"
        enableVibration(true)
        vibrationPattern = longArrayOf(0, 500, 250, 500)
        lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
      }
      notificationManager.createNotificationChannel(channel)
    }
  }
}
