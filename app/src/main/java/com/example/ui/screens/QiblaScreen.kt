package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qibla.QiblaState
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import kotlin.math.roundToInt

@Composable
fun QiblaScreen(
  qiblaState: QiblaState,
  modifier: Modifier = Modifier
) {
  val animatedHeading by animateFloatAsState(targetValue = qiblaState.compassHeading, label = "heading")

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    // Top Info Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "اتجاه القبلة نحو الكعبة المشرفة",
          fontSize = 17.sp,
          fontWeight = FontWeight.Bold,
          color = IslamicGreen
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "زاوية القبلة: ${qiblaState.qiblaBearing.roundToInt()}° • اتجاه البوصلة: ${animatedHeading.roundToInt()}°",
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    // Compass Visualization
    Box(
      modifier = Modifier
        .size(280.dp)
        .clip(CircleShape)
        .background(IslamicGreen.copy(alpha = 0.05f))
        .border(
          width = if (qiblaState.isAlignedWithQibla) 4.dp else 2.dp,
          color = if (qiblaState.isAlignedWithQibla) IslamicGold else IslamicGreen.copy(alpha = 0.4f),
          shape = CircleShape
        ),
      contentAlignment = Alignment.Center
    ) {
      Canvas(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.width / 2

        // Rotate whole dial according to device heading
        rotate(-animatedHeading, pivot = center) {
          // North marker (Red needle)
          val northPath = Path().apply {
            moveTo(center.x, center.y - radius * 0.85f)
            lineTo(center.x - 14f, center.y)
            lineTo(center.x + 14f, center.y)
            close()
          }
          drawPath(northPath, color = Color(0xFFD32F2F))

          // South needle
          val southPath = Path().apply {
            moveTo(center.x, center.y + radius * 0.85f)
            lineTo(center.x - 14f, center.y)
            lineTo(center.x + 14f, center.y)
            close()
          }
          drawPath(southPath, color = Color.Gray)

          // Golden Qibla Indicator Marker pointing towards Kaaba
          rotate(qiblaState.qiblaBearing, pivot = center) {
            val qiblaNeedle = Path().apply {
              moveTo(center.x, center.y - radius * 0.95f)
              lineTo(center.x - 18f, center.y - radius * 0.65f)
              lineTo(center.x + 18f, center.y - radius * 0.65f)
              close()
            }
            drawPath(qiblaNeedle, color = IslamicGold)
          }
        }

        // Center Pivot
        drawCircle(color = IslamicGreen, radius = 16f, center = center)
        drawCircle(color = Color.White, radius = 6f, center = center)
      }
    }

    // Alignment Status Badge
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(
        containerColor = if (qiblaState.isAlignedWithQibla) IslamicGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        Icon(
          imageVector = if (qiblaState.isAlignedWithQibla) Icons.Default.CheckCircle else Icons.Default.Explore,
          contentDescription = null,
          tint = if (qiblaState.isAlignedWithQibla) IslamicGreen else IslamicGold,
          modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = if (qiblaState.isAlignedWithQibla) "أنت الآن باتجاه القبلة الصحيح تماماً!" else "قم بتدوير الهاتف حتى يتطابق السهم الذهبي للأعلى",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = if (qiblaState.isAlignedWithQibla) IslamicGreen else MaterialTheme.colorScheme.onSurface
        )
      }
    }

    Spacer(modifier = Modifier.height(20.dp))
  }
}
