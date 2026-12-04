package com.carvolf.carvolfgarage.app.ghostm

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
import com.carvolf.carvolfgarage.app.ghostm.tokens.GmColors
import com.carvolf.carvolfgarage.app.ghostm.tokens.GmRadius
import com.carvolf.carvolfgarage.app.ghostm.tokens.GmTypography
import com.carvolf.carvolfgarage.app.ghostm.tokens.DarkColors
import com.carvolf.carvolfgarage.app.ghostm.tokens.LightColors
import com.carvolf.carvolfgarage.app.ghostm.tokens.LocalGmColors
import com.carvolf.carvolfgarage.app.ghostm.tokens.LocalGmTypography
import com.carvolf.carvolfgarage.app.ghostm.tokens.sjProFamily

/**
 * GhostM, CarVolf's mobile design system (Ghost UI on Compose). Screens use the Gm* components and read tokens from [GmTheme]; Material 3 is the
 * engine underneath, so its colour scheme, type and shapes are derived from the same tokens and any
 * Material piece we use directly (pull to refresh, the date picker, bottom sheets) matches.
 */
@Composable
fun GhostMTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (dark) DarkColors else LightColors
    val sans = sjProFamily()
    val type = remember(sans) { GmTypography(sans) }
    CompositionLocalProvider(LocalGmColors provides colors, LocalGmTypography provides type) {
        MaterialTheme(colorScheme = colors.toMaterial(), typography = type.toMaterial(), shapes = MaterialShapes, content = content)
    }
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
