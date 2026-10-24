package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.model.IslamicVideo

object YouTubeVideoRepository {

  val defaultVideos: List<IslamicVideo> = listOf(
    IslamicVideo(
      id = "dQ5_z741x44",
      title = "سورة الكهف كاملة بتلاوة خاشعة تريح القلب - القارئ إسلام صبحي",
      channelTitle = "تلاوات قرآنية خاشعة",
      duration = "28:15",
      views = "4.8M مشاهدة",
      publishedAt = "منذ 3 أشهر",
      category = "تلاوات خاشعة",
      description = "تلاوة هادئة ومباركة لسورة الكهف كاملة، نورٌ ما بين الجمعتين برواية حفص عن عاصم."
    ),
    IslamicVideo(
      id = "V1bFr2KGq1g",
      title = "سورة البقرة كاملة لطرد الشياطين وجلب البركة والرزق - الشيخ ماهر المعيقلي",
      channelTitle = "القرآن الكريم مباشر",
      duration = "1:58:30",
      views = "12M مشاهدة",
      publishedAt = "منذ سنة",
      category = "تلاوات خاشعة",
      description = "سورة البقرة بصوت الشيخ ماهر المعيقلي إمام الحرم المكي الشريف، حصن منيع للبيوت."
    ),
    IslamicVideo(
      id = "Yp8h98q2Rlg",
      title = "قصة نبي الله يوسف عليه السلام كاملة - أحسن القصص وعبر الصبر والفرج",
      channelTitle = "قصص الأنبياء والعِبر",
      duration = "42:10",
      views = "2.1M مشاهدة",
      publishedAt = "منذ شهرين",
      category = "قصص الأنبياء",
      description = "قصة نبي الله يوسف الصديق من الرؤيا إلى البئر والسجن حتى ملك مصر، درس عظيم في الثقة بالله."
    ),
    IslamicVideo(
      id = "kx88qK_x6p0",
      title = "قصة نبي الله موسى عليه السلام ومواجهة فرعون وسحرته ومعجزة شق البحر",
      channelTitle = "قصص الأنبياء والعِبر",
      duration = "36:45",
      views = "1.5M مشاهدة",
      publishedAt = "منذ 4 أشهر",
      category = "قصص الأنبياء",
      description = "رحلة كليم الله موسى عليه السلام، والصراع بين الحق والباطل، ويوم النصر والنجاة."
    ),
    IslamicVideo(
      id = "bJzN3q_11_M",
      title = "أذكار الصباح كاملة بصوت عذب ومريح للنفس - حصنك اليومي من كل سوء",
      channelTitle = "حصن المسلم",
      duration = "16:20",
      views = "8.3M مشاهدة",
      publishedAt = "منذ 6 أشهر",
      category = "أذكار وأدعية",
      description = "أذكار الصباح الصحيحة الواردة عن النبي صلى الله عليه وسلم لحفظ النفس والبركة في الرزق."
    ),
    IslamicVideo(
      id = "pW71uS7tUAg",
      title = "أذكار المساء كاملة لدفع الهم والغم والسكينة في البيوت",
      channelTitle = "حصن المسلم",
      duration = "15:40",
      views = "5.7M مشاهدة",
      publishedAt = "منذ 5 أشهر",
      category = "أذكار وأدعية",
      description = "أذكار المساء الصحيحة الثابتة عن خير الأنام، راحة وطمأنينة للقلب قبل النوم."
    ),
    IslamicVideo(
      id = "7T6a5e1pW6I",
      title = "بث مباشر - قناة القرآن الكريم من مكة المكرمة والحرم المكي الشريف 24/7",
      channelTitle = "هيئة الإذاعة والتلفزيون السعودي",
      duration = "مباشر",
      views = "بث حي ومستمر",
      publishedAt = "الآن",
      category = "بث مباشر الحرمين",
      description = "بث مباشر على مدار الساعة للمسجد الحرام بمكة المكرمة وتلاوات أئمة الحرم المكي الشريف."
    ),
    IslamicVideo(
      id = "2dYg3m9mR2U",
      title = "بث مباشر - قناة السنة النبوية من المسجد النبوي الشريف بالمدينة المنورة",
      channelTitle = "هيئة الإذاعة والتلفزيون السعودي",
      duration = "مباشر",
      views = "بث حي ومستمر",
      publishedAt = "الآن",
      category = "بث مباشر الحرمين",
      description = "بث مباشر للمسجد النبوي الشريف وقبر الحبيب المصطفى صلى الله عليه وسلم والروضة الشريفة."
    ),
    IslamicVideo(
      id = "zM6z21x6Y7w",
      title = "سُنن يومية مهجورة تجلب لك ملايين الحسنات ومحبة الله ورسوله",
      channelTitle = "زاد المسلم",
      duration = "14:18",
      views = "920K مشاهدة",
      publishedAt = "منذ أسبوعين",
      category = "أحاديث وسنن",
      description = "شرح عملي ومبسط لسنن النبي صلى الله عليه وسلم في الاستيقاظ والطعام والدخول والخروج."
    ),
    IslamicVideo(
      id = "1a1ntXVfRx8",
      title = "أنمي خالد بن الوليد - الفصل الأول: بداية القصة وبطولات البداية",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "24:15",
      views = "3.2M مشاهدة",
      publishedAt = "سلسلة الأنمي التاريخي",
      category = "بتاع أنمي",
      description = "أول عمل أنمي عربي يوثق سيرة سيف الله المسلول خالد بن الوليد بأسلوب ورسوم سينمائية مشوقة."
    ),
    IslamicVideo(
      id = "zoYJ6_vEmjo",
      title = "أنمي خالد بن الوليد - الفصل الثاني: غزوة مؤتة وفتح مكة المكرمة",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "27:40",
      views = "2.8M مشاهدة",
      publishedAt = "سلسلة الأنمي التاريخي",
      category = "بتاع أنمي",
      description = "عبقرية خالد بن الوليد في معركة مؤتة وتكتيك الانسحاب الإعجازي، ثم يوم الفتح الأعظم."
    ),
    IslamicVideo(
      id = "3EWY51NBgvI",
      title = "أنمي خالد بن الوليد - الفصل الثالث: كمين حنين، غزوة تبوك، ووفاة النبي ﷺ",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "31:10",
      views = "2.4M مشاهدة",
      publishedAt = "سلسلة الأنمي التاريخي",
      category = "بتاع أنمي",
      description = "أحداث درامية ومؤثرة في حياة الصحابة وسيف الله المسلول في أواخر حياة الحبيب المصطفى ﷺ."
    ),
    IslamicVideo(
      id = "HcKyCh7nEzo",
      title = "أنمي خالد بن الوليد - الفصل الرابع: حروب الردة ومعركة اليمامة الفاصلة",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "35:20",
      views = "3.9M مشاهدة",
      publishedAt = "سلسلة الأنمي التاريخي",
      category = "بتاع أنمي",
      description = "مواجهة مسيلمة الكذاب وبطولات الصحابة وحفظ القرآن الكريم في معركة حديقة الموت."
    ),
    IslamicVideo(
      id = "CPVPH5UwbmA",
      title = "أنمي خالد بن الوليد - الفصل الخامس (١): فتح العراق وقاهر الفرس",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "38:45",
      views = "2.9M مشاهدة",
      publishedAt = "سلسلة الأنمي التاريخي",
      category = "بتاع أنمي",
      description = "سقوط معاقل إمبراطورية الفرس تحت أقدام جيوش المسلمين بقيادة العبقري خالد بن الوليد."
    ),
    IslamicVideo(
      id = "E-9eEzqvKRc",
      title = "أنمي خالد بن الوليد - الفصل الخامس (٢): فتوحات العراق والمسير إلى الشام",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "33:18",
      views = "2.1M مشاهدة",
      publishedAt = "سلسلة الأنمي التاريخي",
      category = "بتاع أنمي",
      description = "عبور الصحراء القاحلة في مهمة تاريخية لإنقاذ جيوش المسلمين في الشام ومعركة اليرموك."
    ),
    IslamicVideo(
      id = "fD4Ds9wLHsE",
      title = "أنمي معركة عين جالوت - كيف أوقف سيف الدين قطز وبيبرس جيش المغول؟",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "29:30",
      views = "4.5M مشاهدة",
      publishedAt = "ملحمة عين جالوت",
      category = "بتاع أنمي",
      description = "رسالة هولاكو المرعبة وصرخة قطز الخالدة (واإسلاماه) وتحطيم أسطورة الجيش المغولي الذي لا يُقهر."
    )
  )

