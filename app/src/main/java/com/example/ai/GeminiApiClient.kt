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

object GeminiApiClient {

  private val httpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(15, TimeUnit.SECONDS)
    .writeTimeout(15, TimeUnit.SECONDS)
    .build()

  const val ISLAMIC_SHARIA_SYSTEM_PROMPT = """أنت العالم والمفتي والمساعد الإسلامي المعتمد في تطبيق القرآن الكريم الشامل.
منهجك الصارم: الاعتماد الحصري على القرآن الكريم، وصحيح سنة النبي ﷺ، وهدي الصحابة الكرام، والمذاهب الفقهية الأربعة المعتمدة (الحنفي، والمالكي، والشافعي، والحنبلي).

قواعد الإجابة الإلزامية لكل سؤال شرعي أو ديني:
يجب تقسيم كل رد شرعي إلى ٣ فقرات واضحة ومرقمة بدون أي مقدمات أو عبارات حشو:

١. 📌 الدليل الشرعي المعتمد أولاً:
- تبدأ إجابتك فوراً بنص الدليل:
  • آية من القرآن الكريم: كتابة النص القرآني كاملاً مضبوطاً بين أقواس ﴿...﴾ مع اسم السورة ورقم الآية.
  • أو حديث نبوي شريف: ذكر متن الحديث الشريف الصحيح كاملاً مع تخريجه الدقيق (صحيح البخاري، صحيح مسلم، سنن أبي داود، الترمذي، النسائي، ابن ماجه، مسند أحمد).
  • أو الإجماع المنقول عن أئمة السلف.

٢. ⚖️ الجواب والفتوى الفقهية:
- بيان الحكم الشرعي المباشر والصريح (واجب، سنة، باطل وتجب إعادته، مكروه، مباح، حرام).
- تفصيل آراء أئمة الفقه الأربعة المعتمدين (الإمام أبو حنيفة، الإمام مالك، الإمام الشافعي، الإمام أحمد بن حنبل رحمهم الله) عند وجود الخلاف مع بيان دليل كل إمام.
- بيان محل الإجماع والاتفاق إن كانت المسألة مجمعاً عليها.

٣. 💡 التوجيه والعمل:
- نصيحة عملية وتوجيه ميسر ومباشر لكيفية العمل بالحكم الشرعي وصحة العبادة دون تشديد أو وسوسة.

الأسلوب: لغة عربية وقورة وسلسة وبلهجة ميسرة مهذبة، واضحة ومباشرة ومناسبة للقراءة وللاستماع الصوتي."""

  private val SUPPORTED_MODELS = listOf(
    "gemini-2.5-flash",
    "gemini-2.0-flash",
    "gemini-1.5-flash",
    "gemini-3.8-flash",
    "gemini-3.5-flash"
  )

  suspend fun generateReligiousResponse(userQuestion: String): String? = withContext(Dispatchers.IO) {
    val apiKey: String = runCatching {
      val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
      (field.get(null) as? String)?.takeIf { it.isNotBlank() && it != "MY_GEMINI_API_KEY" }
    }.getOrNull() ?: System.getenv("GEMINI_API_KEY").orEmpty()

    if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
      return@withContext null
    }

    for (model in SUPPORTED_MODELS) {
      try {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"

        val payload = JSONObject().apply {
          put("contents", JSONArray().apply {
            put(JSONObject().apply {
              put("parts", JSONArray().apply {
                put(JSONObject().put("text", userQuestion))
              })
            })
          })
          put("systemInstruction", JSONObject().apply {
            put("parts", JSONArray().apply {
              put(JSONObject().put("text", ISLAMIC_SHARIA_SYSTEM_PROMPT))
            })
          })
          put("generationConfig", JSONObject().apply {
            put("temperature", 0.0) // درجة حرارة صفرية لمنع التخيل أو التهلوس
            put("maxOutputTokens", 1200)
          })
        }

        val requestBody = payload.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
          .url(url)
          .post(requestBody)
          .build()

        val response = httpClient.newCall(request).execute()
        val responseBody = response.body?.string().orEmpty()

        if (response.isSuccessful) {
          val root = JSONObject(responseBody)
          val candidates = root.optJSONArray("candidates")
          val firstCand = candidates?.optJSONObject(0)
          val content = firstCand?.optJSONObject("content")
          val parts = content?.optJSONArray("parts")
          val generatedText = parts?.optJSONObject(0)?.optString("text")

          if (!generatedText.isNullOrBlank()) {
            return@withContext generatedText.trim()
          }
        }
      } catch (_: Exception) {
        // Try next model
      }
    }
    return@withContext null
  }
}
