package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AdhanPlayerState
import com.example.location.UserLocation
import com.example.model.CalculationMethod
import com.example.model.PrayerTimes
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.IslamicGreenDark

@Composable
fun PrayerTimesScreen(
  prayerTimes: PrayerTimes,
  userLocation: UserLocation,
  selectedMethod: CalculationMethod,
  adhanPlayerState: AdhanPlayerState,
  onRefreshLocation: () -> Unit,
  onMethodChange: (CalculationMethod) -> Unit,
  onToggleAdhan: () -> Unit,
  modifier: Modifier = Modifier
) {
  var showMethodDialog by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
  ) {
    // 1. Location and Calculation Method Bar
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = "الموقع الحالي",
              tint = IslamicGreen,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = userLocation.cityName,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = selectedMethod.displayName,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Row {
            IconButton(onClick = { showMethodDialog = true }) {
              Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "طريقة الحساب",
                tint = IslamicGold
              )
            }
            IconButton(onClick = onRefreshLocation, modifier = Modifier.testTag("refresh_location_btn")) {
              Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "تحديث الموقع",
                tint = IslamicGreen
              )
            }
          }
        }
      }
    }

    // 2. Hero Next Prayer Countdown Card
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                listOf(IslamicGreen, IslamicGreenDark)
              )
            )
            .padding(20.dp)
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = com.example.utils.HijriCalendarHelper.getTodayHijriDateString(),
              color = Color.White.copy(alpha = 0.9f),
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "الصلاة القادمة: صلاة ${prayerTimes.nextPrayerName}",
              color = IslamicGold,
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = prayerTimes.timeRemainingToNext,
              color = Color.White,
              fontSize = 36.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "مواقيت فلكية دقيقة بناءً على إحداثيات موقعك",
              color = Color.White.copy(alpha = 0.8f),
              fontSize = 12.sp
            )
          }
        }
      }
    }

    // 3. Authentic Adhan Player Card
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(IslamicGold.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.VolumeUp,
                contentDescription = "أذان الحرم المكي",
                tint = IslamicGreen
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "أذان الحرم المكي الشريف",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = adhanPlayerState.muadhinName,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          FilledIconButton(
            onClick = onToggleAdhan,
            modifier = Modifier.testTag("toggle_adhan_btn"),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = IslamicGreen)
          ) {
            if (adhanPlayerState.isBuffering) {
              CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
              Icon(
                imageVector = if (adhanPlayerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (adhanPlayerState.isPlaying) "إيقاف الأذان" else "تشغيل الأذان",
                tint = Color.White
              )
            }
          }
        }
      }
    }

    // 4. Prayer Times List
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PrayerRowItem("صلاة الفجر", prayerTimes.fajr, prayerTimes.nextPrayerName == "الفجر")
        PrayerRowItem("الشروق", prayerTimes.sunrise, prayerTimes.nextPrayerName == "الشروق")
        PrayerRowItem("صلاة الظهر", prayerTimes.dhuhr, prayerTimes.nextPrayerName == "الظهر")
        PrayerRowItem("صلاة العصر", prayerTimes.asr, prayerTimes.nextPrayerName == "العصر")
        PrayerRowItem("صلاة المغرب", prayerTimes.maghrib, prayerTimes.nextPrayerName == "المغرب")
        PrayerRowItem("صلاة العشاء", prayerTimes.isha, prayerTimes.nextPrayerName == "العشاء")
      }
    }
  }

  // Calculation Method Selector Dialog
  if (showMethodDialog) {
    AlertDialog(
      onDismissRequest = { showMethodDialog = false },
      title = { Text("اختر طريقة حساب المواقيت", fontWeight = FontWeight.Bold, color = IslamicGreen) },
      text = {
        Column {
          CalculationMethod.entries.forEach { method ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = (method == selectedMethod),
                onClick = {
                  onMethodChange(method)
                  showMethodDialog = false
                }
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = method.displayName, fontSize = 14.sp)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showMethodDialog = false }) {
          Text("إغلاق", color = IslamicGreen)
        }
      }
    )
  }
}

@Composable
fun PrayerRowItem(
  name: String,
  time: String,
  isNext: Boolean
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .then(
        if (isNext) Modifier.border(1.5.dp, IslamicGold, RoundedCornerShape(14.dp))
        else Modifier
      ),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isNext) IslamicGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = name,
        fontSize = 16.sp,
        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
        color = if (isNext) IslamicGreen else MaterialTheme.colorScheme.onSurface
      )

      Text(
        text = time,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = if (isNext) IslamicGreen else MaterialTheme.colorScheme.onSurface
      )
    }
  }
}
