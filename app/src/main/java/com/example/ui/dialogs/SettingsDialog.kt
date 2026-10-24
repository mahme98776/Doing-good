package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CalculationMethod
import com.example.ui.theme.CustomThemeColors
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.TajweedColorizer
import com.example.viewmodel.AppThemeMode

@Composable
fun SettingsDialog(
  isOpen: Boolean,
  currentTheme: AppThemeMode,
  fontSize: Float,
  isAutoTafseerAudioEnabled: Boolean,
  selectedCalculationMethod: CalculationMethod,
  isAiVoiceEnabled: Boolean,
  onDismiss: () -> Unit,
  onSelectTheme: (AppThemeMode) -> Unit,
  onFontSizeChange: (Float) -> Unit,
  onIncreaseFontSize: () -> Unit,
  onDecreaseFontSize: () -> Unit,
  onResetFontSize: () -> Unit,
  onToggleAutoTafseerAudio: () -> Unit,
  onSelectCalculationMethod: (CalculationMethod) -> Unit,
  onToggleAiVoice: () -> Unit,
  selectedAdhanVoice: com.example.audio.AdhanVoice = com.example.audio.AdhanVoice.MAKKAH,
  isAdhanPlaying: Boolean = false,
  onSelectAdhanVoice: (com.example.audio.AdhanVoice) -> Unit = {},
  onTogglePlayAdhan: () -> Unit = {},
  khatmahCurrentJuz: Int = 1,
  onIncrementKhatmah: () -> Unit = {},
  onResetKhatmah: () -> Unit = {},
  themeColors: CustomThemeColors = CustomThemeColors(),
  onSelectThemeIndex: (Int) -> Unit = {},
  onBgRgbChange: (Int, Int, Int) -> Unit = { _, _, _ -> },
  onTextRgbChange: (Int, Int, Int) -> Unit = { _, _, _ -> },
  onToggleTajweed: (Boolean) -> Unit = {},
  onBgSliderChange: (Float, Boolean) -> Unit = { _, _ -> },
  onTextSliderChange: (Float) -> Unit = {},
  onToggleBgDark: (Boolean) -> Unit = {},
  isPrayerNotificationsEnabled: Boolean = true,
  onTogglePrayerNotifications: (Boolean) -> Unit = {},
  onTestPrayerNotification: () -> Unit = {}
) {
  if (!isOpen) return

  val spectrumColors = remember {
    listOf(
      Color(0xFFE53935),
      Color(0xFFFB8C00),
      Color(0xFFFDD835),
      Color(0xFF43A047),
      Color(0xFF00ACC1),
      Color(0xFF1E88E5),
      Color(0xFF8E24AA),
      Color(0xFFE53935)
    )
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .fillMaxHeight(0.92f)
        .clip(RoundedCornerShape(24.dp))
        .testTag("settings_dialog_surface"),
      color = MaterialTheme.colorScheme.surface
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(IslamicGreen)
            .padding(horizontal = 18.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(IslamicGold.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Settings, contentDescription = null, tint = IslamicGold)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "إعدادات التطبيق والمصحف",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
              )
              Text(
                text = "ألوان الخلفية والخط • حجم النص • الأذان • التفسير",
                color = IslamicGold,
                fontSize = 11.sp
              )
            }
          }

          IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_settings_btn")) {
            Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = Color.White)
          }
        }

        // Scrollable Settings Content
        Column(
          modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

          // 1. ColorSettingsPanel (نظام الألوان والخط ومصحف التجويد المطابق للصورة)
          ColorSettingsPanel(
            themeColors = themeColors,
            fontSize = fontSize,
            onFontSizeChange = onFontSizeChange,
            onIncreaseFontSize = onIncreaseFontSize,
            onDecreaseFontSize = onDecreaseFontSize,
            onSelectThemeIndex = onSelectThemeIndex,
            onBgRgbChange = onBgRgbChange,
            onTextRgbChange = onTextRgbChange,
            onToggleTajweed = onToggleTajweed
          )

          // 3. التلاوة الصوتية التلقائية للتفسير
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.VolumeUp, contentDescription = null, tint = IslamicGreen)
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(
                      text = "تلاوة التفسير صوتياً تلقائياً",
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                      text = "تشغيل صوت التفسير الميسر مباشرة عند فتح وقراءة الآيات",
                      fontSize = 11.sp,
                      color = Color.Gray
                    )
                  }
                }

                Switch(
                  checked = isAutoTafseerAudioEnabled,
                  onCheckedChange = { onToggleAutoTafseerAudio() },
                  colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = IslamicGreen
                  ),
                  modifier = Modifier.testTag("auto_tafseer_switch")
                )
              }
            }
          }

          // 4. مواقيت الصلاة والأذان التلقائي
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, contentDescription = null, tint = IslamicGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "مواقيت الصلاة والتنبيه التلقائي للأذان",
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = IslamicGreen
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "التطبيق يقوم بالتنبيه التلقائي بصوت الأذان العذب عند دخول وقت كل صلاة.",
                fontSize = 12.sp,
                color = Color.DarkGray
              )

              Spacer(modifier = Modifier.height(10.dp))

              Text(
                text = "طريقة الحساب المعتمدة:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(6.dp))

              CalculationMethod.entries.forEach { method ->
                val isSelected = selectedCalculationMethod == method
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectCalculationMethod(method) }
                    .padding(vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  RadioButton(
                    selected = isSelected,
                    onClick = { onSelectCalculationMethod(method) },
                    colors = RadioButtonDefaults.colors(selectedColor = IslamicGreen)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = method.displayName,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) IslamicGreen else MaterialTheme.colorScheme.onSurface
                  )
                }
              }
              Spacer(modifier = Modifier.height(12.dp))

              Text(
                text = "صوت الأذان المفضل (اختر ما يريح أذنك):",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(6.dp))

              com.example.audio.AdhanVoice.entries.forEach { voice ->
                val isSelected = selectedAdhanVoice == voice
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectAdhanVoice(voice) }
                    .padding(vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                      selected = isSelected,
                      onClick = { onSelectAdhanVoice(voice) },
                      colors = RadioButtonDefaults.colors(selectedColor = IslamicGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                      Text(
                        text = voice.title,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) IslamicGreen else MaterialTheme.colorScheme.onSurface
                      )
                      Text(
                        text = voice.muadhin,
                        fontSize = 11.sp,
                        color = Color.Gray
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              OutlinedButton(
                onClick = onTogglePlayAdhan,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                  contentColor = if (isAdhanPlaying) Color(0xFFD32F2F) else IslamicGreen
                ),
                modifier = Modifier.fillMaxWidth().testTag("test_adhan_settings_btn")
              ) {
                Icon(
                  imageVector = if (isAdhanPlaying) Icons.Default.StopCircle else Icons.Default.VolumeUp,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (isAdhanPlaying) "إيقاف صوت الأذان ⏹️" else "استماع وتجربة الأذان المختار 🔊",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }

          // 5. المساعد الذكي والصوت
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Mic, contentDescription = null, tint = IslamicGreen)
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(
                      text = "الردود الصوتية للمساعد الذكي",
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp
                    )
                    Text(
                      text = "الاستماع لإجابات المساعد الصوتي وتفسير الآيات بصوت ناطق",
                      fontSize = 11.sp,
                      color = Color.Gray
                    )
                  }
                }

                Switch(
                  checked = isAiVoiceEnabled,
                  onCheckedChange = { onToggleAiVoice() },
                  colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = IslamicGreen
                  )
                )
              }
            }
          }

          // 5.5 تنبيهات مواقيت الصلاة في الخلفية (WorkManager)
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = IslamicGreen)
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(
                      text = "تنبيهات مواقيت الصلاة (WorkManager)",
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp
                    )
                    Text(
                      text = if (isPrayerNotificationsEnabled) "مفعلة وتعمل بالخلفية لجميع الصلوات بدقة" else "التنبيهات متوقفة حالياً",
                      fontSize = 11.sp,
                      color = if (isPrayerNotificationsEnabled) IslamicGreen else Color.Gray
                    )
                  }
                }

                Switch(
                  checked = isPrayerNotificationsEnabled,
                  onCheckedChange = { onTogglePrayerNotifications(it) },
                  colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = IslamicGreen
                  )
                )
              }

              if (isPrayerNotificationsEnabled) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                  onClick = onTestPrayerNotification,
                  shape = RoundedCornerShape(8.dp),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = IslamicGreen),
                  modifier = Modifier.align(Alignment.End)
                ) {
                  Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(12.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("تجربة إشعار فوري 🔔", fontSize = 11.sp)
                }
              }
            }
          }

          // 6. خطة الورد القرآني اليومي ومتابعة ختمة المصحف (منظم وأنيق في الإعدادات بدون زحام)
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.BookmarkAdded, contentDescription = null, tint = IslamicGreen)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "خطة الورد اليومي ومتابعة الختمة",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = IslamicGreen
                  )
                }

                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = IslamicGold.copy(alpha = 0.15f)
                ) {
                  Text(
                    text = "الجزء $khatmahCurrentJuz من ٣٠",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = IslamicGold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "يمكنك متابعة قراءتك اليومية بيسر وتحديد ورد يومي دون تشتيت.",
                fontSize = 12.sp,
                color = Color.DarkGray
              )

              Spacer(modifier = Modifier.height(10.dp))

              val progress = (khatmahCurrentJuz.toFloat() / 30f).coerceIn(0f, 1f)
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(4.dp)),
                color = IslamicGreen,
                trackColor = IslamicGreen.copy(alpha = 0.15f)
              )

              Spacer(modifier = Modifier.height(6.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = "إنجاز الختمة: ${(progress * 100).toInt()}%",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = IslamicGreen
                )
                Text(
                  text = "متبقي ${30 - khatmahCurrentJuz} أجزاء",
                  fontSize = 11.sp,
                  color = Color.Gray
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Button(
                  onClick = onIncrementKhatmah,
                  colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("أتممت ورد اليوم بحمد الله", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                  onClick = onResetKhatmah,
                  shape = RoundedCornerShape(10.dp)
                ) {
                  Text("بدء ختمة جديدة", fontSize = 11.sp)
                }
              }
            }
          }

          // Done Button
          Button(
            onClick = onDismiss,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("settings_done_button"),
            colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
            shape = RoundedCornerShape(14.dp)
          ) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("حفظ والعودة للمصحف", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
          }

          Spacer(modifier = Modifier.height(10.dp))
        }
      }
    }
  }
}

