package com.example.ai

import com.example.data.QuranRepository
import com.example.model.Surah

sealed interface VoiceCommandAction {
  data class PlaySurah(val surah: Surah, val responseText: String) : VoiceCommandAction
  data class OpenSurah(val surah: Surah, val ayahNumber: Int? = null, val responseText: String) : VoiceCommandAction
  data class NavigateTab(val tabIndex: Int, val tabName: String, val responseText: String) : VoiceCommandAction
  data class StopAudio(val responseText: String) : VoiceCommandAction
  data class AskAssistant(val question: String) : VoiceCommandAction
}

object VoiceAssistantManager {

  /**
   * تطبيع النصوص العربية وإزالة التشكيل والهمزات للتعرف الصوتي الدقيق بدون أي خطأ
   */
  fun normalizeArabicVoice(text: String): String {
    return text.trim().lowercase()
      .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "") // إزالة حركات التشكيل والتطويل
      .replace("أ", "ا")
      .replace("إ", "ا")
      .replace("آ", "ا")
      .replace("ٱ", "ا")
      .replace("ة", "ه")
      .replace("ى", "ي")
      .replace("ئ", "ي")
      .replace("ؤ", "و")
      .replace(Regex("[^\\u0600-\\u06FF0-9a-zA-Z\\s]"), " ")
      .replace(Regex("\\s+"), " ")
      .trim()
  }

  fun findSurahByVoice(spokenText: String): Surah? {
    val norm = normalizeArabicVoice(spokenText)
    
    // فحص رقم السورة المباشر
    val numRegex = Regex("سوره?\\s*(?:رقم)?\\s*(\\d+)")
    val matchNum = numRegex.find(norm)
    if (matchNum != null) {
      val sNum = matchNum.groupValues[1].toIntOrNull()
      if (sNum != null && sNum in 1..114) {
        return QuranRepository.getSurahByNumber(sNum)
      }
    }

    // تنظيف الكلمات المساعدة للتلاوة والفتح
    val clean = norm
      .replace("سوره", "")
      .replace("سورة", "")
      .replace("شغل", "")
      .replace("شغلنا", "")
      .replace("افتح", "")
      .replace("اقرا", "")
      .replace("اقراه", "")
      .replace("اسمع", "")
      .replace("تلاوه", "")
      .replace("تلاوة", "")
      .replace("صوت", "")
      .replace("الشيخ", "")
      .replace("القران", "")
      .replace("القرءان", "")
      .replace("الكريم", "")
      .replace("هات", "")
      .trim()

    val cleanWithoutAl = if (clean.startsWith("ال")) clean.substring(2).trim() else clean

    for (surah in QuranRepository.surahsList) {
      val sName = normalizeArabicVoice(surah.nameArabic)
      val sNameWithoutAl = if (sName.startsWith("ال")) sName.substring(2).trim() else sName

      if (clean == sName || cleanWithoutAl == sNameWithoutAl) {
        return surah
      }
      if (clean.length >= 3 && (sName == clean || sNameWithoutAl == clean)) {
        return surah
      }
      if (cleanWithoutAl.length >= 3 && (sName.contains(cleanWithoutAl) || sNameWithoutAl.contains(cleanWithoutAl))) {
        return surah
      }
    }

    return null
  }

  fun processVoiceInput(spokenText: String): VoiceCommandAction {
    val norm = normalizeArabicVoice(spokenText)

    // 1. آية الكرسي
    if (norm.contains("ايه الكرسي") || norm.contains("اية الكرسي") || norm.contains("كرسي")) {
      val baqarah = QuranRepository.getSurahByNumber(2)
      if (baqarah != null) {
        return VoiceCommandAction.OpenSurah(
          surah = baqarah,
          ayahNumber = 255,
          responseText = "فتحتلك آية الكرسي من سورة البقرة."
        )
      }
    }

    // 2. إيقاف الصوت والتلاوة
    if (norm == "وقف" || norm == "ايقاف" || norm == "اسكت" || norm == "كفايه" || norm.contains("وقف الصوت") || norm.contains("وقف التلاوه") || norm.contains("وقف الاذان")) {
      return VoiceCommandAction.StopAudio("تم إيقاف الصوت بنجاح.")
    }

    // 3. تشغيل سورة معينة بالصوت
    if (norm.contains("شغل") || norm.contains("اسمع") || norm.contains("تلاوه") || (norm.contains("صوت") && !norm.contains("مساعد"))) {
      val matched = findSurahByVoice(spokenText)
      if (matched != null) {
        return VoiceCommandAction.PlaySurah(
          surah = matched,
          responseText = "شغّلتلك سورة ${matched.nameArabic} بصوت الشيخ المختار."
        )
      }
    }

    // 4. فتح سورة معينة للقراءة
    if (norm.contains("افتح") || norm.contains("اقرا") || norm.contains("هات") || norm.contains("قراءه") || norm.contains("سوره")) {
      val matched = findSurahByVoice(spokenText)
      if (matched != null) {
        return VoiceCommandAction.OpenSurah(
          surah = matched,
          ayahNumber = null,
          responseText = "فتحتلك سورة ${matched.nameArabic} للقراءة."
        )
      }
    }

    // 5. مواقيت الصلاة والأذان
    if (norm.contains("مواقيت") || norm.contains("مواعيد الصلاه") || norm.contains("اذان") || norm.contains("الاذان") || norm.contains("صلاه الفجر") || norm.contains("صلاه الظهر") || norm.contains("صلاه العصر") || norm.contains("صلاه المغرب") || norm.contains("صلاه العشاء") || norm.contains("الصلاه القادمه")) {
      return VoiceCommandAction.NavigateTab(
        tabIndex = 1,
        tabName = "مواقيت الصلاة والأذان",
        responseText = "فتحتلك مواقيت الصلاة الدقيقة والأذان الشريف حسب موقعك الحالي."
      )
    }

    // 6. القبلة والكعبة المشرفة
    if (norm.contains("قبله") || norm.contains("كعبه") || norm.contains("اتجاه القبله") || norm.contains("بوصله") || norm.contains("اصلي فين")) {
      return VoiceCommandAction.NavigateTab(
        tabIndex = 2,
        tabName = "القبلة المشرفة",
        responseText = "فتحتلك بوصلة القبلة المشرفة، وجّه الهاتف باتجاه الكعبة الشريفة."
      )
    }

    // 7. التلاوات وصوت القراء
    if (norm.contains("تلاوات") || norm.contains("قراء") || norm.contains("صوت الشيخ") || norm.contains("الراديو") || norm.contains("استماع")) {
      return VoiceCommandAction.NavigateTab(
        tabIndex = 3,
        tabName = "التلاوات الصوتية",
        responseText = "فتحتلك قسم التلاوات لكبار قرّاء العالم الإسلامي."
      )
    }

    // 8. الأذكار والسبحة وحصن المسلم
    if (norm.contains("اذكار") || norm.contains("سبحه") || norm.contains("تسبيح") || norm.contains("استغفار") || norm.contains("حصن المسلم") || norm.contains("ادعيه") || norm.contains("دعاء") || norm.contains("احاديث") || norm.contains("سنن") || norm.contains("قصص")) {
      return VoiceCommandAction.NavigateTab(
        tabIndex = 4,
        tabName = "الأذكار والسبحة",
        responseText = "فتحتلك حصن المسلم والأذكار والسبحة الإلكترونية والأحاديث الشريفة."
      )
    }

    // 9. الرجوع لفهرس المصحف
    if (norm.contains("المصحف") || norm.contains("السور") || norm.contains("الفهرس") || norm.contains("القران")) {
      return VoiceCommandAction.NavigateTab(
        tabIndex = 0,
        tabName = "المصحف الشريف",
        responseText = "رجعتك لفهرس القرآن الكريم كاملاً."
      )
    }

    // 10. إحالة السؤال الديني أو الفقهي للمساعد الإسلامي الموثوق
    return VoiceCommandAction.AskAssistant(spokenText)
  }
}
