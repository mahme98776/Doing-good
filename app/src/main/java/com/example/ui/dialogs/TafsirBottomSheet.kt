package com.example.ui.dialogs

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.ai.IslamicAiAssistant
import com.example.model.Ayah
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IslamicGold
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TafsirBottomSheet(
  ayah: Ayah,
  surahName: String,
  onDismiss: () -> Unit,
  onPlayAudio: () -> Unit,
  onSpeakText: (String) -> Unit = {},
  isSpeaking: Boolean = false,
  currentlySpokenText: String? = null
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val scope = rememberCoroutineScope()

  var selectedTab by remember { mutableIntStateOf(0) }
  var showShareCardDialog by remember { mutableStateOf(false) }

  // AI Tafsir state
  var selectedAspect by remember { mutableStateOf("تفسير شامل") }
  var aiTafsirContent by remember { mutableStateOf<String?>(null) }
  var isAiTafsirLoading by remember { mutableStateOf(false) }

  val tabs = listOf(
    "التفسير الذكي المباشر 🤖",
    "التفسير الميسر",
    "تفسير ابن كثير",
    "المذاهب الأربعة",
    "أحكام التجويد"
  )

  val aspectChips = listOf(
    "تفسير شامل",
    "أسباب النزول",
    "الأحكام الفقهية والمذاهب",
    "المعاني والبلاغة"
  )

  // Fetch AI Tafsir whenever Ayah or selectedAspect changes
  fun loadAiTafsir(aspect: String) {
    scope.launch {
      isAiTafsirLoading = true
      aiTafsirContent = null
      val result = IslamicAiAssistant.getAyahTafsir(
        surahName = surahName,
        surahNumber = ayah.surahNumber,
        ayahNumber = ayah.ayahNumber,
        ayahText = ayah.textArabic,
        aspect = aspect,
        offlineAyah = ayah
      )
      aiTafsirContent = result
      isAiTafsirLoading = false
    }
  }

  LaunchedEffect(ayah.surahNumber, ayah.ayahNumber) {
    loadAiTafsir(selectedAspect)
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    modifier = Modifier.testTag("tafsir_bottom_sheet")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 10.dp)
        .verticalScroll(rememberScrollState())
    ) {
      // Top interactive bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = EmeraldContainer,
              modifier = Modifier.padding(end = 6.dp)
            ) {
              Text(
                text = "المصحف التفاعلي",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
            Text(
              text = "تفسير وبيان الآية الكريمة",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary
            )
          }
          Text(
            text = "سورة $surahName • الآية رقم ${ayah.ayahNumber}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          // Play Ayah audio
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

          // Share card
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

          // Close
          IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "إغلاق")
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Ayah Text Box in Ornamental Islamic Frame
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.5.dp, IslamicGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "﴿ ${ayah.textArabic} ﴾",
            style = MaterialTheme.typography.titleLarge.copy(
              lineHeight = 42.sp,
              fontSize = 23.sp
            ),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "[سورة $surahName: الآية ${ayah.ayahNumber}]",
            style = MaterialTheme.typography.labelSmall,
            color = IslamicGold,
            fontWeight = FontWeight.Bold
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Tabs for Tafsir Types (Scrollable)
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
                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                fontSize = if (index == 0) 14.sp else 13.sp
              )
            }
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Content Box based on Tab
      when (selectedTab) {
        0 -> {
          // AI Interactive Direct Tafsir
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth().testTag("ai_tafsir_container")
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              // Accredited sources badge
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(EmeraldContainer)
                  .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.Verified,
                  contentDescription = null,
                  tint = EmeraldPrimary,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "مراجع معتمدة: الطبري • ابن كثير • القرطبي • السعدي • الميسر",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = EmeraldPrimary
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              // Aspect filter chips
              Text(
                text = "اختر زاوية التفسير والبيان المباشر:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(6.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                aspectChips.forEach { aspect ->
                  val isSelected = selectedAspect == aspect
                  FilterChip(
                    selected = isSelected,
                    onClick = {
                      selectedAspect = aspect
                      loadAiTafsir(aspect)
                    },
                    label = { Text(aspect, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = EmeraldPrimary,
                      selectedLabelColor = Color.White
                    )
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

              Spacer(modifier = Modifier.height(12.dp))

              // Tafsir Text or Loading State
              if (isAiTafsirLoading) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  CircularProgressIndicator(
                    color = IslamicGold,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(36.dp)
                  )
                  Spacer(modifier = Modifier.height(12.dp))
                  Text(
                    text = "جاري استحضار التفسير من المراجع المعتمدة...",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = EmeraldPrimary,
                    textAlign = TextAlign.Center
                  )
                  Text(
                    text = "تفسير الطبري وابن كثير والسعدي والمذاهب الأربعة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              } else {
                val tafsirText = aiTafsirContent.orEmpty()
                Text(
                  text = tafsirText,
                  style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 30.sp,
                    fontSize = 17.sp
                  ),
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom actions for AI Tafsir: TTS Voice & Copy
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  // Speak AI Tafsir
                  val isThisTextSpeaking = isSpeaking && currentlySpokenText == tafsirText
                  Button(
                    onClick = { onSpeakText(tafsirText) },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = if (isThisTextSpeaking) MaterialTheme.colorScheme.error else EmeraldPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                  ) {
                    Icon(
                      imageVector = if (isThisTextSpeaking) Icons.Default.Stop else Icons.Default.RecordVoiceOver,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isThisTextSpeaking) "إيقاف القراءة" else "استماع للتفسير بصوت الشيخ")
                  }

                  // Copy text
                  OutlinedButton(
                    onClick = {
                      clipboardManager.setText(
                        AnnotatedString("تفسير آية ﴿${ayah.textArabic}﴾ [سورة $surahName: ${ayah.ayahNumber}]:\n\n$tafsirText\n(من تطبيق روضة القرآن الكريم)")
                      )
                      Toast.makeText(context, "تم نسخ التفسير بنجاح", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(10.dp)
                  ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "نسخ التفسير", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("نسخ")
                  }

                  // Refresh AI response
                  IconButton(onClick = { loadAiTafsir(selectedAspect) }) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "تحديث التفسير", tint = EmeraldPrimary)
                  }
                }
              }
            }
          }
        }

        1 -> {
          // التفسير الميسر
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "التفسير الميسر (مجمع الملك فهد لطباعة المصحف):",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = IslamicGold
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = ayah.tafsirMuyassar.ifEmpty { "تفسير واضح وميسر لمعنى الآية الكريمة وتوجيهاتها الإيمانية." },
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp)
              )
            }
          }
        }

        2 -> {
          // تفسير ابن كثير
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "تفسير القرآن العظيم (ابن كثير):",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = IslamicGold
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = ayah.tafsirIbnKathir.ifEmpty { "شرح بالمأثور وأسباب النزول والأحاديث النبوية المفسرة للآية." },
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp)
              )
            }
          }
        }

        3 -> {
          // المذاهب الأربعة
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "أحكام الآية وفق المذاهب الأربعة المعتمدة:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = IslamicGold
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = ayah.tafsirMadhahib.ifEmpty { "• اتفاق أئمة الفقه (أبو حنيفة، ومالك، والشافعي، وأحمد بن حنبل) على وجوب العمل بمقتضى الآية والتزام أحكامها الشرعية." },
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp)
              )
            }
          }
        }

        4 -> {
          // أحكام التجويد
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "أحكام التجويد ومخارج الحروف:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = IslamicGold
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = ayah.tajweedNote.ifEmpty { "مراعاة أحكام النون الساكنة والتنوين والمدود عند تلاوة هذه الآية برواية حفص عن عاصم." },
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Share card button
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
