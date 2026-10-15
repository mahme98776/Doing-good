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
import com.example.model.IslamicStory
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IslamicGold

@Composable
fun StoriesSection(modifier: Modifier = Modifier) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  var searchQuery by remember { mutableStateOf("") }
  val categories = listOf("الكل", "قصص الأنبياء", "سيرة النبي ﷺ", "قصص الصحابة")
  var selectedCategory by remember { mutableStateOf("الكل") }
  var selectedStoryDetail by remember { mutableStateOf<IslamicStory?>(null) }

  val filteredStories = remember(searchQuery, selectedCategory) {
    HadithAndStoriesRepository.allIslamicStories.filter { story ->
      val matchesCat = if (selectedCategory == "الكل") true else story.category == selectedCategory
      val q = searchQuery.trim().lowercase()
      val matchesSearch = if (q.isBlank()) true else {
        story.title.contains(q) ||
            story.summary.contains(q) ||
            story.fullText.contains(q) ||
            story.lessons.any { it.contains(q) }
      }
      matchesCat && matchesSearch
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    // Top Hero Banner
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = GoldContainer.copy(alpha = 0.5f),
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
            .background(IslamicGold),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.AutoStories,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "قصص الأنبياء والسيرة النبوية والصحابة",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldDark
          )
          Text(
            text = "أحسن القصص والعبر المستفادة من سير الصفوة الأخيار",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Search bar
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("story_search_input"),
      placeholder = { Text("ابحث في قصص الأنبياء، السيرة، أو الصحابة...") },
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
      shape = RoundedCornerShape(12.dp)
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Categories Row
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      items(categories) { cat ->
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

    // Stories List
    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(filteredStories, key = { it.id }) { story ->
        DetailedStoryCard(
          story = story,
          onClick = { selectedStoryDetail = story },
          onShare = {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_SUBJECT, story.title)
              putExtra(Intent.EXTRA_TEXT, "${story.title}\n\n${story.summary}\n\n${story.fullText}\n\n(من تطبيق القرآن الكريم والسنّة)")
            }
            context.startActivity(Intent.createChooser(shareIntent, "مشاركة القصة"))
          }
        )
      }

      item {
        Spacer(modifier = Modifier.height(90.dp))
      }
    }
  }

  // Story Full Dialog
  selectedStoryDetail?.let { story ->
    AlertDialog(
      onDismissRequest = { selectedStoryDetail = null },
      title = {
        Column {
          Text(
            text = story.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary
          )
          Spacer(modifier = Modifier.height(4.dp))
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = GoldContainer
          ) {
            Text(
              text = story.category,
              style = MaterialTheme.typography.labelSmall,
              color = IslamicGold,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }
      },
      text = {
        LazyColumn(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          item {
            Text(
              text = story.fullText,
              style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp),
              textAlign = TextAlign.Right
            )
          }

          item {
            HorizontalDivider()
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "📌 الدروس والعبر المستفادة:",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = EmeraldPrimary
            )
          }

          items(story.lessons) { lesson ->
            Row(
              modifier = Modifier.padding(vertical = 2.dp),
              verticalAlignment = Alignment.Top
            ) {
              Text("• ", color = IslamicGold, fontWeight = FontWeight.Bold)
              Text(
                text = lesson,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { selectedStoryDetail = null },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
        ) {
          Text("إغلاق")
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = {
            clipboardManager.setText(AnnotatedString("${story.title}\n\n${story.fullText}"))
            Toast.makeText(context, "تم نسخ القصة", Toast.LENGTH_SHORT).show()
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
fun DetailedStoryCard(
  story: IslamicStory,
  onClick: () -> Unit,
  onShare: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
      .clickable { onClick() }
      .testTag("story_card_${story.id}")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = story.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = EmeraldPrimary,
          modifier = Modifier.weight(1f)
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = GoldContainer
        ) {
          Text(
            text = story.category,
            style = MaterialTheme.typography.labelSmall,
            color = IslamicGold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = story.summary,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Right
      )

      Spacer(modifier = Modifier.height(10.dp))

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "يحتوي على ${story.lessons.size} دروس وعبر",
          style = MaterialTheme.typography.labelSmall,
          color = EmeraldDark
        )

        Row {
          IconButton(onClick = onShare, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = IslamicGold, modifier = Modifier.size(16.dp))
          }
          IconButton(onClick = onClick, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.ArrowForward, contentDescription = "قراءة القصة كاملة", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
          }
        }
      }
    }
  }
}
