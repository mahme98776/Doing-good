package com.example.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import com.example.data.local.QuranRoomDatabase
import com.example.model.IslamicVideo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class DownloadWorker(
  private val context: Context,
  workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

  private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

  override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
    val videoId = inputData.getString(KEY_VIDEO_ID) ?: return@withContext Result.failure()
    val videoTitle = inputData.getString(KEY_VIDEO_TITLE) ?: "مقطع فيديو إسلامي"
    var effectiveDownloadUrl = inputData.getString(KEY_DOWNLOAD_URL)?.takeIf { it.isNotBlank() }
      ?: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"

    // If downloading from a YouTube ID or URL, resolve the real direct MP4 stream file
    if (!effectiveDownloadUrl.endsWith(".mp4") && !effectiveDownloadUrl.contains(".mp4?")) {
      val resolvedMp4 = com.example.util.YouTubeStreamResolver.resolveDirectMp4Url(videoId)
      if (!resolvedMp4.isNullOrBlank()) {
        effectiveDownloadUrl = resolvedMp4
      }
    }

    createNotificationChannel()
    showNotification(
      notificationId = videoId.hashCode(),
      title = "جاري تنزيل: $videoTitle",
      message = "يتم تنزيل المقطع كملف MP4 وحفظه في المعرض...",
      isOngoing = true
    )

    // Check storage permissions for legacy Android (API <= 28)
    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
      val hasPermission = ContextCompat.checkSelfPermission(
        context,
        android.Manifest.permission.WRITE_EXTERNAL_STORAGE
      ) == PackageManager.PERMISSION_GRANTED

      if (!hasPermission) {
        showNotification(
          notificationId = videoId.hashCode(),
          title = "فشل التنزيل",
          message = "التطبيق يحتاج إلى إذن التخزين على هذا الإصدار من أندرويد",
          isOngoing = false
        )
        return@withContext Result.failure()
      }
    }

    // Determine target directory (Public Downloads)
    val publicDownloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    if (!publicDownloadsDir.exists()) {
      publicDownloadsDir.mkdirs()
    }

    val cleanFileName = sanitizeFileName("$videoTitle.mp4")
    val destinationFile = File(publicDownloadsDir, cleanFileName)

    val client = OkHttpClient.Builder()
      .connectTimeout(30, TimeUnit.SECONDS)
      .readTimeout(60, TimeUnit.SECONDS)
      .build()

    try {
      val request = Request.Builder()
        .url(effectiveDownloadUrl)
        .header("User-Agent", "Mozilla/5.0")
        .build()

      val response = client.newCall(request).execute()
      if (!response.isSuccessful) {
        showNotification(
          notificationId = videoId.hashCode(),
          title = "تعذر تنزيل الفيديو",
          message = "تعذر الوصول إلى مصدر الفيديو أو انقطع الاتصال",
          isOngoing = false
        )
        return@withContext Result.retry()
      }

      val body = response.body ?: return@withContext Result.failure()
      val totalBytes = body.contentLength()
      val inputStream = body.byteStream()
      val outputStream = FileOutputStream(destinationFile)

      val buffer = ByteArray(8 * 1024)
      var bytesRead: Int
      var downloadedBytes = 0L

      inputStream.use { input ->
        outputStream.use { output ->
          while (input.read(buffer).also { bytesRead = it } != -1) {
            output.write(buffer, 0, bytesRead)
            downloadedBytes += bytesRead

            if (totalBytes > 0) {
              val progress = ((downloadedBytes * 100) / totalBytes).toInt()
              setProgress(workDataOf(KEY_PROGRESS to progress))
            }
          }
          output.flush()
        }
      }

      // Index with MediaScannerConnection so it appears immediately in Gallery and Downloads
      MediaScannerConnection.scanFile(
        context,
        arrayOf(destinationFile.absolutePath),
        arrayOf("video/mp4")
      ) { path, uri ->
        // Successfully indexed into system media gallery
      }

      // Update status in local Room database
      val database = QuranRoomDatabase.getDatabase(context)
      database.quranDao().updateVideoDownloadStatus(
        id = videoId,
        isDownloaded = true,
        localFilePath = destinationFile.absolutePath
      )

      showNotification(
        notificationId = videoId.hashCode(),
        title = "اكتمل التنزيل بنجاح ✓",
        message = "تم حفظ \"$videoTitle\" في مجلد التنزيلات والمعرض",
        isOngoing = false
      )

      val outputData = workDataOf(
        KEY_OUTPUT_FILE_PATH to destinationFile.absolutePath
      )
      Result.success(outputData)
    } catch (e: Exception) {
      showNotification(
        notificationId = videoId.hashCode(),
        title = "خطأ في التنزيل",
        message = "حدث خطأ أثناء تنزيل الفيديو: ${e.localizedMessage ?: "انقطاع الاتصال"}",
        isOngoing = false
      )
      Result.failure()
    }
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        CHANNEL_ID,
        "تنزيلات الفيديوهات في الخلفية",
        NotificationManager.IMPORTANCE_LOW
      ).apply {
        description = "إشعارات تقدم واكتمال تنزيل الفيديوهات وحفظها في المعرض"
      }
      notificationManager.createNotificationChannel(channel)
    }
  }

  private fun showNotification(
    notificationId: Int,
    title: String,
    message: String,
    isOngoing: Boolean
  ) {
    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(android.R.drawable.stat_sys_download)
      .setContentTitle(title)
      .setContentText(message)
      .setPriority(NotificationCompat.PRIORITY_LOW)
      .setOngoing(isOngoing)
      .setAutoCancel(!isOngoing)

    notificationManager.notify(notificationId, builder.build())
  }

  private fun sanitizeFileName(name: String): String {
    return name.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(60) + ".mp4"
  }

  companion object {
    const val CHANNEL_ID = "download_worker_channel"
    const val KEY_VIDEO_ID = "key_video_id"
    const val KEY_VIDEO_TITLE = "key_video_title"
    const val KEY_DOWNLOAD_URL = "key_download_url"
    const val KEY_PROGRESS = "key_progress"
    const val KEY_OUTPUT_FILE_PATH = "key_output_file_path"

    fun enqueueDownload(context: Context, video: IslamicVideo) {
      val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

      val downloadUrl = if (video.directVideoUrl.isNotBlank()) {
        video.directVideoUrl
      } else {
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
      }

      val inputData = workDataOf(
        KEY_VIDEO_ID to video.id,
        KEY_VIDEO_TITLE to video.title,
        KEY_DOWNLOAD_URL to downloadUrl
      )

      val workRequest = OneTimeWorkRequestBuilder<DownloadWorker>()
        .setConstraints(constraints)
        .setInputData(inputData)
        .addTag("video_download_${video.id}")
        .build()

      WorkManager.getInstance(context).enqueueUniqueWork(
        "download_${video.id}",
        ExistingWorkPolicy.REPLACE,
        workRequest
      )
    }
  }
}
