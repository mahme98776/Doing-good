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
    ),
    IslamicVideo(
      id = "m4P_s881xQe",
      title = "أنمي قصة أصحاب الأخدود - الملك الظالم والغلام والساحر وثبات الإيمان",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "26:40",
      views = "3.1M مشاهدة",
      publishedAt = "قصص القرآن بالأنمي",
      category = "بتاع أنمي",
      description = "قصة الغلام المؤمن والراهب والساحر، والتضحية العظيمة لأهل الإيمان في خندق النار."
    ),
    IslamicVideo(
      id = "k9W7q2_pM0w",
      title = "أنمي قصة النمرود ومحاجة خليل الله إبراهيم عليه السلام",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "22:15",
      views = "2.7M مشاهدة",
      publishedAt = "قصص القرآن بالأنمي",
      category = "بتاع أنمي",
      description = "مناظرة سيدنا إبراهيم مع أطغى ملوك الأرض النمرود ومعجزة النجاة من النار العظيمة."
    ),
    IslamicVideo(
      id = "y3P9v8_11kL",
      title = "أنمي قصة قارون والكنوز التي مفاتيحها تنوء بالعصبة أولي القوة",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "20:50",
      views = "2.3M مشاهدة",
      publishedAt = "قصص القرآن بالأنمي",
      category = "بتاع أنمي",
      description = "عاقبة الغرور والتكبر بالمال، وخسف الأرض بقارون وداره وعبرة لكل زمان."
    ),
    IslamicVideo(
      id = "znhlt5gzCJQ",
      title = "أنمي أقوى القتالات في التاريخ الإسلامي - نزالات فردية أرعبت جيوشاً كاملة",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "28:10",
      views = "4.1M مشاهدة",
      publishedAt = "بطولات وتاريخ",
      category = "بتاع أنمي",
      description = "أشرس المبارزات الفردية للصحابة الكرام كالزبير بن العوام وعلي بن أبي طالب والقعقاع بن عمرو."
    ),
    IslamicVideo(
      id = "1a1ntXVfRx8",
      title = "أنمي طارق بن زياد - معركة وادي لكة وفتح الأندلس العظيم",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "32:15",
      views = "3.6M مشاهدة",
      publishedAt = "سلسلة الفتوحات",
      category = "بتاع أنمي",
      description = "ملحمة فتح الأندلس وعبور المضيق ومواجهة جيش القوط بقيادة القائد طارق بن زياد."
    ),
    IslamicVideo(
      id = "fD4Ds9wLHsE",
      title = "أنمي صلاح الدين الأيوبي - معركة حطين الفاصلة وتحرير بيت المقدس",
      channelTitle = "Bta3 Anime - بتاع انمي",
      duration = "35:40",
      views = "5.2M مشاهدة",
      publishedAt = "ملحمة حطين",
      category = "بتاع أنمي",
      description = "عبقرية الناصر صلاح الدين الأيوبي في استعادة القدس الشريف وسحق جيوش الصليبيين في حطين."
    )
  )

  private const val PREFS_NAME = "bta3_anime_feed_prefs"
  private const val KEY_CUSTOM_VIDEOS = "custom_videos_json"

  fun getStoredVideos(context: Context): List<IslamicVideo> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val jsonString = prefs.getString(KEY_CUSTOM_VIDEOS, null) ?: return defaultVideos
    return try {
      val jsonArray = org.json.JSONArray(jsonString)
      val list = mutableListOf<IslamicVideo>()
      for (i in 0 until jsonArray.length()) {
        val obj = jsonArray.getJSONObject(i)
        list.add(
          IslamicVideo(
            id = obj.getString("id"),
            title = obj.getString("title"),
            channelTitle = obj.optString("channelTitle", "Bta3 Anime - بتاع انمي"),
            channelAvatarUrl = obj.optString("channelAvatarUrl", ""),
            thumbnailUrl = obj.optString("thumbnailUrl", "https://img.youtube.com/vi/${obj.getString("id")}/hqdefault.jpg"),
            duration = obj.optString("duration", "فيديو"),
            views = obj.optString("views", "جديد"),
            publishedAt = obj.optString("publishedAt", "مؤخراً"),
            category = obj.optString("category", "بتاع أنمي"),
            youtubeUrl = obj.optString("youtubeUrl", "https://www.youtube.com/watch?v=${obj.getString("id")}"),
            description = obj.optString("description", "")
          )
        )
      }
      val existingIds = list.map { it.id }.toSet()
      val missingDefaults = defaultVideos.filter { it.id !in existingIds }
      list + missingDefaults
    } catch (_: Exception) {
      defaultVideos
    }
  }

  fun saveVideoToStorage(context: Context, newVideo: IslamicVideo) {
    val current = getStoredVideos(context).toMutableList()
    current.removeAll { it.id == newVideo.id }
    current.add(0, newVideo)
    saveAllToStorage(context, current)
  }

  private fun saveAllToStorage(context: Context, videos: List<IslamicVideo>) {
    try {
      val jsonArray = org.json.JSONArray()
      for (v in videos) {
        val obj = org.json.JSONObject().apply {
          put("id", v.id)
          put("title", v.title)
          put("channelTitle", v.channelTitle)
          put("channelAvatarUrl", v.channelAvatarUrl)
          put("thumbnailUrl", v.thumbnailUrl)
          put("duration", v.duration)
          put("views", v.views)
          put("publishedAt", v.publishedAt)
          put("category", v.category)
          put("youtubeUrl", v.youtubeUrl)
          put("description", v.description)
        }
        jsonArray.put(obj)
      }
      val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      prefs.edit().putString(KEY_CUSTOM_VIDEOS, jsonArray.toString()).apply()
    } catch (_: Exception) {
    }
  }

  suspend fun syncLatestChannelVideos(context: Context): List<IslamicVideo> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    val currentVideos = getStoredVideos(context)
    try {
      val client = okhttp3.OkHttpClient.Builder()
        .connectTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
        .build()

      val request = okhttp3.Request.Builder()
        .url("https://www.youtube.com/feeds/videos.xml?channel_id=UC4_Xw_qM06J8Uf4A8U0gA")
        .header("User-Agent", "Mozilla/5.0")
        .build()

      val response = client.newCall(request).execute()
      val responseBody = response.body?.string().orEmpty()

      if (response.isSuccessful && responseBody.contains("<entry>")) {
        val entryRegex = Regex("<entry>([\\s\\S]*?)</entry>")
        val idRegex = Regex("<yt:videoId>(.*?)</yt:videoId>")
        val titleRegex = Regex("<title>(.*?)</title>")

        val fetchedVideos = mutableListOf<IslamicVideo>()
        for (match in entryRegex.findAll(responseBody)) {
          val entryContent = match.groupValues[1]
          val videoId = idRegex.find(entryContent)?.groupValues?.get(1)
          val title = titleRegex.find(entryContent)?.groupValues?.get(1)

          if (!videoId.isNullOrBlank() && !title.isNullOrBlank()) {
            fetchedVideos.add(
              IslamicVideo(
                id = videoId,
                title = title.replace("&quot;", "\"").replace("&amp;", "&"),
                channelTitle = "Bta3 Anime - بتاع انمي",
                duration = "جديد",
                views = "تحديث تلقائي",
                publishedAt = "حديثاً",
                category = "بتاع أنمي",
                description = "تم جلبه تلقائياً من قناة بتاع أنمي على يوتيوب."
              )
            )
          }
        }

        if (fetchedVideos.isNotEmpty()) {
          val existingIds = currentVideos.map { it.id }.toSet()
          val newItems = fetchedVideos.filter { it.id !in existingIds }
          if (newItems.isNotEmpty()) {
            val updated = newItems + currentVideos
            saveAllToStorage(context, updated)
            return@withContext updated
          }
        }
      }
    } catch (_: Exception) {
    }
    currentVideos
  }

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
