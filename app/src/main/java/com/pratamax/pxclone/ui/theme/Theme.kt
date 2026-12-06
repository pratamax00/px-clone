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
    val Background = Color(0xFF0B0E14)
    val Surface = Color(0xFF121722)
    val SurfaceElevated = Color(0xFF1A2233)
    val Border = Color(0xFF253047)
    val Primary = Color(0xFF6366F1)
    val Secondary = Color(0xFF22D3EE)
    val Success = Color(0xFF34D399)
    val Warning = Color(0xFFFBBF24)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

private val PxDarkColorScheme = darkColorScheme(
    primary = PxColors.Primary,
    onPrimary = Color.White,
    secondary = PxColors.Secondary,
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
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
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
