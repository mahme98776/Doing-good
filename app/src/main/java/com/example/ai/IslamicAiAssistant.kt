package com.example.ai

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AiMessage(
  val sender: String, // "user" or "ai"
  val text: String,
  val timestamp: Long = System.currentTimeMillis()
)

object IslamicAiAssistant {

  private val client = OkHttpClient.Builder()
    .connectTimeout(60, TimeUnit.SECONDS)
    .readTimeout(60, TimeUnit.SECONDS)
    .writeTimeout(60, TimeUnit.SECONDS)
    .build()

  private const val SYSTEM_PROMPT = """أنت مساعد ذكي وصوتي داخل تطبيق القرآن الكريم (زي جيمناي وأليكسا).
بتتكلم باللغة العربية بلهجة مصرية طبيعية، وبتلتزم بالتعليمات دي بدقة:
١. تجاوب فوراً ومباشرة في صلب الموضوع بدون أي مقدمات أو تحيات أو تمهيد.
٢. تختصر جداً وتكون طبيعي وسلس في الكلام.
٣. ممنوع منعاً باتاً استخدام عبارات حشو أو كلام مكرر.
٤. تقسم الإجابة لفقرات واضحة وصغيرة.
٥. معلوماتك دقيقة ومستندة للقرآن الكريم، السنة النبوية الصحيحة، تفاسير الأئمة، والمذاهب الأربعة وأحكام التجويد المعتمدة."""

  suspend fun askAssistant(userQuestion: String): String = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
      return@withContext getAuthenticOfflineAnswer(userQuestion)
    }

    try {
      val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"

      val json = JSONObject().apply {
        put("contents", JSONArray().apply {
          put(JSONObject().apply {
            put("parts", JSONArray().apply {
              put(JSONObject().put("text", userQuestion))
            })
          })
        })
        put("systemInstruction", JSONObject().apply {
          put("parts", JSONArray().apply {
            put(JSONObject().put("text", SYSTEM_PROMPT))
          })
        })
      }

      val requestBody = json.toString().toRequestBody("application/json".toMediaType())
      val request = Request.Builder()
        .url(url)
        .post(requestBody)
        .build()

      val response = client.newCall(request).execute()
      val responseString = response.body?.string() ?: ""

      if (response.isSuccessful) {
        val root = JSONObject(responseString)
        val candidates = root.optJSONArray("candidates")
        val firstCandidate = candidates?.optJSONObject(0)
        val content = firstCandidate?.optJSONObject("content")
        val parts = content?.optJSONArray("parts")
        val text = parts?.optJSONObject(0)?.optString("text")

        if (!text.isNullOrBlank()) {
          return@withContext text
        }
      }

      getAuthenticOfflineAnswer(userQuestion)
    } catch (_: Exception) {
      getAuthenticOfflineAnswer(userQuestion)
    }
  }

  // Authentic Egyptian Arabic direct answers, concise and in clear paragraphs without filler
  private fun getAuthenticOfflineAnswer(query: String): String {
    val q = query.trim().lowercase()

    return when {
      q.contains("تجويد") || q.contains("نون") || q.contains("تنوين") -> {
        """أحكام النون الساكنة والتنوين ٤ أحكام:

الإظهار الحلقي: حروفه ٦ (الهمزة، الهاء، العين، الحاء، الغين، الخاء). بتنطق النون صريحة وواضحة من غير غنة زيادة، زي {مَنْ آمَنَ}.

الإدغام: حروفه في كلمة (يرملون). نوعين: إدغام بغنة في حروف (ينمو) زي {مَن يَقُولُ}، وإدغام من غير غنة في (اللام والراء) زي {مِن رَّبِّهِمْ}.

الإقلاب: حرف الباء بس، بتقلب النون لميم مخفاة مع غنة حركتين، زي {مِن بَعْدِ}.

الإخفاء الحقيقي: باقي الـ ١٥ حرف. بتنطق النون بحالة وسط بين الإظهار والإدغام مع غنة حركتين."""
      }

      q.contains("قلقلة") -> {
        """حروف القلقلة ٥ متجمعة في كلمة: «قُطْبُ جَدّ» (القاف، الطاء، الباء، الجيم، الدال).

مراتبها درجتين أساسيتين:
الصغرى: لما الحرف ييجي ساكن في نص الكلمة، زي {يَبْتَغِ}.

الكبرى: لما تقف على الحرف الساكن في آخر الآية، زي {الْفَلَقْ}، وتكون أشد لو الحرف مشدد زي {وَتَبَّ}."""
      }

      q.contains("فاتحة") || q.contains("مذاهب") || q.contains("المذاهب") -> {
        """حكم قراءة الفاتحة في الصلاة عند المذاهب الأربعة:

الشافعية: ركن أساسي في كل ركعة على الإمام والمأموم والمنفرد، والبسملة آية منها.

المالكية: ركن على الإمام والمنفرد. المأموم ينصت في الجهرية ويقرأ في السرية، والبسملة مش مستحبة في الفريضة.

الحنابلة: ركن على الإمام والمنفرد. المأموم يقرأها في السرية وفي سكتات الإمام، وتسقط لو سمع الإمام بيجهر.

الحنفية: الفرض قراءة أي آيات من القرآن، والفاتحة واجبة وتجزئ في أول ركعتين، والمأموم ينصت خلف الإمام."""
      }

      q.contains("يوسف") || q.contains("قصة") -> {
        """دروس سريعة من قصة سيدنا يوسف:

الصبر وحسن الظن بالله بيحوّل المحنة لتمكين؛ من البئر والسجن لحكم مصر.

العفة ومراقبة ربنا في السر هي سر النجاة والرفعة {قَالَ مَعَاذَ اللَّهِ}.

العفو عند المقدرة؛ قال لإخوته بعد ما رموه: {لَا تَثْرِيبَ عَلَيْكُمُ الْيَوْمَ}، فقابل الإساءة بالإحسان."""
      }

      q.contains("كهف") || q.contains("ملك") || q.contains("فضل") -> {
        """فضل سورة الكهف وسورة الملك:

سورة الكهف: قراءتها يوم الجمعة بتنوّر ليك ما بين الجمعتين، وحفظ أول ١٠ آيات منها بيعصمك من فتنة الدجال.

سورة الملك: ٣٠ آية بتشفع لصاحبها وبتنجيه من عذاب القبر لما يواظب على قراءتها وتدبرها كل ليلة قبل النوم."""
      }

      q.contains("قبلة") || q.contains("صلاة") -> {
        """لتحديد القبلة بدقة:

افتح تاب 'القبلة' من الشريط اللي تحت، وخلي التليفون في وضع أفقي على إيدك.

لف بجسمك لغاية ما السهم الدهبي يشاور على الكعبة ويتحول لونه للأخضر مع اهتزاز التليفون."""
      }

      else -> {
        """أنا معاك يا فندم.

تقدر تطلب مني تشغيل أي سورة بصوت القارئ اللي تحبه، أو فتح السورة للقراءة المباشرة، أو معرفة اتجاه القبلة، أو تسألني في أي حكم تجويد وتفسير آية."""
      }
    }
  }
}
