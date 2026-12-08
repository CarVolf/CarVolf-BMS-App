package com.carvolf.carvolfbms.app.gatepass

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A live camera view that reports the text of each QR code it sees through [onScanned] (repeatedly, while the
 * code stays in view: the caller decides what to ignore). Asks for the camera permission itself. When the
 * camera can't be used (no permission, no camera, or a platform without a scanner yet) it shows [unavailable]
 * with the reason instead, so the screen can point to the pass number and OTP.
 */
@Composable
expect fun QrScanner(
    onScanned: (String) -> Unit,
    modifier: Modifier = Modifier,
    unavailable: @Composable (reason: String) -> Unit,
)
