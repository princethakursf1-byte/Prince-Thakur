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
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = BrandDark,
    onPrimaryContainer = Color.White,
    secondary = BrandPrimary,
    onSecondary = Color.White,
    background = BrandDark,
    onBackground = AppBackground,
    surface = BrandDark,
    onSurface = AppBackground,
    surfaceVariant = MutedBrown,
    onSurfaceVariant = AppBackground,
    outline = OutlineBorder,
    outlineVariant = CardBorder,
    error = ErrorBA,
    onError = Color.White,
    errorContainer = ErrorBAContainer,
    onErrorContainer = ErrorBA
  )

private val LightColorScheme =
  lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = SelectionBg,
    onPrimaryContainer = BrandPrimary,
    secondary = BrandDark,
    onSecondary = AppBackground,
    background = AppBackground,
    onBackground = OnBackground,
    surface = Color.White,
    onSurface = OnBackground,
    surfaceVariant = InactiveBadgeBg,
    onSurfaceVariant = MutedBrown,
    outline = OutlineBorder,
    outlineVariant = CardBorder,
    error = ErrorBA,
    onError = Color.White,
    errorContainer = ErrorBAContainer,
    onErrorContainer = ErrorBA
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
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

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
