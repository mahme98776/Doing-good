package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Ayah
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IslamicGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TafsirBottomSheet(
  ayah: Ayah,
  surahName: String,
  onDismiss: () -> Unit,
  onPlayAudio: () -> Unit
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var showShareCardDialog by remember { mutableStateOf(false) }
  val tabs = listOf("التفسير الميسر", "تفسير ابن كثير", "المذاهب الأربعة", "أحكام التجويد")

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    modifier = Modifier.testTag("tafsir_bottom_sheet")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 12.dp)
        .verticalScroll(rememberScrollState())
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "تفسير وبيان الآية الكريمة",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = "سورة $surahName • آية ${ayah.ayahNumber}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          FilledTonalIconButton(
            onClick = { showShareCardDialog = true },
            colors = IconButtonDefaults.filledTonalIconButtonColors(
              containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
          ) {
            Icon(
              imageVector = Icons.Default.Share,
              contentDescription = "مشاركة بطاقة التفسير",
              tint = MaterialTheme.colorScheme.secondary
            )
          }
          FilledTonalIconButton(
            onClick = onPlayAudio,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer
            )
          ) {
            Icon(
              imageVector = Icons.Default.VolumeUp,
              contentDescription = "استماع للآية",
              tint = MaterialTheme.colorScheme.primary
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "إغلاق")
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Ayah Box in Ornamental Islamic Frame
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, IslamicGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = ayah.textArabic,
            style = MaterialTheme.typography.titleLarge.copy(
              lineHeight = 40.sp,
              fontSize = 22.sp
            ),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Tabs for Tafsir Types
      ScrollableTabRow(
        selectedTabIndex = selectedTab,
        edgePadding = 0.dp,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary
      ) {
        tabs.forEachIndexed { index, title ->
          Tab(
            selected = selectedTab == index,
            onClick = { selectedTab = index },
            text = {
              Text(
                text = title,
                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
              )
            }
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Tafsir Content based on Tab
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          when (selectedTab) {
            0 -> {
              Text(
                text = "التفسير الميسر (مجمع الملك فهد لطباعة المصحف):",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = IslamicGold
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = ayah.tafsirMuyassar.ifEmpty { "تفسير واضح وميسر لمعنى الآية الكريمة وتوجيهاتها الإيمانية." },
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp)
              )
            }
            1 -> {
              Text(
                text = "تفسير القرآن العظيم (ابن كثير):",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = IslamicGold
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = ayah.tafsirIbnKathir.ifEmpty { "شرح بالمأثور وأسباب النزول والأحاديث النبوية المفسرة للآية." },
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp)
              )
            }
            2 -> {
              Text(
                text = "أحكام الآية وفق المذاهب الأربعة المعتمدة:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = IslamicGold
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = ayah.tafsirMadhahib.ifEmpty { "• اتفاق أئمة الفقه (أبو حنيفة، ومالك، والشافعي، وأحمد بن حنبل) على وجوب العمل بمقتضى الآية والتزام أحكامها الشرعية." },
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp)
              )
            }
            3 -> {
              Text(
                text = "أحكام التجويد ومخارج الحروف:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = IslamicGold
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = ayah.tajweedNote.ifEmpty { "مراعاة أحكام النون الساكنة والتنوين والمدود عند تلاوة هذه الآية برواية حفص عن عاصم." },
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Button(
        onClick = { showShareCardDialog = true },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
          containerColor = EmeraldPrimary,
          contentColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp)
      ) {
        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("مشاركة الآية والتفسير كبطاقة دعوية", fontWeight = FontWeight.Bold)
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  if (showShareCardDialog) {
    ShareAyahCardDialog(
      ayah = ayah,
      surahName = surahName,
      surahNumber = ayah.surahNumber,
      initialIncludeTafsir = true,
      onDismiss = { showShareCardDialog = false }
    )
  }
}
