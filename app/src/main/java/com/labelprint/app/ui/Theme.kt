package com.labelprint.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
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
import kotlin.random.Random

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
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp,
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
        fontSize = 18.sp,
        lineHeight = 24.sp,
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

val DockShape = RoundedCornerShape(24.dp)
val CardShape = RoundedCornerShape(32.dp)
val GroupOuter = 32.dp
val GroupInner = 8.dp
val GroupGap = 4.dp

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = CardShape,
)

private val seedHue = Random.nextInt(360).toFloat()

internal fun labelprintColorScheme(seedHue: Float, dark: Boolean): ColorScheme {
    val hue = ((seedHue % 360f) + 360f) % 360f
    val tertiaryHue = (hue + 56f) % 360f
    fun tone(h: Float, saturation: Float, lightness: Float): Color =
        Color.hsl(h, saturation, lightness)

    return if (dark) {
        darkColorScheme(
            primary = tone(hue, 0.65f, 0.72f),
            onPrimary = tone(hue, 0.45f, 0.18f),
            primaryContainer = tone(hue, 0.55f, 0.28f),
            onPrimaryContainer = tone(hue, 0.55f, 0.92f),
            secondary = tone(hue, 0.28f, 0.78f),
            onSecondary = tone(hue, 0.25f, 0.20f),
            secondaryContainer = tone(hue, 0.26f, 0.26f),
            onSecondaryContainer = tone(hue, 0.24f, 0.88f),
            tertiary = tone(tertiaryHue, 0.60f, 0.76f),
            onTertiary = tone(tertiaryHue, 0.45f, 0.18f),
            tertiaryContainer = tone(tertiaryHue, 0.50f, 0.28f),
            onTertiaryContainer = tone(tertiaryHue, 0.50f, 0.92f),
            error = Color(0xFFF97758),
            onError = Color(0xFF450900),
            errorContainer = Color(0xFF85230A),
            onErrorContainer = Color(0xFFFF9B82),
            background = tone(hue, 0.28f, 0.055f),
            onBackground = tone(hue, 0.14f, 0.90f),
            surface = tone(hue, 0.28f, 0.055f),
            onSurface = tone(hue, 0.14f, 0.90f),
            surfaceVariant = tone(hue, 0.20f, 0.16f),
            onSurfaceVariant = tone(hue, 0.14f, 0.76f),
            surfaceDim = tone(hue, 0.28f, 0.055f),
            surfaceBright = tone(hue, 0.22f, 0.20f),
            surfaceContainerLowest = tone(hue, 0.30f, 0.02f),
            surfaceContainerLow = tone(hue, 0.28f, 0.07f),
            surfaceContainer = tone(hue, 0.25f, 0.10f),
            surfaceContainerHigh = tone(hue, 0.22f, 0.13f),
            surfaceContainerHighest = tone(hue, 0.20f, 0.16f),
            outline = tone(hue, 0.14f, 0.58f),
            outlineVariant = tone(hue, 0.16f, 0.28f),
            inverseSurface = tone(hue, 0.12f, 0.92f),
            inverseOnSurface = tone(hue, 0.12f, 0.30f),
            inversePrimary = tone(hue, 0.55f, 0.40f),
            scrim = Color.Black,
        )
    } else {
        lightColorScheme(
            primary = tone(hue, 0.53f, 0.30f),
            onPrimary = tone(hue, 0.65f, 0.98f),
            primaryContainer = tone(hue, 0.78f, 0.82f),
            onPrimaryContainer = tone(hue, 0.65f, 0.10f),
            secondary = tone(hue, 0.35f, 0.34f),
            onSecondary = tone(hue, 0.35f, 0.98f),
            secondaryContainer = tone(hue, 0.33f, 0.85f),
            onSecondaryContainer = tone(hue, 0.55f, 0.12f),
            tertiary = tone(tertiaryHue, 0.55f, 0.30f),
            onTertiary = tone(tertiaryHue, 0.60f, 0.98f),
            tertiaryContainer = tone(tertiaryHue, 0.66f, 0.91f),
            onTertiaryContainer = tone(tertiaryHue, 0.50f, 0.18f),
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = tone(hue, 0.43f, 0.973f),
            onBackground = tone(hue, 0.14f, 0.104f),
            surface = tone(hue, 0.43f, 0.973f),
            onSurface = tone(hue, 0.14f, 0.104f),
            surfaceVariant = tone(hue, 0.22f, 0.88f),
            onSurfaceVariant = tone(hue, 0.10f, 0.31f),
            surfaceDim = tone(hue, 0.25f, 0.87f),
            surfaceBright = tone(hue, 0.43f, 0.973f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = tone(hue, 0.30f, 0.96f),
            surfaceContainer = tone(hue, 0.22f, 0.929f),
            surfaceContainerHigh = tone(hue, 0.19f, 0.908f),
            surfaceContainerHighest = tone(hue, 0.19f, 0.855f),
            outline = tone(hue, 0.14f, 0.45f),
            outlineVariant = tone(hue, 0.18f, 0.78f),
            inverseSurface = tone(hue, 0.16f, 0.20f),
            inverseOnSurface = tone(hue, 0.12f, 0.92f),
            inversePrimary = tone(hue, 0.55f, 0.80f),
            scrim = Color.Black,
        )
    }
}

@Composable
fun LabelprintTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = labelprintColorScheme(seedHue, darkTheme),
        motionScheme = MotionScheme.expressive(),
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
