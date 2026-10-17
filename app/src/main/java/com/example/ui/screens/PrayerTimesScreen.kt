package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AdhanOption
import com.example.audio.AdhanPlayerManager
import com.example.audio.AdhanPlayerState
import com.example.prayer.CalculationMethod
import com.example.prayer.JuristicMethod
import com.example.prayer.PrayerAlarmReceiver
import com.example.prayer.PrayerState
import com.example.prayer.PrayerTimesManager
import com.example.ui.theme.*

@Composable
fun PrayerTimesScreen(
  prayerState: PrayerState,
  prayerTimesManager: PrayerTimesManager,
  adhanPlayerManager: AdhanPlayerManager,
  adhanPlayerState: AdhanPlayerState,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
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
    Triple("القدس الشريف", 31.7683, 35.2137),
    Triple("دبي، الإمارات", 25.2048, 55.2708),
    Triple("عمان، الأردن", 31.9454, 35.9284)
  )

  var showMethodDialog by remember { mutableStateOf(false) }

  val infiniteTransition = rememberInfiniteTransition(label = "adhan_pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = if (adhanPlayerState.isPlaying) 1.15f else 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse_scale"
  )

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(6.dp))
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
              if (prayerState.isLocationLoading) {
                CircularProgressIndicator(
                  color = IslamicGold,
                  strokeWidth = 2.dp,
                  modifier = Modifier.size(18.dp)
                )
              } else {
                Icon(
                  imageVector = Icons.Default.MyLocation,
                  contentDescription = "تحديد الموقع الجغرافي بالـ GPS",
                  tint = IslamicGold,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = "الصلاة القادمة: ${prayerState.nextPrayerName}",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f)
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = prayerState.timeRemaining,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = IslamicGold
          )
          Spacer(modifier = Modifier.height(8.dp))

          // Calculation method badge
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.12f),
            modifier = Modifier.clickable { showMethodDialog = true }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = null,
                tint = IslamicGold,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "${prayerState.calculationMethod.titleArabic} • ${prayerState.juristicMethod.titleArabic}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
              )
            }
          }
        }
      }
    }

    // Direct Adhan Player Card (الاستماع لصوت الأذان الشرعي)
    item {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.5.dp, if (adhanPlayerState.isPlaying) IslamicGold else EmeraldPrimary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
          .testTag("adhan_audio_player_card")
      ) {
        Column(
          modifier = Modifier.padding(16.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .scale(pulseScale)
                  .clip(CircleShape)
                  .background(if (adhanPlayerState.isPlaying) IslamicGold else EmeraldContainer),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = if (adhanPlayerState.isPlaying) Icons.Default.GraphicEq else Icons.Default.Campaign,
                  contentDescription = "صوت الأذان",
                  tint = if (adhanPlayerState.isPlaying) Color.White else EmeraldPrimary,
                  modifier = Modifier.size(26.dp)
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "صوت الأذان الشرعي الشريف",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary
                )
                Text(
                  text = adhanPlayerState.selectedAdhan.muadhinArabic,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              FilledIconButton(
                onClick = { adhanPlayerManager.togglePlay() },
                colors = IconButtonDefaults.filledIconButtonColors(
                  containerColor = if (adhanPlayerState.isPlaying) IslamicGold else EmeraldPrimary
                ),
                modifier = Modifier.size(48.dp)
              ) {
                if (adhanPlayerState.isBuffering) {
                  CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                  )
                } else {
                  Icon(
                    imageVector = if (adhanPlayerState.isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = if (adhanPlayerState.isPlaying) "إيقاف الأذان" else "تشغيل الأذان",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Adhan selection badges
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            AdhanPlayerManager.availableAdhans.forEach { adhan ->
              val isSelected = adhanPlayerState.selectedAdhan.id == adhan.id
              FilterChip(
                selected = isSelected,
                onClick = { adhanPlayerManager.selectAdhan(adhan) },
                label = { Text(adhan.locationArabic, style = MaterialTheme.typography.labelSmall) },
                leadingIcon = if (isSelected) {
                  { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = GoldContainer,
                  selectedLabelColor = Color(0xFF6D4C00)
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Test alert button
          OutlinedButton(
            onClick = {
              val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra("PRAYER_NAME", prayerState.nextPrayerName)
                putExtra("IS_PRE_ALERT", false)
              }
              context.sendBroadcast(intent)
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("تجربة تنبيه الأذان الفعلي الآن", style = MaterialTheme.typography.labelMedium)
          }

          if (adhanPlayerState.isPlaying) {
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
              modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
              color = IslamicGold
            )
          }

          if (adhanPlayerState.errorMessage != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = adhanPlayerState.errorMessage,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.error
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
        text = "مواقيت الصلوات اليومية والإشعارات:",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = EmeraldPrimary
      )
    }

    items(prayerState.prayers) { prayer ->
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (prayer.nameArabic == prayerState.nextPrayerName) GoldContainer else EmeraldContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = if (prayer.nameArabic == "الشروق") Icons.Default.WbTwilight else Icons.Default.AccessTime,
                contentDescription = null,
                tint = if (prayer.nameArabic == prayerState.nextPrayerName) IslamicGold else EmeraldPrimary,
                modifier = Modifier.size(22.dp)
              )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
              Text(
                text = prayer.nameArabic,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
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
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = EmeraldPrimary
            )
            Spacer(modifier = Modifier.width(12.dp))
            if (prayer.nameArabic != "الشروق") {
              IconButton(
                onClick = { prayerTimesManager.togglePrayerNotification(prayer.nameArabic, !prayer.isNotificationEnabled) }
              ) {
                Icon(
                  imageVector = if (prayer.isNotificationEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                  contentDescription = "تنبيه الصلاة",
                  tint = if (prayer.isNotificationEnabled) IslamicGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(80.dp))
    }
  }

  // Method Selector Dialog
  if (showMethodDialog) {
    AlertDialog(
      onDismissRequest = { showMethodDialog = false },
      title = { Text("طريقة الحساب الفلكي والمذهب", fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("طريقة الحساب المعتمدة:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
          CalculationMethod.entries.forEach { method ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  prayerTimesManager.setCalculationMethod(method)
                  showMethodDialog = false
                }
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = prayerState.calculationMethod == method,
                onClick = {
                  prayerTimesManager.setCalculationMethod(method)
                  showMethodDialog = false
                }
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(method.titleArabic, style = MaterialTheme.typography.bodySmall)
            }
          }

          Divider()

          Text("طريقة حساب صلاة العصر:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
          JuristicMethod.entries.forEach { juristic ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  prayerTimesManager.setJuristicMethod(juristic)
                  showMethodDialog = false
                }
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = prayerState.juristicMethod == juristic,
                onClick = {
                  prayerTimesManager.setJuristicMethod(juristic)
                  showMethodDialog = false
                }
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(juristic.titleArabic, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showMethodDialog = false }) {
          Text("إغلاق")
        }
      }
    )
  }
}
