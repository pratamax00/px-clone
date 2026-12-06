package com.pratamax.pxclone.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object PxColors {
    val Background = Color(0xFF000000)
    val Surface = Color(0xFF141414)
    val SurfaceElevated = Color(0xFF1F1F1F)
    val Border = Color(0xFF262626)
    val Primary = Color(0xFFFFFFFF)
    val OnPrimary = Color(0xFF000000)
    val Accent = Color(0xFFFF4D00)
    val RunningGreen = Color(0xFF22C55E)
    val RunningBorder = Color(0xFF1F3D2B)
    val Destructive = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFA3A3A3)
    val TextMuted = Color(0xFF737373)
}

private val PxDarkColorScheme = darkColorScheme(
    primary = PxColors.Primary,
    onPrimary = PxColors.OnPrimary,
    secondary = PxColors.Accent,
    onSecondary = Color.White,
    background = PxColors.Background,
    onBackground = PxColors.TextPrimary,
    surface = PxColors.Surface,
    onSurface = PxColors.TextPrimary,
    surfaceVariant = PxColors.SurfaceElevated,
    onSurfaceVariant = PxColors.TextSecondary,
    outline = PxColors.Border
)

private val PxTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun PxCloneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PxDarkColorScheme,
        typography = PxTypography,
        content = content
    )
}
