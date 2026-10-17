package com.example.ui.screens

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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiMessage
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IslamicGold

@Composable
fun IslamicAiScreen(
  messages: List<AiMessage>,
  isLoading: Boolean,
  onSendMessage: (String) -> Unit,
  onVoiceClick: (() -> Unit)? = null,
  onToggleSpeech: (String) -> Unit = {},
  currentlySpokenText: String? = null,
  modifier: Modifier = Modifier
) {
  var inputText by remember { mutableStateOf("") }
  val listState = rememberLazyListState()
  val clipboardManager = LocalClipboardManager.current

  val suggestedPrompts = listOf(
    "حكم الشك في الصلاة وسجود السهو",
    "نواقض الوضوء المتفق عليها والمختلف فيها",
    "حكم قراءة الفاتحة خلف الإمام عند المذاهب الأربعة",
    "أحكام النون الساكنة والتنوين بالتفصيل",
    "مراتب وأحكام القلقلة في التجويد"
  )

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 14.dp)
  ) {
    // Header Banner
    Spacer(modifier = Modifier.height(6.dp))
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = EmeraldDark,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ai_assistant_header")
    ) {
      Row(
        modifier = Modifier.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(IslamicGold.copy(alpha = 0.2f))
            .border(1.5.dp, IslamicGold, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = IslamicGold,
            modifier = Modifier.size(24.dp)
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
          Text(
            text = "المساعد الإسلامي والفتاوى الشرعية",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Text(
            text = "استخراج الفتوى والتشريع الإسلامي بالدليل أولاً من القرآن وصحيح السنّة",
            style = MaterialTheme.typography.bodySmall,
            color = IslamicGold
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Suggested Questions Chips
    Text(
      text = "أسئلة شائعة يمكنك طرحها مباشرة:",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(4.dp))
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      items(suggestedPrompts) { prompt ->
        SuggestionChip(
          onClick = { onSendMessage(prompt) },
          label = { Text(prompt, style = MaterialTheme.typography.labelSmall) },
          icon = {
            Icon(imageVector = Icons.Default.QuestionAnswer, contentDescription = null, modifier = Modifier.size(14.dp))
          }
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Chat Messages List
    LazyColumn(
      state = listState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      if (messages.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 36.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                tint = IslamicGold,
                modifier = Modifier.size(48.dp)
              )
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "السلام عليكم ورحمة الله وبركاته",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "اسألني عن أي حكم تجويدي، تفسير آية كريمة، أو قصة من قصص الأنبياء والصحابة وسأجيبك بأوثق المصادر الإسلامية الأصيلة.",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp)
              )
            }
          }
        }
      }

      items(messages) { msg ->
        val isUser = msg.sender == "user"
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = if (isUser) Arrangement.Start else Arrangement.End
        ) {
          Surface(
            shape = RoundedCornerShape(
              topStart = 16.dp,
              topEnd = 16.dp,
              bottomStart = if (isUser) 4.dp else 16.dp,
              bottomEnd = if (isUser) 16.dp else 4.dp
            ),
            color = if (isUser) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier
              .widthIn(max = 320.dp)
              .border(
                1.dp,
                if (isUser) EmeraldPrimary else IslamicGold.copy(alpha = 0.3f),
                RoundedCornerShape(16.dp)
              )
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = if (isUser) "سؤالك" else "خطيب المنبر",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (isUser) IslamicGold else EmeraldPrimary
                )
                if (!isUser) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                      onClick = { onToggleSpeech(msg.text) },
                      modifier = Modifier.size(24.dp)
                    ) {
                      Icon(
                        imageVector = if (currentlySpokenText == msg.text) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = "استماع للإجابة صوتياً",
                        tint = if (currentlySpokenText == msg.text) IslamicGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                      )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                      onClick = { clipboardManager.setText(AnnotatedString(msg.text)) },
                      modifier = Modifier.size(24.dp)
                    ) {
                      Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "نسخ الإجابة",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(4.dp))

              Text(
                text = msg.text,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Right
              )
            }
          }
        }
      }

      if (isLoading) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
          ) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.padding(4.dp)
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  color = IslamicGold,
                  strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "جاري استحضار الإجابة الموثوقة...",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Text Input Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedTextField(
        value = inputText,
        onValueChange = { inputText = it },
        placeholder = { Text("اكتب سؤالك الشرعي أو التجويدي هنا...") },
        modifier = Modifier
          .weight(1f)
          .testTag("ai_input_text_field"),
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = EmeraldPrimary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        maxLines = 3
      )

      if (onVoiceClick != null) {
        Spacer(modifier = Modifier.width(6.dp))
        FilledTonalIconButton(
          onClick = onVoiceClick,
          colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = IslamicGold.copy(alpha = 0.2f),
            contentColor = IslamicGold
          ),
          modifier = Modifier
            .size(48.dp)
            .testTag("ai_voice_button")
        ) {
          Icon(
            imageVector = Icons.Default.Mic,
            contentDescription = "المساعد الصوتي",
            tint = IslamicGold
          )
        }
      }

      Spacer(modifier = Modifier.width(6.dp))

      FilledIconButton(
        onClick = {
          if (inputText.isNotBlank() && !isLoading) {
            onSendMessage(inputText.trim())
            inputText = ""
          }
        },
        enabled = inputText.isNotBlank() && !isLoading,
        colors = IconButtonDefaults.filledIconButtonColors(
          containerColor = EmeraldPrimary
        ),
        modifier = Modifier
          .size(48.dp)
          .testTag("ai_send_button")
      ) {
        Icon(
          imageVector = Icons.Default.Send,
          contentDescription = "إرسال",
          tint = Color.White
        )
      }
    }
  }
}
