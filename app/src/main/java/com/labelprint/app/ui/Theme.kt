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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.labelprint.app.R

private val Jakarta = FontFamily(
    Font(R.font.plus_jakarta_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_bold, FontWeight.Bold),
)

private val BaseTypography = Typography()

private fun TextStyle.jakarta() = copy(fontFamily = Jakarta)

private val AppTypography = Typography(
    displayLarge = BaseTypography.displayLarge.jakarta(),
    displayMedium = BaseTypography.displayMedium.jakarta(),
    displaySmall = BaseTypography.displaySmall.jakarta(),
    headlineLarge = BaseTypography.headlineLarge.jakarta(),
    headlineMedium = BaseTypography.headlineMedium.jakarta(),
    headlineSmall = BaseTypography.headlineSmall.jakarta().copy(fontWeight = FontWeight.Bold),
    titleLarge = BaseTypography.titleLarge.jakarta(),
    titleMedium = BaseTypography.titleMedium.jakarta().copy(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
    ),
    titleSmall = BaseTypography.titleSmall.jakarta().copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = BaseTypography.bodyLarge.jakarta().copy(fontWeight = FontWeight.Normal),
    bodyMedium = BaseTypography.bodyMedium.jakarta().copy(fontWeight = FontWeight.Normal),
    bodySmall = BaseTypography.bodySmall.jakarta().copy(fontWeight = FontWeight.Normal),
    labelLarge = BaseTypography.labelLarge.jakarta().copy(
        fontSize = 16.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    labelMedium = BaseTypography.labelMedium.jakarta().copy(fontWeight = FontWeight.SemiBold),
    labelSmall = BaseTypography.labelSmall.jakarta().copy(fontWeight = FontWeight.SemiBold),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF7A5245),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF6DCC6),
    onPrimaryContainer = Color(0xFF2E160C),
    secondary = Color(0xFF7A5245),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF6DCC6),
    onSecondaryContainer = Color(0xFF2E160C),
    background = Color(0xFFFFF8F2),
    onBackground = Color(0xFF231915),
    surface = Color(0xFFFFF8F2),
    onSurface = Color(0xFF231915),
    surfaceVariant = Color(0xFFF3E2CA),
    onSurfaceVariant = Color(0xFF5A463D),
    surfaceContainerLowest = Color(0xFFFFF8F2),
    surfaceContainerLow = Color(0xFFFBEDD8),
    surfaceContainer = Color(0xFFFBEDD8),
    surfaceContainerHigh = Color(0xFFF3E2CA),
    surfaceContainerHighest = Color(0xFFF3E2CA),
    outline = Color(0xFF5A463D),
    outlineVariant = Color(0xFFF3E2CA),
    error = Color(0xFFB3261E),
    inverseSurface = Color(0xFF231915),
    inverseOnSurface = Color(0xFFFFF8F2),
    inversePrimary = Color(0xFFF6DCC6),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE8B996),
    onPrimary = Color(0xFF3F2418),
    primaryContainer = Color(0xFF5E3C2F),
    onPrimaryContainer = Color(0xFFFFE3D1),
    secondary = Color(0xFFE8B996),
    onSecondary = Color(0xFF3F2418),
    secondaryContainer = Color(0xFF5E3C2F),
    onSecondaryContainer = Color(0xFFFFE3D1),
    background = Color(0xFF181210),
    onBackground = Color(0xFFF1DFD7),
    surface = Color(0xFF181210),
    onSurface = Color(0xFFF1DFD7),
    surfaceVariant = Color(0xFF322722),
    onSurfaceVariant = Color(0xFFD6C2B8),
    surfaceContainerLowest = Color(0xFF181210),
    surfaceContainerLow = Color(0xFF261D19),
    surfaceContainer = Color(0xFF261D19),
    surfaceContainerHigh = Color(0xFF322722),
    surfaceContainerHighest = Color(0xFF322722),
    outline = Color(0xFFD6C2B8),
    outlineVariant = Color(0xFF322722),
    error = Color(0xFFFFB4AB),
    inverseSurface = Color(0xFFF1DFD7),
    inverseOnSurface = Color(0xFF231915),
    inversePrimary = Color(0xFF7A5245),
)

@Composable
fun LabelprintTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
