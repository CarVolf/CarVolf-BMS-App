package com.carvolf.carvolfbms.app.ghostm

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.carvolf.carvolfbms.shared.settings.brandShades
import com.carvolf.carvolfbms.app.ghostm.tokens.GmColors
import com.carvolf.carvolfbms.app.ghostm.tokens.GmRadius
import com.carvolf.carvolfbms.app.ghostm.tokens.GmTypography
import com.carvolf.carvolfbms.app.ghostm.tokens.DarkColors
import com.carvolf.carvolfbms.app.ghostm.tokens.LightColors
import com.carvolf.carvolfbms.app.ghostm.tokens.LocalGmColors
import com.carvolf.carvolfbms.app.ghostm.tokens.LocalGmTypography
import com.carvolf.carvolfbms.app.ghostm.tokens.sjProFamily

/**
 * GhostM, CarVolf's mobile design system (Ghost UI on Compose). Screens use the Gm* components and read tokens from [GmTheme]; Material 3 is the
 * engine underneath, so its colour scheme, type and shapes are derived from the same tokens and any
 * Material piece we use directly (pull to refresh, the date picker, bottom sheets) matches.
 *
 * [brandColor] (0xRRGGBB, a paid garage's own colour) replaces the CarVolf blue in the primary family only:
 * buttons, the current tab and menu item, links and focus. Status colours and charts stay.
 */
@Composable
fun GhostMTheme(dark: Boolean = isSystemInDarkTheme(), brandColor: Int? = null, content: @Composable () -> Unit) {
    val colors = remember(dark, brandColor) { (if (dark) DarkColors else LightColors).withBrand(brandColor) }
    val sans = sjProFamily()
    val type = remember(sans) { GmTypography(sans) }
    CompositionLocalProvider(LocalGmColors provides colors, LocalGmTypography provides type) {
        MaterialTheme(colorScheme = colors.toMaterial(), typography = type.toMaterial(), shapes = MaterialShapes, content = content)
    }
}

/** [base] with the primary family worked out from [brand]; the menu's current item takes the light-theme shade in both themes, as the blue does. */
internal fun GmColors.withBrand(brand: Int?): GmColors {
    if (brand == null) return this
    val shades = brandShades(brand, dark = isDark)
    val onMatte = brandShades(brand, dark = false)
    fun c(rgb: Int) = Color(0xFF000000 or rgb.toLong())
    return copy(
        primary = c(shades.primary),
        primaryHover = c(shades.primaryHover),
        primaryActive = c(shades.primaryActive),
        primarySubtle = c(shades.primarySubtle),
        onPrimary = c(shades.onPrimary),
        focusRing = c(shades.primary),
        textLink = c(shades.textLink),
        sidebarActive = c(onMatte.primary),
        onSidebarActive = c(onMatte.onPrimary),
    )
}

/** Token access: `GmTheme.colors.textMuted`; text styles through `GmType`. Spacing, radius and the rest are plain objects in `tokens`. */
object GmTheme {
    val colors: GmColors
        @Composable @ReadOnlyComposable get() = LocalGmColors.current
}

private fun GmColors.toMaterial() = (if (isDark) darkColorScheme() else lightColorScheme()).copy(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primarySubtle,
    onPrimaryContainer = textPrimary,
    secondary = textSecondary,
    onSecondary = surface,
    secondaryContainer = primarySubtle,
    onSecondaryContainer = textPrimary,
    tertiary = primary,
    onTertiary = onPrimary,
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
    surfaceContainerHighest = surfaceElevated,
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

private fun GmTypography.toMaterial() = Typography(
    displaySmall = display,
    headlineLarge = display,
    headlineMedium = h1,
    headlineSmall = h1,
    titleLarge = h2,
    titleMedium = h4,
    titleSmall = label,
    bodyLarge = bodyLarge,
    bodyMedium = body,
    bodySmall = bodySmall,
    labelLarge = label,
    labelMedium = labelSmall,
    labelSmall = overline,
)

private val MaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(GmRadius.xs),
    small = GmRadius.controlShape,
    medium = GmRadius.controlShape,
    large = GmRadius.cardShape,
    extraLarge = GmRadius.cardShape,
)
