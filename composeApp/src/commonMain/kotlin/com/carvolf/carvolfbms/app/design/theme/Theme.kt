package com.carvolf.carvolfbms.app.design.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.shared.brand.BrandColor

/**
 * The app's theme: official Material 3 (Jetpack Compose material3) with CarVolf's colours.
 *
 * Screens use Material 3 components directly and read [MaterialTheme.colorScheme], [MaterialTheme.typography] and
 * [MaterialTheme.shapes]. Shapes, type scale and component sizes are Material 3's own defaults; only the colours
 * and the typeface (SJ Pro, the web's) are CarVolf's. Colours Material has no role for (status tones, number
 * plates, charts, the side menu) come from [MaterialTheme.carVolf].
 */
@Composable
fun CarVolfTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (dark) DarkColors else LightColors
    val typography = carVolfTypography(sjProFamily())
    CompositionLocalProvider(LocalCarVolfColors provides colors) {
        MaterialTheme(colorScheme = colors.toColorScheme(), typography = typography, shapes = CarVolfShapes, content = content)
    }
}

/**
 * The garage's own brand colour ([brandColor], "#RRGGBB" from GET /api/v1/me → garage.brandColor) in place of CarVolf
 * blue for everything inside: primary buttons, the selected tab and drawer item, links and focus. Status, chart and
 * surface colours don't change. Null or malformed keeps the default. Use inside [CarVolfTheme]; it follows its light
 * or dark mode.
 */
@Composable
fun CarVolfBrandTheme(brandColor: String?, content: @Composable () -> Unit) {
    val base = MaterialTheme.carVolf
    val colors = remember(base, brandColor) { base.withBrand(brandColor) }
    CompositionLocalProvider(LocalCarVolfColors provides colors) {
        MaterialTheme(colorScheme = colors.toColorScheme(), typography = MaterialTheme.typography, shapes = MaterialTheme.shapes, content = content)
    }
}

/**
 * Material 3's shapes with the design system's 8dp corners on text fields (extraSmall), so inputs match the
 * buttons (design/components/Buttons.kt) instead of Material's squarer 4dp.
 */
internal val CarVolfShapes = Shapes(extraSmall = RoundedCornerShape(8.dp))

/** CarVolf colours Material 3 has no role for: `MaterialTheme.carVolf.success`, `.plateBackground`, `.chart1`… */
val MaterialTheme.carVolf: CarVolfColors
    @Composable @ReadOnlyComposable get() = LocalCarVolfColors.current

/** The colours for a status [Tone]: `color` for dots and strokes, `subtle` for fills, `text` readable on both. */
val Tone.colors: ToneColors
    @Composable @ReadOnlyComposable get() = LocalCarVolfColors.current.tone(this)

/**
 * These colours with the primary family built from [brandColor]; the same instance when there is none. The side
 * menu is matte in both themes, so its current item takes the light-theme shade, as the blue does.
 */
internal fun CarVolfColors.withBrand(brandColor: String?): CarVolfColors {
    val s = BrandColor.shades(brandColor, dark = isDark) ?: return this
    val onMatte = BrandColor.shades(brandColor, dark = false) ?: s
    return copy(
        primary = Color(s.primary),
        primaryHover = Color(s.primaryHover),
        primaryActive = Color(s.primaryActive),
        primarySubtle = Color(s.primarySubtle),
        onPrimary = Color(s.onPrimary),
        focusRing = Color(s.focusRing),
        textLink = Color(s.textLink),
        sidebarActive = Color(onMatte.primary),
        onSidebarActive = Color(onMatte.onPrimary),
    )
}

/** CarVolf's palette in Material 3's colour roles, light and dark. */
internal fun CarVolfColors.toColorScheme(): ColorScheme = (if (isDark) darkColorScheme() else lightColorScheme()).copy(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primarySubtle,
    onPrimaryContainer = textPrimary,
    inversePrimary = primaryActive,
    secondary = textSecondary,
    onSecondary = surface,
    secondaryContainer = primarySubtle,
    onSecondaryContainer = textPrimary,
    tertiary = brandSecondary,
    onTertiary = onPrimary,
    tertiaryContainer = brandSecondarySubtle,
    onTertiaryContainer = textPrimary,
    background = background,
    onBackground = textPrimary,
    surface = surface,
    onSurface = textPrimary,
    surfaceVariant = muted,
    onSurfaceVariant = textMuted,
    surfaceTint = surface,
    surfaceContainerLowest = surface,
    surfaceContainerLow = surface,
    surfaceContainer = surface,
    surfaceContainerHigh = surfaceElevated,
    surfaceContainerHighest = muted,
    surfaceBright = surface,
    surfaceDim = background,
    outline = borderStrong,
    outlineVariant = border,
    error = error,
    onError = onError,
    errorContainer = errorSubtle,
    onErrorContainer = errorText,
    scrim = scrim,
)
