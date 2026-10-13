package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.azkar.AzkarCategory
import com.example.azkar.AzkarItem
import com.example.azkar.AzkarManager
import com.example.ui.dialogs.AzkarItemCard
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IslamicGold

@Composable
fun AzkarScreen(
  azkarManager: AzkarManager,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val selectedCategory by azkarManager.selectedCategory.collectAsStateWithLifecycle()
  val azkarItems by azkarManager.azkarItems.collectAsStateWithLifecycle()
  val reminderSettings by azkarManager.reminderSettings.collectAsStateWithLifecycle()

  var showReminderDialog by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(6.dp))
      // Hero Card for Azkar Hub
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmeraldDark,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "الأذكار وحصن المسلم",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
              Text(
                text = "﴿ أَلا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ﴾",
                style = MaterialTheme.typography.bodyMedium,
                color = IslamicGold
              )
            }

            IconButton(
              onClick = { showReminderDialog = true },
              modifier = Modifier
                .size(42.dp)
                .background(Color.White.copy(alpha = 0.15f), CircleShape)
            ) {
              Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = "ضبط التذكيرات اليومية",
                tint = IslamicGold
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Daily Reminder Status Pill
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White.copy(alpha = 0.1f),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showReminderDialog = true }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.NotificationsActive,
                  contentDescription = null,
                  tint = IslamicGold,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "التذكير اليومي: صباحاً (${String.format("%02d:%02d", reminderSettings.morningHour, reminderSettings.morningMinute)}) • مساءً (${String.format("%02d:%02d", reminderSettings.eveningHour, reminderSettings.eveningMinute)})",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White
                )
              }
              Text(
                text = "تعديل",
                style = MaterialTheme.typography.labelSmall,
                color = IslamicGold,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }

    // Categories Horizontal Selector
    item {
      Text(
        text = "أقسام الأذكار والأوراد اليومية:",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = EmeraldPrimary
      )
      Spacer(modifier = Modifier.height(6.dp))
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(AzkarCategory.entries) { category ->
          val isSelected = selectedCategory == category
          FilterChip(
            selected = isSelected,
            onClick = { azkarManager.selectCategory(category) },
            label = {
              Text(
                text = category.titleArabic,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = EmeraldContainer,
              selectedLabelColor = EmeraldPrimary
            )
          )
        }
      }
    }

    // Category Summary & Reset Header
    item {
      val completed = azkarItems.count { it.currentCount >= it.countTarget }
      val total = azkarItems.size
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = selectedCategory.titleArabic,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "${selectedCategory.subtitleArabic} ($completed من $total مكتمل)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        TextButton(onClick = { azkarManager.resetCategoryCounts(selectedCategory) }) {
          Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("تصفير العدادات", style = MaterialTheme.typography.labelMedium)
        }
      }
    }

    // Azkar List Items
    items(azkarItems, key = { it.id }) { item ->
      AzkarItemCard(
        item = item,
        onIncrement = { azkarManager.incrementCount(item) }
      )
    }

    item {
      Spacer(modifier = Modifier.height(80.dp))
    }
  }

  // Reminder Settings Dialog
  if (showReminderDialog) {
    AlertDialog(
      onDismissRequest = { showReminderDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Alarm, contentDescription = null, tint = IslamicGold)
          Spacer(modifier = Modifier.width(8.dp))
          Text("إعدادات مواعيد الأذكار والتنبيهات", fontWeight = FontWeight.Bold)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
          Text(
            text = "قم بجدولة أوقات التنبيه التلقائي لأذكار الصباح والمساء وفق ما يناسب جدولك اليومي:",
            style = MaterialTheme.typography.bodySmall
          )

          // Morning setting card
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text("تنبيه أذكار الصباح", fontWeight = FontWeight.Bold)
                Switch(
                  checked = reminderSettings.morningEnabled,
                  onCheckedChange = {
                    azkarManager.updateReminderSettings(reminderSettings.copy(morningEnabled = it))
                  }
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "الساعة: ${String.format("%02d:%02d", reminderSettings.morningHour, reminderSettings.morningMinute)} صباحاً",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldPrimary,
                fontWeight = FontWeight.SemiBold
              )
            }
          }

          // Evening setting card
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text("تنبيه أذكار المساء", fontWeight = FontWeight.Bold)
                Switch(
                  checked = reminderSettings.eveningEnabled,
                  onCheckedChange = {
                    azkarManager.updateReminderSettings(reminderSettings.copy(eveningEnabled = it))
                  }
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "الساعة: ${String.format("%02d:%02d", reminderSettings.eveningHour, reminderSettings.eveningMinute)} مساءً",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldPrimary,
                fontWeight = FontWeight.SemiBold
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { showReminderDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
        ) {
          Text("تم وحفظ")
        }
      }
    )
  }
}
