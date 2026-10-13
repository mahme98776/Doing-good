package com.example.ui.dialogs

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.Ayah
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IslamicGold

enum class CardThemePreset(
  val title: String,
  val backgroundColor: Color,
  val textColor: Color,
  val accentColor: Color,
  val borderColor: Color
) {
  EMERALD(
    "الزمردي الملكي",
    EmeraldDark,
    Color.White,
    IslamicGold,
    IslamicGold.copy(alpha = 0.6f)
  ),
  MIDNIGHT(
    "الليل القرآني",
    Color(0xFF111827),
    Color(0xFFF9FAFB),
    IslamicGold,
    IslamicGold.copy(alpha = 0.5f)
  ),
  PARCHMENT(
    "المصحف العتيق",
    Color(0xFFFDFBF7),
    Color(0xFF2C2416),
    Color(0xFFB45309),
    Color(0xFFD97706).copy(alpha = 0.5f)
  )
}

@Composable
fun ShareAyahCardDialog(
  ayah: Ayah,
  surahName: String,
  surahNumber: Int,
  initialIncludeTafsir: Boolean = false,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current

  var selectedPreset by remember { mutableStateOf(CardThemePreset.EMERALD) }
  var includeTafsir by remember { mutableStateOf(initialIncludeTafsir) }
  var includeIbnKathir by remember { mutableStateOf(false) }
  var isCopied by remember { mutableStateOf(false) }

  fun generateShareText(): String {
    val builder = StringBuilder()
    builder.append("✨ بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ✨\n\n")
    builder.append("﴿ ${ayah.textArabic} ﴾\n\n")
    builder.append("📖 [سورة $surahName • الآية ${ayah.ayahNumber}]\n")

    if (includeTafsir && ayah.tafsirMuyassar.isNotEmpty()) {
      builder.append("\n💡 التفسير الميسر:\n${ayah.tafsirMuyassar}\n")
    }

    if (includeIbnKathir && ayah.tafsirIbnKathir.isNotEmpty()) {
      builder.append("\n📚 تفسير ابن كثير:\n${ayah.tafsirIbnKathir}\n")
    }

    builder.append("\n━━━━━━━━━━━━━━━━━━━━\n")
    builder.append("🕌 تطبيق القرآن الكريم والأذكار اليومية")
    return builder.toString()
  }

  fun shareViaIntent(targetPackage: String? = null) {
    val text = generateShareText()
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "آية من سورة $surahName")
      putExtra(Intent.EXTRA_TEXT, text)
      if (targetPackage != null) {
        setPackage(targetPackage)
      }
    }
    try {
      if (targetPackage != null) {
        context.startActivity(sendIntent)
      } else {
        context.startActivity(Intent.createChooser(sendIntent, "مشاركة البطاقة القرآنية"))
      }
    } catch (_: Exception) {
      // Fallback to normal chooser if specific app isn't installed
      context.startActivity(Intent.createChooser(sendIntent, "مشاركة البطاقة القرآنية"))
    }
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
          .verticalScroll(rememberScrollState())
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Share,
              contentDescription = null,
              tint = IslamicGold,
              modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "مشاركة الآية والبطاقة",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold
            )
          }

          IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "إغلاق")
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // THE PREVIEW CARD
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = selectedPreset.backgroundColor,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, selectedPreset.borderColor, RoundedCornerShape(18.dp))
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            // Ornamental Top Accents
            Text(
              text = "✨ بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ✨",
              style = MaterialTheme.typography.labelSmall,
              color = selectedPreset.accentColor,
              fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Ayah Arabic Text
            Text(
              text = "﴿ ${ayah.textArabic} ﴾",
              style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 21.sp,
                lineHeight = 38.sp
              ),
              color = selectedPreset.textColor,
              textAlign = TextAlign.Center,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Surah & Ayah Badge
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = selectedPreset.accentColor.copy(alpha = 0.2f),
              border = androidx.compose.foundation.BorderStroke(1.dp, selectedPreset.accentColor)
            ) {
              Text(
                text = "سورة $surahName • الآية ${ayah.ayahNumber}",
                style = MaterialTheme.typography.labelSmall,
                color = selectedPreset.accentColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
              )
            }

            // Optional Tafsir
            if (includeTafsir && ayah.tafsirMuyassar.isNotEmpty()) {
              Spacer(modifier = Modifier.height(12.dp))
              Divider(color = selectedPreset.borderColor.copy(alpha = 0.3f))
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "التفسير الميسر: ${ayah.tafsirMuyassar}",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 22.sp),
                color = selectedPreset.textColor.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
              )
            }

            // Optional Ibn Kathir
            if (includeIbnKathir && ayah.tafsirIbnKathir.isNotEmpty()) {
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "تفسير ابن كثير: ${ayah.tafsirIbnKathir}",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 22.sp),
                color = selectedPreset.textColor.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Themes Selector
        Text(
          text = "اختر تصميم ونمط البطاقة:",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = EmeraldPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          CardThemePreset.entries.forEach { preset ->
            val isSelected = selectedPreset == preset
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isSelected) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary) else null,
              modifier = Modifier
                .weight(1f)
                .clickable { selectedPreset = preset }
            ) {
              Text(
                text = preset.title,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Toggles
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("تضمين التفسير الميسر", style = MaterialTheme.typography.bodySmall)
          Switch(
            checked = includeTafsir,
            onCheckedChange = { includeTafsir = it },
            modifier = Modifier.scale(0.85f)
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("تضمين تفسير ابن كثير", style = MaterialTheme.typography.bodySmall)
          Switch(
            checked = includeIbnKathir,
            onCheckedChange = { includeIbnKathir = it },
            modifier = Modifier.scale(0.85f)
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Primary Actions
        Button(
          onClick = { shareViaIntent() },
          modifier = Modifier.fillMaxWidth(),
          colors = ButtonDefaults.buttonColors(
            containerColor = EmeraldPrimary,
            contentColor = Color.White
          ),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("مشاركة البطاقة عبر التطبيقات", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = {
              clipboardManager.setText(AnnotatedString(generateShareText()))
              isCopied = true
            },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(
              imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isCopied) "تم النسخ بنجاح!" else "نسخ البطاقة")
          }

          FilledTonalButton(
            onClick = { shareViaIntent("com.whatsapp") },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
              containerColor = GoldContainer,
              contentColor = Color(0xFF78350F)
            )
          ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("واتساب", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

private fun Modifier.scale(scale: Float): Modifier = this.then(
  Modifier.size((48 * scale).dp, (28 * scale).dp)
)