  fun extractVideoId(input: String): String {
    val trimmed = input.trim()
    if (!trimmed.contains("/") && !trimmed.contains("?") && trimmed.length in 8..15) {
      return trimmed
    }
    // Pattern: youtu.be/ID or watch?v=ID
    val regex = Regex("(?:youtu\\.be\\/|youtube\\.com\\/(?:embed\\/|v\\/|watch\\?v=|watch\\?.+&v=))([\\w-]{11})")
    val match = regex.find(trimmed)
    return match?.groupValues?.getOrNull(1) ?: trimmed
  }

  fun openYouTubeVideo(context: Context, videoId: String) {
    val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:$videoId"))
    appIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
    try {
      context.startActivity(appIntent)
    } catch (_: Exception) {
      // Fallback to web browser
      val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId"))
      webIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
      try {
        context.startActivity(webIntent)
      } catch (_: Exception) {
        // Safe ignore
      }
    }
  }

  fun shareVideo(context: Context, video: IslamicVideo) {
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, video.title)
      putExtra(Intent.EXTRA_TEXT, "${video.title}\nشاهد عبر يوتيوب: ${video.youtubeUrl}\n(تمت المشاركة من تطبيق القرآن الكريم والأذكار)")
      flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
    try {
      context.startActivity(Intent.createChooser(intent, "مشاركة الفيديو").apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
      })
    } catch (_: Exception) {
    }
  }

  fun openInSystemBrowser(context: Context, url: String) {
    try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
      }
      context.startActivity(intent)
    } catch (_: Exception) {
    }
  }
}
