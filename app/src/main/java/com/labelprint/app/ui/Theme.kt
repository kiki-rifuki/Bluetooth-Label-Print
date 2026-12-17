package com.labelprint.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.labelprint.app.R

private val InstrumentSans = FontFamily(
    Font(R.font.instrument_sans_semibold, FontWeight.SemiBold),
)

private val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
)

private val SourceCodePro = FontFamily(
    Font(R.font.source_code_pro_medium, FontWeight.Medium),
)

val MonoTextStyle = TextStyle(
    fontFamily = SourceCodePro,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    fontFeatureSettings = "tnum",
)

val TabularTextStyle = TextStyle(fontFeatureSettings = "tnum")

private val AppTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = InstrumentSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = InstrumentSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = InstrumentSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = InstrumentSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = InstrumentSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.25.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
    ),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val MatchaColors = darkColorScheme(
    primary = Color(0xFFB0CFA5),
    onPrimary = Color(0xFF2C4727),
    primaryContainer = Color(0xFF3E5937),
    onPrimaryContainer = Color(0xFFCCECC0),
    secondary = Color(0xFFBBCCB2),
    onSecondary = Color(0xFF364431),
    secondaryContainer = Color(0xFF313F2D),
    onSecondaryContainer = Color(0xFFB3C4AB),
    tertiary = Color(0xFFFFFDB8),
    onTertiary = Color(0xFF62622C),
    tertiaryContainer = Color(0xFFF0EFAB),
    onTertiaryContainer = Color(0xFF595924),
    error = Color(0xFFF97758),
    onError = Color(0xFF450900),
    errorContainer = Color(0xFF85230A),
    onErrorContainer = Color(0xFFFF9B82),
    background = Color(0xFF0C0F0B),
    onBackground = Color(0xFFE1E8DA),
    surface = Color(0xFF0C0F0B),
    onSurface = Color(0xFFE1E8DA),
    surfaceVariant = Color(0xFF21271F),
    onSurfaceVariant = Color(0xFFA6ADA1),
    surfaceDim = Color(0xFF0C0F0B),
    surfaceBright = Color(0xFF282E25),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF10140F),
    surfaceContainer = Color(0xFF161B14),
    surfaceContainerHigh = Color(0xFF1C211A),
    surfaceContainerHighest = Color(0xFF21271F),
    outline = Color(0xFF71776C),
    outlineVariant = Color(0xFF434A40),
    inverseSurface = Color(0xFFF8FAF2),
    inverseOnSurface = Color(0xFF535650),
    inversePrimary = Color(0xFF4A6643),
    scrim = Color(0xFF000000),
)

@Composable
fun LabelprintTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MatchaColors,
        motionScheme = MotionScheme.expressive(),
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
