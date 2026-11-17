package com.osvaldo.questlife.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Indigo900 = Color(0xFF12102B)
val Indigo800 = Color(0xFF1B1840)
val Indigo700 = Color(0xFF2A2660)
val Gold = Color(0xFFE6B54A)
val GoldDark = Color(0xFF8A6500)
val Parchment = Color(0xFFF6EBD0)
val ParchmentDim = Color(0xFFE9D9AE)
val HpRed = Color(0xFFD64545)
val XpGreen = Color(0xFF4CAF7A)
val Amber = Color(0xFFF2A93B)
val OkGreen = Color(0xFF3FAE5F)

private val DarkScheme = darkColorScheme(
    primary = Gold, onPrimary = Indigo900,
    primaryContainer = Indigo700, onPrimaryContainer = Parchment,
    secondary = Color(0xFF9C8CFF), onSecondary = Indigo900,
    secondaryContainer = Indigo700, onSecondaryContainer = Parchment,
    tertiary = HpRed, background = Indigo900, onBackground = Parchment,
    surface = Indigo800, onSurface = Parchment,
    surfaceVariant = Indigo700, onSurfaceVariant = ParchmentDim,
    error = HpRed, outline = Color(0xFF6B64A8),
)

private val LightScheme = lightColorScheme(
    primary = GoldDark, onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE9A8), onPrimaryContainer = Color(0xFF3A2A00),
    secondary = Color(0xFF3F3A8C), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2DFFF), onSecondaryContainer = Indigo900,
    tertiary = HpRed, background = Parchment, onBackground = Indigo900,
    surface = Color(0xFFFFF7E3), onSurface = Indigo900,
    surfaceVariant = ParchmentDim, onSurfaceVariant = Color(0xFF4A4468),
    error = Color(0xFFB3261E), outline = Color(0xFF8B7F5E),
)

private val Display = FontFamily.Serif
val QuestTypography = Typography(
    headlineMedium = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 28.sp),
    titleLarge = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, letterSpacing = 0.5.sp),
)

@Composable
fun QuestLifeTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        typography = QuestTypography,
        content = content,
    )
}
