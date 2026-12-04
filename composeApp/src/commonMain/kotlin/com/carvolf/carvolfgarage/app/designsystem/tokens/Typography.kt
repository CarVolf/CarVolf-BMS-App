package com.carvolf.carvolfgarage.app.designsystem.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/*
 * Type scale. Sizes follow the web (docs/design/design-system.md → Typography: 24 page title, 18 section,
 * 16 card title, 14 body and labels, 12 meta), with 28 and 20 added for phone headings. Hierarchy comes
 * from size and weight; use at most three sizes on one screen.
 *
 * Font: the platform font (Roboto on Android, SF on iOS) until the brand font is bundled; see docs/design-system.md.
 */
private val Sans = FontFamily.Default
private val Mono = FontFamily.Monospace

private fun style(size: Int, line: Int, weight: FontWeight, family: FontFamily = Sans, tracking: Float = 0f) =
    TextStyle(fontFamily = family, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = tracking.em)

@Immutable
object CvType {
    /** One per screen at most: a figure or a sign-in heading. */
    val display = style(28, 36, FontWeight.SemiBold)
    /** Screen title. */
    val h1 = style(24, 32, FontWeight.SemiBold)
    /** Large section or sheet title. */
    val h2 = style(20, 28, FontWeight.SemiBold)
    /** Section and dialog title. */
    val h3 = style(18, 26, FontWeight.SemiBold)
    /** Card and panel title. */
    val h4 = style(16, 24, FontWeight.SemiBold)

    /** The main line of a list row. */
    val bodyLarge = style(16, 24, FontWeight.Normal)
    /** Body, form values, list details. */
    val body = style(14, 20, FontWeight.Normal)
    /** Meta, timestamps. */
    val bodySmall = style(12, 16, FontWeight.Normal)

    /** Labels, buttons, tabs, nav. */
    val label = style(14, 20, FontWeight.Medium)
    /** Badges and compact labels. */
    val labelSmall = style(12, 16, FontWeight.Medium)
    /** Helper and error text under fields. */
    val caption = style(12, 16, FontWeight.Normal)
    /** Small upper-case group labels over lists. Never for sentences. */
    val overline = style(11, 16, FontWeight.Medium, tracking = 0.06f)

    /** Job IDs, part numbers, registration numbers. */
    val code = style(14, 20, FontWeight.Medium, Mono)
    val codeLarge = style(18, 26, FontWeight.SemiBold, Mono)

    /** Money, quantities, odometer and counters: tabular figures so columns line up. */
    val numeric = body.copy(fontFeatureSettings = "tnum")
}
