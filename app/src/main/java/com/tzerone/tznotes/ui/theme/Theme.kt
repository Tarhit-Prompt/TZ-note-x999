package com.tzerone.tznotes.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val TZDarkScheme = darkColorScheme(
    primary = TZColors.Accent,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = TZColors.AccentStrong,
    background = TZColors.Bg,
    onBackground = TZColors.Text,
    surface = TZColors.BgElevated,
    onSurface = TZColors.Text,
    surfaceVariant = TZColors.Card,
    onSurfaceVariant = TZColors.TextMuted,
    outline = TZColors.CardBorder,
    error = TZColors.Danger
)

val TZTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        letterSpacing = (-0.2).sp,
        color = TZColors.Text
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 19.5.sp,
        color = TZColors.Text
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 27.sp,
        color = TZColors.Text
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 21.sp,
        color = TZColors.TextMuted
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 11.5.sp,
        letterSpacing = 0.8.sp,
        color = TZColors.TextFaint
    )
)

@Composable
fun TZNotesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TZDarkScheme,
        typography = TZTypography,
        content = content
    )
}
