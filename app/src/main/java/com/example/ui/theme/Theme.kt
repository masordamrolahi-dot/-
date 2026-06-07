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
    primary = MedicalCyan, // Clean premium Indigo-600
    secondary = SimorghGold,
    tertiary = TextGrey,
    background = MedicalNavy, // Slate-50 background
    surface = MedicalSurface, // Pure white cards
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Slate900, // Rich dark slate-900 text on background
    onSurface = Slate900 // Rich dark slate-900 text on cards
  )

private val LightColorScheme = DarkColorScheme

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme for luxury medical feels
  dynamicColor: Boolean = false, // Preserve our custom curated therapeutic hues
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
