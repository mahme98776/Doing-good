package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HizbDefinition
import com.example.data.JuzDefinition
import com.example.data.QuranJuzHizbData
import com.example.data.QuranRepository
import com.example.data.local.QuranRoomRepository
import com.example.model.Surah
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen

enum class QuranBrowseMode(val title: String) {
  SURAHS("السور (١١٤)"),
  JUZ("الأجزاء (٣٠)"),
  HIZB("الأحزاب (٦٠)"),
  FAVORITES("المفضلة ❤️")
}

@Composable
fun QuranListScreen(
  surahs: List<Surah>,
  onSurahClick: (Surah) -> Unit,
  onPlaySurah: (Surah) -> Unit,
  onAyahClick: (Int, Int) -> Unit,
  onSearchAyahs: (String) -> List<QuranRepository.AyahSearchResult>,
  favoriteAyahsList: List<com.example.data.local.FavoriteAyahEntity> = emptyList(),
  onRemoveFavorite: (Int, Int) -> Unit = { _, _ -> },
  userLocation: com.example.location.UserLocation? = null,
  prayerTimes: com.example.model.PrayerTimes? = null,
  qiblaState: com.example.compass.QiblaState? = null,
  onOpenPrayersTab: () -> Unit = {},
  onOpenQiblaTab: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  var searchQuery by remember { mutableStateOf("") }
  var browseMode by remember { mutableStateOf(QuranBrowseMode.SURAHS) }
  var selectedFilterTab by remember { mutableIntStateOf(0) }

  val cleanQuery = remember(searchQuery) {
    QuranRepository.normalizeArabic(searchQuery)
  }

  val matchingSurahs = remember(cleanQuery, surahs) {
    if (cleanQuery.isBlank()) surahs
    else {
      surahs.filter {
        QuranRepository.normalizeArabic(it.nameArabic).contains(cleanQuery) ||
            it.nameEnglish.contains(cleanQuery, ignoreCase = true) ||
            it.number.toString() == cleanQuery
      }
    }
  }

  val matchingAyahs = remember(searchQuery) {
    if (searchQuery.trim().length >= 2) {
      onSearchAyahs(searchQuery.trim())
    } else {
      emptyList()
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    // Unified Search Bar
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("surah_search_input"),
      placeholder = { Text("ابحث باسم السورة، رقمها، أو أي كلمة من أي آية...", fontSize = 13.sp) },
      leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = IslamicGreen) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Default.Clear, contentDescription = "مسح البحث", tint = Color.Gray)
          }
        }
      },
      shape = RoundedCornerShape(16.dp),
      singleLine = true,
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = IslamicGreen,
        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.6f)
      )
    )

    // Main Screen Location & Prayer Times & Qibla Banner
    if (searchQuery.isBlank() && prayerTimes != null) {
      Spacer(modifier = Modifier.height(10.dp))
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          // City and Next Prayer Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.LocationOn, contentDescription = null, tint = IslamicGreen, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = userLocation?.cityName ?: "موقعك الحالي",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
            }

            val nextTime = when (prayerTimes.nextPrayerName) {
              "الفجر" -> prayerTimes.fajr
              "الشروق" -> prayerTimes.sunrise
              "الظهر" -> prayerTimes.dhuhr
              "العصر" -> prayerTimes.asr
              "المغرب" -> prayerTimes.maghrib
              "العشاء" -> prayerTimes.isha
              else -> prayerTimes.fajr
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = IslamicGold.copy(alpha = 0.15f)
            ) {
              Text(
                text = "الصلاة القادمة: ${prayerTimes.nextPrayerName} ($nextTime)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF795548),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Mini Prayer times row & Qibla
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("الفجر ${prayerTimes.fajr}", fontSize = 10.sp, color = Color.Gray)
              Text("•", fontSize = 10.sp, color = Color.LightGray)
              Text("الظهر ${prayerTimes.dhuhr}", fontSize = 10.sp, color = Color.Gray)
              Text("•", fontSize = 10.sp, color = Color.Gray)
              Text("العصر ${prayerTimes.asr}", fontSize = 10.sp, color = Color.Gray)
              Text("•", fontSize = 10.sp, color = Color.Gray)
              Text("المغرب ${prayerTimes.maghrib}", fontSize = 10.sp, color = Color.Gray)
              Text("•", fontSize = 10.sp, color = Color.Gray)
              Text("العشاء ${prayerTimes.isha}", fontSize = 10.sp, color = Color.Gray)
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Qibla direction glance
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.clickable { onOpenQiblaTab() }
            ) {
              Icon(Icons.Default.Explore, contentDescription = null, tint = IslamicGold, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              val qAngle = qiblaState?.qiblaDirection?.toInt() ?: 136
              Text(
                text = "القبلة: $qAngle° نحو مكة المكرمة",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = IslamicGreen
              )
            }

            TextButton(
              onClick = onOpenPrayersTab,
              contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
            ) {
              Text("كل المواقيت والأذان ←", fontSize = 11.sp, color = IslamicGreen)
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Browse Mode Selector (السور / الأجزاء / الأحزاب)
    if (searchQuery.isBlank()) {
      TabRow(
        selectedTabIndex = browseMode.ordinal,
        containerColor = Color.Transparent,
        contentColor = IslamicGreen,
        divider = {}
      ) {
        QuranBrowseMode.entries.forEach { mode ->
          val isSelected = browseMode == mode
          Tab(
            selected = isSelected,
            onClick = { browseMode = mode },
            text = {
              Text(
                text = mode.title,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) IslamicGreen else Color.Gray
              )
            }
          )
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
    }

    // Filter chips when searching
    if (searchQuery.isNotBlank()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        FilterChip(
          selected = selectedFilterTab == 0,
          onClick = { selectedFilterTab = 0 },
          label = { Text("الكل (${matchingSurahs.size + matchingAyahs.size})", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = IslamicGreen,
            selectedLabelColor = Color.White
          )
        )
        FilterChip(
          selected = selectedFilterTab == 1,
          onClick = { selectedFilterTab = 1 },
          label = { Text("السور (${matchingSurahs.size})", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = IslamicGreen,
            selectedLabelColor = Color.White
          )
        )
        FilterChip(
          selected = selectedFilterTab == 2,
          onClick = { selectedFilterTab = 2 },
          label = { Text("الآيات الكريمة (${matchingAyahs.size})", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = IslamicGreen,
            selectedLabelColor = Color.White
          )
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
    }

    // Main Content List
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 85.dp)
    ) {
      if (searchQuery.isNotBlank()) {
        val showSurahs = selectedFilterTab == 0 || selectedFilterTab == 1
        val showAyahs = selectedFilterTab == 0 || selectedFilterTab == 2

        if (showSurahs && matchingSurahs.isNotEmpty()) {
          item {
            Text(
              text = "السور المطابقة (${matchingSurahs.size})",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGreen,
              modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
            )
          }
          items(matchingSurahs, key = { "surah_${it.number}" }) { surah ->
            SurahCardItem(
              surah = surah,
              onClick = { onSurahClick(surah) },
              onPlayClick = { onPlaySurah(surah) }
            )
          }
        }

        if (showAyahs && matchingAyahs.isNotEmpty()) {
          item {
            Text(
              text = "الآيات الكريمة المطابقة (${matchingAyahs.size})",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGold,
              modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
            )
          }
          items(matchingAyahs, key = { "ayah_${it.surahNumber}_${it.ayahNumber}" }) { result ->
            AyahSearchResultCard(
              result = result,
              onClick = { onAyahClick(result.surahNumber, result.ayahNumber) }
            )
          }
        }

        if (matchingSurahs.isEmpty() && matchingAyahs.isEmpty()) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                  imageVector = Icons.Default.SearchOff,
                  contentDescription = null,
                  tint = Color.Gray,
                  modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "لا توجد نتائج مطابقة لبحثك",
                  fontSize = 14.sp,
                  color = Color.Gray
                )
              }
            }
          }
        }
      } else {
        // Normal View by selected Browse Mode
        when (browseMode) {
          QuranBrowseMode.SURAHS -> {
            items(surahs, key = { it.number }) { surah ->
              SurahCardItem(
                surah = surah,
                onClick = { onSurahClick(surah) },
                onPlayClick = { onPlaySurah(surah) }
              )
            }
          }

          QuranBrowseMode.JUZ -> {
            // 30 Juz items with verified Ayah navigation
            items(QuranJuzHizbData.JUZ_LIST, key = { it.number }) { juzDef ->
              JuzCardItem(
                juz = juzDef,
                onNavigateToAyah = onAyahClick
              )
            }
          }

          QuranBrowseMode.HIZB -> {
            // 60 Hizb items with verified Ayah navigation
            items(QuranJuzHizbData.HIZB_LIST, key = { it.number }) { hizbDef ->
              HizbCardItem(
                hizb = hizbDef,
                onClick = { onAyahClick(hizbDef.startSurahNumber, hizbDef.startAyahNumber) }
              )
            }
          }

          QuranBrowseMode.FAVORITES -> {
            if (favoriteAyahsList.isEmpty()) {
              item {
                Card(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 30.dp),
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                  Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Icon(
                      imageVector = Icons.Default.FavoriteBorder,
                      contentDescription = null,
                      tint = Color(0xFFE91E63),
                      modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                      text = "لا توجد آيات مفضلة محفوظة حالياً",
                      fontWeight = FontWeight.Bold,
                      fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = "اضغط على رمز القلب ❤️ بجانب أي آية أثناء القراءة لحفظها والرجوع إليها بسهولة في أي وقت.",
                      fontSize = 13.sp,
                      color = Color.Gray,
                      textAlign = TextAlign.Center
                    )
                  }
                }
              }
            } else {
              items(favoriteAyahsList, key = { "${it.surahNumber}_${it.ayahNumber}" }) { fav ->
                Card(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAyahClick(fav.surahNumber, fav.ayahNumber) },
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                  Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Text(
                        text = "سورة ${fav.surahNameArabic} - الآية [${fav.ayahNumber}]",
                        fontWeight = FontWeight.Bold,
                        color = IslamicGreen,
                        fontSize = 15.sp
                      )
                      IconButton(
                        onClick = { onRemoveFavorite(fav.surahNumber, fav.ayahNumber) },
                        modifier = Modifier.size(32.dp)
                      ) {
                        Icon(
                          imageVector = Icons.Default.Favorite,
                          contentDescription = "إزالة من المفضلة",
                          tint = Color(0xFFE91E63)
                        )
                      }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = "﴿ ${fav.ayahText.trim()} ﴾",
                      fontSize = 18.sp,
                      lineHeight = 30.sp,
                      textAlign = TextAlign.Right,
                      modifier = Modifier.fillMaxWidth()
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun SurahCardItem(
  surah: Surah,
  onClick: () -> Unit,
  onPlayClick: () -> Unit
) {
  val juz = QuranRoomRepository.getJuzForSurah(surah.number)
  val hizb = QuranRoomRepository.getHizbForSurah(surah.number)

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("surah_item_${surah.number}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        // Surah Order Badge (كبير وواضح)
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(IslamicGreen.copy(alpha = 0.1f))
            .border(1.5.dp, IslamicGreen.copy(alpha = 0.4f), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "${surah.number}",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = IslamicGreen
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "سورة ${surah.nameArabic}",
              fontSize = 20.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = if (surah.revelationType == "مكية") IslamicGreen.copy(alpha = 0.12f) else IslamicGold.copy(alpha = 0.2f)
            ) {
              Text(
                text = surah.revelationType,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (surah.revelationType == "مكية") IslamicGreen else Color(0xFF8D6E63),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "الجزء $juz • الحزب $hizb • ${surah.numberOfAyahs} آيات • صـ ${surah.pageNumber}",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = "الجزء $juz • الحزب $hizb",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = IslamicGold
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onPlayClick,
          modifier = Modifier.size(36.dp)
        ) {
          Icon(
            imageVector = Icons.Default.PlayCircleOutline,
            contentDescription = "استماع للسورة",
            tint = IslamicGreen,
            modifier = Modifier.size(24.dp)
          )
        }
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}

@Composable
fun JuzCardItem(
  juz: JuzDefinition,
  onNavigateToAyah: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onNavigateToAyah(juz.startSurahNumber, juz.startAyahNumber) }
      .testTag("juz_card_${juz.number}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Top Row: Juz Number badge, Name, Page badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(IslamicGold.copy(alpha = 0.15f))
              .border(1.5.dp, IslamicGold, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "${juz.number}",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGold
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "${juz.name}: ${juz.openingPhrase}",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "البداية: سورة ${juz.startSurahName} (الآية ${juz.startAyahNumber})",
              fontSize = 12.sp,
              color = IslamicGreen,
              fontWeight = FontWeight.SemiBold
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = IslamicGold.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, IslamicGold.copy(alpha = 0.3f))
        ) {
          Text(
            text = "صـ ${juz.startPageNumber}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = IslamicGold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Verse Snippet (مطلع الجزء)
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
      ) {
        Text(
          text = "﴿ ${juz.firstAyahSnippet} ﴾",
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Ahzab buttons inside Juz
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        val h1 = QuranJuzHizbData.getHizb(juz.firstHizbNumber)
        val h2 = QuranJuzHizbData.getHizb(juz.secondHizbNumber)

        if (h1 != null) {
          OutlinedButton(
            onClick = { onNavigateToAyah(h1.startSurahNumber, h1.startAyahNumber) },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp, horizontal = 6.dp)
          ) {
            Text(
              text = "الحزب ${h1.number} (ص ${h1.startPageNumber})",
              fontSize = 11.sp,
              maxLines = 1
            )
          }
        }
        if (h2 != null) {
          OutlinedButton(
            onClick = { onNavigateToAyah(h2.startSurahNumber, h2.startAyahNumber) },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp, horizontal = 6.dp)
          ) {
            Text(
              text = "الحزب ${h2.number} (ص ${h2.startPageNumber})",
              fontSize = 11.sp,
              maxLines = 1
            )
          }
        }
      }

      if (juz.surahs.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "السور ونطاق الآيات في هذا الجزء:",
          fontSize = 11.sp,
          color = Color.Gray
        )
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(juz.surahs) { sRange ->
            SuggestionChip(
              onClick = { onNavigateToAyah(sRange.surahNumber, sRange.startAyah) },
              label = {
                Text(
                  text = "${sRange.surahName} (${sRange.startAyah}-${sRange.endAyah})",
                  fontSize = 11.sp
                )
              }
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Direct Action Button to open the Juz
      Button(
        onClick = { onNavigateToAyah(juz.startSurahNumber, juz.startAyahNumber) },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("open_juz_button_${juz.number}"),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
      ) {
        Icon(
          imageVector = Icons.Default.MenuBook,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
          tint = Color.White
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "قراءة الجزء ${juz.number} من سورة ${juz.startSurahName} (آية ${juz.startAyahNumber} • صـ ${juz.startPageNumber})",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White
        )
      }
    }
  }
}

@Composable
fun HizbCardItem(
  hizb: HizbDefinition,
  onClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("hizb_card_${hizb.number}"),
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
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(IslamicGreen.copy(alpha = 0.12f))
              .border(1.5.dp, IslamicGreen, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "${hizb.number}",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGreen
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column {
            Text(
              text = "الحزب رقم ${hizb.number}",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "الجزء ${hizb.juzNumber} (${if (hizb.isSecondHalf) "النصف الثاني" else "النصف الأول"}) • سورة ${hizb.startSurahName}",
              fontSize = 12.sp,
              color = Color.Gray
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = IslamicGold.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, IslamicGold.copy(alpha = 0.3f))
        ) {
          Text(
            text = "صـ ${hizb.startPageNumber}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = IslamicGold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // First verse snippet
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
      ) {
        Text(
          text = "﴿ ${hizb.firstAyahSnippet} ﴾",
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Direct Action Button
      Button(
        onClick = onClick,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("open_hizb_button_${hizb.number}"),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen)
      ) {
        Icon(
          imageVector = Icons.Default.MenuBook,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
          tint = Color.White
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "قراءة الحزب من سورة ${hizb.startSurahName} (آية ${hizb.startAyahNumber} • صـ ${hizb.startPageNumber})",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White
        )
      }
    }
  }
}

@Composable
fun AyahSearchResultCard(
  result: QuranRepository.AyahSearchResult,
  onClick: () -> Unit
) {
  var isTafseerExpanded by remember { mutableStateOf(false) }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("ayah_result_${result.surahNumber}_${result.ayahNumber}"),
    shape = RoundedCornerShape(14.dp),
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
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = IslamicGreen.copy(alpha = 0.12f)
          ) {
            Text(
              text = "سورة ${result.surahNameArabic}",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGreen,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "الآية رقم ${result.ayahNumber}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        // Action Buttons: Open in Surah AND Toggle Quick Tafseer Right Here!
        Row(verticalAlignment = Alignment.CenterVertically) {
          // Quick Tafseer toggle button
          FilledTonalButton(
            onClick = { isTafseerExpanded = !isTafseerExpanded },
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            modifier = Modifier.height(30.dp)
          ) {
            Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isTafseerExpanded) "إخفاء التفسير" else "تفسير سريع", fontSize = 11.sp)
          }

          Spacer(modifier = Modifier.width(6.dp))

          // Jump to Surah Button
          Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
            modifier = Modifier.height(30.dp)
          ) {
            Text("فتح السورة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(2.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = result.ayahText,
        fontSize = 17.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Normal,
        textAlign = TextAlign.Right,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onClick)
      )

      if (isTafseerExpanded) {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = IslamicGreen.copy(alpha = 0.06f),
          border = androidx.compose.foundation.BorderStroke(1.dp, IslamicGreen.copy(alpha = 0.2f)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "التفسير الميسر:",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = com.example.data.TafseerRepository.getTafseer(result.surahNumber, result.ayahNumber),
              fontSize = 13.sp,
              lineHeight = 22.sp,
              textAlign = TextAlign.Right,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }
    }
  }
}
