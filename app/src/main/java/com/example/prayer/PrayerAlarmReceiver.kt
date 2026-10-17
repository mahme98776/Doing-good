package com.example.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity

class PrayerAlarmReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent) {
    val prayerName = intent.getStringExtra("PRAYER_NAME") ?: "الصلاة"
    val isPreAlert = intent.getBooleanExtra("IS_PRE_ALERT", false)

    val channelId = if (isPreAlert) "prayer_pre_alert_channel" else "prayer_adhan_channel"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    val title = if (isPreAlert) {
      "⏳ اقترب موعد أذان $prayerName (بقي ١٥ دقيقة)"
    } else {
      "🕌 حان الآن موعد أذان $prayerName"
    }

    val content = if (isPreAlert) {
      "استعد للوضوء وصلاة السنن، بارك الله في وقتك ورزقك الخشوع."
    } else {
      "الله أكبر الله أكبر.. حي على الصلاة، حي على الفلاح. أقم صلاتك تنل بركتك."
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channelName = if (isPreAlert) "تنبيه اقتراب الصلاة (١٥ دقيقة مسبقاً)" else "أذان وتنبيهات الصلوات الخمس"
      val importance = NotificationManager.IMPORTANCE_HIGH
      val channel = NotificationChannel(channelId, channelName, importance).apply {
        description = "تنبيهات أوقات الصلاة والأذان بدقة حسب موقعك"
        enableVibration(true)
        vibrationPattern = longArrayOf(0, 500, 200, 500)
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        setSound(
          soundUri,
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        )
      }
      notificationManager.createNotificationChannel(channel)
    }

    val launchIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra("OPEN_TAB", "PRAYER")
    }

    val pendingIntent = PendingIntent.getActivity(
      context,
      prayerName.hashCode(),
      launchIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, channelId)
      .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
      .setContentTitle(title)
      .setContentText(content)
      .setStyle(NotificationCompat.BigTextStyle().bigText(content))
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .setVibrate(longArrayOf(0, 500, 200, 500))
      .build()

    val notifId = if (isPreAlert) prayerName.hashCode() + 5000 else prayerName.hashCode()
    notificationManager.notify(notifId, notification)

    if (!isPreAlert) {
      try {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
        val wakeLock = powerManager?.newWakeLock(android.os.PowerManager.PARTIAL_WAKE_LOCK, "PrayerAlarm:AdhanWakeLock")
        wakeLock?.acquire(3 * 60 * 1000L)

        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
        val maxVol = audioManager?.getStreamMaxVolume(android.media.AudioManager.STREAM_ALARM) ?: 10
        audioManager?.setStreamVolume(android.media.AudioManager.STREAM_ALARM, (maxVol * 0.9f).toInt(), 0)

        val mp = android.media.MediaPlayer.create(context, com.example.R.raw.adhan_makkah)
        mp?.start()
        mp?.setOnCompletionListener {
          try {
            if (wakeLock?.isHeld == true) wakeLock.release()
          } catch (_: Exception) {}
          it.release()
        }
      } catch (_: Exception) {}
    }
  }
}
