package com.osvaldo.questlife.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object E4Colors {
    val navy = Color(0xFF0B2A5B)
    val navyDeep = Color(0xFF0F3268)
    val ink = Color(0xFF1F2D3D)
    val slate = Color(0xFF5B6B7C)
    val blue = Color(0xFF0079BF)
    val amber = Color(0xFFF5A623)
    val paleBlue = Color(0xFFEAF2FB)
    val lightBlue = Color(0xFFCADCFC)
    val success = Color(0xFF2E8B57)
    val danger = Color(0xFFC0392B)
}

private val DarkBackground = Color(0xFF08182F)
private val DarkCard = Color(0xFF123866)
private val DarkBlue = Color(0xFF4DA8E0)

private val DarkColors = darkColorScheme(
    primary = E4Colors.lightBlue, onPrimary = E4Colors.navy,
    primaryContainer = E4Colors.navyDeep, onPrimaryContainer = E4Colors.lightBlue,
    secondary = DarkBlue, onSecondary = DarkBackground,
    secondaryContainer = E4Colors.amber, onSecondaryContainer = E4Colors.navy,
    tertiary = E4Colors.amber, onTertiary = E4Colors.navy,
    tertiaryContainer = E4Colors.amber, onTertiaryContainer = E4Colors.navy,
    background = DarkBackground, onBackground = E4Colors.paleBlue,
    surface = E4Colors.navy, onSurface = E4Colors.paleBlue,
    surfaceVariant = DarkCard, onSurfaceVariant = E4Colors.lightBlue,
    surfaceDim = DarkBackground, surfaceBright = DarkCard,
    surfaceContainerLowest = DarkBackground, surfaceContainerLow = E4Colors.navy,
    surfaceContainer = E4Colors.navyDeep, surfaceContainerHigh = DarkCard,
    surfaceContainerHighest = DarkCard,
    outline = Color(0xFF91A7C4), outlineVariant = Color(0xFF426289),
    error = Color(0xFFFFB4A8), onError = Color(0xFF590E08),
    errorContainer = Color(0xFF80271D), onErrorContainer = Color(0xFFFFDAD4),
    inverseSurface = E4Colors.paleBlue, inverseOnSurface = E4Colors.ink,
    inversePrimary = E4Colors.navy, surfaceTint = DarkBlue,
)

private val LightColors = lightColorScheme(
    primary = E4Colors.navy, onPrimary = Color.White,
    primaryContainer = E4Colors.paleBlue, onPrimaryContainer = E4Colors.navy,
    secondary = E4Colors.blue, onSecondary = Color.White,
    secondaryContainer = E4Colors.amber, onSecondaryContainer = E4Colors.navy,
    tertiary = E4Colors.amber, onTertiary = E4Colors.navy,
    tertiaryContainer = E4Colors.amber, onTertiaryContainer = E4Colors.navy,
    background = Color.White, onBackground = E4Colors.ink,
    surface = Color.White, onSurface = E4Colors.ink,
    surfaceVariant = E4Colors.paleBlue, onSurfaceVariant = E4Colors.slate,
    surfaceDim = E4Colors.paleBlue, surfaceBright = Color.White,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF5F9FE),
    surfaceContainer = E4Colors.paleBlue, surfaceContainerHigh = Color(0xFFE0ECFA),
    surfaceContainerHighest = Color(0xFFD7E5F8),
    outline = E4Colors.slate, outlineVariant = E4Colors.lightBlue,
    error = E4Colors.danger, onError = Color.White,
    errorContainer = Color(0xFFFADAD4), onErrorContainer = Color(0xFF77251C),
    inverseSurface = E4Colors.ink, inverseOnSurface = E4Colors.paleBlue,
    inversePrimary = E4Colors.lightBlue, surfaceTint = E4Colors.navy,
)

private val SerifBold = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
private val Sans = TextStyle(fontFamily = FontFamily.SansSerif)
private val Label = Sans.copy(fontWeight = FontWeight.Bold)

private val E4Typography = Typography(
    displayLarge = SerifBold.copy(fontSize = 57.sp, lineHeight = 64.sp),
    displayMedium = SerifBold.copy(fontSize = 45.sp, lineHeight = 52.sp),
    displaySmall = SerifBold.copy(fontSize = 40.sp, lineHeight = 46.sp),
    headlineLarge = SerifBold.copy(fontSize = 34.sp, lineHeight = 40.sp),
    headlineMedium = SerifBold.copy(fontSize = 32.sp, lineHeight = 38.sp),
    headlineSmall = SerifBold.copy(fontSize = 28.sp, lineHeight = 34.sp),
    titleLarge = SerifBold.copy(fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = SerifBold.copy(fontSize = 18.sp, lineHeight = 24.sp),
    titleSmall = SerifBold.copy(fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = Sans.copy(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = Sans.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = Sans.copy(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = Label.copy(fontSize = 16.sp, lineHeight = 22.sp),
    labelMedium = Label.copy(fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = Label.copy(fontSize = 11.sp, lineHeight = 16.sp),
)

private val E4Shapes = Shapes(
    extraSmall = RoundedCornerShape(5.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun QuestLifeTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = E4Typography,
        shapes = E4Shapes,
        content = content,
    )
}
