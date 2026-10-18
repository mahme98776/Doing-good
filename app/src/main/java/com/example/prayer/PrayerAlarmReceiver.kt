package com.example.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

class PrayerAlarmReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent?) {
    val prayerName = intent?.getStringExtra("PRAYER_NAME") ?: "الصلاة"
    val isPreAlert = intent?.getBooleanExtra("IS_PRE_ALERT", false) ?: false

    showPrayerNotification(context, prayerName, isPreAlert)
  }

  private fun showPrayerNotification(context: Context, prayerName: String, isPreAlert: Boolean) {
    val channelId = "prayer_adhan_channel"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        channelId,
        "تنبيهات مواقيت الصلاة والأذان",
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "إشعارات مواقيت الصلاة والأذان الشرعي"
        enableVibration(true)
      }
      notificationManager.createNotificationChannel(channel)
    }

    val contentIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      prayerName.hashCode(),
      contentIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val title = if (isPreAlert) "اقترب موعد صلاة $prayerName" else "حان الآن موعد أذان $prayerName"
    val message = if (isPreAlert) "استعد للوضوء وأداء صلاة $prayerName" else "حيّ على الصلاة، حيّ على الفلاح"

    val notification = NotificationCompat.Builder(context, channelId)
      .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
      .setContentTitle(title)
      .setContentText(message)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .build()

    val notifId = if (isPreAlert) prayerName.hashCode() + 5000 else prayerName.hashCode()
    notificationManager.notify(notifId, notification)

    if (!isPreAlert) {
      try {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        audioManager?.let { am ->
          val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
          val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
          if (current < max / 2) {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, (max * 0.7).toInt().coerceAtLeast(1), 0)
          }
        }
        val player = MediaPlayer.create(context, R.raw.adhan_makkah).apply {
          setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ALARM)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
        }
        player.start()
        player.setOnCompletionListener { it.release() }
      } catch (_: Exception) {}
    }
  }
}
