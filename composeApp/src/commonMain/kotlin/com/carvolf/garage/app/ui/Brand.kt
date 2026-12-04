package com.carvolf.garage.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** The CarVolf Garage wordmark; the lettering follows light/dark like the web's dark and white variants. */
@Composable
fun BrandLogo(modifier: Modifier = Modifier) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val logo = remember(dark) { carVolfLogo(ink = if (dark) Color(0xFFF6F8F9) else Color(0xFF202020)) }
    Image(logo, contentDescription = "CarVolf Garage", modifier = modifier.aspectRatio(LOGO_ASPECT))
}
