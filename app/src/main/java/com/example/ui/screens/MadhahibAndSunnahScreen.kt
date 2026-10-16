package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ComparativeFiqhIssue
import com.example.data.HadithAndStoriesRepository
import com.example.data.ImamBiography
import com.example.data.MadhahibRepository
import com.example.model.HadithItem
import com.example.ui.theme.*

@Composable
fun MadhahibAndSunnahScreen(
  onSpeakText: (String) -> Unit = {},
  currentlySpokenText: String? = null,
  modifier: Modifier = Modifier
) {
  var selectedTopTab by remember { mutableIntStateOf(0) }
  val tabs = listOf("المذاهب الأربعة والفقه ⚖️", "السنّة النبوية الشريفة 📜")

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
  ) {
    Spacer(modifier = Modifier.height(8.dp))

    // Top Segmented Bar
    TabRow(
      selectedTabIndex = selectedTopTab,
      containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
      contentColor = EmeraldPrimary,
      modifier = Modifier.clip(RoundedCornerShape(14.dp))
    ) {
      tabs.forEachIndexed { index, title ->
        Tab(
          selected = selectedTopTab == index,
          onClick = { selectedTopTab = index },
          text = {
            Text(
              text = title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = if (selectedTopTab == index) FontWeight.Bold else FontWeight.Normal,
              modifier = Modifier.padding(vertical = 10.dp)
            )
          }
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    when (selectedTopTab) {
      0 -> MadhahibTabContent(onSpeakText, currentlySpokenText)
      1 -> SunnahTabContent(onSpeakText, currentlySpokenText)
    }
  }
}

@Composable
private fun MadhahibTabContent(
  onSpeakText: (String) -> Unit,
  currentlySpokenText: String?
) {
  var subSectionIndex by remember { mutableIntStateOf(0) }
  val subSections = listOf("الأئمة الأربعة 🕌", "الفقه المقارن والمسائل ⚖️")

  var expandedImamId by remember { mutableStateOf<Int?>(1) }
  var expandedIssueId by remember { mutableStateOf<Int?>(1) }

  Column(modifier = Modifier.fillMaxSize()) {
    // Sub-segment
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      subSections.forEachIndexed { index, name ->
        FilterChip(
          selected = subSectionIndex == index,
          onClick = { subSectionIndex = index },
          label = {
            Text(
              text = name,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (subSectionIndex == index) FontWeight.Bold else FontWeight.Normal
            )
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = EmeraldPrimary,
            selectedLabelColor = Color.White
          ),
          modifier = Modifier.weight(1f)
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(14.dp),
      contentPadding = PaddingValues(bottom = 90.dp)
    ) {
      if (subSectionIndex == 0) {
        // Hero note for elders
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = GoldContainer.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                tint = IslamicGold,
                modifier = Modifier.size(36.dp)
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "أئمة الفقه الإسلامي المعتمدون",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "أبو حنيفة • مالك • الشافعي • أحمد بن حنبل — أئمة الهدى الذين اتفقت الأمة على عدالتهم وعلمهم.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }

        items(MadhahibRepository.imams) { imam ->
          val isExpanded = expandedImamId == imam.id
          ImamBiographyCard(
            imam = imam,
            isExpanded = isExpanded,
            onToggleExpand = {
              expandedImamId = if (isExpanded) null else imam.id
            },
            onSpeakText = onSpeakText,
            isSpeaking = currentlySpokenText?.contains(imam.name) == true
          )
        }
      } else {
        // Comparative Fiqh Issues
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = EmeraldContainer.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Balance,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(36.dp)
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "الفقه المقارن الميسر بالأدلة",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = EmeraldDark
                )
                Text(
                  text = "عرض آراء المذاهب الأربعة في أشهر المسائل العبادية مع الدليل ووجه التيسير دون تعصب.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }

        items(MadhahibRepository.comparativeFiqhList) { issue ->
          val isExpanded = expandedIssueId == issue.id
          ComparativeIssueCard(
            issue = issue,
            isExpanded = isExpanded,
            onToggleExpand = {
              expandedIssueId = if (isExpanded) null else issue.id
            },
            onSpeakText = onSpeakText,
            isSpeaking = currentlySpokenText?.contains(issue.title) == true
          )
        }
      }
    }
  }
}

@Composable
private fun ImamBiographyCard(
  imam: ImamBiography,
  isExpanded: Boolean,
  onToggleExpand: () -> Unit,
  onSpeakText: (String) -> Unit,
  isSpeaking: Boolean
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = if (isExpanded) 1.5.dp else 1.dp,
        color = if (isExpanded) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
        shape = RoundedCornerShape(16.dp)
      )
      .clickable { onToggleExpand() }
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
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
              .background(if (isExpanded) EmeraldPrimary else EmeraldContainer),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = imam.id.toString(),
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = if (isExpanded) Color.White else EmeraldPrimary
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = imam.name,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = EmeraldDark
            )
            Text(
              text = imam.title,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = {
              val speech = "${imam.name}. ${imam.title}. ${imam.statusAndPraise}. قوله المأثور: ${imam.goldenQuote}"
              onSpeakText(speech)
            }
          ) {
            Icon(
              imageVector = if (isSpeaking) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
              contentDescription = "استماع",
              tint = if (isSpeaking) IslamicGold else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Icon(
            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = EmeraldPrimary
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "⏳ ${imam.birthDeathHijri} • 📍 المولد: ${imam.birthplace} • 🕊️ المدفن: ${imam.burialPlace}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Medium
      )

      AnimatedVisibility(visible = isExpanded) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
          Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "منزلته وثناء العلماء عليه:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = IslamicGold
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = imam.statusAndPraise,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 22.sp
          )

          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "أصول الاستنباط في المذهب:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
          Spacer(modifier = Modifier.height(6.dp))
          imam.methodologyAndFoundations.forEach { rule ->
            Row(
              modifier = Modifier.padding(vertical = 2.dp),
              verticalAlignment = Alignment.Top
            ) {
              Text("• ", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
              Text(rule, style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "أهم أمهات كتب المذهب المعتمدة:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
          Spacer(modifier = Modifier.height(6.dp))
          imam.majorBooks.forEach { book ->
            Row(
              modifier = Modifier.padding(vertical = 2.dp),
              verticalAlignment = Alignment.Top
            ) {
              Text("📖 ", fontSize = 12.sp)
              Text(book, style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = "من درره وأقواله الخالدة:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = IslamicGold
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = imam.goldenQuote,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                lineHeight = 22.sp
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ComparativeIssueCard(
  issue: ComparativeFiqhIssue,
  isExpanded: Boolean,
  onToggleExpand: () -> Unit,
  onSpeakText: (String) -> Unit,
  isSpeaking: Boolean
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = if (isExpanded) 1.5.dp else 1.dp,
        color = if (isExpanded) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
        shape = RoundedCornerShape(16.dp)
      )
      .clickable { onToggleExpand() }
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = EmeraldContainer,
            modifier = Modifier.padding(bottom = 4.dp)
          ) {
            Text(
              text = issue.category,
              style = MaterialTheme.typography.labelSmall,
              color = EmeraldDark,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
          }
          Text(
            text = issue.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldDark
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = {
              val full = "${issue.title}. ${issue.question}. ${issue.hanafiView}. ${issue.malikiView}. ${issue.shafiiView}. ${issue.hanbaliView}. الخلاصة: ${issue.conclusionAndEase}"
              onSpeakText(full)
            }
          ) {
            Icon(
              imageVector = if (isSpeaking) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
              contentDescription = "استماع",
              tint = if (isSpeaking) IslamicGold else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Icon(
            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = EmeraldPrimary
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = issue.question,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      AnimatedVisibility(visible = isExpanded) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
          Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
          Spacer(modifier = Modifier.height(10.dp))

          // Four Madhahib Views
          MadhabViewRow("المذهب الحنفي", issue.hanafiView, EmeraldDark)
          Spacer(modifier = Modifier.height(8.dp))
          MadhabViewRow("المذهب المالكي", issue.malikiView, Color(0xFF1E5631))
          Spacer(modifier = Modifier.height(8.dp))
          MadhabViewRow("المذهب الشافعي", issue.shafiiView, Color(0xFF0D5C75))
          Spacer(modifier = Modifier.height(8.dp))
          MadhabViewRow("المذهب الحنبلي", issue.hanbaliView, Color(0xFF8B5E00))

          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = GoldContainer.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = "📜 بيان الأدلة ومأخذ الخلاف:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = IslamicGold
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = issue.evidenceSummary,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 20.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = EmeraldContainer.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = "✨ ثمرة الخلاف والتيسير على المسلمين:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = issue.conclusionAndEase,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                lineHeight = 20.sp
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MadhabViewRow(title: String, text: String, color: Color) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = color.copy(alpha = 0.08f),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        lineHeight = 20.sp,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
}

@Composable
private fun SunnahTabContent(
  onSpeakText: (String) -> Unit,
  currentlySpokenText: String?
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("الكل") }
  var selectedHadithDetail by remember { mutableStateOf<HadithItem?>(null) }

  val filteredHadiths = remember(searchQuery, selectedCategory) {
    HadithAndStoriesRepository.allAuthenticHadiths.filter { hadith ->
      val matchesCat = if (selectedCategory == "الكل") true else hadith.category == selectedCategory
      val q = searchQuery.trim().lowercase()
      val matchesSearch = if (q.isBlank()) true else {
        hadith.matn.contains(q) ||
            hadith.title.contains(q) ||
            hadith.narrator.contains(q) ||
            hadith.explanation.contains(q) ||
            hadith.source.contains(q)
      }
      matchesCat && matchesSearch
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    // Search
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier.fillMaxWidth(),
      placeholder = { Text("ابحث في متون الأحاديث والصحاح...") },
      leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EmeraldPrimary) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Default.Clear, contentDescription = "مسح")
          }
        }
      },
      shape = RoundedCornerShape(14.dp),
      singleLine = true
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Categories
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      items(HadithAndStoriesRepository.hadithCategories) { cat ->
        FilterChip(
          selected = selectedCategory == cat,
          onClick = { selectedCategory = cat },
          label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = EmeraldPrimary,
            selectedLabelColor = Color.White
          )
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      contentPadding = PaddingValues(bottom = 90.dp)
    ) {
      items(filteredHadiths) { hadith ->
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = hadith.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldDark,
                modifier = Modifier.weight(1f)
              )
              Row {
                IconButton(
                  onClick = {
                    val full = "${hadith.title}. عن ${hadith.narrator}. قال رسول الله صلى الله عليه وسلم: ${hadith.matn}. رواه: ${hadith.source}."
                    onSpeakText(full)
                  }
                ) {
                  val isSpk = currentlySpokenText?.contains(hadith.title) == true
                  Icon(
                    imageVector = if (isSpk) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                    contentDescription = "استماع",
                    tint = if (isSpk) IslamicGold else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
                IconButton(
                  onClick = {
                    val share = "${hadith.title}\nعن ${hadith.narrator}\n${hadith.matn}\nالمصدر: ${hadith.source}"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                      type = "text/plain"
                      putExtra(Intent.EXTRA_TEXT, share)
                    }
                    context.startActivity(Intent.createChooser(intent, "مشاركة الحديث الشريف"))
                  }
                ) {
                  Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = EmeraldPrimary)
                }
              }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "عن: ${hadith.narrator}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = EmeraldContainer.copy(alpha = 0.35f),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = hadith.matn,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                lineHeight = 26.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(12.dp)
              )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "🔍 التخريج: ${hadith.source}",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              color = EmeraldPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "💡 الشرح والمعنى: ${hadith.explanation}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              lineHeight = 20.sp
            )
          }
        }
      }
    }
  }
}
