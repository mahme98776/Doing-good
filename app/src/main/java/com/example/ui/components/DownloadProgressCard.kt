package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.download.DownloadStatus
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen

@Composable
fun DownloadProgressCard(
  status: DownloadStatus,
  onCancel: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier
) {
  AnimatedVisibility(
    visible = status !is DownloadStatus.Idle,
    enter = fadeIn() + slideInVertically(),
    exit = fadeOut() + slideOutVertically(),
    modifier = modifier
  ) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f)
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        when (status) {
          is DownloadStatus.Resolving -> {
            CircularProgressIndicator(
              modifier = Modifier.size(40.dp),
              color = IslamicGreen,
              strokeWidth = 3.dp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "جاري جلب رابط الفيديو الفعلي...",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = status.videoTitle,
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            IconButton(onClick = onCancel) {
              Icon(Icons.Default.Close, contentDescription = "إلغاء", tint = Color.Gray)
            }
          }

          is DownloadStatus.Downloading -> {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.size(48.dp)
            ) {
              CircularProgressIndicator(
                progress = { status.progressPercent / 100f },
                modifier = Modifier.size(48.dp),
                color = IslamicGreen,
                trackColor = IslamicGreen.copy(alpha = 0.2f),
                strokeWidth = 4.dp
              )
              Text(
                text = "${status.progressPercent}%",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "جاري التنزيل إلى مجلد التنزيلات العام...",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = status.videoTitle,
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              if (status.totalBytes > 0) {
                val downloadedMb = String.format("%.1f", status.downloadedBytes / (1024f * 1024f))
                val totalMb = String.format("%.1f", status.totalBytes / (1024f * 1024f))
                Text(
                  text = "$downloadedMb ميجابايت من $totalMb ميجابايت",
                  fontSize = 10.sp,
                  color = IslamicGold,
                  fontWeight = FontWeight.Medium
                )
              }
            }

            IconButton(onClick = onCancel) {
              Icon(Icons.Default.Close, contentDescription = "إلغاء", tint = Color.Gray)
            }
          }

          is DownloadStatus.Success -> {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFF2E7D32)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
              )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "تم التنزيل وحُفظ في المعرض والتنزيلات ✓",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
              )
              Text(
                text = status.videoTitle,
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            TextButton(onClick = onDismiss) {
              Text("تم", fontWeight = FontWeight.Bold, color = IslamicGreen)
            }
          }

          is DownloadStatus.Error -> {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.error),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Error,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
              )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "فشل التنزيل",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
              )
              Text(
                text = status.errorMessage,
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
            }

            TextButton(onClick = onDismiss) {
              Text("إغلاق", color = Color.Gray)
            }
          }

          DownloadStatus.Idle -> {}
        }
      }
    }
  }
}
