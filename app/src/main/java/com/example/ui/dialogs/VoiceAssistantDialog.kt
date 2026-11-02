package com.example.ui.dialogs

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.ai.AiMessage
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen

@Composable
fun VoiceAssistantDialog(
  isOpen: Boolean,
  aiMessages: List<AiMessage>,
  isThinking: Boolean,
  isTtsSpeaking: Boolean,
  isVoiceEnabled: Boolean = true,
  onDismiss: () -> Unit,
  onSendMessage: (String) -> Unit,
  onStopTts: () -> Unit,
  onSpeakText: (String) -> Unit,
  onToggleVoice: () -> Unit = {}
) {
  if (!isOpen) return

  var inputText by remember { mutableStateOf("") }
  val context = LocalContext.current
  val listState = rememberLazyListState()

  val speechLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult()
  ) { result ->
    try {
      if (result.resultCode == Activity.RESULT_OK) {
        val data = result.data
        val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
          inputText = spoken
          onSendMessage(spoken)
          inputText = ""
        }
      }
    } catch (_: Exception) {
      // Safe fallback
    }
  }

  fun launchSpeechRecognizerSafely() {
    try {
      val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar")
        putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "ar")
        putExtra(RecognizerIntent.EXTRA_PROMPT, "تحدث بسؤالك أو استفسارك وسأجيبك فوراً...")
      }
      speechLauncher.launch(intent)
    } catch (e: ActivityNotFoundException) {
      Toast.makeText(
        context,
        "خدمة التعرف الصوتي غير مثبتة في هذا الجهاز، يمكنك كتابة سؤالك وسأجيبك فوراً",
        Toast.LENGTH_LONG
      ).show()
    } catch (e: SecurityException) {
      Toast.makeText(
        context,
        "يرجى السماح بصلاحية الميكروفون من إعدادات الجهاز",
        Toast.LENGTH_LONG
      ).show()
    } catch (t: Throwable) {
      Toast.makeText(
        context,
        "تعذر بدء التسجيل الصوتي، يمكنك كتابة سؤالك بالأسفل",
        Toast.LENGTH_SHORT
      ).show()
    }
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    if (isGranted) {
      launchSpeechRecognizerSafely()
    } else {
      Toast.makeText(
        context,
        "نحتاج إذن الميكروفون للاستماع إلى سؤالك الصوتي",
        Toast.LENGTH_SHORT
      ).show()
    }
  }

  fun onMicButtonClick() {
    val hasPermission = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED

    if (hasPermission) {
      launchSpeechRecognizerSafely()
    } else {
      permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  val sampleQuestions = listOf(
    "افتح سورة الكهف 📖",
    "شغل سورة البقرة 🎧",
    "مواقيت الصلاة والأذان 🕌",
    "كيف أصلي صلاة الاستخارة؟ 🤲",
    "أحكام سجود السهو بالتفصيل؟ ✨",
    "حكم قراءة الفاتحة خلف الإمام؟",
    "مفطرات الصيام وما لا يفطر؟",
    "نواقض الوضوء عند المذاهب الأربعة؟",
    "فضل آية الكرسي والرقية الشرعية 🛡️"
  )

  LaunchedEffect(aiMessages.size) {
    if (aiMessages.isNotEmpty()) {
      listState.animateScrollToItem(aiMessages.size - 1)
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .fillMaxHeight(0.92f)
        .clip(RoundedCornerShape(24.dp)),
      color = MaterialTheme.colorScheme.surface
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(IslamicGreen)
            .padding(horizontal = 16.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(IslamicGold.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = IslamicGold)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "المساعد الإسلامي والفقهي",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
              )
              Text(
                text = if (isVoiceEnabled) "الصوت مفعل • إجابات منطوقة" else "الصوت مكتوم • إجابات نصية فقط",
                color = if (isVoiceEnabled) IslamicGold else Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            // Master Voice Mute / Unmute Button
            IconButton(
              onClick = onToggleVoice,
              modifier = Modifier.testTag("toggle_voice_btn")
            ) {
              Icon(
                imageVector = if (isVoiceEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                contentDescription = if (isVoiceEnabled) "كتم صوت الذكاء الاصطناعي" else "تشغيل صوت الذكاء الاصطناعي",
                tint = if (isVoiceEnabled) IslamicGold else Color.White.copy(alpha = 0.6f)
              )
            }

            IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_assistant_btn")) {
              Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = Color.White)
            }
          }
        }

        // Quick Suggestions
        LazyRow(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(sampleQuestions) { question ->
            AssistChip(
              onClick = {
                onSendMessage(question)
              },
              label = { Text(question, fontSize = 12.sp) }
            )
          }
        }

        // Messages List
        LazyColumn(
          state = listState,
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(aiMessages) { msg ->
            val isAi = msg.sender == "ai"
            Card(
              modifier = Modifier
                .fillMaxWidth(if (isAi) 1.0f else 0.85f),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isAi) IslamicGreen.copy(alpha = 0.08f) else IslamicGold.copy(alpha = 0.15f)
              )
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = if (isAi) Icons.Default.School else Icons.Default.Person,
                      contentDescription = null,
                      tint = if (isAi) IslamicGreen else Color(0xFF6D4C41),
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = if (isAi) "العالم والمفتي الإسلامي" else "سؤالك",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isAi) IslamicGreen else Color(0xFF6D4C41)
                    )
                  }

                  if (isAi) {
                    // Play/Stop Audio for this specific response
                    IconButton(
                      onClick = { onSpeakText(msg.text) },
                      modifier = Modifier
                        .size(32.dp)
                        .testTag("speak_message_btn")
                    ) {
                      Icon(
                        imageVector = if (isTtsSpeaking) Icons.Default.StopCircle else Icons.Default.VolumeUp,
                        contentDescription = if (isTtsSpeaking) "إيقاف الصوت" else "قراءة الإجابة صوتياً",
                        tint = IslamicGreen,
                        modifier = Modifier.size(20.dp)
                      )
                    }
                  }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                  text = msg.text,
                  fontSize = 15.sp,
                  lineHeight = 24.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }

          if (isThinking) {
            item {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = IslamicGreen, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Text("جاري استخراج الدليل الشرعي وصياغة الفتوى...", fontSize = 13.sp, color = IslamicGreen)
              }
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        // Prominent Microphone Action Banner for Kids and Seniors (زر ميكروفون كبير وعلامة توضيحية)
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable { onMicButtonClick() }
            .testTag("assistant_large_mic_card"),
          shape = RoundedCornerShape(16.dp),
          color = IslamicGreen.copy(alpha = 0.08f),
          border = androidx.compose.foundation.BorderStroke(1.5.dp, IslamicGreen.copy(alpha = 0.4f))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(IslamicGreen),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "تحدث بالصوت",
                tint = IslamicGold,
                modifier = Modifier.size(26.dp)
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "اضغط هنا للتحدث بالصوت 🎙️",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = IslamicGreen
              )
              Text(
                text = "اطرح أي سؤال عن القرآن الكريم، التفسير، الأحكام الفقهية أو السنة النبوية",
                fontSize = 11.sp,
                color = Color.DarkGray
              )
            }
          }
        }

        // Input Field and Buttons
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            placeholder = { Text("أو اكتب سؤالك الشرعي هنا...", fontSize = 13.sp) },
            modifier = Modifier
              .weight(1f)
              .testTag("assistant_text_input"),
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = IslamicGreen,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            singleLine = true
          )

          Spacer(modifier = Modifier.width(8.dp))

          // Send Button
          FilledIconButton(
            onClick = {
              if (inputText.isNotBlank()) {
                val q = inputText.trim()
                inputText = ""
                onSendMessage(q)
              }
            },
            modifier = Modifier.testTag("assistant_send_button"),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = IslamicGreen)
          ) {
            Icon(Icons.Default.Send, contentDescription = "إرسال السؤال", tint = Color.White)
          }

          Spacer(modifier = Modifier.width(4.dp))

          // In-row Voice input mic (محمي تماماً من الخروج المفاجئ)
          FilledIconButton(
            onClick = { onMicButtonClick() },
            modifier = Modifier.testTag("assistant_voice_mic_btn"),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = IslamicGold)
          ) {
            Icon(Icons.Default.Mic, contentDescription = "تحدث بصوتك", tint = Color.White)
          }
        }
      }
    }
  }
}
