package com.carvolf.carvolfbms.app.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.carvolf.carvolfbms.app.resources.Res
import com.carvolf.carvolfbms.app.resources.sj_pro_bold
import com.carvolf.carvolfbms.app.resources.sj_pro_light
import com.carvolf.carvolfbms.app.resources.sj_pro_medium
import com.carvolf.carvolfbms.app.resources.sj_pro_regular
import com.carvolf.carvolfbms.app.resources.sj_pro_semibold
import org.jetbrains.compose.resources.Font

/*
 * Type: Material 3's type scale (displayLarge … labelSmall, sizes and weights unchanged) set in SJ Pro, the web's
 * typeface, bundled from composeResources/font as a Latin subset (Basic Latin, Latin-1, Latin Extended-A/B, ₹).
 *
 * Which role for what: headlineSmall a figure or sign-in heading, titleLarge a sheet or dialog title, titleMedium a
 * card or section title, bodyLarge list titles, bodyMedium body text, bodySmall meta and captions, labelLarge
 * buttons and field labels, labelMedium badges, labelSmall overlines.
 */

/** SJ Pro in the five weights the web loads (300–700). */
@Composable
fun sjProFamily(): FontFamily = FontFamily(
    Font(Res.font.sj_pro_light, FontWeight.Light),
    Font(Res.font.sj_pro_regular, FontWeight.Normal),
    Font(Res.font.sj_pro_medium, FontWeight.Medium),
    Font(Res.font.sj_pro_semibold, FontWeight.SemiBold),
    Font(Res.font.sj_pro_bold, FontWeight.Bold),
)

/** Material 3's default type scale, every role in [family]. */
fun carVolfTypography(family: FontFamily): Typography {
    val m3 = Typography()
    fun TextStyle.sj() = copy(fontFamily = family)
    return Typography(
        displayLarge = m3.displayLarge.sj(), displayMedium = m3.displayMedium.sj(), displaySmall = m3.displaySmall.sj(),
        headlineLarge = m3.headlineLarge.sj(), headlineMedium = m3.headlineMedium.sj(), headlineSmall = m3.headlineSmall.sj(),
        titleLarge = m3.titleLarge.sj(), titleMedium = m3.titleMedium.sj(), titleSmall = m3.titleSmall.sj(),
        bodyLarge = m3.bodyLarge.sj(), bodyMedium = m3.bodyMedium.sj(), bodySmall = m3.bodySmall.sj(),
        labelLarge = m3.labelLarge.sj(), labelMedium = m3.labelMedium.sj(), labelSmall = m3.labelSmall.sj(),
    )
}

/** Codes, registrations and IDs: [TextStyle] in the platform monospace (the web's Geist Mono isn't bundled). */
fun TextStyle.mono(): TextStyle = copy(fontFamily = FontFamily.Monospace)

/** Figures that line up in columns (money, quantities): tabular digits. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

/** Shorthand for a monospace body: `style = MaterialTheme.codeStyle`. */
val MaterialTheme.codeStyle: TextStyle
    @Composable @ReadOnlyComposable get() = typography.bodyMedium.mono()
