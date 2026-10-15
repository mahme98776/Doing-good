package com.example.ui.dialogs

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IslamicGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceAssistantDialog(
  onDismiss: () -> Unit,
  onProcessVoiceCommand: (String) -> Unit,
  lastFeedback: String? = null
) {
  val context = androidx.compose.ui.platform.LocalContext.current
  var isListeningLocal by remember { mutableStateOf(false) }
  var recognizedText by remember { mutableStateOf("") }
  var manualInput by remember { mutableStateOf("") }
  var speechErrorMessage by remember { mutableStateOf<String?>(null) }

  val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = if (isListeningLocal) 1.22f else 1.05f,
    animationSpec = infiniteRepeatable(
      animation = tween(900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse_scale"
  )

  // Speech recognition launcher
  val speechLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult()
  ) { result ->
    isListeningLocal = false
    if (result.resultCode == Activity.RESULT_OK) {
      val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
      val spoken = matches?.firstOrNull()
      if (!spoken.isNullOrBlank()) {
        speechErrorMessage = null
        recognizedText = spoken
        onProcessVoiceCommand(spoken)
      }
    } else {
      speechErrorMessage = null
    }
  }

  fun startListening() {
    speechErrorMessage = null
    try {
      val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar-EG")
        putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "ar-EG")
        putExtra(RecognizerIntent.EXTRA_PROMPT, "المساعد الصوتي الذكي.. تحدث الآن")
      }
      val activities = context.packageManager.queryIntentActivities(intent, 0)
      if (activities.isEmpty()) {
        isListeningLocal = false
        speechErrorMessage = "محاكي المتصفح لا يحتوي على تطبيق تحويل الصوت؛ يمكنك كتابة الأمر أو النقر على الأوامر السريعة بالأسفل فوراً."
      } else {
        isListeningLocal = true
        speechLauncher.launch(intent)
      }
    } catch (e: Exception) {
      isListeningLocal = false
      speechErrorMessage = "تعذر تشغيل المايك في المحاكي؛ جرب اختيار أمر من المقترحات أو كتابته."
    }
  }

  val sampleVoicePills = listOf(
    "شغل سورة الكهف",
    "افتح سورة الملك",
    "فين اتجاه القبلة",
    "أذكار الصباح",
    "أحكام النون والتنوين",
    "شغل سورة البقرة"
  )

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    modifier = Modifier.testTag("voice_assistant_modal")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(EmeraldContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.GraphicEq,
              contentDescription = null,
              tint = EmeraldPrimary
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "المساعد الصوتي الذكي",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = EmeraldPrimary
            )
            Text(
              text = "زي أليكسا وجيمناي • ينفذ أوامرك فوراً",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        IconButton(onClick = onDismiss) {
          Icon(Icons.Default.Close, contentDescription = "إغلاق")
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Pulsing Mic Circle Button
      Box(
        modifier = Modifier
          .size(100.dp)
          .scale(pulseScale)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              listOf(IslamicGold, EmeraldPrimary, EmeraldDark)
            )
          )
          .border(3.dp, IslamicGold.copy(alpha = 0.8f), CircleShape)
          .clickable { startListening() }
          .testTag("voice_mic_trigger_button"),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = if (isListeningLocal) Icons.Default.Hearing else Icons.Default.Mic,
          contentDescription = "بدء التسجيل الصوتي",
          tint = Color.White,
          modifier = Modifier.size(46.dp)
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = if (isListeningLocal) "سامعك كويس.. اتفضل اتكلم" else "اضغط على المايك للتحدث بصوتك",
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = if (isListeningLocal) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
      )

      // Spoken text display or response
      if (recognizedText.isNotBlank()) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = EmeraldContainer.copy(alpha = 0.4f),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "سمعتك قولت: «$recognizedText»",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = EmeraldPrimary,
            modifier = Modifier.padding(10.dp),
            textAlign = TextAlign.Center
          )
        }
      }

      // Assistant execution feedback
      if (!lastFeedback.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = lastFeedback,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(12.dp),
            textAlign = TextAlign.Right
          )
        }
      }

      // Speech Error / Emulator notice
      if (!speechErrorMessage.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = speechErrorMessage ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(10.dp),
            textAlign = TextAlign.Center
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "أو اختر أمر صوتي سريع لتجربته فوراً:",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Quick Suggestion Voice Pills
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        items(sampleVoicePills) { pill ->
          SuggestionChip(
            onClick = {
              recognizedText = pill
              onProcessVoiceCommand(pill)
            },
            label = { Text(pill, fontSize = 12.sp) },
            icon = {
              Icon(
                Icons.Default.VolumeUp,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = EmeraldPrimary
              )
            }
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Direct text execution input
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedTextField(
          value = manualInput,
          onValueChange = { manualInput = it },
          placeholder = { Text("أو اكتب أمرك هنا (مثال: شغل سورة يس)...", fontSize = 12.sp) },
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(20.dp),
          singleLine = true
        )
        Spacer(modifier = Modifier.width(8.dp))
        FilledIconButton(
          onClick = {
            if (manualInput.isNotBlank()) {
              val cmd = manualInput.trim()
              manualInput = ""
              recognizedText = cmd
              onProcessVoiceCommand(cmd)
            }
          },
          enabled = manualInput.isNotBlank(),
          colors = IconButtonDefaults.filledIconButtonColors(containerColor = EmeraldPrimary)
        ) {
          Icon(Icons.Default.Send, contentDescription = "تنفيذ")
        }
      }
    }
  }
}
