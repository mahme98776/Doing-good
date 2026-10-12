package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = EmeraldLight,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = EmeraldContainer,
    secondary = IslamicGoldLight,
    onSecondary = androidx.compose.ui.graphics.Color.Black,
    secondaryContainer = IslamicGoldDark,
    onSecondaryContainer = GoldContainer,
    background = DarkNightBg,
    onBackground = TextPrimaryDark,
    surface = DarkNightSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkNightSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = DarkNightBorder
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = IslamicGold,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    background = WarmParchmentBg,
    onBackground = TextPrimaryLight,
    surface = ParchmentSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFF0EBE1),
    onSurfaceVariant = TextSecondaryLight,
    outline = ParchmentBorder
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
