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
    val Background = Color(0xFF0D0F12)
    val Surface = Color(0xFF15181E)
    val SurfaceElevated = Color(0xFF1C2028)
    val Border = Color(0xFF262B35)
    val Primary = Color(0xFF2563EB)
    val PrimarySoft = Color(0xFF172554)
    val PrimaryText = Color(0xFF60A5FA)
    val Emerald = Color(0xFF10B981)
    val EmeraldSoft = Color(0xFF064E3B)
    val Amber = Color(0xFFF59E0B)
    val AmberSoft = Color(0xFF451A03)
    val TextPrimary = Color(0xFFF4F4F5)
    val TextSecondary = Color(0xFFA1A1AA)
    val TextMuted = Color(0xFF71717A)
}

private val PxDarkColorScheme = darkColorScheme(
    primary = PxColors.Primary,
    onPrimary = Color.White,
    secondary = PxColors.Emerald,
    onSecondary = PxColors.Background,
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
        fontSize = 22.sp,
        lineHeight = 28.sp,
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
