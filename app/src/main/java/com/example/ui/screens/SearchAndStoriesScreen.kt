package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.data.AzkarRepository
import com.example.data.IslamicContentRepository
import com.example.data.local.HadithEntity
import com.example.data.local.SunnahEntity
import com.example.model.Zikr
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.util.NetworkConnectivityObserver

enum class IslamicSection(val title: String) {
  AZKAR("الأذكار والسبحة"),
  HADITH("الأحاديث النبوية"),
  SUNAN("السنن اليومية"),
  STORIES("قصص وعِبَر"),
  VIDEOS("مرئيات يوتيوب")
}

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
  roomHadiths: List<HadithEntity> = emptyList(),
  roomSunan: List<SunnahEntity> = emptyList(),
  onToggleHadithFavorite: (Int, Boolean) -> Unit = { _, _ -> },
  onToggleSunnahCompleted: (Int, Boolean) -> Unit = { _, _ -> },
  onToggleSunnahFavorite: (Int, Boolean) -> Unit = { _, _ -> },
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val connectivityObserver = remember { NetworkConnectivityObserver(context) }
  val isConnected by connectivityObserver.isConnected.collectAsState(initial = connectivityObserver.isCurrentlyConnected())

  var activeSection by remember { mutableStateOf(IslamicSection.AZKAR) }
  val clipboardManager = LocalClipboardManager.current
  var copiedToast by remember { mutableStateOf<String?>(null) }

  // Gracefully hide and switch away from VIDEOS when offline, matching the user condition
  LaunchedEffect(isConnected) {
    if (!isConnected && activeSection == IslamicSection.VIDEOS) {
      activeSection = IslamicSection.AZKAR
    }
  }

  // Clear toast after 2 seconds
  LaunchedEffect(copiedToast) {
    if (copiedToast != null) {
      kotlinx.coroutines.delay(2000)
      copiedToast = null
    }
  }

  val azkarCategories = listOf("أذكار الصباح", "أذكار المساء", "أذكار بعد الصلاة", "أذكار النوم", "الرقية والأدعية")
  var showPhraseDialog by remember { mutableStateOf(false) }

  val availableSections = remember(isConnected) {
    // مرئيات يوتيوب تم جعلها تعليق بناءً على طلبك دون حذف أي حرف من الكود
    /*
    if (isConnected) {
      IslamicSection.entries
    } else {
      IslamicSection.entries.filter { it != IslamicSection.VIDEOS }
    }
    */
    listOf(
      IslamicSection.AZKAR,
      IslamicSection.HADITH,
      IslamicSection.SUNAN,
      IslamicSection.STORIES
      /* IslamicSection.VIDEOS */
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
  ) {
    // 1. Top Section Selector (Scrollable Tabs)
    LazyRow(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 10.dp, bottom = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(availableSections) { section ->
        val isSelected = activeSection == section
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (isSelected) IslamicGreen else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
          ),
          modifier = Modifier
            .clickable { activeSection = section }
            .testTag("islamic_section_${section.name}")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            if (section == IslamicSection.VIDEOS) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(if (isSelected) Color.White else Color(0xFFE53935))
              )
              Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
              text = section.title,
              fontSize = 12.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center
            )
          }
        }
      }
    }

    // Copied feedback banner
    AnimatedVisibility(visible = copiedToast != null) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(containerColor = IslamicGold.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(8.dp)
      ) {
        Text(
          text = copiedToast.orEmpty(),
          color = IslamicGreen,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(8.dp),
          textAlign = TextAlign.Center
        )
      }
    }

    // 2. Body based on activeSection
    when (activeSection) {
      IslamicSection.AZKAR -> {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          contentPadding = PaddingValues(bottom = 80.dp)
        ) {
          // Electronic Tasbih Card
          item {
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "السبحة الإلكترونية المباركة",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = IslamicGreen
                  )
                  IconButton(onClick = onResetTasbih, modifier = Modifier.testTag("reset_tasbih_btn")) {
                    Icon(Icons.Default.Refresh, contentDescription = "تصفير السبحة", tint = Color.Gray)
                  }
                }

                TextButton(onClick = { showPhraseDialog = true }) {
                  Text(
                    text = "$selectedTasbihPhrase  ▼",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = IslamicGold
                  )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                  modifier = Modifier
                    .size(115.dp)
                    .clip(CircleShape)
                    .background(IslamicGreen)
                    .clickable { onIncrementTasbih() }
                    .testTag("tasbih_tap_button"),
                  contentAlignment = Alignment.Center
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                      text = "$tasbihCount",
                      fontSize = 32.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color.White
                    )
                    Text(
                      text = "اضغط للتسبيح",
                      fontSize = 11.sp,
                      color = Color.White.copy(alpha = 0.85f)
                    )
                  }
                }
              }
            }
          }

          // Azkar Sub-categories Chips
          item {
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              items(azkarCategories) { cat ->
                val isSelected = cat == currentCategory
                FilterChip(
                  selected = isSelected,
                  onClick = { onCategorySelected(cat) },
                  label = { Text(cat, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = IslamicGreen,
                    selectedLabelColor = Color.White
                  ),
                  shape = RoundedCornerShape(20.dp)
                )
              }
            }
          }

          // Azkar Items
          items(azkarList, key = { it.id }) { zikr ->
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp)
              ) {
                Text(
                  text = zikr.text,
                  fontSize = 16.sp,
                  lineHeight = 26.sp,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = zikr.reward,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.weight(1f)
                  )

                  Button(
                    onClick = { onIncrementZikr(zikr.id) },
                    enabled = zikr.count > 0,
                    colors = ButtonDefaults.buttonColors(
                      containerColor = if (zikr.count > 0) IslamicGreen else Color.LightGray
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                  ) {
                    if (zikr.count > 0) {
                      Text("التكرار: ${zikr.count}", fontSize = 12.sp, color = Color.White)
                    } else {
                      Icon(Icons.Default.Check, contentDescription = "تم", tint = Color.DarkGray, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("اكتمل", fontSize = 12.sp, color = Color.DarkGray)
                    }
                  }
                }
              }
            }
          }
        }
      }

      IslamicSection.HADITH -> {
        var hadithFilter by remember { mutableStateOf("الكل") }
        val displayedHadiths = remember(roomHadiths, hadithFilter) {
          val baseList = if (roomHadiths.isNotEmpty()) {
            roomHadiths
          } else {
            IslamicContentRepository.hadithsList.map { h ->
              HadithEntity(h.id, h.text, h.narrator, h.source, h.category, h.benefit, false)
            }
          }
          when (hadithFilter) {
            "المفضلة ❤️" -> baseList.filter { it.isFavorite }
            "الكل" -> baseList
            else -> baseList.filter { it.category == hadithFilter }
          }
        }

        val hadithCategories = listOf("الكل", "المفضلة ❤️", "الإخلاص والنية", "فضل العلم", "الأخلاق والمحبة", "فضل الذكر", "فضل القرآن")
        val dailyHadith = remember(roomHadiths) {
          if (roomHadiths.isNotEmpty()) roomHadiths.first() else null
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          contentPadding = PaddingValues(bottom = 80.dp)
        ) {
          // Daily Hadith Highlight Card (حديث اليوم المبارك)
          if (dailyHadith != null && hadithFilter == "الكل") {
            item {
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = IslamicGreen.copy(alpha = 0.08f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, IslamicGold.copy(alpha = 0.6f))
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Default.Star, contentDescription = null, tint = IslamicGold, modifier = Modifier.size(20.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text("حديث اليوم المبارك", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = IslamicGreen)
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = IslamicGold.copy(alpha = 0.2f)) {
                      Text("توجيه نبوي", fontSize = 11.sp, color = IslamicGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                  }
                  Spacer(modifier = Modifier.height(8.dp))
                  Text(
                    text = "« ${dailyHadith.text} »",
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = "المصدر: ${dailyHadith.source}",
                    fontSize = 11.sp,
                    color = IslamicGold,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }
          }

          // Category Filter Chips
          item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(hadithCategories) { cat ->
                val isSelected = cat == hadithFilter
                FilterChip(
                  selected = isSelected,
                  onClick = { hadithFilter = cat },
                  label = { Text(cat, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = IslamicGreen,
                    selectedLabelColor = Color.White
                  ),
                  shape = RoundedCornerShape(20.dp)
                )
              }
            }
          }

          if (displayedHadiths.isEmpty()) {
            item {
              Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("لا توجد أحاديث في هذا التصنيف حالياً", fontSize = 13.sp, color = Color.Gray)
              }
            }
          } else {
            items(displayedHadiths, key = { it.id }) { hadith ->
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = IslamicGreen.copy(alpha = 0.12f)
                    ) {
                      Text(
                        text = hadith.category,
                        fontSize = 12.sp,
                        color = IslamicGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                      )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                      // Favorite Toggle
                      IconButton(
                        onClick = { onToggleHadithFavorite(hadith.id, !hadith.isFavorite) },
                        modifier = Modifier.size(32.dp)
                      ) {
                        Icon(
                          imageVector = if (hadith.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                          contentDescription = "المفضلة",
                          tint = if (hadith.isFavorite) Color.Red else Color.Gray,
                          modifier = Modifier.size(20.dp)
                        )
                      }

                      // Share / Copy
                      IconButton(
                        onClick = {
                          clipboardManager.setText(AnnotatedString("${hadith.text}\n[${hadith.source}]"))
                          copiedToast = "تم نسخ الحديث الشريف بنجاح"
                        },
                        modifier = Modifier.size(32.dp)
                      ) {
                        Icon(Icons.Default.Share, contentDescription = "نسخ الحديث", tint = IslamicGold, modifier = Modifier.size(18.dp))
                      }
                    }
                  }

                  Spacer(modifier = Modifier.height(10.dp))

                  Text(
                    text = "« ${hadith.text} »",
                    fontSize = 16.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )

                  Spacer(modifier = Modifier.height(10.dp))

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Text(
                      text = "الراوي: ${hadith.narrator}",
                      fontSize = 12.sp,
                      color = Color.Gray
                    )
                    Text(
                      text = hadith.source,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = IslamicGold
                    )
                  }

                  Spacer(modifier = Modifier.height(8.dp))
                  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                  Spacer(modifier = Modifier.height(8.dp))

                  Text(
                    text = "💡 الفائدة والدرس: ${hadith.benefit}",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }
        }
      }

      IslamicSection.SUNAN -> {
        var sunnahFilter by remember { mutableStateOf("الكل") }
        val allSunanList = remember(roomSunan) {
          if (roomSunan.isNotEmpty()) {
            roomSunan
          } else {
            IslamicContentRepository.sunanList.map { s ->
              SunnahEntity(s.id, s.title, s.description, s.hadithProof, s.category, false, false)
            }
          }
        }

        val completedCount = allSunanList.count { it.isCompletedToday }
        val totalCount = allSunanList.size
        val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

        val displayedSunan = remember(allSunanList, sunnahFilter) {
          when (sunnahFilter) {
            "المنجزة اليوم ✅" -> allSunanList.filter { it.isCompletedToday }
            "المفضلة ❤️" -> allSunanList.filter { it.isFavorite }
            "الكل" -> allSunanList
            else -> allSunanList.filter { it.category == sunnahFilter }
          }
        }

        val sunnahCategories = listOf("الكل", "المنجزة اليوم ✅", "المفضلة ❤️", "الاستيقاظ والنوم", "الصلاة والمسجد", "الطعام والشراب")

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          contentPadding = PaddingValues(bottom = 80.dp)
        ) {
          // Daily Sunan Progress Tracker Card
          item {
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = IslamicGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "متابعة السنن اليومية",
                      fontSize = 15.sp,
                      fontWeight = FontWeight.Bold,
                      color = IslamicGreen
                    )
                  }
                  Text(
                    text = "$completedCount من $totalCount سنة",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = IslamicGold
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                  progress = { progress },
                  modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                  color = IslamicGreen,
                  trackColor = IslamicGreen.copy(alpha = 0.15f)
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = if (completedCount == totalCount) "مبارك! أنجزت جميع السنن اليومية بحمد الله 🎉" else "أحيِ سنة نبيك المصطفى ﷺ اليوم واكسب الأجر العظيم.",
                  fontSize = 11.sp,
                  color = Color.Gray
                )
              }
            }
          }

          // Category Filter Chips
          item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(sunnahCategories) { cat ->
                val isSelected = cat == sunnahFilter
                FilterChip(
                  selected = isSelected,
                  onClick = { sunnahFilter = cat },
                  label = { Text(cat, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = IslamicGreen,
                    selectedLabelColor = Color.White
                  ),
                  shape = RoundedCornerShape(20.dp)
                )
              }
            }
          }

          if (displayedSunan.isEmpty()) {
            item {
              Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("لا توجد سنن في هذا التصنيف حالياً", fontSize = 13.sp, color = Color.Gray)
              }
            }
          } else {
            items(displayedSunan, key = { it.id }) { sunnah ->
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                  containerColor = if (sunnah.isCompletedToday) IslamicGreen.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = sunnah.title,
                      fontSize = 15.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (sunnah.isCompletedToday) IslamicGreen else MaterialTheme.colorScheme.onSurface
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      // Favorite
                      IconButton(
                        onClick = { onToggleSunnahFavorite(sunnah.id, !sunnah.isFavorite) },
                        modifier = Modifier.size(32.dp)
                      ) {
                        Icon(
                          imageVector = if (sunnah.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                          contentDescription = "المفضلة",
                          tint = if (sunnah.isFavorite) Color.Red else Color.Gray,
                          modifier = Modifier.size(18.dp)
                        )
                      }
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = IslamicGold.copy(alpha = 0.15f)
                      ) {
                        Text(
                          text = sunnah.category,
                          fontSize = 11.sp,
                          color = IslamicGold,
                          fontWeight = FontWeight.Bold,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                      }
                    }
                  }

                  Spacer(modifier = Modifier.height(8.dp))

                  Text(
                    text = sunnah.description,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )

                  Spacer(modifier = Modifier.height(10.dp))

                  Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                  ) {
                    Text(
                      text = "📜 الدليل: ${sunnah.hadithProof}",
                      fontSize = 12.sp,
                      lineHeight = 18.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.padding(10.dp)
                    )
                  }

                  Spacer(modifier = Modifier.height(12.dp))

                  // Completion Action Button (تسجيل إنجاز السنة اليومية)
                  Button(
                    onClick = { onToggleSunnahCompleted(sunnah.id, !sunnah.isCompletedToday) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = if (sunnah.isCompletedToday) IslamicGreen else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp)
                  ) {
                    Icon(
                      imageVector = if (sunnah.isCompletedToday) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                      contentDescription = null,
                      tint = if (sunnah.isCompletedToday) Color.White else Color.Gray,
                      modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = if (sunnah.isCompletedToday) "تم تطبيق السنة اليوم بنجاح ✓" else "تسجيل كـ مُطبقة اليوم",
                      color = if (sunnah.isCompletedToday) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
              }
            }
          }
        }
      }

      IslamicSection.STORIES -> {
        var storyFilter by remember { mutableStateOf("الكل") }
        val filteredStories = remember(storyFilter) {
          when (storyFilter) {
            "قصص الأنبياء" -> IslamicContentRepository.storiesList.filter { it.category == "قصص الأنبياء" }
            "سير الصحابة" -> IslamicContentRepository.storiesList.filter { it.category == "سير الصحابة" }
            else -> IslamicContentRepository.storiesList
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          contentPadding = PaddingValues(bottom = 80.dp)
        ) {
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              listOf("الكل", "قصص الأنبياء", "سير الصحابة").forEach { filter ->
                FilterChip(
                  selected = storyFilter == filter,
                  onClick = { storyFilter = filter },
                  label = { Text(filter, fontSize = 12.sp) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = IslamicGreen,
                    selectedLabelColor = Color.White
                  ),
                  shape = RoundedCornerShape(16.dp)
                )
              }
            }
          }

          items(filteredStories, key = { it.id }) { story ->
            var isExpanded by remember { mutableStateOf(false) }

            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = story.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = IslamicGreen
                  )
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (story.category == "قصص الأنبياء") IslamicGreen.copy(alpha = 0.12f) else IslamicGold.copy(alpha = 0.15f)
                  ) {
                    Text(
                      text = story.category,
                      fontSize = 11.sp,
                      color = if (story.category == "قصص الأنبياء") IslamicGreen else IslamicGold,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                  text = story.subtitle,
                  fontSize = 13.sp,
                  color = Color.Gray,
                  fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                  text = story.fullText,
                  fontSize = 14.sp,
                  lineHeight = 24.sp,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = if (isExpanded) Int.MAX_VALUE else 3
                )

                TextButton(
                  onClick = { isExpanded = !isExpanded },
                  modifier = Modifier.align(Alignment.End)
                ) {
                  Text(
                    text = if (isExpanded) "عرض أقل ▲" else "اقرأ القصة كاملة والعِبَر ▼",
                    fontSize = 12.sp,
                    color = IslamicGold,
                    fontWeight = FontWeight.Bold
                  )
                }

                AnimatedVisibility(visible = isExpanded) {
                  Column(modifier = Modifier.padding(top = 8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                      text = "🎯 الدروس والعِبَر المستفادة:",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = IslamicGreen
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    story.lessons.forEach { lesson ->
                      Row(
                        modifier = Modifier
                          .fillMaxWidth()
                          .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top
                      ) {
                        Text("• ", color = IslamicGold, fontWeight = FontWeight.Bold)
                        Text(lesson, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      IslamicSection.VIDEOS -> {
        /*
        // تم الاحتفاظ بكود مرئيات يوتيوب كاملاً كتعليق دون حذف أي حرف:
        VideoFeedScreen(modifier = Modifier.fillMaxSize())
        */
        Box(
          modifier = Modifier.fillMaxSize().padding(24.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "تم تعطيل قسم المرئيات مؤقتاً كتعليق بناءً على طلبك",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
          )
        }
      }
    }
  }

  // Tasbih Phrase Selection Dialog
  if (showPhraseDialog) {
    AlertDialog(
      onDismissRequest = { showPhraseDialog = false },
      title = { Text("اختر صيغة التسبيح", fontWeight = FontWeight.Bold, color = IslamicGreen) },
      text = {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          items(AzkarRepository.tasbihItems) { phrase ->
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onTasbihPhraseSelected(phrase)
                  showPhraseDialog = false
                },
              shape = RoundedCornerShape(10.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (phrase == selectedTasbihPhrase) IslamicGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
              )
            ) {
              Text(
                text = phrase,
                modifier = Modifier.padding(14.dp),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (phrase == selectedTasbihPhrase) IslamicGreen else MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showPhraseDialog = false }) {
          Text("إغلاق", color = IslamicGreen)
        }
      }
    )
  }
}
