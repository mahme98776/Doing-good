package com.example.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.audio.AdhanPlayerManager

class PrayerAlarmReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val prayerName = intent.getStringExtra("PRAYER_NAME") ?: "الصلاة"

    val adhanPlayer = AdhanPlayerManager(context)
    adhanPlayer.playAdhan(prayerName)

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channelId = "prayer_adhan_audio_v2"
    val adhanSoundUri = android.net.Uri.parse("android.resource://" + context.packageName + "/" + R.raw.adhan_makkah)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val audioAttributes = android.media.AudioAttributes.Builder()
        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
        .build()

      val channel = NotificationChannel(
        channelId,
        "مواقيت الصلاة والأذان",
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "إشعار بدخول وقت الصلاة مع صوت الأذان الشريف"
        setSound(adhanSoundUri, audioAttributes)
        enableVibration(true)
        vibrationPattern = longArrayOf(0, 800, 400, 800)
        lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
      }
      notificationManager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, channelId)
      .setSmallIcon(R.drawable.ic_launcher_foreground)
      .setContentTitle("🕌 حان الآن وقت أذان $prayerName")
      .setContentText("حي على الصلاة، حي على الفلاح • تقبل الله طاعتكم")
      .setPriority(NotificationCompat.PRIORITY_MAX)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
      .setSound(adhanSoundUri)
      .setVibrate(longArrayOf(0, 800, 400, 800))
      .setAutoCancel(true)
      .build()

    notificationManager.notify(prayerName.hashCode(), notification)
  }
}
