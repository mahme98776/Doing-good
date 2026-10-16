package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = EmeraldOnPrimary,
  primaryContainer = EmeraldContainer,
  onPrimaryContainer = EmeraldDark,
  secondary = IslamicGold,
  onSecondary = EmeraldOnPrimary,
  secondaryContainer = GoldContainer,
  onSecondaryContainer = GoldOnContainer,
  tertiary = EmeraldDark,
  background = IslamicBackgroundLight,
  surface = IslamicSurfaceLight,
  surfaceVariant = IslamicSurfaceVariant,
  onSurface = IslamicOnSurface,
  onSurfaceVariant = IslamicOnSurfaceVariant
)

private val DarkColorScheme = darkColorScheme(
  primary = EmeraldPrimary,
  onPrimary = EmeraldOnPrimary,
  primaryContainer = EmeraldDark,
  onPrimaryContainer = EmeraldContainer,
  secondary = IslamicGold,
  onSecondary = EmeraldOnPrimary,
  secondaryContainer = GoldContainer,
  onSecondaryContainer = GoldOnContainer,
  tertiary = IslamicGold,
  background = DarkNightBg,
  surface = DarkNightSurface,
  surfaceVariant = Color(0xFF262A28),
  onSurface = TextPrimaryDark,
  onSurfaceVariant = Color(0xFFA5B2AA)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      window?.let {
        WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = !darkTheme
      }
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

@Composable
fun SmartHelperTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  MyApplicationTheme(darkTheme = darkTheme, content = content)
}
