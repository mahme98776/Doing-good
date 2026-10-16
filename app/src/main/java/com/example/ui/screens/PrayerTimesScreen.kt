package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prayer.PrayerState
import com.example.prayer.PrayerTimesManager
import com.example.ui.theme.*

@Composable
fun PrayerTimesScreen(
  prayerState: PrayerState,
  prayerTimesManager: PrayerTimesManager,
  isAdhanPlaying: Boolean = false,
  playingPrayerName: String? = null,
  onPlayAdhan: (String) -> Unit = {},
  onStopAdhan: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val locationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      prayerTimesManager.fetchCurrentLocation()
    }
  }

  val cities = listOf(
    Triple("القاهرة، مصر", 30.0444, 31.2357),
    Triple("مكة المكرمة", 21.3891, 39.8579),
    Triple("المدينة المنورة", 24.5247, 39.5692),
    Triple("الرياض، السعودية", 24.7136, 46.6753),
    Triple("دبي، الإمارات", 25.2048, 55.2708),
    Triple("القدس الشريف", 31.7683, 35.2137),
    Triple("عمان، الأردن", 31.9454, 35.9284)
  )

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    contentPadding = PaddingValues(top = 8.dp, bottom = 90.dp)
  ) {
    item {
      // Hero Header Card for Prayer Times
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmeraldDark,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = IslamicGold,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = prayerState.locationName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            }

            IconButton(
              onClick = { locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
              modifier = Modifier
                .size(36.dp)
                .background(Color.White.copy(alpha = 0.15f), CircleShape)
            ) {
              Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "تحديد الموقع الجغرافي",
                tint = IslamicGold,
                modifier = Modifier.size(18.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = "الصلاة القادمة: صلاة ${prayerState.nextPrayerName}",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.85f)
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = prayerState.timeRemaining,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = IslamicGold
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "حساب دقيق للأوقات الخمسة حسب إحداثيات موقعك الجغرافي",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Adhan direct button
          Button(
            onClick = {
              if (isAdhanPlaying) onStopAdhan() else onPlayAdhan(prayerState.nextPrayerName)
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isAdhanPlaying) Color(0xFFC62828) else IslamicGold
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
          ) {
            Icon(
              imageVector = if (isAdhanPlaying) Icons.Default.Stop else Icons.Default.VolumeUp,
              contentDescription = null,
              tint = if (isAdhanPlaying) Color.White else EmeraldDark,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isAdhanPlaying) "إيقاف الأذان" else "🕌 استمع للأذان كاملاً الآن",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = if (isAdhanPlaying) Color.White else EmeraldDark
            )
          }
        }
      }
    }

    // City Quick Selector
    item {
      Text(
        text = "اختر العواصم والمدن الإسلامية:",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = EmeraldPrimary
      )
      Spacer(modifier = Modifier.height(6.dp))
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(cities) { (cityName, lat, lon) ->
          val isSelected = prayerState.locationName.contains(cityName.substringBefore("،"))
          FilterChip(
            selected = isSelected,
            onClick = { prayerTimesManager.selectCity(cityName, lat, lon) },
            label = { Text(cityName, style = MaterialTheme.typography.labelSmall) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = EmeraldContainer,
              selectedLabelColor = EmeraldPrimary
            )
          )
        }
      }
    }

    item {
      Text(
        text = "مواقيت الصلوات الخمس وسماع الأذان لكل صلاة:",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = EmeraldPrimary
      )
    }

    items(prayerState.prayers) { prayer ->
      val isThisPrayerAdhanPlaying = isAdhanPlaying && playingPrayerName == prayer.nameArabic

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(
            width = if (isThisPrayerAdhanPlaying) 2.dp else 1.dp,
            color = if (isThisPrayerAdhanPlaying) IslamicGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            shape = RoundedCornerShape(14.dp)
          )
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (prayer.nameArabic == prayerState.nextPrayerName) GoldContainer else EmeraldContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = if (prayer.nameArabic == "الشروق") Icons.Default.WbTwilight else Icons.Default.AccessTime,
                contentDescription = null,
                tint = if (prayer.nameArabic == prayerState.nextPrayerName) IslamicGold else EmeraldPrimary,
                modifier = Modifier.size(24.dp)
              )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
              Text(
                text = "صلاة ${prayer.nameArabic}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (prayer.nameArabic == prayerState.nextPrayerName) EmeraldDark else MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = prayer.nameEnglish,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = prayer.timeString,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = EmeraldPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))

            if (prayer.nameArabic != "الشروق") {
              // Hear Adhan button for this specific prayer
              IconButton(
                onClick = {
                  if (isThisPrayerAdhanPlaying) onStopAdhan() else onPlayAdhan(prayer.nameArabic)
                }
              ) {
                Icon(
                  imageVector = if (isThisPrayerAdhanPlaying) Icons.Default.Stop else Icons.Default.VolumeUp,
                  contentDescription = "استماع للأذان",
                  tint = if (isThisPrayerAdhanPlaying) Color(0xFFC62828) else IslamicGold
                )
              }

              // Toggle Notification
              IconButton(
                onClick = { prayerTimesManager.togglePrayerNotification(prayer.nameArabic, !prayer.isNotificationEnabled) }
              ) {
                Icon(
                  imageVector = if (prayer.isNotificationEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                  contentDescription = "تنبيه الصلاة",
                  tint = if (prayer.isNotificationEnabled) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }
    }
  }
}
