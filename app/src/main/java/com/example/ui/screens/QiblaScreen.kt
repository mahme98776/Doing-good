package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.compass.QiblaState
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
  qiblaState: QiblaState,
  modifier: Modifier = Modifier
) {
  val animatedAzimuth by animateFloatAsState(
    targetValue = -qiblaState.azimuth,
    animationSpec = tween(durationMillis = 200),
    label = "compass_rotation"
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    // 1. Top Status Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(
        containerColor = if (qiblaState.isAligned) IslamicGreen.copy(alpha = 0.15f)
        else MaterialTheme.colorScheme.surface
      )
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = if (qiblaState.isAligned) Icons.Default.CheckCircle else Icons.Default.Explore,
          contentDescription = null,
          tint = if (qiblaState.isAligned) IslamicGreen else IslamicGold,
          modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = if (qiblaState.isAligned) "أنت تواجه القبلة المشرفة الآن تماماً ✓" else "قم بتدوير الهاتف باتجاه الكعبة المشرفة",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = if (qiblaState.isAligned) IslamicGreen else MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "زاوية القبلة: ${qiblaState.qiblaDirection.roundToInt()}° • البعد عن مكة: ${qiblaState.distanceKm.roundToInt()} كم",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    // 2. Interactive Kaaba Compass Dial
    Box(
      modifier = Modifier
        .size(300.dp)
        .testTag("qibla_compass_dial"),
      contentAlignment = Alignment.Center
    ) {
      // Rotating Compass Dial
      Box(
        modifier = Modifier
          .fillMaxSize()
          .rotate(animatedAzimuth)
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val center = Offset(size.width / 2, size.height / 2)
          val radius = size.minDimension / 2 - 12.dp.toPx()

          // Dial Outer Ring
          drawCircle(
            color = Color(0xFFE0E0E0),
            radius = radius,
            center = center,
            style = Stroke(width = 3.dp.toPx())
          )

          // Compass ticks (every 30 degrees)
          for (deg in 0 until 360 step 30) {
            val rad = Math.toRadians((deg - 90).toDouble())
            val startR = if (deg % 90 == 0) radius - 16.dp.toPx() else radius - 8.dp.toPx()
            val start = Offset(center.x + startR * cos(rad).toFloat(), center.y + startR * sin(rad).toFloat())
            val end = Offset(center.x + radius * cos(rad).toFloat(), center.y + radius * sin(rad).toFloat())
            drawLine(
              color = if (deg == 0) Color.Red else Color.Gray,
              start = start,
              end = end,
              strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx()
            )
          }

          // Qibla Indicator Marker (Green Diamond towards Qibla direction)
          val qiblaRad = Math.toRadians((qiblaState.qiblaDirection - 90).toDouble())
          val qX = center.x + (radius - 22.dp.toPx()) * cos(qiblaRad).toFloat()
          val qY = center.y + (radius - 22.dp.toPx()) * sin(qiblaRad).toFloat()

          drawCircle(
            color = Color(0xFFC59B27),
            radius = 12.dp.toPx(),
            center = Offset(qX, qY)
          )
          drawCircle(
            color = Color(0xFF1B5E20),
            radius = 8.dp.toPx(),
            center = Offset(qX, qY)
          )

          // Needle Arrow (North red, South gray)
          val needlePath = Path().apply {
            moveTo(center.x, center.y - radius + 20.dp.toPx())
            lineTo(center.x - 12.dp.toPx(), center.y)
            lineTo(center.x + 12.dp.toPx(), center.y)
            close()
          }
          drawPath(needlePath, color = Color(0xFFD32F2F))

          val southPath = Path().apply {
            moveTo(center.x, center.y + radius - 20.dp.toPx())
            lineTo(center.x - 12.dp.toPx(), center.y)
            lineTo(center.x + 12.dp.toPx(), center.y)
            close()
          }
          drawPath(southPath, color = Color(0xFF757575))
        }
      }

      // Center Kaaba Emblem
      Box(
        modifier = Modifier
          .size(52.dp)
          .clip(CircleShape)
          .background(if (qiblaState.isAligned) IslamicGreen else Color(0xFF212121))
          .border(2.dp, IslamicGold, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "الكعبة",
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp
        )
      }
    }

    // 3. Sensor Guidance Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 60.dp),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "نصيحة لضبط الدقة: حرّك الهاتف بحركة رقم (8) في الهواء للمعايرة",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}
