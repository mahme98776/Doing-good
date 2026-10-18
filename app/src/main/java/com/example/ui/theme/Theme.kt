package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = IslamicGreenLight,
  onPrimary = Color.White,
  primaryContainer = IslamicGreenDark,
  onPrimaryContainer = IslamicGoldLight,
  secondary = IslamicGold,
  onSecondary = Color.Black,
  background = QuranDarkBg,
  surface = QuranDarkSurface,
  onBackground = QuranDarkText,
  onSurface = QuranDarkText
)

private val LightColorScheme = lightColorScheme(
  primary = IslamicGreen,
  onPrimary = Color.White,
  primaryContainer = QuranPageBgLight,
  onPrimaryContainer = IslamicGreenDark,
  secondary = IslamicGold,
  onSecondary = Color.Black,
  background = QuranPageBgLight,
  surface = Color.White,
  onBackground = QuranTextLight,
  onSurface = QuranTextLight
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
