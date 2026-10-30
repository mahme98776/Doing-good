package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.compass.QiblaState
import com.example.location.LocationService
import com.example.location.PredefinedCity
import com.example.location.UserLocation
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(
  qiblaState: QiblaState,
  userLocation: UserLocation = UserLocation(),
  onRefreshLocation: () -> Unit = {},
  onSelectCity: (PredefinedCity) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var wasAligned by remember { mutableStateOf(false) }
  var showCityDialog by remember { mutableStateOf(false) }
  val colorScheme = MaterialTheme.colorScheme

  // Haptic feedback vibration when phone aligns directly with Kaaba direction
  LaunchedEffect(qiblaState.isAligned) {
    if (qiblaState.isAligned && !wasAligned) {
      try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
          vibratorManager?.defaultVibrator
        } else {
          @Suppress("DEPRECATION")
          context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          vibrator?.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
          @Suppress("DEPRECATION")
          vibrator?.vibrate(120)
        }
      } catch (_: Exception) {}
    }
    wasAligned = qiblaState.isAligned
  }

  val animatedAzimuth by animateFloatAsState(
    targetValue = -qiblaState.azimuth,
    animationSpec = tween(durationMillis = 200),
    label = "compass_rotation"
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    // 1. Location & GPS Header Bar
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("qibla_location_card"),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier
            .weight(1f)
            .clickable { showCityDialog = true },
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(IslamicGreen.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = null,
              tint = IslamicGreen,
              modifier = Modifier.size(20.dp)
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          Column {
            Text(
              text = userLocation.cityName,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "إحداثيات: ${String.format("%.2f", userLocation.latitude)}°N, ${String.format("%.2f", userLocation.longitude)}°E (انقر للتغيير)",
              fontSize = 10.sp,
              color = Color.Gray
            )
          }
        }

        IconButton(
          onClick = onRefreshLocation,
          modifier = Modifier.size(36.dp).testTag("refresh_qibla_location_btn")
        ) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "تحديث الموقع عبر GPS",
            tint = IslamicGreen,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }

    // 2. Alignment Guidance Status Banner
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(
        containerColor = if (qiblaState.isAligned) IslamicGreen.copy(alpha = 0.18f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
      ),
      border = if (qiblaState.isAligned) {
        androidx.compose.foundation.BorderStroke(1.5.dp, IslamicGreen)
      } else null
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (qiblaState.isAligned) IslamicGreen else IslamicGold.copy(alpha = 0.2f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (qiblaState.isAligned) Icons.Default.CheckCircle else Icons.Default.NearMe,
            contentDescription = null,
            tint = if (qiblaState.isAligned) Color.White else IslamicGold,
            modifier = Modifier.size(24.dp)
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
          Text(
            text = if (qiblaState.isAligned) "أنت تواجه القبلة المشرفة الآن تماماً ✓" else "وجّه الهاتف نحو علامة الكعبة المشرفة",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (qiblaState.isAligned) IslamicGreen else MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = if (qiblaState.isAligned) "تقبل الله صلاتكم وطاعتكم" else "درجة زاوية الكعبة: ${qiblaState.qiblaDirection.roundToInt()}° • بعد مكة المكرمة: ${qiblaState.distanceKm.roundToInt()} كم",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    // 3. Interactive Kaaba Compass Dial
    Box(
      modifier = Modifier
        .size(310.dp)
        .testTag("qibla_compass_dial"),
      contentAlignment = Alignment.Center
    ) {
      // Outer Glow when Aligned
      if (qiblaState.isAligned) {
        Box(
          modifier = Modifier
            .size(300.dp)
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                colors = listOf(IslamicGreen.copy(alpha = 0.35f), Color.Transparent)
              )
            )
        )
      }

      // Rotating Compass Dial
      Box(
        modifier = Modifier
          .fillMaxSize()
          .rotate(animatedAzimuth)
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val center = Offset(size.width / 2, size.height / 2)
          val radius = size.minDimension / 2 - 14.dp.toPx()

          // Outer Metallic Ring
          drawCircle(
            color = Color(0xFFD4AF37),
            radius = radius + 4.dp.toPx(),
            center = center,
            style = Stroke(width = 2.dp.toPx())
          )
          val isDarkDial = colorScheme.background.red < 0.4f
          drawCircle(
            color = if (isDarkDial) Color(0xFF3A423C) else Color(0xFFE8E8E8),
            radius = radius,
            center = center,
            style = Stroke(width = 3.dp.toPx())
          )

          // Compass degree ticks (every 15 and 30 degrees)
          for (deg in 0 until 360 step 15) {
            val rad = Math.toRadians((deg - 90).toDouble())
            val isMajor = deg % 90 == 0
            val isMedium = deg % 30 == 0
            val startR = when {
              isMajor -> radius - 16.dp.toPx()
              isMedium -> radius - 10.dp.toPx()
              else -> radius - 6.dp.toPx()
            }
            val start = Offset(center.x + startR * cos(rad).toFloat(), center.y + startR * sin(rad).toFloat())
            val end = Offset(center.x + radius * cos(rad).toFloat(), center.y + radius * sin(rad).toFloat())

            drawLine(
              color = if (deg == 0) Color(0xFFD32F2F) else if (isMajor) Color(0xFF333333) else Color(0xFF9E9E9E),
              start = start,
              end = end,
              strokeWidth = if (isMajor) 3.5.dp.toPx() else if (isMedium) 2.dp.toPx() else 1.dp.toPx()
            )
          }

          // Qibla Direction Kaaba Marker (Golden Circle with Green Emerald center)
          val qiblaRad = Math.toRadians((qiblaState.qiblaDirection - 90).toDouble())
          val qX = center.x + (radius - 24.dp.toPx()) * cos(qiblaRad).toFloat()
          val qY = center.y + (radius - 24.dp.toPx()) * sin(qiblaRad).toFloat()

          // Qibla pointer line from center towards Kaaba
          drawLine(
            color = Color(0xFF2E7D32).copy(alpha = 0.5f),
            start = center,
            end = Offset(qX, qY),
            strokeWidth = 2.dp.toPx()
          )

          drawCircle(
            color = Color(0xFFC59B27),
            radius = 14.dp.toPx(),
            center = Offset(qX, qY)
          )
          drawCircle(
            color = Color(0xFF1B5E20),
            radius = 10.dp.toPx(),
            center = Offset(qX, qY)
          )
          drawCircle(
            color = Color.White,
            radius = 4.dp.toPx(),
            center = Offset(qX, qY)
          )

          // North Needle Arrow (Red Pointer)
          val northArrow = Path().apply {
            moveTo(center.x, center.y - radius + 18.dp.toPx())
            lineTo(center.x - 10.dp.toPx(), center.y - 10.dp.toPx())
            lineTo(center.x, center.y - 4.dp.toPx())
            close()
          }
          drawPath(northArrow, color = Color(0xFFE53935))

          val northRight = Path().apply {
            moveTo(center.x, center.y - radius + 18.dp.toPx())
            lineTo(center.x + 10.dp.toPx(), center.y - 10.dp.toPx())
            lineTo(center.x, center.y - 4.dp.toPx())
            close()
          }
          drawPath(northRight, color = Color(0xFFB71C1C))

          // South Needle Arrow (Gray Pointer)
          val southArrow = Path().apply {
            moveTo(center.x, center.y + radius - 18.dp.toPx())
            lineTo(center.x - 10.dp.toPx(), center.y + 10.dp.toPx())
            lineTo(center.x, center.y + 4.dp.toPx())
            close()
          }
          drawPath(southArrow, color = Color(0xFF9E9E9E))

          val southRight = Path().apply {
            moveTo(center.x, center.y + radius - 18.dp.toPx())
            lineTo(center.x + 10.dp.toPx(), center.y + 10.dp.toPx())
            lineTo(center.x, center.y + 4.dp.toPx())
            close()
          }
          drawPath(southRight, color = Color(0xFF616161))
        }
      }

      // Center Kaaba Emblem
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(CircleShape)
          .background(
            if (qiblaState.isAligned) IslamicGreen else Color(0xFF1E1E1E)
          )
          .border(2.5.dp, IslamicGold, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "🕋",
            fontSize = 18.sp
          )
          Text(
            text = "الكعبة",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp
          )
        }
      }
    }

    // 4. Metrics Dashboard (3-Column Card)
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("زاوية القبلة", fontSize = 11.sp, color = Color.Gray)
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${qiblaState.qiblaDirection.roundToInt()}°",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = IslamicGreen
          )
        }

        Box(modifier = Modifier.width(1.dp).height(30.dp).background(colorScheme.outlineVariant))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("اتجاه هاتفك", fontSize = 11.sp, color = Color.Gray)
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${qiblaState.azimuth.roundToInt()}°",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }

        Box(modifier = Modifier.width(1.dp).height(30.dp).background(colorScheme.outlineVariant))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("المسافة لمكة", fontSize = 11.sp, color = Color.Gray)
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${qiblaState.distanceKm.roundToInt()} كم",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = IslamicGold
          )
        }
      }
    }

    // 5. Calibration Guidance Note
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 65.dp),
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
      Text(
        text = "💡 للمعايرة الدقيقة: ضع الهاتف مستوياً على راحة يدك، وحرّكه في الهواء على شكل رقم (8) بعيداً عن المعادن والمغناطيس.",
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(10.dp)
      )
    }
  }

  // Predefined City Selection Dialog
  if (showCityDialog) {
    AlertDialog(
      onDismissRequest = { showCityDialog = false },
      title = {
        Text(
          text = "اختر المدينة لحساب اتجاه القبلة",
          fontWeight = FontWeight.Bold,
          color = IslamicGreen
        )
      },
      text = {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          items(LocationService.POPULAR_CITIES) { city ->
            val isSelected = userLocation.cityName.contains(city.name)
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onSelectCity(city)
                  showCityDialog = false
                },
              shape = RoundedCornerShape(10.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isSelected) IslamicGreen.copy(alpha = 0.15f)
                else MaterialTheme.colorScheme.surface
              )
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "${city.name} - ${city.country}",
                  fontSize = 14.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color = if (isSelected) IslamicGreen else MaterialTheme.colorScheme.onSurface
                )
                if (isSelected) {
                  Icon(Icons.Default.CheckCircle, contentDescription = null, tint = IslamicGreen, modifier = Modifier.size(18.dp))
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showCityDialog = false }) {
          Text("إلغاء", color = Color.Gray)
        }
      }
    )
  }
}
