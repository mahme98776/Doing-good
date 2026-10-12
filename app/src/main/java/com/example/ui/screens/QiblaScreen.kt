package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.QuranRepository
import com.example.model.CityLocation
import com.example.model.QiblaFavorite
import com.example.qibla.QiblaManager
import com.example.qibla.QiblaState
import com.example.ui.theme.*
import com.google.android.gms.location.LocationServices
import kotlin.math.*

@Composable
fun QiblaScreen(
  qiblaState: QiblaState,
  qiblaManager: QiblaManager,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var showCityDialog by remember { mutableStateOf(false) }
  val favorites by qiblaManager.favoriteLocations.collectAsStateWithLifecycle()
  var showAddFavoriteDialog by remember { mutableStateOf(false) }
  var newFavoriteName by remember { mutableStateOf("") }

  // Location permission launcher
  val locationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { permissions ->
    val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
    val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    if (fineGranted || coarseGranted) {
      fetchCurrentGpsLocation(context, qiblaManager)
    }
  }

  val animatedRelativeAngle by animateFloatAsState(
    targetValue = qiblaState.relativeAngleDegrees,
    label = "relative_angle"
  )

  val bannerBgColor by animateColorAsState(
    targetValue = if (qiblaState.isFacingQibla) QiblaGreen else EmeraldPrimary,
    label = "banner_color"
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // Top Info Card (City, Distance, Status)
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = bannerBgColor,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("qibla_status_banner")
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { showCityDialog = true }
          ) {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = "المدينة",
              tint = IslamicGold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = qiblaState.currentCityName,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
            Icon(
              imageVector = Icons.Default.ArrowDropDown,
              contentDescription = "تغيير المدينة",
              tint = Color.White
            )
          }

          FilledTonalButton(
            onClick = {
              val fineGranted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
              ) == PackageManager.PERMISSION_GRANTED
              if (fineGranted) {
                fetchCurrentGpsLocation(context, qiblaManager)
              } else {
                locationPermissionLauncher.launch(
                  arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                  )
                )
              }
            },
            colors = ButtonDefaults.filledTonalButtonColors(
              containerColor = Color.White.copy(alpha = 0.2f),
              contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            shape = RoundedCornerShape(8.dp)
          ) {
            Icon(imageVector = Icons.Default.MyLocation, contentDescription = "تحديد موقعي GPS", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("موقعي", style = MaterialTheme.typography.labelSmall)
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = if (qiblaState.isFacingQibla) "🕋 أنت تواجه القبلة المشرفة الآن تماماً!"
          else "وجّه الهاتف حتى يشير السهم الذهبي إلى الأعلى",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = "المسافة إلى الكعبة المشرفة: ${qiblaState.distanceToKaabaKm} كم تقريباً",
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.85f)
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Favorite Qibla Locations Section
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "المواقع المفضلة:",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
      TextButton(
        onClick = { showAddFavoriteDialog = true },
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
      ) {
        Icon(imageVector = Icons.Default.Add, contentDescription = "إضافة مفضلة", modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("حفظ الموقع الحالي", style = MaterialTheme.typography.labelSmall)
      }
    }

    androidx.compose.foundation.lazy.LazyRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(favorites) { fav ->
        val isSelected = (abs(fav.latitude - qiblaState.latitude) < 0.001 && abs(fav.longitude - qiblaState.longitude) < 0.001)
        FilterChip(
          selected = isSelected,
          onClick = {
            qiblaManager.updateLocation(fav.latitude, fav.longitude, fav.cityName)
          },
          label = { Text(fav.name) },
          leadingIcon = {
            Icon(
              imageVector = if (fav.name.contains("منزل")) Icons.Default.Home else if (fav.name.contains("عمل")) Icons.Default.Work else Icons.Default.Place,
              contentDescription = fav.name,
              modifier = Modifier.size(16.dp)
            )
          },
          trailingIcon = {
            if (!listOf("home", "work", "makkah", "madinah").contains(fav.id)) {
              IconButton(
                onClick = { qiblaManager.removeFavorite(fav.id) },
                modifier = Modifier.size(18.dp)
              ) {
                Icon(Icons.Default.Close, contentDescription = "حذف", modifier = Modifier.size(12.dp))
              }
            }
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = EmeraldContainer,
            selectedLabelColor = EmeraldPrimary
          )
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Interactive Animated Compass Dial
    Box(
      modifier = Modifier
        .size(290.dp)
        .testTag("qibla_compass_dial"),
      contentAlignment = Alignment.Center
    ) {
      CompassCanvas(
        azimuth = qiblaState.azimuthDegrees,
        qiblaAngle = qiblaState.qiblaBearingDegrees,
        isFacingQibla = qiblaState.isFacingQibla
      )

      // Center Kaaba Emblem
      Box(
        modifier = Modifier
          .size(54.dp)
          .clip(CircleShape)
          .background(if (qiblaState.isFacingQibla) QiblaGreen else KaabaBlack)
          .border(2.dp, IslamicGold, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "🕋",
          fontSize = 24.sp
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Data Readouts: Compass Heading & Qibla Angle
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.weight(1f)
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "اتجاه البوصلة",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = "${qiblaState.azimuthDegrees.roundToInt()}°",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.weight(1f)
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "زاوية القبلة",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = "${qiblaState.qiblaBearingDegrees.roundToInt()}°",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = IslamicGold
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Calibration note
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = "معايرة",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "للحصول على أعلى دقة، ضع الهاتف على سطح مستوٍ وحركه على شكل الرقم 8 لمعايرة الحساسات والمغناطيسية.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }

  // City Picker Dialog
  if (showCityDialog) {
    AlertDialog(
      onDismissRequest = { showCityDialog = false },
      title = {
        Text("اختر المدينة لحساب اتجاه القبلة بدقة", fontWeight = FontWeight.Bold)
      },
      text = {
        LazyColumn(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          items(QuranRepository.popularCities) { city ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  qiblaManager.selectCity(city)
                  showCityDialog = false
                }
                .padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = city.nameArabic,
                fontWeight = if (city.nameArabic == qiblaState.currentCityName) FontWeight.Bold else FontWeight.Normal,
                color = if (city.nameArabic == qiblaState.currentCityName) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = city.nameEnglish,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showCityDialog = false }) {
          Text("إغلاق")
        }
      }
    )
  }

  // Add Favorite Dialog
  if (showAddFavoriteDialog) {
    AlertDialog(
      onDismissRequest = { showAddFavoriteDialog = false },
      title = { Text("حفظ الموقع الحالي في المفضلة", fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("اختر اسماً لهذا الموقع (مثل: المنزل، العمل، بيت العائلة، إلخ):")
          OutlinedTextField(
            value = newFavoriteName,
            onValueChange = { newFavoriteName = it },
            placeholder = { Text("اسم الموقع (مثال: المنزل)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          Text(
            text = "الموقع الحالي: ${qiblaState.currentCityName}\nخط العرض: ${qiblaState.latitude}\nخط الطول: ${qiblaState.longitude}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newFavoriteName.isNotBlank()) {
              qiblaManager.addFavorite(newFavoriteName.trim(), qiblaState.latitude, qiblaState.longitude, qiblaState.currentCityName)
              newFavoriteName = ""
              showAddFavoriteDialog = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
        ) {
          Text("حفظ")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddFavoriteDialog = false }) {
          Text("إلغاء")
        }
      }
    )
  }
}

@Composable
fun CompassCanvas(
  azimuth: Float,
  qiblaAngle: Float,
  isFacingQibla: Boolean
) {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val center = Offset(size.width / 2, size.height / 2)
    val radius = size.minDimension / 2 - 16.dp.toPx()

    // Outer Circle Ring
    drawCircle(
      color = if (isFacingQibla) QiblaGreen else IslamicGold,
      radius = radius,
      center = center,
      style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
    )

    // Inner subtle disk
    drawCircle(
      color = if (isFacingQibla) QiblaGreen.copy(alpha = 0.08f) else Color.Transparent,
      radius = radius - 4.dp.toPx(),
      center = center
    )

    // Draw Compass markings rotated by -azimuth
    rotate(degrees = -azimuth, pivot = center) {
      // 12 hour/degree tick marks
      for (i in 0 until 360 step 15) {
        val angleRad = Math.toRadians(i.toDouble())
        val isMajor = (i % 90 == 0)
        val tickLength = if (isMajor) 18.dp.toPx() else 8.dp.toPx()
        val startX = center.x + (radius - tickLength) * sin(angleRad).toFloat()
        val startY = center.y - (radius - tickLength) * cos(angleRad).toFloat()
        val endX = center.x + radius * sin(angleRad).toFloat()
        val endY = center.y - radius * cos(angleRad).toFloat()

        drawLine(
          color = if (isMajor) EmeraldPrimary else Color.Gray.copy(alpha = 0.5f),
          start = Offset(startX, startY),
          end = Offset(endX, endY),
          strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx()
        )
      }

      // North Needle (Red)
      val northPath = Path().apply {
        moveTo(center.x, center.y - radius + 24.dp.toPx())
        lineTo(center.x - 10.dp.toPx(), center.y - 30.dp.toPx())
        lineTo(center.x + 10.dp.toPx(), center.y - 30.dp.toPx())
        close()
      }
      drawPath(northPath, color = Color(0xFFD32F2F))

      // South Needle (Silver)
      val southPath = Path().apply {
        moveTo(center.x, center.y + radius - 24.dp.toPx())
        lineTo(center.x - 8.dp.toPx(), center.y + 30.dp.toPx())
        lineTo(center.x + 8.dp.toPx(), center.y + 30.dp.toPx())
        close()
      }
      drawPath(southPath, color = Color(0xFF9E9E9E))

      // Qibla Pointer on the compass dial (pointing to Qibla angle)
      rotate(degrees = qiblaAngle, pivot = center) {
        val qiblaNeedle = Path().apply {
          moveTo(center.x, center.y - radius + 12.dp.toPx())
          lineTo(center.x - 14.dp.toPx(), center.y - radius + 40.dp.toPx())
          lineTo(center.x + 14.dp.toPx(), center.y - radius + 40.dp.toPx())
          close()
        }
        drawPath(qiblaNeedle, color = if (isFacingQibla) QiblaGreen else IslamicGold)

        drawLine(
          color = if (isFacingQibla) QiblaGreen else IslamicGold,
          start = Offset(center.x, center.y - 30.dp.toPx()),
          end = Offset(center.x, center.y - radius + 38.dp.toPx()),
          strokeWidth = 3.5.dp.toPx()
        )
      }
    }
  }
}

private fun fetchCurrentGpsLocation(context: Context, qiblaManager: QiblaManager) {
  try {
    val fusedClient = LocationServices.getFusedLocationProviderClient(context)
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    ) {
      fusedClient.lastLocation.addOnSuccessListener { loc: Location? ->
        if (loc != null) {
          qiblaManager.updateLocation(loc.latitude, loc.longitude, "موقعي الحالي (GPS)")
        }
      }
    }
  } catch (_: Exception) {}
}
