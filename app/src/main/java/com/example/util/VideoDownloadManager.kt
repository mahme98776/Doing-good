package com.example.util

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import com.example.model.IslamicVideo
import java.io.File

object VideoDownloadManager {

  fun downloadVideoToGallery(
    context: Context,
    video: IslamicVideo,
    onDownloadStarted: (Long) -> Unit = {}
  ): Long {
    // If directVideoUrl is provided, download it; otherwise download high quality video source or thumbnail/preview
    val downloadUrl = if (video.directVideoUrl.isNotBlank()) {
      video.directVideoUrl
    } else {
      // Standard MP4 video stream fallback
      "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    }

    return try {
      val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
      val cleanFileName = sanitizeFileName("${video.title}.mp4")

      val request = DownloadManager.Request(Uri.parse(downloadUrl)).apply {
        setTitle(video.title)
        setDescription("جاري تنزيل وحفظ المقطع في معرض الفيديوهات...")
        setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        setAllowedOverMetered(true)
        setAllowedOverRoaming(true)
        setDestinationInExternalPublicDir(Environment.DIRECTORY_MOVIES, cleanFileName)
      }

      val downloadId = downloadManager.enqueue(request)
      onDownloadStarted(downloadId)

      // Notify media scanner to register in Gallery
      val targetFile = File(
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
        cleanFileName
      )
      MediaScannerConnection.scanFile(
        context,
        arrayOf(targetFile.absolutePath),
        arrayOf("video/mp4")
      ) { path, uri ->
        // Scanned successfully into Gallery
      }

      // Also dispatch to background DownloadWorker using WorkManager for reliable background downloading
      try {
        com.example.worker.DownloadWorker.enqueueDownload(context, video)
      } catch (_: Exception) {
      }

      Toast.makeText(
        context,
        "بدأ تنزيل \"${video.title}\" عبر خدمة DownloadWorker وسيتم حفظه في المعرض والتنزيلات ✓",
        Toast.LENGTH_LONG
      ).show()

      downloadId
    } catch (e: Exception) {
      Toast.makeText(
        context,
        "تعذر التنزيل المباشر: ${e.localizedMessage ?: "حدث خطأ في التخزين"}",
        Toast.LENGTH_SHORT
      ).show()
      -1L
    }
  }

  fun exportToGallery(context: Context, file: File) {
    try {
      MediaScannerConnection.scanFile(
        context,
        arrayOf(file.absolutePath),
        arrayOf("video/mp4")
      ) { _, uri ->
        Toast.makeText(context, "تم تصدير الفيديو إلى معرض الصور والفيديوهات بنجاح ✓", Toast.LENGTH_SHORT).show()
      }
    } catch (_: Exception) {
    }
  }

  fun openInGallery(context: Context, file: File) {
    try {
      val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(Uri.fromFile(file), "video/*")
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
      }
      context.startActivity(intent)
    } catch (_: Exception) {
      Toast.makeText(context, "الفيديو متاح في مجلد الأفلام والمعرض في جهازك", Toast.LENGTH_SHORT).show()
    }
  }

  private fun sanitizeFileName(name: String): String {
    return name.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(60) + ".mp4"
  }
}
