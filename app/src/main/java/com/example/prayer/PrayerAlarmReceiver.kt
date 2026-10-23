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
    val channelId = "prayer_adhan_channel"

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        channelId,
        "تنبيهات الأذان ومواقيت الصلاة",
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "إشعار بدخول وقت الصلاة مع صوت الأذان الشريف"
      }
      notificationManager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, channelId)
      .setSmallIcon(R.drawable.ic_launcher_foreground)
      .setContentTitle("حان الآن وقت أذان $prayerName")
      .setContentText("حي على الصلاة، حي على الفلاح - تذكير بالصلاة في وقتها")
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setAutoCancel(true)
      .build()

    notificationManager.notify(prayerName.hashCode(), notification)
  }
}
