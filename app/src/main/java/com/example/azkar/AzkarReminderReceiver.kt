package com.example.azkar

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity

class AzkarReminderReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent) {
    val type = intent.getStringExtra("REMINDER_TYPE") ?: "MORNING"
    val isMorning = type == "MORNING"

    val title = if (isMorning) "🌿 حان الآن وقت أذكار الصباح" else "🌙 حان الآن وقت أذكار المساء"
    val content = if (isMorning) {
      "ابدأ يومك بذكر الله وتوكّل عليه لتنال البركة والحفظ طوال اليوم."
    } else {
      "حصّن نفسك وأهلك بأذكار المساء واستمتع بالسكينة والطمأنينة."
    }

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channelId = "azkar_daily_channel"

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        channelId,
        "تذكيرات الأذكار اليومية",
        NotificationManager.IMPORTANCE_DEFAULT
      ).apply {
        description = "إشعارات يومية لأذكار الصباح والمساء والتحصينات"
      }
      notificationManager.createNotificationChannel(channel)
    }

    val launchIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra("OPEN_AZKAR_CATEGORY", if (isMorning) "MORNING" else "EVENING")
    }

    val pendingIntent = PendingIntent.getActivity(
      context,
      if (isMorning) 1001 else 1002,
      launchIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, channelId)
      .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
      .setContentTitle(title)
      .setContentText(content)
      .setStyle(NotificationCompat.BigTextStyle().bigText(content))
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .build()

    notificationManager.notify(if (isMorning) 1001 else 1002, notification)
  }
}
