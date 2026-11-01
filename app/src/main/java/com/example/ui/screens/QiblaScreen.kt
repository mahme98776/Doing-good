package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.*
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
import java.util.Locale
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
  onStartCompass: () -> Unit = {},
  onStopCompass: () -> Unit = {},
  onManualHeadingChange: (Float) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var wasAligned by remember { mutableStateOf(false) }
  var showCityDialog by remember { mutableStateOf(false) }
  val colorScheme = MaterialTheme.colorScheme

  val locationPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
  ) { perms ->
    if (perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
        perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
      onRefreshLocation()
    }
  }

  // Ensure sensors and GPS are started when the screen is viewed
  DisposableEffect(Unit) {
    onStartCompass()
    if (!userLocation.isDetected) {
      locationPermissionLauncher.launch(
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
      )
    } else {
      onRefreshLocation()
    }
    onDispose {
      onStopCompass()
    }
  }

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
    animationSpec = tween(durationMillis = 180),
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
              .background(if (userLocation.isDetected) IslamicGreen.copy(alpha = 0.15f) else IslamicGold.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = null,
              tint = if (userLocation.isDetected) IslamicGreen else IslamicGold,
              modifier = Modifier.size(20.dp)
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = userLocation.cityName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.width(6.dp))
              Surface(
                shape = RoundedCornerShape(4.dp),
                color = if (userLocation.isDetected) IslamicGreen.copy(alpha = 0.15f) else IslamicGold.copy(alpha = 0.2f)
              ) {
                Text(
                  text = if (userLocation.isDetected) "GPS نشط ومضبوط" else "تحديد يدوي",
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (userLocation.isDetected) IslamicGreen else IslamicGold,
                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
              }
            }
            Text(
              text = "إحداثيات: ${String.format(Locale.US, "%.2f", userLocation.latitude)}°N, ${String.format(Locale.US, "%.2f", userLocation.longitude)}°E (انقر للتغيير)",
              fontSize = 10.sp,
              color = Color.Gray
            )
          }
        }

        IconButton(
          onClick = {
            locationPermissionLauncher.launch(
              arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
            onRefreshLocation()
          },
          modifier = Modifier.size(36.dp).testTag("refresh_qibla_location_btn")
        ) {
          Icon(
            imageVector = Icons.Default.MyLocation,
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
      border = if (qiblaState.isAligned) androidx.compose.foundation.BorderStroke(1.5.dp, IslamicGreen) else null
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = if (qiblaState.isAligned) Icons.Default.CheckCircle else Icons.Default.Explore,
          contentDescription = null,
          tint = if (qiblaState.isAligned) IslamicGreen else IslamicGold,
          modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = if (qiblaState.isAligned) "أنت الآن في اتجاه القبلة الشريفة تماماً 🕋"
          else "قم بتدوير الهاتف حتى يتطابق السهم الذهبي مع الكعبة",
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = if (qiblaState.isAligned) IslamicGreen else MaterialTheme.colorScheme.onSurface
        )
      }
    }

    // 3. Central Qibla Compass Dial (Fixed Arrow with Rotating Compass)
    Box(
      modifier = Modifier
        .size(270.dp)
        .testTag("qibla_compass_dial"),
      contentAlignment = Alignment.Center
    ) {
      // Rotating Compass Background Disc
      Box(
        modifier = Modifier
          .fillMaxSize()
          .rotate(animatedAzimuth)
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val radius = size.minDimension / 2 - 12.dp.toPx()
          val center = Offset(size.width / 2, size.height / 2)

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
            val startX = center.x + startR * cos(rad).toFloat()
            val startY = center.y + startR * sin(rad).toFloat()
            val endX = center.x + radius * cos(rad).toFloat()
            val endY = center.y + radius * sin(rad).toFloat()

            drawLine(
              color = if (isMajor) IslamicGreen else if (isDarkDial) Color(0xFF6B7280) else Color(0xFFB0BEC5),
              start = Offset(startX, startY),
              end = Offset(endX, endY),
              strokeWidth = if (isMajor) 2.5f else 1.5f
            )
          }

          // Four Cardinal Directions Markers
          // North Arrow (Red)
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
          drawPath(northRight, color = Color(0xFFC62828))

          // South Arrow (Dark Grey)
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

        // Cardinal Letter Badges
        Box(modifier = Modifier.fillMaxSize()) {
          Text(
            text = "ش (N)",
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color(0xFFE53935),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp)
          )
          Text(
            text = "ج (S)",
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp)
          )
          Text(
            text = "ق (E)",
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 18.dp)
          )
          Text(
            text = "غ (W)",
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 18.dp)
          )
        }
      }

      // Dynamic Golden Kaaba Indicator Arrow (Relative to Qibla Angle)
      val relativeQiblaAngle = (qiblaState.qiblaDirection - qiblaState.azimuth)
      val animatedQiblaPointer by animateFloatAsState(
        targetValue = relativeQiblaAngle,
        animationSpec = tween(durationMillis = 180),
        label = "qibla_pointer"
      )

      Box(
        modifier = Modifier
          .fillMaxSize()
          .rotate(animatedQiblaPointer)
      ) {
        Column(
          modifier = Modifier
            .fillMaxHeight(0.5f)
            .align(Alignment.TopCenter),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Top
        ) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(if (qiblaState.isAligned) IslamicGreen else IslamicGold)
              .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.NearMe,
              contentDescription = "اتجاه القبلة",
              tint = Color.White,
              modifier = Modifier.size(24.dp)
            )
          }

          Box(
            modifier = Modifier
              .width(3.dp)
              .weight(1f)
              .background(
                Brush.verticalGradient(
                  listOf(
                    if (qiblaState.isAligned) IslamicGreen else IslamicGold,
                    Color.Transparent
                  )
                )
              )
          )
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

    // Manual Heading Slider / Buttons if sensor is missing
    if (!qiblaState.hasSensor) {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
      ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "الجهاز بدون مستشعر مغناطيسي - يمكنك تدوير البوصلة يدوياً للمحاذاة:",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
          ) {
            FilledTonalButton(onClick = { onManualHeadingChange(qiblaState.azimuth - 15f) }) {
              Text("⟲ -15°")
            }
            Text(
              text = "${qiblaState.azimuth.roundToInt()}°",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = IslamicGreen
            )
            FilledTonalButton(onClick = { onManualHeadingChange(qiblaState.azimuth + 15f) }) {
              Text("+15° ⟳")
            }
          }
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
          Text("زاوية القبلة بالـ GPS", fontSize = 11.sp, color = Color.Gray)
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
          text = "اختر المدينة لحساب اتجاه القبلة ومواقيتها",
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
