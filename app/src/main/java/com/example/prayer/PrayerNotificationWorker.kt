package com.example.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.net.Uri
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.audio.AdhanPlayerManager
import java.io.File
import java.io.FileOutputStream

class PrayerNotificationWorker(
  private val context: Context,
  workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

  companion object {
    private const val TAG = "PrayerNotificationWorker"
    const val KEY_PRAYER_NAME = "key_prayer_name"
    const val KEY_LOCATION_NAME = "key_location_name"
    const val KEY_PRAYER_TIME = "key_prayer_time"
    const val CHANNEL_ID = "prayer_adhan_audio_v2"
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

    val adhanSoundUri = android.net.Uri.parse("android.resource://" + context.packageName + "/" + R.raw.adhan_makkah)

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
      .setSound(adhanSoundUri)
      .setVibrate(longArrayOf(0, 800, 400, 800))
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

    // Trigger automatic adhan audio playback upon entering prayer time with verified Media3 ExoPlayer
    try {
      val prefs = context.getSharedPreferences("prayer_work_prefs", Context.MODE_PRIVATE)
      val playAdhanSound = prefs.getBoolean("play_adhan_sound", true)
      if (playAdhanSound) {
        playBackgroundAdhanWithMedia3(prayerName)
      } else {
        Log.d(TAG, "Adhan sound playback is disabled in preferences.")
      }
    } catch (e: Exception) {
      Log.e(TAG, "Failed reading adhan preferences: ${e.message}", e)
    }

    // Automatically refresh and schedule the upcoming prayers for the next days
    try {
      PrayerWorkScheduler.scheduleAllPrayers(context)
    } catch (_: Exception) {}

    return Result.success()
  }

  /**
   * Media3 ExoPlayer verification and background audio playback:
   * Retrieves audio reliably from local storage / cache / assets,
   * configures audio attributes with ALARM usage, and attaches comprehensive
   * state and error listeners for debugging background execution.
   */
  private fun playBackgroundAdhanWithMedia3(prayerName: String) {
    try {
      Log.d(TAG, "Verifying Media3 Player implementation in WorkManager task for: $prayerName")

      // 1. Ensure audio file is cached locally on device storage for instant offline retrieval
      val audioCacheFile = File(context.cacheDir, "adhan_makkah.mp3")
      if (!audioCacheFile.exists() || audioCacheFile.length() == 0L) {
        try {
          context.resources.openRawResource(R.raw.adhan_makkah).use { input ->
            FileOutputStream(audioCacheFile).use { output ->
              input.copyTo(output)
            }
          }
          Log.d(TAG, "Audio file cached successfully at: ${audioCacheFile.absolutePath} (size: ${audioCacheFile.length()} bytes)")
        } catch (fileEx: Exception) {
          Log.e(TAG, "Error caching raw audio resource to local storage: ${fileEx.message}", fileEx)
        }
      } else {
        Log.d(TAG, "Audio file retrieved from local cache: ${audioCacheFile.absolutePath} (size: ${audioCacheFile.length()} bytes)")
      }

      val mediaUri = if (audioCacheFile.exists() && audioCacheFile.length() > 0L) {
        Uri.fromFile(audioCacheFile)
      } else {
        Uri.parse("android.resource://${context.packageName}/${R.raw.adhan_makkah}")
      }

      val mediaItem = MediaItem.fromUri(mediaUri)

      val media3AudioAttributes = androidx.media3.common.AudioAttributes.Builder()
        .setUsage(C.USAGE_ALARM)
        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
        .build()

      val player = ExoPlayer.Builder(context).build().apply {
        setAudioAttributes(media3AudioAttributes, /* handleAudioFocus= */ true)
        setMediaItem(mediaItem)
        addListener(object : Player.Listener {
          override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
              Player.STATE_IDLE -> Log.d(TAG, "Media3 Player State: STATE_IDLE")
              Player.STATE_BUFFERING -> Log.d(TAG, "Media3 Player State: STATE_BUFFERING")
              Player.STATE_READY -> Log.d(TAG, "Media3 Player State: STATE_READY - playing: $isPlaying, duration: $duration ms")
              Player.STATE_ENDED -> {
                Log.d(TAG, "Media3 Player State: STATE_ENDED - background playback completed successfully")
                try {
                  release()
                } catch (_: Exception) {}
              }
            }
          }

          override fun onPlayerError(error: PlaybackException) {
            Log.e(TAG, "Media3 Player error during background execution: ${error.errorCodeName} (Code: ${error.errorCode}) - ${error.message}", error)
          }
        })
        prepare()
        play()
      }
      Log.d(TAG, "Media3 ExoPlayer successfully initialized and playback started for $prayerName")
    } catch (e: Exception) {
      Log.e(TAG, "Fatal exception initializing Media3 Player in WorkManager task: ${e.message}", e)
    }
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      try {
        notificationManager.deleteNotificationChannel("prayer_adhan_channel")
      } catch (_: Exception) {}

      val adhanSoundUri = android.net.Uri.parse("android.resource://" + context.packageName + "/" + R.raw.adhan_makkah)
      val audioAttributes = android.media.AudioAttributes.Builder()
        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
        .build()

      val channel = NotificationChannel(
        CHANNEL_ID,
        CHANNEL_NAME,
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "تنبيهات دخول وقت الصلاة الشريفة بدقة مع صوت الأذان الشريف"
        setSound(adhanSoundUri, audioAttributes)
        enableVibration(true)
        vibrationPattern = longArrayOf(0, 800, 400, 800)
        lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
      }
      notificationManager.createNotificationChannel(channel)
    }
  }
}
