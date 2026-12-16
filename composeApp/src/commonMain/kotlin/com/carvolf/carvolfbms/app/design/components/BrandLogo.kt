package com.carvolf.carvolfbms.app.design.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.carvolf.carvolfbms.app.design.theme.LOGO_ASPECT
import com.carvolf.carvolfbms.app.design.theme.LOGO_INK_DARK
import com.carvolf.carvolfbms.app.design.theme.LOGO_INK_LIGHT
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.design.theme.carVolfLogo

/**
 * The only way to show the CarVolf wordmark; never recolour, crop or redraw it. Minimum width 112dp.
 * [onDark] draws the white ink: on a dark theme by default, and always on the matte side menu.
 */
@Composable
fun BrandLogo(modifier: Modifier = Modifier, onDark: Boolean = MaterialTheme.carVolf.isDark) {
    val logo = remember(onDark) { carVolfLogo(ink = if (onDark) LOGO_INK_LIGHT else LOGO_INK_DARK) }
    Image(logo, contentDescription = "CarVolf BMS", modifier = modifier.aspectRatio(LOGO_ASPECT))
}
