package com.carvolf.carvolfbms.shared.settings

import kotlin.math.pow

/*
 * A paid garage's own primary colour (GET /api/v1/me → garage.brandColor, "#RRGGBB"), turned into the shades the
 * app's primary needs in each theme. Only the primary family changes: buttons, the current tab and menu item,
 * links and focus. Status colours and charts keep the CarVolf palette.
 *
 * The owner can pick any colour, so each shade is moved just far enough to stay readable (WCAG 2.1): a filled
 * control 3:1 against the page, text on it 4.5:1, links 4.5:1 on cards. Colours are 0xRRGGBB ints so this stays
 * free of UI code and testable.
 */

private val HEX = Regex("^#[0-9A-Fa-f]{6}$")

/** "#E11D48" → 0xE11D48; null for null or anything that isn't "#" and six hex digits. */
fun parseBrandColor(hex: String?): Int? = hex?.trim()?.takeIf { HEX.matches(it) }?.substring(1)?.toInt(16)

/** The primary family for one theme, as 0xRRGGBB. */
data class BrandShades(
    val primary: Int,
    val primaryHover: Int,
    val primaryActive: Int,
    val primarySubtle: Int,
    val onPrimary: Int,
    val textLink: Int,
)

/** Light-theme surfaces (GhostM LightColors) and dark-theme ones (DarkColors) the shades are checked against. */
private const val LIGHT_SURFACE = 0xFFFFFF
private const val LIGHT_BACKGROUND = 0xF6F8F9
private const val DARK_SURFACE = 0x1E1F23
private const val DARK_BACKGROUND = 0x131416
private const val WHITE = 0xFFFFFF
private const val BLACK = 0x000000
private const val INK = 0x09090B // textPrimary in light: text on a pale primary

/** Shades of [brand] (0xRRGGBB) for the light theme, or the dark one when [dark]. */
fun brandShades(brand: Int, dark: Boolean): BrandShades = if (dark) darkShades(brand) else lightShades(brand)

private fun lightShades(brand: Int): BrandShades {
    // A pale brand (yellow, mint) wouldn't show as a button on the light page: darken until it does.
    val primary = until(brand, BLACK) { contrast(it, LIGHT_BACKGROUND) >= 3.0 }
    return BrandShades(
        primary = primary,
        primaryHover = mix(primary, BLACK, 0.12),
        primaryActive = mix(primary, BLACK, 0.25),
        primarySubtle = mix(primary, WHITE, 0.90),
        onPrimary = onColor(primary, dark = INK, light = WHITE),
        textLink = until(primary, BLACK) { contrast(it, LIGHT_SURFACE) >= 4.5 },
    )
}

private fun darkShades(brand: Int): BrandShades {
    // As the CarVolf blue does (#1C70D4 → #4C93EA), the dark theme lifts the brand a little, then further if it
    // would still sink into the dark page.
    val primary = until(mix(brand, WHITE, 0.2), WHITE) { contrast(it, DARK_BACKGROUND) >= 3.0 }
    return BrandShades(
        primary = primary,
        primaryHover = mix(primary, WHITE, 0.12),
        primaryActive = mix(primary, WHITE, 0.25),
        primarySubtle = mix(primary, DARK_BACKGROUND, 0.80),
        onPrimary = onColor(primary, dark = mix(primary, BLACK, 0.85), light = WHITE),
        textLink = until(primary, WHITE) { contrast(it, DARK_SURFACE) >= 4.5 },
    )
}

/** Whichever of [dark] and [light] reads better on [background]. */
private fun onColor(background: Int, dark: Int, light: Int): Int =
    if (contrast(dark, background) >= contrast(light, background)) dark else light

/** [color] moved toward [target] in 2% steps until [ok]; [target] itself if nothing before it passes. */
private fun until(color: Int, target: Int, ok: (Int) -> Boolean): Int {
    for (step in 0..50) {
        val c = mix(color, target, step / 50.0)
        if (ok(c)) return c
    }
    return target
}

/** [a] with [amount] (0..1) of [b] mixed in, per channel. */
fun mix(a: Int, b: Int, amount: Double): Int {
    fun ch(c: Int, shift: Int) = (c shr shift) and 0xFF
    fun blend(shift: Int) = (ch(a, shift) + (ch(b, shift) - ch(a, shift)) * amount).let { kotlin.math.round(it).toInt().coerceIn(0, 255) }
    return (blend(16) shl 16) or (blend(8) shl 8) or blend(0)
}

/** WCAG 2.1 contrast ratio of two 0xRRGGBB colours, 1 to 21. */
fun contrast(a: Int, b: Int): Double {
    val la = luminance(a)
    val lb = luminance(b)
    return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
}

private fun luminance(rgb: Int): Double {
    fun lin(shift: Int): Double {
        val c = ((rgb shr shift) and 0xFF) / 255.0
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * lin(16) + 0.7152 * lin(8) + 0.0722 * lin(0)
}
