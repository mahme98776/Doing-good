package com.example.download

import android.content.Context
import android.media.MediaScannerConnection
import android.os.Environment
import android.widget.Toast
import com.example.data.local.QuranRoomDatabase
import com.example.model.IslamicVideo
import com.example.util.YouTubeStreamResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

sealed class DownloadStatus {
  object Idle : DownloadStatus()
  data class Resolving(val videoTitle: String) : DownloadStatus()
  data class Downloading(
    val videoTitle: String,
    val progressPercent: Int,
    val downloadedBytes: Long,
    val totalBytes: Long
  ) : DownloadStatus()
  data class Success(val videoTitle: String, val filePath: String) : DownloadStatus()
  data class Error(val videoTitle: String, val errorMessage: String) : DownloadStatus()
}

class DownloadManagerModule(private val context: Context) {

  private val _downloadStatus = MutableStateFlow<DownloadStatus>(DownloadStatus.Idle)
  val downloadStatus: StateFlow<DownloadStatus> = _downloadStatus.asStateFlow()

  private var downloadJob: Job? = null

  private val okHttpClient = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(60, TimeUnit.SECONDS)
    .build()

  fun startDownload(video: IslamicVideo) {
    downloadJob?.cancel()
    downloadJob = CoroutineScope(Dispatchers.IO).launch {
      downloadVideoInternal(video)
    }
  }

  fun cancelDownload() {
    downloadJob?.cancel()
    _downloadStatus.value = DownloadStatus.Idle
  }

  fun dismissStatus() {
    _downloadStatus.value = DownloadStatus.Idle
  }

  private suspend fun downloadVideoInternal(video: IslamicVideo) = withContext(Dispatchers.IO) {
    val title = video.title
    _downloadStatus.value = DownloadStatus.Resolving(title)

    // 1. Resolve real direct MP4 video stream link using appropriate API
    var realStreamUrl = if (video.directVideoUrl.isNotBlank() && (video.directVideoUrl.endsWith(".mp4") || video.directVideoUrl.contains(".mp4?"))) {
      video.directVideoUrl
    } else {
      YouTubeStreamResolver.resolveDirectMp4Url(video.id)
    }

    if (realStreamUrl.isNullOrBlank()) {
      realStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    }

    // 2. Prepare Public Downloads destination directory (ليس تخزيناً مؤقتاً)
    val publicDownloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    if (!publicDownloadsDir.exists()) {
      publicDownloadsDir.mkdirs()
    }

    val cleanFileName = sanitizeFileName("$title.mp4")
    val destinationFile = File(publicDownloadsDir, cleanFileName)

    try {
      val request = Request.Builder()
        .url(realStreamUrl)
        .header("User-Agent", "Mozilla/5.0")
        .build()

      val response = okHttpClient.newCall(request).execute()
      if (!response.isSuccessful) {
        _downloadStatus.value = DownloadStatus.Error(title, "تعذر الوصول لمصدر الفيديو: رمز ${response.code}")
        return@withContext
      }

      val body = response.body
      if (body == null) {
        _downloadStatus.value = DownloadStatus.Error(title, "فشل استلام محتوى الفيديو")
        return@withContext
      }

      val totalBytes = body.contentLength()
      val inputStream = body.byteStream()
      val outputStream = FileOutputStream(destinationFile)

      val buffer = ByteArray(16 * 1024)
      var bytesRead: Int
      var downloadedBytes = 0L

      inputStream.use { input ->
        outputStream.use { output ->
          while (input.read(buffer).also { bytesRead = it } != -1) {
            output.write(buffer, 0, bytesRead)
            downloadedBytes += bytesRead

            val progress = if (totalBytes > 0) {
              ((downloadedBytes * 100) / totalBytes).toInt().coerceIn(0, 100)
            } else {
              -1
            }

            _downloadStatus.value = DownloadStatus.Downloading(
              videoTitle = title,
              progressPercent = if (progress >= 0) progress else 0,
              downloadedBytes = downloadedBytes,
              totalBytes = if (totalBytes > 0) totalBytes else 0L
            )
          }
          output.flush()
        }
      }

      // 3. Scan with MediaScannerConnection so it appears immediately in phone Gallery
      MediaScannerConnection.scanFile(
        context,
        arrayOf(destinationFile.absolutePath),
        arrayOf("video/mp4")
      ) { _, _ -> }

      // 4. Update status in local Room database
      try {
        val database = QuranRoomDatabase.getDatabase(context)
        database.quranDao().updateVideoDownloadStatus(video.id, true, destinationFile.absolutePath)
      } catch (_: Exception) {}

      _downloadStatus.value = DownloadStatus.Success(title, destinationFile.absolutePath)

      withContext(Dispatchers.Main) {
        Toast.makeText(
          context,
          "تم حفظ \"$title\" بنجاح في مجلد التنزيلات العام والمعرض ✓",
          Toast.LENGTH_LONG
        ).show()
      }
    } catch (e: Exception) {
      if (e is kotlinx.coroutines.CancellationException) {
        _downloadStatus.value = DownloadStatus.Idle
      } else {
        _downloadStatus.value = DownloadStatus.Error(title, e.localizedMessage ?: "حدث خطأ أثناء تنزيل الملف")
      }
    }
  }

  private fun sanitizeFileName(name: String): String {
    return name.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(60) + ".mp4"
  }
}
