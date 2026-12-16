package com.carvolf.carvolfbms.app.design.theme

import androidx.compose.ui.unit.dp

/*
 * Spacing and layout widths. Component sizes (button and field heights, paddings inside components, corner radii)
 * are Material 3's own: don't override them. These values are for the space between and around components.
 */

/** 4dp grid. Screen margins and gaps between sections and cards use [md]; inside a card, [sm] between lines. */
object Spacing {
    val none = 0.dp
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp

    /** Screen margin. */
    val screen = md
    /** Between sections and cards in a column. */
    val section = md
    /** Between form fields. */
    val field = sm
}

/** Content widths, so tablets don't stretch a phone layout edge to edge. */
object Widths {
    /** Below this a layout is a phone. */
    val compact = 600.dp
    val expanded = 840.dp
    val content = 840.dp
    val form = 560.dp
    val dialog = 480.dp
}

/** Icon sizes for icons outside Material components (Material components size their own). */
object IconSize {
    val sm = 18.dp
    val md = 24.dp
    val lg = 40.dp
}
