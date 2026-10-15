package com.example.data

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

class GeminiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun askGemini(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (_: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "DEFAULT_GEMINI_KEY") {
            return@withContext getFriendlyFallbackResponse(prompt)
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

            // System instruction tailored for Grade 1 elementary school child
            val systemInstruction = "أنت 'فرهود' الصديق الذكي والمرح للأطفال في الصف الأول الابتدائي. " +
                    "تحدث باللغة العربية بأسلوب لطيف جداً وبسيط، بجمل قصيرة وواضحة، مع تشجيع دائم وإيموجي مرحة. " +
                    "ساعد الطفل في الحروف، الأرقام، الألوان، القصص القصيرة المفيدة، والعلوم المبسطة."

            val jsonBody = JSONObject().apply {
                // systemInstruction
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", systemInstruction) })
                    })
                })
                // contents
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        })
                    })
                })
                // generationConfig
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                    put("maxOutputTokens", 500)
                })
            }

            val request = Request.Builder()
                .url(url)
                .post(jsonBody.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (!response.isSuccessful || responseBody.isNullOrEmpty()) {
                return@withContext getFriendlyFallbackResponse(prompt)
            }

            val jsonResponse = JSONObject(responseBody)
            val candidates = jsonResponse.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val candidate = candidates.getJSONObject(0)
                val content = candidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    val text = parts.getJSONObject(0).optString("text")
                    if (text.isNotBlank()) {
                        return@withContext text.trim()
                    }
                }
            }

            getFriendlyFallbackResponse(prompt)
        } catch (e: Exception) {
            getFriendlyFallbackResponse(prompt)
        }
    }

    private fun getFriendlyFallbackResponse(prompt: String): String {
        val lower = prompt.trim().lowercase()
        return when {
            lower.contains("حرف") || lower.contains("أ") || lower.contains("ب") || lower.contains("ت") -> {
                "أهلاً يا بطل! 🌟 الحروف العربية جميلة جداً: أ أرنب يجري، ب بطة تعوم، ت تمساح لطيف! ما هو حرفك المفضل اليوم؟ 🎨"
            }
            lower.contains("رقم") || lower.contains("عد") || lower.contains("حساب") || lower.contains("+") || lower.contains("1") -> {
                "أنت ذكي وشاطر جداً في الحساب! 🔢\n1، 2، 3، 4، 5!\nإذا كان معك تفاحتان وأعطيتك تفاحة أخرى، فكم تفاحة معك الآن؟ 🍎🍏 (3 تفاحات رائعة!)"
            }
            lower.contains("قصة") || lower.contains("حكاية") -> {
                "كان يا ما كان في غابة خضراء جميلة 🌳، كان هناك أرنوب صغير يحب مساعدة أصدقائه كل صباح. وفي يوم مشمس وجد عصفوراً صغيراً، فساعده ليعود لعشه، فشكره العصفور وغنى له أحلى أغنية! 🐰✨ هل تحب أن نحكي قصة أخرى؟"
            }
            lower.contains("حيوان") || lower.contains("أسد") || lower.contains("فيل") || lower.contains("قطة") -> {
                "عالم الحيوانات ممتع جداً! 🐾 الأسد ملك الغابة ويزأر بقوة 🦁، والفيل له خرطوم طويل وجميل 🐘، والقطة تقول مياو مياو! 🐱 ما هو حيوانك المفضل؟"
            }
            lower.contains("أهلا") || lower.contains("مرحبا") || lower.contains("سلام") -> {
                "أهلاً يا صديقي الصغير الشاطر! 🌟 أنا مساعدك الذكي، وفرحان جداً إني بتكلم معاك! تحب نتعلم حروف ولا أرقام ولا نحكي قصة حلوة؟ 🚀"
            }
            else -> {
                "سؤالك رائع وممتاز يا بطل! 🌟 أنت طفل ذكي ومحب للاستكشاف. تذكر أن العلم والتعلم يجعلنا أبطالاً خارقين كل يوم! 🚀✨ هل تريد أن تسألني شيئاً آخر؟"
            }
        }
    }
}
