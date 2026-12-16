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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFFF9F1C),
    onPrimary = Color(0xFF1A1100),
    primaryContainer = Color(0xFF3A2A08),
    onPrimaryContainer = Color(0xFFFFD9A0),
    background = Color(0xFF0E0F11),
    onBackground = Color(0xFFECEEF1),
    surface = Color(0xFF16181B),
    onSurface = Color(0xFFECEEF1),
    surfaceVariant = Color(0xFF1E2125),
    onSurfaceVariant = Color(0xFF9AA0A8),
    surfaceContainerLow = Color(0xFF16181B),
    surfaceContainer = Color(0xFF1E2125),
    surfaceContainerHigh = Color(0xFF1E2125),
    outline = Color(0xFF2C3036),
    outlineVariant = Color(0xFF2C3036),
    error = Color(0xFFFF5C5C),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFFC96A00),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE2BF),
    onPrimaryContainer = Color(0xFF3A1F00),
    background = Color(0xFFF7F5F0),
    onBackground = Color(0xFF16140F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF16140F),
    surfaceVariant = Color(0xFFF0EDE6),
    onSurfaceVariant = Color(0xFF6B665A),
    surfaceContainerLow = Color(0xFFF7F5F0),
    surfaceContainer = Color(0xFFF0EDE6),
    surfaceContainerHigh = Color(0xFFF0EDE6),
    outline = Color(0xFFD9D4C7),
    outlineVariant = Color(0xFFD9D4C7),
    error = Color(0xFFC62828),
)

private val LabelTypography = Typography().copy(
    headlineLarge = TextStyle(
        fontSize = 44.sp,
        lineHeight = 48.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-1).sp,
        fontFeatureSettings = "tnum",
    ),
    titleLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleSmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.2.sp,
    ),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

private val LabelShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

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
