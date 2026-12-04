package com.carvolf.carvolfgarage.app.designsystem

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
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvColors
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvRadius
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvTypography
import com.carvolf.carvolfgarage.app.designsystem.tokens.DarkColors
import com.carvolf.carvolfgarage.app.designsystem.tokens.LightColors
import com.carvolf.carvolfgarage.app.designsystem.tokens.LocalCvColors
import com.carvolf.carvolfgarage.app.designsystem.tokens.LocalCvTypography
import com.carvolf.carvolfgarage.app.designsystem.tokens.sjProFamily

/**
 * The CarVolf theme. Screens use the Cv* components and read tokens from [CvTheme]; Material 3 is the
 * engine underneath, so its colour scheme, type and shapes are derived from the same tokens and any
 * Material piece we use directly (pull to refresh, the date picker, bottom sheets) matches.
 */
@Composable
fun CarVolfTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (dark) DarkColors else LightColors
    val sans = sjProFamily()
    val type = remember(sans) { CvTypography(sans) }
    CompositionLocalProvider(LocalCvColors provides colors, LocalCvTypography provides type) {
        MaterialTheme(colorScheme = colors.toMaterial(), typography = type.toMaterial(), shapes = MaterialShapes, content = content)
    }
}

/** Token access: `CvTheme.colors.textMuted`; text styles through `CvType`. Spacing, radius and the rest are plain objects in `tokens`. */
object CvTheme {
    val colors: CvColors
        @Composable @ReadOnlyComposable get() = LocalCvColors.current
}

private fun CvColors.toMaterial() = (if (isDark) darkColorScheme() else lightColorScheme()).copy(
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

private fun CvTypography.toMaterial() = Typography(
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
    extraSmall = RoundedCornerShape(CvRadius.xs),
    small = CvRadius.controlShape,
    medium = CvRadius.controlShape,
    large = CvRadius.cardShape,
    extraLarge = CvRadius.cardShape,
)
