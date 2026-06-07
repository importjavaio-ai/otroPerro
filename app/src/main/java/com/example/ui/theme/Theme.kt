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
    primary = AmberPrimaryDark,
    secondary = TerracottaSecondaryDark,
    tertiary = DeepTealAccentDark,
    background = ChocolateBackgroundDark,
    surface = CocoaSurfaceDark,
    onPrimary = Color(0xFF161311),
    onSecondary = Color(0xFF161311),
    onBackground = Color(0xFFFDF9F4),
    onSurface = Color(0xFFFDF9F4)
)

private val LightColorScheme = lightColorScheme(
    primary = AmberPrimary,
    secondary = TerracottaSecondary,
    tertiary = DeepTealAccent,
    background = SoftCreamBackground,
    surface = CocoaSurface,
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFFFFFFFF),
    onBackground = Color(0xFF2E1A05),
    onSurface = Color(0xFF3B250B)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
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
