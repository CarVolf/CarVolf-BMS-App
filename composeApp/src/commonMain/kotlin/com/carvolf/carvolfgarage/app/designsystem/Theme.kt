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
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvColors
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvRadius
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType
import com.carvolf.carvolfgarage.app.designsystem.tokens.DarkColors
import com.carvolf.carvolfgarage.app.designsystem.tokens.LightColors
import com.carvolf.carvolfgarage.app.designsystem.tokens.LocalCvColors

/**
 * The CarVolf theme. Screens use the Cv* components and read tokens from [CvTheme]; Material 3 is the
 * engine underneath, so its colour scheme, type and shapes are derived from the same tokens and any
 * Material piece we use directly (pull to refresh, the date picker, bottom sheets) matches.
 */
@Composable
fun CarVolfTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (dark) DarkColors else LightColors
    CompositionLocalProvider(LocalCvColors provides colors) {
        MaterialTheme(colorScheme = colors.toMaterial(), typography = MaterialType, shapes = MaterialShapes, content = content)
    }
}

/** Token access: `CvTheme.colors.textMuted`. Spacing, radius and the rest are plain objects in `tokens`. */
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

private val MaterialType = Typography(
    displaySmall = CvType.display,
    headlineLarge = CvType.display,
    headlineMedium = CvType.h1,
    headlineSmall = CvType.h1,
    titleLarge = CvType.h2,
    titleMedium = CvType.h4,
    titleSmall = CvType.label,
    bodyLarge = CvType.bodyLarge,
    bodyMedium = CvType.body,
    bodySmall = CvType.bodySmall,
    labelLarge = CvType.label,
    labelMedium = CvType.labelSmall,
    labelSmall = CvType.overline,
)

private val MaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(CvRadius.xs),
    small = CvRadius.controlShape,
    medium = CvRadius.controlShape,
    large = CvRadius.cardShape,
    extraLarge = CvRadius.cardShape,
)
