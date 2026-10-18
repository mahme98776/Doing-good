package com.example.ui.dialogs

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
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
import com.example.ai.AiMessage
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGreen

@Composable
fun VoiceAssistantDialog(
  isOpen: Boolean,
  aiMessages: List<AiMessage>,
  isThinking: Boolean,
  isTtsSpeaking: Boolean,
  onDismiss: () -> Unit,
  onSendMessage: (String) -> Unit,
  onStopTts: () -> Unit,
  onSpeakText: (String) -> Unit
) {
  if (!isOpen) return

  var inputText by remember { mutableStateOf("") }
  val context = LocalContext.current
  val listState = rememberLazyListState()

  val speechLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult()
  ) { result ->
    if (result.resultCode == Activity.RESULT_OK) {
      val data = result.data
      val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
      if (!spoken.isNullOrBlank()) {
        inputText = spoken
        onSendMessage(spoken)
        inputText = ""
      }
    }
  }

  val sampleQuestions = listOf(
    "حكم خروج الريح في الصلاة؟",
    "الشك في عدد الركعات وسجود السهو؟",
    "نواقض الوضوء عند المذاهب الأربعة؟",
    "قراءة الفاتحة خلف الإمام؟",
    "مفطرات الصيام وما لا يفطر؟",
    "أحكام النون الساكنة والتنوين؟"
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
        .fillMaxHeight(0.9f)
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
          Row(verticalAlignment = Alignment.CenterVertically) {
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
                text = "إخراج الفتوى بالدليل الشرعي المعتمد أولاً",
                color = IslamicGold,
                fontSize = 11.sp
              )
            }
          }

          IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_assistant_btn")) {
            Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = Color.White)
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
                .fillMaxWidth(if (isAi) 1.0f else 0.85f)
                .align(if (isAi) Alignment.Start else Alignment.End),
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
                  Text(
                    text = if (isAi) "العالم والمفتي الإسلامي" else "أنت",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAi) IslamicGreen else Color(0xFF6D4C41)
                  )

                  if (isAi) {
                    IconButton(onClick = { onSpeakText(msg.text) }, modifier = Modifier.size(28.dp)) {
                      Icon(
                        imageVector = if (isTtsSpeaking) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = "استماع صوتي للإجابة",
                        tint = IslamicGreen,
                        modifier = Modifier.size(18.dp)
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

        // Bottom Input Bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Voice Recognition Button
          FilledIconButton(
            onClick = {
              try {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                  putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                  putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")
                  putExtra(RecognizerIntent.EXTRA_PROMPT, "تفضل بسؤالك الشرعي أو قل اسم سورة لتشغيلها...")
                }
                speechLauncher.launch(intent)
              } catch (_: Exception) {}
            },
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = IslamicGold),
            modifier = Modifier.testTag("voice_assistant_mic_btn")
          ) {
            Icon(Icons.Default.Mic, contentDescription = "تحدث بصوتك", tint = Color.Black)
          }

          Spacer(modifier = Modifier.width(8.dp))

          // Text Field
          OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            modifier = Modifier
              .weight(1f)
              .testTag("assistant_input_field"),
            placeholder = { Text("اكتب سؤالك الشرعي هنا...", fontSize = 13.sp) },
            shape = RoundedCornerShape(20.dp),
            maxLines = 3
          )

          Spacer(modifier = Modifier.width(8.dp))

          // Send Button
          FilledIconButton(
            onClick = {
              if (inputText.isNotBlank()) {
                val text = inputText.trim()
                inputText = ""
                onSendMessage(text)
              }
            },
            enabled = inputText.isNotBlank(),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = IslamicGreen),
            modifier = Modifier.testTag("assistant_send_btn")
          ) {
            Icon(Icons.Default.Send, contentDescription = "إرسال", tint = Color.White)
          }
        }
      }
    }
  }
}
