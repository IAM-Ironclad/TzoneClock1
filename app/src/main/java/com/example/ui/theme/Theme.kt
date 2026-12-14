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

private val DarkColorScheme =
  darkColorScheme(
    primary = MeridianBlueLight,
    onPrimary = SlateInk,
    primaryContainer = NightSurfaceElevated,
    onPrimaryContainer = NightTextPrimary,
    secondary = MoonSilverText,
    onSecondary = SlateInk,
    background = DeepNightCanvas,
    onBackground = NightTextPrimary,
    surface = NightSurface,
    onSurface = NightTextPrimary,
    surfaceVariant = NightSurfaceElevated,
    onSurfaceVariant = NightTextSecondary,
    outline = Color(0xFF283654),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = MeridianBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = SlateInk,
    secondary = SunGold,
    onSecondary = Color.White,
    background = PaperCanvas,
    onBackground = SlateInk,
    surface = PureSurface,
    onSurface = SlateInk,
    surfaceVariant = Color(0xFFEAEFF7),
    onSurfaceVariant = SlateSecondary,
    outline = SoftBorder,
  )

@Composable
fun MeridianTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Intentional palette kept consistent on legacy versions; dynamic color supported on Android 12+
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = MeridianTypography, content = content)
}
