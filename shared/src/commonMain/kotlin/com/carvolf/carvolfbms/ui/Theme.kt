package com.carvolf.carvolfbms.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Tokens from "CarVolf BMS Design System.fig" (page "CRM Reference", mobile sections, and the
 * "CarVolf Theme" variable collection). Extracted values live in design/specs/.
 *
 * The design sets type in Inter / SF Pro Rounded. SF Pro is Apple-only and isn't bundled; text
 * uses the platform sans (Roboto on Android), which has close metrics to Inter.
 */
@Immutable
data class CvColors(
    val primary: Color,        // #1C70D4 primary actions, selected tab, links
    val onPrimary: Color,
    val background: Color,     // #F6F8F9 screen background
    val surface: Color,        // #FFFFFF cards, headers, inputs
    val text: Color,           // #202020 primary text
    val subText: Color,        // #8D9EB2 "Mono" secondary text, placeholders, inactive icons
    val stroke: Color,         // #E6E6E6 1px card and input borders
    val green: Color,
    val yellow: Color,
    val red: Color,
    val orange: Color,
    val purple: Color,
    val indigo: Color,
    val teal: Color,
    val brand: Color,          // #FFD600 CarVolf yellow (switches, accents)
    val onBrand: Color,
    val switchOff: Color,
    val dark: Boolean,
)

val CvLight = CvColors(
    primary = Color(0xFF1C70D4), onPrimary = Color.White,
    background = Color(0xFFF6F8F9), surface = Color.White,
    text = Color(0xFF202020), subText = Color(0xFF8D9EB2), stroke = Color(0xFFE6E6E6),
    green = Color(0xFF00C080), yellow = Color(0xFFE3AB00), red = Color(0xFFF01616),
    orange = Color(0xFFF47531), purple = Color(0xFF9333EA), indigo = Color(0xFF2563EB),
    teal = Color(0xFF038C73), brand = Color(0xFFFFD600), onBrand = Color(0xFF202020),
    switchOff = Color(0xFFE0E7F3), dark = false,
)

// Dark values from the "Dark Mode" collection of the CarVolf Theme.
val CvDark = CvLight.copy(
    background = Color(0xFF121212), surface = Color(0xFF282828),
    text = Color(0xFFFFFFFF), subText = Color(0xFF8D9EB2), stroke = Color(0xFF666666),
    switchOff = Color(0xFF474747), dark = true,
)

val LocalCvColors = staticCompositionLocalOf { CvLight }

object Cv {
    val colors: CvColors @Composable get() = LocalCvColors.current
}

private fun scheme(c: CvColors) = if (c.dark) darkColorScheme(
    primary = c.primary, onPrimary = c.onPrimary, background = c.background, surface = c.surface,
    onBackground = c.text, onSurface = c.text, onSurfaceVariant = c.subText, surfaceVariant = c.background,
    outline = c.stroke, outlineVariant = c.stroke, error = c.red,
) else lightColorScheme(
    primary = c.primary, onPrimary = c.onPrimary, background = c.background, surface = c.surface,
    onBackground = c.text, onSurface = c.text, onSurfaceVariant = c.subText, surfaceVariant = c.background,
    outline = c.stroke, outlineVariant = c.stroke, error = c.red,
)

private val Sans = FontFamily.Default
private fun style(size: Int, weight: FontWeight, line: Int = (size * 1.3).toInt()) =
    TextStyle(fontFamily = Sans, fontSize = size.sp, fontWeight = weight, lineHeight = line.sp)

// Sizes used across the mobile frames: 20/18 bold titles, 15–16 card titles, 13–14 body, 11–12 captions.
private val CvTypography = Typography(
    headlineSmall = style(24, FontWeight.Bold),
    titleLarge = style(20, FontWeight.Bold),
    titleMedium = style(18, FontWeight.Bold),
    titleSmall = style(15, FontWeight.Bold),
    bodyLarge = style(15, FontWeight.Normal),
    bodyMedium = style(14, FontWeight.Normal),
    bodySmall = style(12, FontWeight.Normal),
    labelLarge = style(14, FontWeight.SemiBold),
    labelMedium = style(12, FontWeight.Medium),
    labelSmall = style(11, FontWeight.Medium),
)

private val CvShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
// The staff mobile frames are designed in light mode only, so the app stays light until dark is designed and checked.
fun CarVolfTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    val colors = if (dark) CvDark else CvLight
    CompositionLocalProvider(LocalCvColors provides colors) {
        MaterialTheme(colorScheme = scheme(colors), typography = CvTypography, shapes = CvShapes, content = content)
    }
}
