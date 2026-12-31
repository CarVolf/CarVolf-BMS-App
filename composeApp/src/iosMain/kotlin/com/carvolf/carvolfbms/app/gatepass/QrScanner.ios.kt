package com.carvolf.carvolfbms.app.gatepass

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** iPhone scanning (AVFoundation) comes with the iOS release; until then the gate uses pass number and OTP. */
@Composable
actual fun QrScanner(
    onScanned: (String) -> Unit,
    modifier: Modifier,
    instead: String,
    unavailable: @Composable (reason: String) -> Unit,
) {
    unavailable("Scanning with the camera isn't available on iPhone yet. $instead")
}
