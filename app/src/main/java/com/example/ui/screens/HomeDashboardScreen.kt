package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Bookmark
import com.example.prayer.PrayerState
import com.example.qibla.QiblaState
import com.example.ui.theme.*
import com.example.utils.HijriCalendarHelper
import com.example.viewmodel.AppTab

@Composable
fun HomeDashboardScreen(
  prayerState: PrayerState,
  qiblaState: QiblaState,
  lastRead: Bookmark?,
  isAdhanPlaying: Boolean,
  onNavigateTab: (AppTab) -> Unit,
  onOpenVoiceAssistant: () -> Unit,
  onPlayAdhan: () -> Unit,
  onStopAdhan: () -> Unit,
  onResumeLastRead: (Bookmark) -> Unit,
  modifier: Modifier = Modifier
) {
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    contentPadding = PaddingValues(top = 8.dp, bottom = 90.dp)
  ) {
    // Top Greeting & Hijri Date Header
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = EmeraldDark,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "السلام عليكم ورحمة الله وبركاته",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "مرحباً بك في روضة القرآن الكريم والسنّة والمذاهب الأربعة",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(10.dp))
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.15f)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = IslamicGold,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = HijriCalendarHelper.getTodayHijriDateString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = IslamicGold
              )
            }
          }
        }
      }
    }

    // Voice Assistant Direct Action Card (Giant Voice Button for Senior)
    item {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = GoldContainer.copy(alpha = 0.6f),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.5.dp, IslamicGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
          .clickable { onOpenVoiceAssistant() }
          .testTag("home_voice_assistant_card")
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(54.dp)
              .clip(CircleShape)
              .background(
                Brush.linearGradient(listOf(IslamicGold, Color(0xFFB8860B)))
              ),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Mic,
              contentDescription = "تحدث بصوتك",
              tint = Color.White,
              modifier = Modifier.size(30.dp)
            )
          }
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "🎙️ المساعد الصوتي والذكي المدمج",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = EmeraldDark
            )
            Text(
              text = "اضغط هنا وتحدث بصوتك أو اسأل أي مسألة بالفقه والقرآن وسيجيبك فوراً بالأدلة.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              lineHeight = 18.sp
            )
          }
        }
      }
    }

    // Next Prayer & Adhan Bar
    item {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, EmeraldPrimary.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(EmeraldContainer),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.AccessTime,
                  contentDescription = null,
                  tint = EmeraldPrimary,
                  modifier = Modifier.size(22.dp)
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "الصلاة القادمة: ${prayerState.nextPrayerName}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = EmeraldDark
                )
                Text(
                  text = "المتبقي: ${prayerState.timeRemaining} • ${prayerState.locationName}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            Button(
              onClick = {
                if (isAdhanPlaying) onStopAdhan() else onPlayAdhan()
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isAdhanPlaying) Color(0xFFC62828) else EmeraldPrimary
              ),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Icon(
                imageVector = if (isAdhanPlaying) Icons.Default.Stop else Icons.Default.VolumeUp,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (isAdhanPlaying) "إيقاف الأذان" else "أذّن الآن",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }

    // Resume Last Read Banner (if exists)
    lastRead?.let { bookmark ->
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = EmeraldContainer.copy(alpha = 0.45f),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onResumeLastRead(bookmark) }
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Icon(
                imageVector = Icons.Default.Bookmark,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(24.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "مواصلة القراءة من حيث توقفت",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = EmeraldDark
                )
                Text(
                  text = "سورة ${bookmark.surahName} • الآية ${bookmark.ayahNumber}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
            Text(
              text = "تابع ⬅",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = EmeraldPrimary
            )
          }
        }
      }
    }

    // Main Sections Heading
    item {
      Text(
        text = "الأقسام الرئيسية للتطبيق (اضغط للانتقال المباشر):",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = EmeraldDark
      )
    }

    // 1. Holy Quran Card
    item {
      BigNavigationCard(
        title = "📖 المصحف الشريف كاملاً (١١٤ سورة)",
        subtitle = "جميع سور وآيات القرآن الكريم (٦٢٣٦ آية) بالرسم العثماني المعتمد، والتجويد الملون، والتفسير الميسر، وتفسير المذاهب الأربعة، والتلاوة الصوتية.",
        badge = "١١٤ سورة تامة",
        badgeColor = EmeraldPrimary,
        icon = Icons.Default.MenuBook,
        onClick = { onNavigateTab(AppTab.QURAN) }
      )
    }

    // 2. The Four Madhahib & Sunnah Card
    item {
      BigNavigationCard(
        title = "⚖️ المذاهب الأربعة والسنّة النبوية",
        subtitle = "تراجم الأئمة الأربعة (أبو حنيفة، مالك، الشافعي، أحمد بن حنبل)، أصول الفقه، المسائل المقارنة مع الأدلة، والأربعون النووية كاملة مع التخريج والشرح.",
        badge = "أبو حنيفة • مالك • الشافعي • أحمد",
        badgeColor = Color(0xFF1E5631),
        icon = Icons.Default.Balance,
        onClick = { onNavigateTab(AppTab.SEARCH) }
      )
    }

    // 3. Prayer Times & Adhan Card
    item {
      BigNavigationCard(
        title = "🕌 مواقيت الصلاة والأذان المباشر",
        subtitle = "مواقيت الصلوات الخمس بدقة فلكية حسب موقعك، تنبيهات الأذان، وسماع الأذان بصوت شجي بضغطة واحدة.",
        badge = "الأوقات الخمسة + الأذان",
        badgeColor = IslamicGold,
        icon = Icons.Default.AccessTime,
        onClick = { onNavigateTab(AppTab.PRAYER_TIMES) }
      )
    }

    // 4. Qibla Compass Card
    item {
      BigNavigationCard(
        title = "🧭 بوصلة اتجاه القبلة المشرفة",
        subtitle = "تحديد اتجاه الكعبة المشرفة بمكة المكرمة مباشرة بمستشعرات البوصلة والحركة بجهازك، مع حساب المسافة بدقة والاهتزاز عند التوجّه الصحيح.",
        badge = "${qiblaState.distanceToKaabaKm} كم إلى مكة",
        badgeColor = Color(0xFF0D5C75),
        icon = Icons.Default.Explore,
        onClick = { onNavigateTab(AppTab.QIBLA) }
      )
    }

    // 5. Intelligent AI Assistant Card
    item {
      BigNavigationCard(
        title = "🎙️ المساعد الصوتي والذكي",
        subtitle = "اسأل أي سؤال في التفسير، الفقه، السيرة، وأحكام الدين، بالصوت أو الكتابة، وتلقَّ الإجابة الواضحة بالأدلة من الكتاب والسنة وأقوال المذاهب الأربعة.",
        badge = "صوتي وكتابي",
        badgeColor = EmeraldPrimary,
        icon = Icons.Default.AutoAwesome,
        onClick = { onNavigateTab(AppTab.AI) }
      )
    }

    // 6. Azkar and Tasbih Card
    item {
      BigNavigationCard(
        title = "📿 الأذكار وحصن المسلم والسبحة",
        subtitle = "أذكار الصباح والمساء، أذكار الصلاة والنوم، والسبحة الإلكترونية ذات الأزرار الكبيرة والاهتزاز المريح.",
        badge = "حصن المسلم",
        badgeColor = Color(0xFF4A6572),
        icon = Icons.Default.VolunteerActivism,
        onClick = { onNavigateTab(AppTab.AZKAR) }
      )
    }

    // 7. Audio Recitations Card
    item {
      BigNavigationCard(
        title = "🎧 التلاوات القرآنية الصوتية",
        subtitle = "استمع إلى القرآن الكريم بأصوات كبار قراء العالم الإسلامي: الحصري، المنشاوي، عبد الباسط، والعفاسي.",
        badge = "كبار القراء",
        badgeColor = EmeraldDark,
        icon = Icons.Default.Headphones,
        onClick = { onNavigateTab(AppTab.AUDIO) }
      )
    }
  }
}

@Composable
private fun BigNavigationCard(
  title: String,
  subtitle: String,
  badge: String,
  badgeColor: Color,
  icon: ImageVector,
  onClick: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
      .clickable { onClick() }
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(50.dp)
          .clip(CircleShape)
          .background(badgeColor.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = badgeColor,
          modifier = Modifier.size(28.dp)
        )
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldDark
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Surface(
          shape = RoundedCornerShape(6.dp),
          color = badgeColor.copy(alpha = 0.15f)
        ) {
          Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = badgeColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
          )
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      Icon(
        imageVector = Icons.Default.ArrowForwardIos,
        contentDescription = "انتقال",
        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        modifier = Modifier.size(16.dp)
      )
    }
  }
}
