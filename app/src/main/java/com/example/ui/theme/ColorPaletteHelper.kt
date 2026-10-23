package com.example.ui.theme

data class AppColorTheme(
  val id: Int,
  val title: String,
  val subtitle: String,
  val bgHex: Long,
  val cardHex: Long,
  val textHex: Long,
  val swatchColor: Long,
  val isDark: Boolean
)

data class CustomThemeColors(
  val bgHex: Long = 0xFFFAF7EE,
  val cardHex: Long = 0xFFFFFFFF,
  val textHex: Long = 0xFF122818,
  val themeIndex: Int = 0,
  val isDarkBg: Boolean = false,
  val isCustom: Boolean = false,
  val isTajweedEnabled: Boolean = true
) {
  val bgRed: Int get() = ((bgHex shr 16) and 0xFF).toInt()
  val bgGreen: Int get() = ((bgHex shr 8) and 0xFF).toInt()
  val bgBlue: Int get() = (bgHex and 0xFF).toInt()

  val textRed: Int get() = ((textHex shr 16) and 0xFF).toInt()
  val textGreen: Int get() = ((textHex shr 8) and 0xFF).toInt()
  val textBlue: Int get() = (textHex and 0xFF).toInt()

  companion object {
    fun rgbToHex(r: Int, g: Int, b: Int): Long {
      val cr = r.coerceIn(0, 255).toLong()
      val cg = g.coerceIn(0, 255).toLong()
      val cb = b.coerceIn(0, 255).toLong()
      return 0xFF000000L or (cr shl 16) or (cg shl 8) or cb
    }
  }
}

object QuranColorPalette {
  val ALL_THEMES = listOf(
    AppColorTheme(
      id = 0,
      title = "ورق المصحف الأصيل",
      subtitle = "عاجي دافئ كلاسيكي مريح جداً للعين",
      bgHex = 0xFFFAF7EE,
      cardHex = 0xFFFFFFFF,
      textHex = 0xFF122818,
      swatchColor = 0xFFE0D8BE,
      isDark = false
    ),
    AppColorTheme(
      id = 1,
      title = "الأخضر الزمردي الملكي",
      subtitle = "أخضر ناصع مريح مستوحى من الروضة الشريفة",
      bgHex = 0xFFE2F5E5,
      cardHex = 0xFFFFFFFF,
      textHex = 0xFF093B14,
      swatchColor = 0xFF43A047,
      isDark = false
    ),
    AppColorTheme(
      id = 2,
      title = "الأزرق السماوي الهادئ",
      subtitle = "سماوي صافٍ يريح الأعصاب أثناء القراءة الطويلة",
      bgHex = 0xFFE1F2FB,
      cardHex = 0xFFFFFFFF,
      textHex = 0xFF0A2E52,
      swatchColor = 0xFF1E88E5,
      isDark = false
    ),
    AppColorTheme(
      id = 3,
      title = "السيبيا والمخطوطات",
      subtitle = "بيج صحراوي دافئ كأوراق المخطوطات الأثرية",
      bgHex = 0xFFF3E7D3,
      cardHex = 0xFFFCF6EE,
      textHex = 0xFF3A1C0B,
      swatchColor = 0xFF8D6E63,
      isDark = false
    ),
    AppColorTheme(
      id = 4,
      title = "الذهبي الشمسي المبهج",
      subtitle = "إشراقة دافئة وحبر عنبري مريح للعين",
      bgHex = 0xFFFFF8E1,
      cardHex = 0xFFFFFFFF,
      textHex = 0xFF3D2504,
      swatchColor = 0xFFFBC02D,
      isDark = false
    ),
    AppColorTheme(
      id = 5,
      title = "الخزامي واللافندر",
      subtitle = "خزامي ناعم مهدئ للأعصاب في الأجواء الهادئة",
      bgHex = 0xFFF2EAF7,
      cardHex = 0xFFFFFFFF,
      textHex = 0xFF331149,
      swatchColor = 0xFF8E24AA,
      isDark = false
    ),
    AppColorTheme(
      id = 6,
      title = "الوضع الليلي الفحمي",
      subtitle = "لقراءة هادئة في الظلام التام دون أي وهج",
      bgHex = 0xFF111417,
      cardHex = 0xFF1E2227,
      textHex = 0xFFF5F6F7,
      swatchColor = 0xFF212121,
      isDark = true
    )
  )

  fun getThemeByIndex(index: Int): AppColorTheme {
    val safeIdx = index.coerceIn(0, ALL_THEMES.size - 1)
    return ALL_THEMES[safeIdx]
  }
}

object ColorPaletteHelper {
  fun getLuminance(colorHex: Long): Double {
    val r = ((colorHex shr 16) and 0xFF) / 255.0
    val g = ((colorHex shr 8) and 0xFF) / 255.0
    val b = (colorHex and 0xFF) / 255.0

    val rLin = if (r <= 0.03928) r / 12.92 else Math.pow((r + 0.055) / 1.055, 2.4)
    val gLin = if (g <= 0.03928) g / 12.92 else Math.pow((g + 0.055) / 1.055, 2.4)
    val bLin = if (b <= 0.03928) b / 12.92 else Math.pow((b + 0.055) / 1.055, 2.4)

    return 0.2126 * rLin + 0.7152 * gLin + 0.0722 * bLin
  }

  fun getContrastRatio(color1: Long, color2: Long): Double {
    val l1 = getLuminance(color1)
    val l2 = getLuminance(color2)
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
  }
}
