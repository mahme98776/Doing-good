package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity

class QuranAudioService : Service() {

  companion object {
    const val CHANNEL_ID = "quran_audio_channel"
    const val NOTIFICATION_ID = 1001

    const val ACTION_START = "ACTION_START"
    const val ACTION_STOP = "ACTION_STOP"

    const val EXTRA_SURAH_NAME = "EXTRA_SURAH_NAME"
    const val EXTRA_AYAH_NUM = "EXTRA_AYAH_NUM"
    const val EXTRA_RECITER_NAME = "EXTRA_RECITER_NAME"

    fun start(context: Context, surahName: String, ayahNumber: Int, reciterName: String) {
      val intent = Intent(context, QuranAudioService::class.java).apply {
        action = ACTION_START
        putExtra(EXTRA_SURAH_NAME, surahName)
        putExtra(EXTRA_AYAH_NUM, ayahNumber)
        putExtra(EXTRA_RECITER_NAME, reciterName)
      }
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          context.startForegroundService(intent)
        } else {
          context.startService(intent)
        }
      } catch (_: Exception) {}
    }

    fun stop(context: Context) {
      val intent = Intent(context, QuranAudioService::class.java).apply {
        action = ACTION_STOP
      }
      try {
        context.startService(intent)
      } catch (_: Exception) {}
    }
  }

  override fun onCreate() {
    super.onCreate()
    createNotificationChannel()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    when (intent?.action) {
      ACTION_STOP -> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
          stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
          @Suppress("DEPRECATION")
          stopForeground(true)
        }
        stopSelf()
      }
      ACTION_START -> {
        val surahName = intent.getStringExtra(EXTRA_SURAH_NAME) ?: "سورة الفاتحة"
        val ayahNum = intent.getIntExtra(EXTRA_AYAH_NUM, 1)
        val reciterName = intent.getStringExtra(EXTRA_RECITER_NAME) ?: "القارئ"
        val notification = buildNotification(surahName, ayahNum, reciterName)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
          startForeground(NOTIFICATION_ID, notification)
        }
      }
    }
    return START_NOT_STICKY
  }

  private fun buildNotification(surahName: String, ayahNum: Int, reciterName: String): Notification {
    val pendingIntent = PendingIntent.getActivity(
      this,
      0,
      Intent(this, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
      },
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setContentTitle("تلاوة القرآن الكريم • $surahName")
      .setContentText("الآية: $ayahNum • بصوت $reciterName")
      .setSmallIcon(android.R.drawable.ic_media_play)
      .setOngoing(true)
      .setPriority(NotificationCompat.PRIORITY_LOW)
      .setContentIntent(pendingIntent)
      .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
      .build()
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        CHANNEL_ID,
        "تشغيل القرآن الكريم",
        NotificationManager.IMPORTANCE_LOW
      ).apply {
        description = "إشعار تشغيل تلاوة القرآن الكريم في الخلفية"
        setShowBadge(false)
      }
      val manager = getSystemService(NotificationManager::class.java)
      manager?.createNotificationChannel(channel)
    }
  }

  override fun onBind(intent: Intent?): IBinder? = null
}
