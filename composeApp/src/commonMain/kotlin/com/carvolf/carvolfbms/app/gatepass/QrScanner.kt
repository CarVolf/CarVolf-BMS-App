package com.carvolf.carvolfbms.app.gatepass

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A live camera view that reports the text of each QR code it sees through [onScanned] (repeatedly, while the
 * code stays in view: the caller decides what to ignore). Asks for the camera permission itself. When the
 * camera can't be used (no permission, no camera, or a platform without a scanner yet) it shows [unavailable]
 * with the reason instead, followed by [instead]: what to do without the camera.
 */
@Composable
expect fun QrScanner(
    onScanned: (String) -> Unit,
    modifier: Modifier = Modifier,
    instead: String = "Enter the gate pass number and the receiver's OTP.",
    unavailable: @Composable (reason: String) -> Unit,
)
