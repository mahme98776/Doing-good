package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString

object TajweedColorizer {

  // Distinct, accessible Tajweed colors
  val COLOR_MADD = Color(0xFFD32F2F)      // أحمر: أحكام المدود
  val COLOR_GHUNNAH = Color(0xFF2E7D32)   // أخضر: الغنة والإخفاء والإقلاب
  val COLOR_QALQALAH = Color(0xFF1565C0)  // أزرق: حروف القلقلة (قطب جد)
  val COLOR_SILENT = Color(0xFF78909C)    // رمادي: الحروف التي لا تلفظ (همزة الوصل)

  private val QALQALAH_CHARS = setOf('ق', 'ط', 'ب', 'ج', 'د')
  private val IKHFAA_CHARS = setOf('ت', 'ث', 'ج', 'د', 'ذ', 'ز', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ف', 'ق', 'ك')
  private val IDGHAM_GHUNNAH_CHARS = setOf('ي', 'ن', 'م', 'و')
  private val TANWEEN_CHARS = setOf('\u064B', '\u064C', '\u064D') // ً ٌ ٍ
  private val SUKOON_CHARS = setOf('\u0652', '\u06DF', '\u06E1') // ْ ۟ ۡ
  private val MADDAH_MARKS = setOf('\u0653', '\u06E4') // ٓ ۤ

  fun colorizeAyah(
    text: String,
    defaultColor: Color,
    isTajweedEnabled: Boolean = true
  ): AnnotatedString {
    if (!isTajweedEnabled) {
      return AnnotatedString(text, SpanStyle(color = defaultColor))
    }

    return buildAnnotatedString {
      append(text)
      addStyle(SpanStyle(color = defaultColor), 0, text.length)

      val len = text.length
      var i = 0

      while (i < len) {
        val ch = text[i]

        // 1. Hamzat Wasl (همزة الوصل) -> Gray
        if (ch == '\u0671' || ch == 'ٱ') {
          addStyle(SpanStyle(color = COLOR_SILENT), i, i + 1)
          i++
          continue
        }

        // 2. Madd (المدود) -> Red
        // Alif with Maddah (آ)
        if (ch == 'آ' || ch == '\u0622') {
          addStyle(SpanStyle(color = COLOR_MADD), i, i + 1)
          i++
          continue
        }

        // Maddah mark over letter
        if (MADDAH_MARKS.contains(ch)) {
          // Color current mark and previous base letter
          val start = (i - 1).coerceAtLeast(0)
          addStyle(SpanStyle(color = COLOR_MADD), start, i + 1)
          i++
          continue
        }

        // 3. Shaddah with Noon or Meem (نّ أو مّ) -> Ghunnah Green
        if (ch == 'ن' || ch == 'م') {
          val next = if (i + 1 < len) text[i + 1] else ' '
          val nextNext = if (i + 2 < len) text[i + 2] else ' '
          if (next == '\u0651' || nextNext == '\u0651') { // ّ
            val endIdx = if (nextNext == '\u0651') i + 3 else i + 2
            addStyle(SpanStyle(color = COLOR_GHUNNAH), i, endIdx.coerceAtMost(len))
            i = endIdx
            continue
          }
        }

        // 4. Iqlab (ميم الإقلاب الصغيرة ۭ أو ۢ) -> Ghunnah Green
        if (ch == '\u06E2' || ch == '\u06ED') {
          val start = (i - 1).coerceAtLeast(0)
          addStyle(SpanStyle(color = COLOR_GHUNNAH), start, i + 1)
          i++
          continue
        }

        // 5. Qalqalah (ق، ط، ب، ج، د ساكنة أو عند الوقف) -> Blue
        if (QALQALAH_CHARS.contains(ch)) {
          var isQalqalah = false
          var checkIdx = i + 1
          while (checkIdx < len && (text[checkIdx] in '\u064B'..'\u065F' || text[checkIdx] in '\u0670'..'\u06ED')) {
            if (SUKOON_CHARS.contains(text[checkIdx])) {
              isQalqalah = true
              break
            }
            checkIdx++
          }

          // If at the end of word or before space/punctuation
          if (!isQalqalah) {
            val nextNonDiacritic = text.substring(i + 1).firstOrNull { it !in '\u064B'..'\u065F' }
            if (nextNonDiacritic == null || nextNonDiacritic == ' ' || nextNonDiacritic in "،.؛:۝۞") {
              isQalqalah = true
            }
          }

          if (isQalqalah) {
            val endIdx = (checkIdx + 1).coerceAtMost(len)
            addStyle(SpanStyle(color = COLOR_QALQALAH), i, endIdx)
            i = endIdx
            continue
          }
        }

        // 6. Ikhfaa or Idgham with Ghunnah after Noon Sakinah or Tanween
        if (ch == 'ن' || TANWEEN_CHARS.contains(ch)) {
          // Look ahead to the next non-diacritic letter
          var lookAhead = i + 1
          while (lookAhead < len && (text[lookAhead] in '\u064B'..'\u065F' || text[lookAhead] == ' ')) {
            lookAhead++
          }
          if (lookAhead < len) {
            val targetChar = text[lookAhead]
            if (IKHFAA_CHARS.contains(targetChar) || IDGHAM_GHUNNAH_CHARS.contains(targetChar)) {
              addStyle(SpanStyle(color = COLOR_GHUNNAH), i, (lookAhead + 1).coerceAtMost(len))
            }
          }
        }

        i++
      }
    }
  }
}
