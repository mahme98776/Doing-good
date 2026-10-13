package com.example.ui.dialogs

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.azkar.AzkarCategory
import com.example.azkar.AzkarItem
import com.example.azkar.AzkarManager
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IslamicGold

@Composable
fun MorningEveningAzkarDialog(
  azkarManager: AzkarManager,
  initialCategory: AzkarCategory = AzkarCategory.MORNING,
  onDismiss: () -> Unit
) {
  var activeCategory by remember { mutableStateOf(initialCategory) }
  var showSettingsDialog by remember { mutableStateOf(false) }

  val azkarItems by azkarManager.azkarItems.collectAsStateWithLifecycle()
  val reminderSettings by azkarManager.reminderSettings.collectAsStateWithLifecycle()

  LaunchedEffect(activeCategory) {
    azkarManager.selectCategory(activeCategory)
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.9f)
        .padding(vertical = 12.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp)
      ) {
        // Top Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (activeCategory == AzkarCategory.MORNING) GoldContainer else EmeraldContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = if (activeCategory == AzkarCategory.MORNING) Icons.Default.WbSunny else Icons.Default.NightsStay,
                contentDescription = null,
                tint = if (activeCategory == AzkarCategory.MORNING) Color(0xFFB45309) else EmeraldPrimary,
                modifier = Modifier.size(22.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = if (activeCategory == AzkarCategory.MORNING) "حصن الصباح" else "حصن المساء",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = activeCategory.subtitleArabic,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Row {
            IconButton(onClick = { showSettingsDialog = true }) {
              Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = "ضبط أوقات التذكير",
                tint = IslamicGold
              )
            }
            IconButton(onClick = onDismiss) {
              Icon(imageVector = Icons.Default.Close, contentDescription = "إغلاق")
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Segmented Switcher for Morning / Evening
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          listOf(AzkarCategory.MORNING, AzkarCategory.EVENING).forEach { cat ->
            val isSelected = activeCategory == cat
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isSelected) EmeraldPrimary else Color.Transparent,
              modifier = Modifier
                .weight(1f)
                .clickable { activeCategory = cat }
            ) {
              Row(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = if (cat == AzkarCategory.MORNING) Icons.Default.WbSunny else Icons.Default.NightsStay,
                  contentDescription = null,
                  tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = cat.titleArabic,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Progress bar for completed azkar in category
        val completedCount = azkarItems.count { it.currentCount >= it.countTarget }
        val totalCount = azkarItems.size
        val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = EmeraldDark.copy(alpha = 0.08f),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "الإنجاز: $completedCount من $totalCount أذكار مكتملة",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = EmeraldPrimary
              )
              Spacer(modifier = Modifier.height(6.dp))
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = IslamicGold,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            TextButton(
              onClick = { azkarManager.resetCategoryCounts(activeCategory) }
            ) {
              Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("إعادة", style = MaterialTheme.typography.labelSmall)
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Azkar list
        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(azkarItems, key = { it.id }) { item ->
            AzkarItemCard(
              item = item,
              onIncrement = { azkarManager.incrementCount(item) }
            )
          }
        }
      }
    }
  }

  // Quick Daily Reminder Dialog
  if (showSettingsDialog) {
    AlertDialog(
      onDismissRequest = { showSettingsDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = IslamicGold)
          Spacer(modifier = Modifier.width(8.dp))
          Text("مواعيد التذكير اليومي بالأذكار", fontWeight = FontWeight.Bold)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Text(
            text = "يتم إرسال إشعار تذكيري في الوقت المحدد لتذكيرك بالأذكار وحصنك الحصين:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          // Morning setting
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column {
                Text("تنبيه أذكار الصباح", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                Text(
                  String.format("%02d:%02d صباحاً", reminderSettings.morningHour, reminderSettings.morningMinute),
                  style = MaterialTheme.typography.bodySmall,
                  color = EmeraldPrimary
                )
              }
              Switch(
                checked = reminderSettings.morningEnabled,
                onCheckedChange = {
                  azkarManager.updateReminderSettings(reminderSettings.copy(morningEnabled = it))
                }
              )
            }
          }

          // Evening setting
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column {
                Text("تنبيه أذكار المساء", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                Text(
                  String.format("%02d:%02d مساءً", reminderSettings.eveningHour % 12, reminderSettings.eveningMinute),
                  style = MaterialTheme.typography.bodySmall,
                  color = EmeraldPrimary
                )
              }
              Switch(
                checked = reminderSettings.eveningEnabled,
                onCheckedChange = {
                  azkarManager.updateReminderSettings(reminderSettings.copy(eveningEnabled = it))
                }
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { showSettingsDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
        ) {
          Text("حفظ وإغلاق")
        }
      }
    )
  }
}

@Composable
fun AzkarItemCard(
  item: AzkarItem,
  onIncrement: () -> Unit
) {
  val isCompleted = item.currentCount >= item.countTarget
  val remaining = maxOf(0, item.countTarget - item.currentCount)

  val cardBg by animateColorAsState(
    if (isCompleted) EmeraldContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
    label = "azkarCardBg"
  )

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = cardBg,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = 1.dp,
        color = if (isCompleted) EmeraldPrimary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
        shape = RoundedCornerShape(16.dp)
      )
      .clickable(enabled = !isCompleted) { onIncrement() }
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Zikr Text in clear legible Arabic
      Text(
        text = item.textArabic,
        style = MaterialTheme.typography.bodyLarge.copy(
          fontSize = 17.sp,
          lineHeight = 30.sp
        ),
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Start,
        color = MaterialTheme.colorScheme.onSurface
      )

      if (item.virtue.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = IslamicGold.copy(alpha = 0.12f)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Star,
              contentDescription = null,
              tint = IslamicGold,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "${item.virtue} (${item.reference})",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF92400E)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Bottom Row: Counter Button and Target Indicator
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
          ) {
            Text(
              text = "التكرار: ${item.countTarget} مرة",
              style = MaterialTheme.typography.labelSmall,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }

          if (isCompleted) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = EmeraldPrimary
            ) {
              Text(
                text = "✓ اكتمل الذكر",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }
        }

        // Tactile Counter Pill Button
        Button(
          onClick = onIncrement,
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isCompleted) EmeraldPrimary else IslamicGold,
            contentColor = Color.White
          ),
          shape = RoundedCornerShape(20.dp),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
        ) {
          Icon(
            imageVector = if (isCompleted) Icons.Default.Check else Icons.Default.TouchApp,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isCompleted) "تم (${item.currentCount})" else "اضغط ($remaining متبقي)",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium
          )
        }
      }
    }
  }
}
