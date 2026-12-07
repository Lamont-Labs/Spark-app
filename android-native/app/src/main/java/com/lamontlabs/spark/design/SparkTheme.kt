package com.lamontlabs.spark.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import com.lamontlabs.spark.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Legacy palette aliases are retained until all existing screens are migrated.
object SparkPalette {
    val Void = Color(0xFF1D1821)
    val Midnight = Color(0xFF241C27)
    val NightCard = Color(0xFF302430)
    val RaisedCard = Color(0xFF40303C)
    val Electric = Color(0xFFDBAAC2)
    val Cyan = Color(0xFFFFB399)
    val Ice = Color(0xFFFFF2E2)
    val MutedBlue = Color(0xFFD8C5CB)
    val Hairline = Color(0xFF927780)

    // Transitional aliases for previously implemented screens.
    val Ivory = Ice
    val Paper = Color(0xFFFFF5EC)
    val Ink = Color(0xFF281E27)
    val MutedInk = Color(0xFF594452)
    val Peach = Cyan
    val Lavender = Electric
    val Apricot = Color(0xFFFFD2A4)
    val Plum = Midnight
    val Dusk = RaisedCard
    val Coral = Cyan
    val Cream = Ice
    val Mist = MutedBlue
    val Mauve = Electric
    val NightLavender = Cyan
    val NightIvory = Ice
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF8B3F34),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDED0),
    onPrimaryContainer = SparkPalette.Ink,
    secondary = Color(0xFF704257),
    onSecondary = Color.White,
    background = Color(0xFFFFF6EF),
    onBackground = SparkPalette.Ink,
    surface = Color.White,
    onSurface = SparkPalette.Ink,
    onSurfaceVariant = SparkPalette.MutedInk,
    outline = Color(0xFF806A72)
)

private val DarkColors = darkColorScheme(
    primary = SparkPalette.Cyan,
    onPrimary = SparkPalette.Void,
    primaryContainer = SparkPalette.RaisedCard,
    onPrimaryContainer = SparkPalette.Ice,
    secondary = SparkPalette.Electric,
    onSecondary = SparkPalette.Void,
    background = SparkPalette.Void,
    onBackground = SparkPalette.Ice,
    surface = SparkPalette.NightCard,
    onSurface = SparkPalette.Ice,
    onSurfaceVariant = SparkPalette.MutedBlue,
    outline = SparkPalette.Hairline,
    surfaceVariant = SparkPalette.RaisedCard,
    outlineVariant = Color(0xFF5F4857),
    secondaryContainer = SparkPalette.RaisedCard,
    onSecondaryContainer = SparkPalette.Ice,
    tertiary = SparkPalette.Apricot,
    onTertiary = SparkPalette.Void,
    surfaceContainerLowest = SparkPalette.Void,
    surfaceContainerLow = SparkPalette.Midnight,
    surfaceContainer = SparkPalette.NightCard,
    surfaceContainerHigh = SparkPalette.RaisedCard,
    surfaceContainerHighest = Color(0xFF4B3847)
)

object SparkSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 24.dp
    val Xxl = 32.dp
}

object SparkMotion {
    const val QuickMs = 120
    const val StandardMs = 220
    const val DeliberateMs = 320
}

private val SparkShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val EditorialSerif = FontFamily(
    Font(R.font.cormorant_medium, FontWeight.Medium),
    Font(R.font.cormorant_semibold, FontWeight.SemiBold)
)

private val SparkTypography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = EditorialSerif, letterSpacing = (-1.6).sp),
        displayMedium = base.displayMedium.copy(fontFamily = EditorialSerif, letterSpacing = (-1).sp),
        displaySmall = base.displaySmall.copy(fontFamily = EditorialSerif, fontWeight = FontWeight.Medium),
        headlineMedium = base.headlineMedium.copy(fontFamily = EditorialSerif),
        headlineLarge = base.headlineLarge.copy(
            fontFamily = EditorialSerif,
            fontSize = 38.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.65).sp,
            lineHeight = 42.sp
        ),
        headlineSmall = base.headlineSmall.copy(
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.3).sp
        ),
        titleLarge = base.titleLarge.copy(
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp
        ),
        labelMedium = base.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.copy(lineHeight = 25.sp),
        bodyMedium = base.bodyMedium.copy(lineHeight = 22.sp)
    )
}

@Composable
fun SparkTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = SparkShapes,
        typography = SparkTypography,
        content = content
    )
}
