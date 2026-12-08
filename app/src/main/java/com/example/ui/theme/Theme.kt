package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val HaierDarkColorScheme =
  darkColorScheme(
    primary = PrimaryButtonBackground,
    onPrimary = ButtonTextMint,
    primaryContainer = ButtonBackground,
    onPrimaryContainer = GreenBright,
    secondary = HeadingBlue,
    onSecondary = AppBackground,
    tertiary = SavedDateOrange,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = CardBackground,
    onSurface = TextPrimary,
    surfaceVariant = ButtonBackground,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    error = PureRed,
    onError = ButtonTextMint,
  )

@Composable
fun HaierSalaryTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = HaierDarkColorScheme,
    typography = Typography,
    content = content,
  )
}
