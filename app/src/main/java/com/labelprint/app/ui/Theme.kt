package com.labelprint.app.ui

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

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFFF9F1C),
    onPrimary = Color(0xFF1A1100),
    primaryContainer = Color(0xFFFF9F1C),
    onPrimaryContainer = Color(0xFF1A1100),
    background = Color(0xFF0B0B0C),
    onBackground = Color(0xFFF2F2F0),
    surface = Color(0xFF0B0B0C),
    onSurface = Color(0xFFF2F2F0),
    surfaceVariant = Color(0xFF141416),
    onSurfaceVariant = Color(0xFF8E8E93),
    surfaceContainerLowest = Color(0xFF0B0B0C),
    surfaceContainerLow = Color(0xFF0B0B0C),
    surfaceContainer = Color(0xFF141416),
    surfaceContainerHigh = Color(0xFF141416),
    surfaceContainerHighest = Color(0xFF1A1A1D),
    outline = Color(0xFF26262A),
    outlineVariant = Color(0xFF26262A),
    error = Color(0xFFFF5C5C),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFFC96A00),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC96A00),
    onPrimaryContainer = Color(0xFFFFFFFF),
    background = Color(0xFFF4F2EC),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFF4F2EC),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFEAE7DD),
    onSurfaceVariant = Color(0xFF6B665A),
    surfaceContainerLowest = Color(0xFFF4F2EC),
    surfaceContainerLow = Color(0xFFF4F2EC),
    surfaceContainer = Color(0xFFEAE7DD),
    surfaceContainerHigh = Color(0xFFEAE7DD),
    surfaceContainerHighest = Color(0xFFE2DED2),
    outline = Color(0xFFD8D4C8),
    outlineVariant = Color(0xFFD8D4C8),
    error = Color(0xFFC62828),
)

private val LabelTypography = Typography().copy(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 40.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1).sp,
        fontFeatureSettings = "tnum",
    ),
    titleLarge = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
    ),
    titleMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.sp,
    ),
    bodyLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

private val LabelShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(12.dp),
)

object Tech {
    val Section = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.sp,
    )
    val Data = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
    val Small = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
    val Number = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 40.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1).sp,
        fontFeatureSettings = "tnum",
    )
    val Display = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 64.sp,
        lineHeight = 68.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-2).sp,
        fontFeatureSettings = "tnum",
    )
}

@Composable
fun successColor(): Color = if (isSystemInDarkTheme()) Color(0xFF3DDC84) else Color(0xFF1E8E4E)

@Composable
fun LabelprintTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkScheme else LightScheme,
        typography = LabelTypography,
        shapes = LabelShapes,
        content = content,
    )
}
