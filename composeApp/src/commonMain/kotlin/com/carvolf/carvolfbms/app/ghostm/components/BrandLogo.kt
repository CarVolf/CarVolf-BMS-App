package com.carvolf.carvolfbms.app.ghostm.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.tokens.LOGO_ASPECT
import com.carvolf.carvolfbms.app.ghostm.tokens.LOGO_INK_DARK
import com.carvolf.carvolfbms.app.ghostm.tokens.LOGO_INK_LIGHT
import com.carvolf.carvolfbms.app.ghostm.tokens.carVolfLogo

/**
 * The only way to show the CarVolf wordmark, except while something loads ([GmLogoLoader]). The lettering follows light and dark like the web's
 * dark and white logo files; never recolour, crop or redraw it. Minimum width 112dp.
 */
/** The wordmark. [onDark] draws the white ink: on a dark theme by default, and always on the matte side menu. */
@Composable
fun BrandLogo(modifier: Modifier = Modifier, onDark: Boolean = GmTheme.colors.isDark) {
    val logo = remember(onDark) { carVolfLogo(ink = if (onDark) LOGO_INK_LIGHT else LOGO_INK_DARK) }
    Image(logo, contentDescription = "CarVolf BMS", modifier = modifier.aspectRatio(LOGO_ASPECT))
}