@Composable
fun ColorSettingsPanel(
  themeColors: CustomThemeColors,
  fontSize: Float,
  onFontSizeChange: (Float) -> Unit,
  onIncreaseFontSize: () -> Unit,
  onDecreaseFontSize: () -> Unit,
  onSelectThemeIndex: (Int) -> Unit,
  onBgRgbChange: (Int, Int, Int) -> Unit,
  onTextRgbChange: (Int, Int, Int) -> Unit,
  onToggleTajweed: (Boolean) -> Unit,
  modifier: Modifier = Modifier
) {
  val allThemes = com.example.ui.theme.QuranColorPalette.ALL_THEMES
  val contrastRatio = remember(themeColors.bgHex, themeColors.textHex) {
    com.example.ui.theme.ColorPaletteHelper.getContrastRatio(themeColors.bgHex, themeColors.textHex)
  }

  // Tan / Parchment background styling matching the user's screenshot
  val panelBg = Color(0xFFF7F3E9)
  val panelBorder = Color(0xFF5D4037)

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // 1. Top Live Preview Box (مطابق لقمة الصورة)
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color(themeColors.bgHex),
      border = BorderStroke(2.dp, panelBorder),
      shadowElevation = 2.dp,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        val previewText = remember(themeColors.textHex, themeColors.isTajweedEnabled) {
          TajweedColorizer.colorizeAyah(
            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            defaultColor = Color(themeColors.textHex),
            isTajweedEnabled = themeColors.isTajweedEnabled
          )
        }
        Text(
          text = previewText,
          fontSize = fontSize.sp,
          lineHeight = (fontSize * 1.7f).sp,
          textAlign = TextAlign.Center,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          Text(
            text = "معاينة حية لشكل الخط والخلفية",
            fontSize = 11.sp,
            color = Color(themeColors.textHex).copy(alpha = 0.75f)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color(themeColors.textHex).copy(alpha = 0.1f)
          ) {
            Text(
              text = "وضوح ${String.format(java.util.Locale.US, "%.1f", contrastRatio)}:1",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = Color(themeColors.textHex),
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }
      }
    }

    // 2. Box: حجم الخط (مطابق للصورة)
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = panelBg,
      border = BorderStroke(2.dp, panelBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "${fontSize.toInt()}",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723)
          )
          Text(
            text = "حجم الخط :",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedButton(
            onClick = onDecreaseFontSize,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.5.dp, Color(0xFF795548)),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFEFE6D5)),
            modifier = Modifier.weight(1f)
          ) {
            Text("تصغير", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
          }

          OutlinedButton(
            onClick = onIncreaseFontSize,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.5.dp, Color(0xFF795548)),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFEFE6D5)),
            modifier = Modifier.weight(1f)
          ) {
            Text("تكبير", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
          }
        }
      }
    }

    // 3. Box: لون الخط (مطابق للصورة تماماً مع شريط المعاينة والـ 3 أشرطة RGB)
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = panelBg,
      border = BorderStroke(2.dp, panelBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .height(34.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(Color(themeColors.textHex))
              .border(1.dp, Color(0xFF5D4037), RoundedCornerShape(6.dp))
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "لون الخط :",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723)
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Red Slider
        RgbSliderRow(
          badgeColor = Color(0xFFD32F2F),
          value = themeColors.textRed,
          onValueChange = { onTextRgbChange(it, themeColors.textGreen, themeColors.textBlue) },
          sliderColor = Color(0xFF00796B)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Green Slider
        RgbSliderRow(
          badgeColor = Color(0xFF388E3C),
          value = themeColors.textGreen,
          onValueChange = { onTextRgbChange(themeColors.textRed, it, themeColors.textBlue) },
          sliderColor = Color(0xFF00796B)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Blue Slider
        RgbSliderRow(
          badgeColor = Color(0xFF1976D2),
          value = themeColors.textBlue,
          onValueChange = { onTextRgbChange(themeColors.textRed, themeColors.textGreen, it) },
          sliderColor = Color(0xFF00796B)
        )
      }
    }

    // 4. Box: لون الخلفية (مطابق للصورة تماماً مع شريط المعاينة والـ 3 أشرطة RGB)
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = panelBg,
      border = BorderStroke(2.dp, panelBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .height(34.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(Color(themeColors.bgHex))
              .border(1.dp, Color(0xFF5D4037), RoundedCornerShape(6.dp))
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "لون الخلفية :",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723)
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Red Slider
        RgbSliderRow(
          badgeColor = Color(0xFFD32F2F),
          value = themeColors.bgRed,
          onValueChange = { onBgRgbChange(it, themeColors.bgGreen, themeColors.bgBlue) },
          sliderColor = Color(0xFF00796B)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Green Slider
        RgbSliderRow(
          badgeColor = Color(0xFF388E3C),
          value = themeColors.bgGreen,
          onValueChange = { onBgRgbChange(themeColors.bgRed, it, themeColors.bgBlue) },
          sliderColor = Color(0xFF00796B)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Blue Slider
        RgbSliderRow(
          badgeColor = Color(0xFF1976D2),
          value = themeColors.bgBlue,
          onValueChange = { onBgRgbChange(themeColors.bgRed, themeColors.bgGreen, it) },
          sliderColor = Color(0xFF00796B)
        )
      }
    }

    // 5. Box: تلوين أحكام التجويد (مصحف التجويد الملون)
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = panelBg,
      border = BorderStroke(2.dp, panelBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Switch(
            checked = themeColors.isTajweedEnabled,
            onCheckedChange = onToggleTajweed,
            colors = SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = IslamicGreen
            )
          )
          Text(
            text = "تلوين أحكام التجويد بالمصحف :",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723)
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "عند التفعيل تظهر حروف التلاوة ملونة بالأحكام الشرعية (🔴 أحمر للمدود • 🟢 أخضر للغنة والإخفاء • 🔵 أزرق للقلقلة) مع توحيد ألوان باقي التطبيق.",
          fontSize = 11.sp,
          color = Color(0xFF5D4037),
          lineHeight = 17.sp
        )
      }
    }

    // 6. Box: نماذج ألوان جاهزة سريعة
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = panelBg,
      border = BorderStroke(2.dp, panelBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Text(
          text = "نماذج ألوان سريعة جاهزة :",
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF3E2723)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          allThemes.forEach { theme ->
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier
                .clickable { onSelectThemeIndex(theme.id) }
                .padding(2.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(Color(theme.swatchColor))
                  .border(2.dp, Color(0xFF5D4037), CircleShape)
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = when (theme.id) {
                  0 -> "عاجي"
                  1 -> "زمردي"
                  2 -> "سماوي"
                  3 -> "سيبيا"
                  4 -> "ذهبي"
                  5 -> "خزامي"
                  else -> "ليلي"
                },
                fontSize = 10.sp,
                color = Color(0xFF3E2723),
                fontWeight = FontWeight.Bold
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = IslamicGreen.copy(alpha = 0.08f))
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "حفظ جميع حقوق النشر لمحمد سليمة",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = IslamicGreen
            )
            Text(
              text = "المكان: فكرية",
              fontSize = 11.sp,
              color = Color.Gray
            )
          }
        }
      }
    }
  }
}

@Composable
fun RgbSliderRow(
  badgeColor: Color,
  value: Int,
  onValueChange: (Int) -> Unit,
  sliderColor: Color,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically
  ) {
    // 3-digit badge box (just like screenshot)
    Box(
      modifier = Modifier
        .size(width = 46.dp, height = 30.dp)
        .clip(RoundedCornerShape(6.dp))
        .background(badgeColor),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = String.format(java.util.Locale.US, "%03d", value),
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp
      )
    }

    Spacer(modifier = Modifier.width(8.dp))

    // Slider
    Slider(
      value = value.toFloat(),
      onValueChange = { onValueChange(it.toInt().coerceIn(0, 255)) },
      valueRange = 0f..255f,
      colors = SliderDefaults.colors(
        thumbColor = sliderColor,
        activeTrackColor = sliderColor,
        inactiveTrackColor = sliderColor.copy(alpha = 0.3f)
      ),
      modifier = Modifier.weight(1f)
    )
  }
}
