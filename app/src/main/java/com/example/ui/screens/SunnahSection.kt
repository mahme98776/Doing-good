package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HadithAndStoriesRepository
import com.example.model.HadithItem
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IslamicGold

@Composable
fun SunnahSection(modifier: Modifier = Modifier) {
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

  Column(modifier = modifier.fillMaxSize()) {
    // Header Banner
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = EmeraldContainer.copy(alpha = 0.5f),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(EmeraldPrimary),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.MenuBook,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "السنّة النبوية المطهرة والأحاديث الصحيحة",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldDark
          )
          Text(
            text = "الأربعون النووية كاملة • صحيح البخاري ومسلم • مع التخريج والشرح",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Search bar for Hadiths
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("hadith_search_input"),
      placeholder = { Text("ابحث في أحاديث السنّة، الراوي، أو الموضوع...") },
      leadingIcon = {
        Icon(imageVector = Icons.Default.Search, contentDescription = "بحث", tint = EmeraldPrimary)
      },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(imageVector = Icons.Default.Clear, contentDescription = "مسح")
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EmeraldPrimary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
      )
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Categories Horizontal Row
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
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
          ),
          modifier = Modifier.testTag("hadith_cat_$cat")
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Results count
    Text(
      text = "عرض ${filteredHadiths.size} حديثاً شريفاً معتمداً",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 4.dp)
    )

    Spacer(modifier = Modifier.height(6.dp))

    // List of Hadiths
    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(filteredHadiths, key = { it.id }) { hadith ->
        ComprehensiveHadithCard(
          hadith = hadith,
          onClick = { selectedHadithDetail = hadith },
          onCopy = {
            clipboardManager.setText(AnnotatedString("${hadith.title}\n\nعن ${hadith.narrator}:\n${hadith.matn}\n\nالمصدر: ${hadith.source}\nالشرح: ${hadith.explanation}"))
            Toast.makeText(context, "تم نسخ الحديث الشريف إلى الحافظة", Toast.LENGTH_SHORT).show()
          },
          onShare = {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_SUBJECT, hadith.title)
              putExtra(Intent.EXTRA_TEXT, "${hadith.title}\n\nعن ${hadith.narrator}:\n${hadith.matn}\n\nالمصدر: ${hadith.source}\nالشرح: ${hadith.explanation}\n\n(من تطبيق القرآن الكريم والسنّة)")
            }
            context.startActivity(Intent.createChooser(shareIntent, "مشاركة الحديث الشريف"))
          }
        )
      }

      item {
        Spacer(modifier = Modifier.height(90.dp))
      }
    }
  }

  // Hadith Detailed Dialog
  selectedHadithDetail?.let { hadith ->
    AlertDialog(
      onDismissRequest = { selectedHadithDetail = null },
      title = {
        Column {
          Text(
            text = hadith.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "القسم: ${hadith.category}",
            style = MaterialTheme.typography.labelSmall,
            color = IslamicGold
          )
        }
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = GoldContainer,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "عن ${hadith.narrator}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = IslamicGold,
              modifier = Modifier.padding(10.dp)
            )
          }

          Text(
            text = hadith.matn,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Right
          )

          HorizontalDivider()

          Text(
            text = "تخريج الحديث: ${hadith.source}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )

          Text(
            text = "بيان المعنى وهدي الحديث:\n${hadith.explanation}",
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 22.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Right
          )
        }
      },
      confirmButton = {
        Button(
          onClick = { selectedHadithDetail = null },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
        ) {
          Text("إغلاق")
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = {
            clipboardManager.setText(AnnotatedString("${hadith.title}\n\nعن ${hadith.narrator}:\n${hadith.matn}\n\nالمصدر: ${hadith.source}"))
            Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
          }
        ) {
          Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("نسخ")
        }
      }
    )
  }
}

@Composable
fun ComprehensiveHadithCard(
  hadith: HadithItem,
  onClick: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
      .clickable { onClick() }
      .testTag("hadith_card_${hadith.id}")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      // Header: Number/Title & Category Badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = hadith.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = EmeraldPrimary,
          modifier = Modifier.weight(1f)
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = EmeraldContainer
        ) {
          Text(
            text = hadith.category,
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldDark,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Narrator
      Text(
        text = "عن: ${hadith.narrator}",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = IslamicGold
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Matn
      Text(
        text = hadith.matn,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Right,
        fontWeight = FontWeight.Medium
      )

      Spacer(modifier = Modifier.height(10.dp))

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

      Spacer(modifier = Modifier.height(6.dp))

      // Footer: Source and Action Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = hadith.source,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )

        Row {
          IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.ContentCopy, contentDescription = "نسخ الحديث", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
          }
          IconButton(onClick = onShare, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = IslamicGold, modifier = Modifier.size(16.dp))
          }
          IconButton(onClick = onClick, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.OpenInNew, contentDescription = "تفاصيل", tint = EmeraldDark, modifier = Modifier.size(16.dp))
          }
        }
      }
    }
  }
}
