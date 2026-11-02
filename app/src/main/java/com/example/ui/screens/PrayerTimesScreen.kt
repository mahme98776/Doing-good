package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AdhanPlayerState
import com.example.location.LocationService
import com.example.location.PredefinedCity
import com.example.location.UserLocation
import com.example.model.CalculationMethod
import com.example.model.PrayerTimes
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.IslamicGreenDark
import com.example.utils.HijriCalendarHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PrayerTimesScreen(
  prayerTimes: PrayerTimes,
  userLocation: UserLocation,
  selectedMethod: CalculationMethod,
  adhanPlayerState: AdhanPlayerState,
  onRefreshLocation: () -> Unit,
  onMethodChange: (CalculationMethod) -> Unit,
  onToggleAdhan: () -> Unit,
  onSelectCity: ((PredefinedCity) -> Unit)? = null,
  minuteOffsets: Map<String, Int> = emptyMap(),
  onAdjustOffset: (String, Int) -> Unit = { _, _ -> },
  onResetOffsets: () -> Unit = {},
  onSelectVoice: ((com.example.audio.AdhanVoice) -> Unit)? = null,
  isNotificationsEnabled: Boolean = true,
  onToggleNotifications: (Boolean) -> Unit = {},
  onTestNotification: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  var showMethodDialog by remember { mutableStateOf(false) }
  var showCityDialog by remember { mutableStateOf(false) }
  var showOffsetsDialog by remember { mutableStateOf(false) }
  var showVoiceDialog by remember { mutableStateOf(false) }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    if (isGranted) {
      onToggleNotifications(true)
    }
  }

  val locationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { permissions ->
    val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    if (granted) {
      onRefreshLocation()
    }
  }

  val gregorianDateStr = remember {
    SimpleDateFormat("EEEE، d MMMM yyyy م", Locale("ar")).format(Date())
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
  ) {
    // 1. Location Bar
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(IslamicGreen.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.LocationOn,
                  contentDescription = "الموقع الحالي",
                  tint = IslamicGreen,
                  modifier = Modifier.size(24.dp)
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = userLocation.cityName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (userLocation.isDetected) IslamicGreen.copy(alpha = 0.15f) else IslamicGold.copy(alpha = 0.2f)
                  ) {
                    Text(
                      text = if (userLocation.isDetected) "GPS" else "تحديد يدوي",
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (userLocation.isDetected) IslamicGreen else IslamicGold,
                      maxLines = 1,
                      softWrap = false,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.clickable { showMethodDialog = true }
                ) {
                  Text(
                    text = "${selectedMethod.displayName} • ${prayerTimes.timezoneLabel}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                  )
                  Spacer(modifier = Modifier.width(2.dp))
                  Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "تغيير طريقة الحساب الفلكي",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              // زر اختيار وتغيير المدينة
              FilledTonalButton(
                onClick = { showCityDialog = true },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                  containerColor = IslamicGreen.copy(alpha = 0.1f),
                  contentColor = IslamicGreen
                ),
                modifier = Modifier.height(34.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.LocationCity,
                  contentDescription = null,
                  modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("المدينة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }

              Spacer(modifier = Modifier.width(4.dp))

              // زر تعديل دقائق الصلاة
              IconButton(
                onClick = { showOffsetsDialog = true },
                modifier = Modifier.size(34.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Tune,
                  contentDescription = "تعديل دقائق الصلاة",
                  tint = if (minuteOffsets.values.any { it != 0 }) IslamicGold else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp)
                )
              }

              // زر تحديث الموقع عبر الـ GPS
              IconButton(
                onClick = {
                  locationPermissionLauncher.launch(
                    arrayOf(
                      Manifest.permission.ACCESS_FINE_LOCATION,
                      Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                  )
                },
                modifier = Modifier
                  .size(34.dp)
                  .testTag("refresh_location_btn")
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
        }
      }
    }

    // تنبيه تفعيل وتحديث الموقع الفعلي عبر GPS إذا كان يدوياً
    if (!userLocation.isDetected) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = IslamicGreen.copy(alpha = 0.08f)),
          border = BorderStroke(1.dp, IslamicGreen.copy(alpha = 0.3f))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.GpsFixed,
                contentDescription = null,
                tint = IslamicGreen,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "للحصول على مواقيت الصلاة بدقة الثواني حسب موقعك الجغرافي الفعلي، حدد الموقع عبر GPS",
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 16.sp
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                locationPermissionLauncher.launch(
                  arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                  )
                )
              },
              colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
              modifier = Modifier.height(32.dp)
            ) {
              Text("تحديد GPS", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    // 2. Next Prayer Countdown Card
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
              text = HijriCalendarHelper.getTodayHijriDateString(),
              color = IslamicGold,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = gregorianDateStr,
              color = Color.White.copy(alpha = 0.85f),
              fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = Color.White.copy(alpha = 0.15f)
            ) {
              Text(
                text = "الصلاة القادمة: صلاة ${prayerTimes.nextPrayerName}",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = prayerTimes.timeRemainingToNext,
              color = Color.White,
              fontSize = 38.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "مواقيت فلكية دقيقة بدقة الثواني بنظام Meeus & NOAA",
              color = Color.White.copy(alpha = 0.85f),
              fontSize = 11.sp
            )
          }
        }
      }
    }

    // 3. Adhan Player Card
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
                text = adhanPlayerState.selectedVoice.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "${adhanPlayerState.muadhinName} • اضغط لتغيير الصوت",
                fontSize = 12.sp,
                color = IslamicGreen
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { showVoiceDialog = true }) {
              Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = "اختيار صوت الأذان",
                tint = IslamicGold
              )
            }

            Spacer(modifier = Modifier.width(4.dp))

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
    }

    // 3.5 Prayer Notifications Card (بطاقة تنبيهات الأذان والصلوات الأنيقة)
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (isNotificationsEnabled) IslamicGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, if (isNotificationsEnabled) IslamicGreen.copy(alpha = 0.35f) else Color.LightGray.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isNotificationsEnabled) IslamicGreen else Color.LightGray.copy(alpha = 0.45f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = if (isNotificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "تنبيهات الأذان والصلوات",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = if (isNotificationsEnabled) "صوت الأذان وإشعار عند دخول وقت كل صلاة" else "التنبيهات متوقفة حالياً",
                fontSize = 11.5.sp,
                color = if (isNotificationsEnabled) IslamicGreen else Color.Gray,
                maxLines = 1
              )
            }
          }

          Switch(
            checked = isNotificationsEnabled,
            onCheckedChange = { isChecked ->
              if (isChecked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              }
              onToggleNotifications(isChecked)
            },
            colors = SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = IslamicGreen
            ),
            modifier = Modifier.testTag("prayer_notifications_switch")
          )
        }
      }
    }

    // 4. Prayer Times Schedule List
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PrayerRowItem("الفجر", prayerTimes.fajr, prayerTimes.nextPrayerName == "الفجر", Icons.Default.WbTwilight, minuteOffsets["الفجر"] ?: 0)
        PrayerRowItem("الشروق", prayerTimes.sunrise, prayerTimes.nextPrayerName == "الشروق", Icons.Default.WbSunny, minuteOffsets["الشروق"] ?: 0)
        PrayerRowItem("الظهر", prayerTimes.dhuhr, prayerTimes.nextPrayerName == "الظهر", Icons.Default.WbSunny, minuteOffsets["الظهر"] ?: 0)
        PrayerRowItem("العصر", prayerTimes.asr, prayerTimes.nextPrayerName == "العصر", Icons.Default.BrightnessMedium, minuteOffsets["العصر"] ?: 0)
        PrayerRowItem("المغرب", prayerTimes.maghrib, prayerTimes.nextPrayerName == "المغرب", Icons.Default.Brightness4, minuteOffsets["المغرب"] ?: 0)
        PrayerRowItem("العشاء", prayerTimes.isha, prayerTimes.nextPrayerName == "العشاء", Icons.Default.NightsStay, minuteOffsets["العشاء"] ?: 0)
      }
    }
  }

  // Calculation Method Dialog
  if (showMethodDialog) {
    AlertDialog(
      onDismissRequest = { showMethodDialog = false },
      title = { Text("طريقة حساب المواقيت الفلكية", fontWeight = FontWeight.Bold, color = IslamicGreen) },
      text = {
        Column {
          CalculationMethod.entries.forEach { method ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onMethodChange(method)
                  showMethodDialog = false
                }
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

  // City Chooser Dialog
  if (showCityDialog) {
    AlertDialog(
      onDismissRequest = { showCityDialog = false },
      title = { Text("اختر المدينة أو العاصمة", fontWeight = FontWeight.Bold, color = IslamicGreen) },
      text = {
        LazyColumn(modifier = Modifier.heightIn(max = 350.dp)) {
          items(LocationService.POPULAR_CITIES) { city ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onSelectCity?.invoke(city)
                  showCityDialog = false
                }
                .padding(vertical = 10.dp, horizontal = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column {
                Text(
                  text = city.name,
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = city.country,
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = null,
                tint = IslamicGreen
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showCityDialog = false }) {
          Text("إغلاق", color = IslamicGreen)
        }
      }
    )
  }

  // Fine-tuning offsets Dialog
  if (showOffsetsDialog) {
    AlertDialog(
      onDismissRequest = { showOffsetsDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Tune, contentDescription = null, tint = IslamicGreen)
          Spacer(modifier = Modifier.width(8.dp))
          Text("ضبط المواعيد بالدقائق", fontWeight = FontWeight.Bold, color = IslamicGreen, fontSize = 17.sp)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "يمكنك تقديم أو تأخير أي صلاة بالدقائق لتطابق توقيت مسجدك تماماً:",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(4.dp))
          val prayerList = listOf("الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء")
          prayerList.forEach { pName ->
            val offset = minuteOffsets[pName] ?: 0
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(text = pName, fontWeight = FontWeight.Medium, fontSize = 14.sp)
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { onAdjustOffset(pName, -1) },
                  modifier = Modifier.size(32.dp)
                ) {
                  Icon(Icons.Default.Remove, contentDescription = "إنقاص دقيقة", tint = MaterialTheme.colorScheme.onSurface)
                }
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = if (offset != 0) IslamicGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                  modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                  Text(
                    text = if (offset > 0) "+$offset د" else if (offset < 0) "$offset د" else "0",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (offset != 0) IslamicGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                  )
                }
                IconButton(
                  onClick = { onAdjustOffset(pName, 1) },
                  modifier = Modifier.size(32.dp)
                ) {
                  Icon(Icons.Default.Add, contentDescription = "زيادة دقيقة", tint = IslamicGreen)
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showOffsetsDialog = false }) {
          Text("حفظ وإغلاق", color = IslamicGreen, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { onResetOffsets() }) {
          Text("إعادة الضبط", color = MaterialTheme.colorScheme.error)
        }
      }
    )
  }

  // Voice Selection Dialog (اختيار صوت الأذان المريح للأذن)
  if (showVoiceDialog) {
    AlertDialog(
      onDismissRequest = { showVoiceDialog = false },
      title = { Text("اختر صوت الأذان (ما يريح أذنك)", fontWeight = FontWeight.Bold, color = IslamicGreen) },
      text = {
        Column {
          com.example.audio.AdhanVoice.entries.forEach { voice ->
            val isSelected = adhanPlayerState.selectedVoice == voice
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onSelectVoice?.invoke(voice)
                  showVoiceDialog = false
                }
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = isSelected,
                onClick = {
                  onSelectVoice?.invoke(voice)
                  showVoiceDialog = false
                },
                colors = RadioButtonDefaults.colors(selectedColor = IslamicGreen)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = voice.title,
                  fontSize = 14.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color = if (isSelected) IslamicGreen else MaterialTheme.colorScheme.onSurface
                )
                Text(text = voice.muadhin, fontSize = 11.sp, color = Color.Gray)
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showVoiceDialog = false }) {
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
  isNext: Boolean,
  icon: ImageVector,
  offset: Int = 0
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
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (isNext) IslamicGold.copy(alpha = 0.2f) else IslamicGreen.copy(alpha = 0.08f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isNext) IslamicGold else IslamicGreen,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "صلاة $name",
              fontSize = 16.sp,
              fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
              color = if (isNext) IslamicGreen else MaterialTheme.colorScheme.onSurface
            )
            if (offset != 0) {
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (offset > 0) "(+$offset د)" else "($offset د)",
                fontSize = 11.sp,
                color = IslamicGold,
                fontWeight = FontWeight.Bold
              )
            }
          }
          if (isNext) {
            Text(
              text = "الصلاة القادمة",
              fontSize = 11.sp,
              color = IslamicGold,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }

      Text(
        text = time,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = if (isNext) IslamicGreen else MaterialTheme.colorScheme.onSurface
      )
    }
  }
}
