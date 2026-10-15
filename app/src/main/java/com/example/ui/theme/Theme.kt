package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = KidPrimary,
    onPrimary = KidOnPrimary,
    primaryContainer = KidPrimaryContainer,
    onPrimaryContainer = KidOnPrimaryContainer,
    secondary = KidSecondary,
    onSecondary = KidOnSecondary,
    secondaryContainer = KidSecondaryContainer,
    onSecondaryContainer = KidOnSecondaryContainer,
    tertiary = KidTertiary,
    onTertiary = KidOnTertiary,
    tertiaryContainer = KidTertiaryContainer,
    onTertiaryContainer = KidOnTertiaryContainer,
    background = KidBackground,
    surface = KidSurface,
    surfaceVariant = KidSurfaceVariant,
    onSurface = KidOnSurface,
    onSurfaceVariant = KidOnSurfaceVariant
)

@Composable
fun SmartHelperTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
