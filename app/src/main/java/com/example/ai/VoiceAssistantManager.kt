package com.example.ai

import com.example.data.QuranRepository
import com.example.model.Surah

sealed interface VoiceCommandAction {
  data class PlaySurah(val surah: Surah, val responseText: String) : VoiceCommandAction
  data class OpenSurah(val surah: Surah, val responseText: String) : VoiceCommandAction
  data class NavigateTab(val tabIndex: Int, val tabName: String, val responseText: String) : VoiceCommandAction
  data class AskAssistant(val question: String) : VoiceCommandAction
}

object VoiceAssistantManager {

  fun findSurahByVoice(spokenText: String): Surah? {
    val clean = spokenText.trim()
      .replace("سورة", "")
      .replace("سوره", "")
      .replace("شغل", "")
      .replace("شغلنا", "")
      .replace("افتح", "")
      .replace("اقرا", "")
      .replace("اقرأ", "")
      .replace("اسمع", "")
      .replace("تلاوة", "")
      .replace("تلاوه", "")
      .replace("صوت", "")
      .replace("الشيخ", "")
      .replace("القرآن", "")
      .replace("القران", "")
      .trim()

    val normalizedClean = clean.replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
      .replace("أ", "ا").replace("إ", "ا").replace("آ", "ا").replace("ة", "ه").replace("ى", "ي")

    return QuranRepository.surahsList.find { surah ->
      val sName = surah.nameArabic.replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
        .replace("أ", "ا").replace("إ", "ا").replace("آ", "ا").replace("ة", "ه").replace("ى", "ي")

      val sNameWithoutAl = if (sName.startsWith("ال")) sName.substring(2) else sName
      val queryWithoutAl = if (normalizedClean.startsWith("ال")) normalizedClean.substring(2) else normalizedClean

      sName == normalizedClean ||
          sNameWithoutAl == queryWithoutAl ||
          (normalizedClean.length >= 3 && sName.contains(normalizedClean)) ||
          (queryWithoutAl.length >= 3 && sName.contains(queryWithoutAl))
    }
  }

  fun processVoiceInput(spokenText: String): VoiceCommandAction {
    val q = spokenText.trim().lowercase()

    // 1. Play audio recitations
    if (q.contains("شغل") || q.contains("اسمع") || q.contains("تلاوة") || q.contains("تلاوه") || q.contains("صوت")) {
      val matchedSurah = findSurahByVoice(spokenText)
      if (matchedSurah != null) {
        return VoiceCommandAction.PlaySurah(
          surah = matchedSurah,
          responseText = "شغّلتلك سورة ${matchedSurah.nameArabic} بصوت القارئ المختار."
        )
      }
    }

    // 2. Open Surah reader
    if (q.contains("افتح") || q.contains("اقرا") || q.contains("اقرأ") || q.contains("هات") || q.contains("قراءة") || q.contains("قراءه")) {
      val matchedSurah = findSurahByVoice(spokenText)
      if (matchedSurah != null) {
        return VoiceCommandAction.OpenSurah(
          surah = matchedSurah,
          responseText = "فتحتلك سورة ${matchedSurah.nameArabic} عشان تقراها دلوقتي."
        )
      }
    }

    if (q.contains("سورة") || q.contains("سوره")) {
      val matchedSurah = findSurahByVoice(spokenText)
      if (matchedSurah != null) {
        return VoiceCommandAction.OpenSurah(
          surah = matchedSurah,
          responseText = "فتحتلك سورة ${matchedSurah.nameArabic}."
        )
      }
    }

    // 3. Qibla
    if (q.contains("قبلة") || q.contains("قبله") || q.contains("كعبة") || q.contains("كعبه") || q.contains("اصلي") || q.contains("أصلي")) {
      return VoiceCommandAction.NavigateTab(
        tabIndex = 2,
        tabName = "القبلة",
        responseText = "فتحتلك بوصلة القبلة، وجّه الجهاز في اتجاه السهم عشان تظبط القبلة بالظبط."
      )
    }

    // 4. Azkar and Tasbih
    if (q.contains("اذكار") || q.contains("أذكار") || q.contains("سبحة") || q.contains("سبحه") || q.contains("تسبيح") || q.contains("استغفار")) {
      return VoiceCommandAction.NavigateTab(
        tabIndex = 4,
        tabName = "الأذكار والسبحة",
        responseText = "فتحتلك قسم الأذكار والسبحة الإلكترونية."
      )
    }

    // 5. Quran List tab
    if (q.contains("المصحف") || q.contains("السور") || q.contains("فهرس")) {
      return VoiceCommandAction.NavigateTab(
        tabIndex = 0,
        tabName = "المصحف",
        responseText = "رجعتك لفهرس المصحف الشريف وكل السور الـ ١١٤."
      )
    }

    // 6. Otherwise send to the intelligent Islamic Assistant
    return VoiceCommandAction.AskAssistant(spokenText)
  }
}
