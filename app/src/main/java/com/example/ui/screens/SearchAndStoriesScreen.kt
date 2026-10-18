package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AzkarRepository
import com.example.model.Zikr
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen

@Composable
fun SearchAndStoriesScreen(
  azkarList: List<Zikr>,
  currentCategory: String,
  tasbihCount: Int,
  selectedTasbihPhrase: String,
  onCategorySelected: (String) -> Unit,
  onIncrementZikr: (Int) -> Unit,
  onIncrementTasbih: () -> Unit,
  onResetTasbih: () -> Unit,
  onTasbihPhraseSelected: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val categories = listOf("أذكار الصباح", "أذكار المساء", "أذكار بعد الصلاة")
  var showPhraseDialog by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
  ) {
    // 1. Electronic Tasbih Hero Card
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "السبحة الإلكترونية",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGreen
            )
            IconButton(onClick = onResetTasbih, modifier = Modifier.testTag("reset_tasbih_btn")) {
              Icon(Icons.Default.Refresh, contentDescription = "تصفير السبحة", tint = Color.Gray)
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Clickable current phrase to change
          TextButton(onClick = { showPhraseDialog = true }) {
            Text(
              text = "$selectedTasbihPhrase  ▼",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGold
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Huge Circular Tap Button for Tasbih
          Box(
            modifier = Modifier
              .size(130.dp)
              .clip(CircleShape)
              .background(IslamicGreen)
              .clickable { onIncrementTasbih() }
              .testTag("increment_tasbih_btn"),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "$tasbihCount",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
              )
              Text(
                text = "سبّح",
                fontSize = 13.sp,
                color = IslamicGold
              )
            }
          }
        }
      }
    }

    // 2. Azkar Category Tabs
    item {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        items(categories) { cat ->
          val isSelected = cat == currentCategory
          FilterChip(
            selected = isSelected,
            onClick = { onCategorySelected(cat) },
            label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = IslamicGreen,
              selectedLabelColor = Color.White
            )
          )
        }
      }
    }

    // 3. Azkar Items List
    items(azkarList, key = { it.id }) { zikr ->
      ZikrItemCard(
        zikr = zikr,
        onTap = { onIncrementZikr(zikr.id) }
      )
    }
  }

  // Phrase selection dialog
  if (showPhraseDialog) {
    AlertDialog(
      onDismissRequest = { showPhraseDialog = false },
      title = { Text("اختر الذكر للسبحة", fontWeight = FontWeight.Bold, color = IslamicGreen) },
      text = {
        Column {
          AzkarRepository.tasbihItems.forEach { phrase ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onTasbihPhraseSelected(phrase)
                  showPhraseDialog = false
                }
                .padding(vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = (phrase == selectedTasbihPhrase),
                onClick = {
                  onTasbihPhraseSelected(phrase)
                  showPhraseDialog = false
                }
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = phrase, fontSize = 15.sp)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showPhraseDialog = false }) {
          Text("إلغاء", color = IslamicGreen)
        }
      }
    )
  }
}

@Composable
fun ZikrItemCard(
  zikr: Zikr,
  onTap: () -> Unit
) {
  val isCompleted = zikr.currentCount >= zikr.count

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onTap() }
      .testTag("zikr_card_${zikr.id}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isCompleted) IslamicGreen.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp)
    ) {
      Text(
        text = zikr.text,
        fontSize = 17.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface
      )

      if (zikr.reward.isNotBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "الفضل: ${zikr.reward}",
          fontSize = 12.sp,
          color = IslamicGold
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "${zikr.currentCount} / ${zikr.count}",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = if (isCompleted) IslamicGreen else MaterialTheme.colorScheme.onSurfaceVariant
        )

        Button(
          onClick = onTap,
          enabled = !isCompleted,
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isCompleted) Color.Gray else IslamicGreen
          ),
          shape = RoundedCornerShape(12.dp)
        ) {
          if (isCompleted) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(4.dp))
            Text("تم")
          } else {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(4.dp))
            Text("تكرار")
          }
        }
      }
    }
  }
}
