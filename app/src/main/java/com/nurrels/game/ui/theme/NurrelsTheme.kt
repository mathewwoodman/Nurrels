package com.nurrels.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object NurrelsColors {
    val Background = Color(0xFF0B091A)
    val Surface = Color(0xFF161332)
    val SurfaceElevated = Color(0xFF211C4A)
    val CardBorder = Color(0xFF342C6E)

    val Cyan = Color(0xFF00F5D4)
    val Magenta = Color(0xFFFF3CAC)
    val Gold = Color(0xFFFFD166)
    val Purple = Color(0xFF9B5DE5)
    val Coral = Color(0xFFFF5D73)
    val Lime = Color(0xFF4ADE80)

    val TextPrimary = Color(0xFFF8F9FF)
    val TextSecondary = Color(0xFFB4B1D6)
    val TextMuted = Color(0xFF7B77A3)
}

private val NurrelsDarkScheme = darkColorScheme(
    primary = NurrelsColors.Cyan,
    onPrimary = Color(0xFF071A19),
    secondary = NurrelsColors.Magenta,
    onSecondary = Color.White,
    tertiary = NurrelsColors.Gold,
    background = NurrelsColors.Background,
    onBackground = NurrelsColors.TextPrimary,
    surface = NurrelsColors.Surface,
    onSurface = NurrelsColors.TextPrimary,
    surfaceVariant = NurrelsColors.SurfaceElevated,
    onSurfaceVariant = NurrelsColors.TextSecondary,
    error = NurrelsColors.Coral
)

private val NurrelsTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Black,
        fontSize = 42.sp,
        letterSpacing = (-1.2).sp,
        color = NurrelsColors.TextPrimary
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        letterSpacing = (-0.5).sp,
        color = NurrelsColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = NurrelsColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = NurrelsColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = NurrelsColors.TextSecondary
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 14.sp,
        letterSpacing = 0.8.sp,
        color = NurrelsColors.TextPrimary
    )
)

@Composable
fun NurrelsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NurrelsDarkScheme,
        typography = NurrelsTypography,
        content = content
    )
}
