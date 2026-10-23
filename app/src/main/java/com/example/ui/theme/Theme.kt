package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
  primary = IslamicGreenLight,
  secondary = IslamicGold,
  tertiary = IslamicGoldLight,
  background = Color(0xFF121413),
  surface = Color(0xFF1B1E1C),
  onPrimary = Color.White,
  onSecondary = Color.Black,
  onBackground = Color(0xFFE2E3E1),
  onSurface = Color(0xFFE2E3E1)
)

private val LightColorScheme = lightColorScheme(
  primary = IslamicGreen,
  secondary = IslamicGold,
  tertiary = IslamicGreenDark,
  background = Color(0xFFF9FAF9),
  surface = Color.White,
  onPrimary = Color.White,
  onSecondary = Color.Black,
  onBackground = Color(0xFF1A1C1A),
  onSurface = Color(0xFF1A1C1A)
)

@Composable
fun MyApplicationTheme(
  themeColors: CustomThemeColors? = null,
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit
) {
  val baseScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    darkTheme || (themeColors?.isDarkBg == true) -> DarkColorScheme
    else -> LightColorScheme
  }

  val finalScheme = if (themeColors != null) {
    val bg = Color(themeColors.bgHex)
    val card = Color(themeColors.cardHex)
    val text = Color(themeColors.textHex)
    baseScheme.copy(
      background = bg,
      surface = card,
      surfaceVariant = if (themeColors.isDarkBg) card.copy(alpha = 0.9f) else card,
      onBackground = text,
      onSurface = text,
      onSurfaceVariant = text.copy(alpha = 0.85f)
    )
  } else {
    baseScheme
  }

  MaterialTheme(
    colorScheme = finalScheme,
    typography = Typography,
    content = content
  )
}
