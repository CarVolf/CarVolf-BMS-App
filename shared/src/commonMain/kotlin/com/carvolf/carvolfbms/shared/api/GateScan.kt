package com.carvolf.carvolfbms.shared.api

/** [GateOutcome.reason] set by the app, not the server: the release was sent but no answer came back. */
const val GATE_UNCONFIRMED = "unconfirmed"

/** What one scan at the gate did. [outcome] is null when the pass wasn't active, so no delivery was tried. */
data class GateScanResult(val pass: GatePassLookup, val outcome: GateOutcome?)

/**
 * One scan of the printed QR delivers the vehicle: look the pass up (for the plate and receiver to show), then
 * release it on the same token. A used, cancelled or not-ready pass is returned without trying. The server decides
 * and records the delivery; it refuses a pass that was already used, so scanning twice can't deliver twice.
 *
 * A failed lookup throws. A failure after it comes back as a refusal, with the pass, because the vehicle is known.
 */
suspend fun ApiClient.deliverByScan(token: String): GateScanResult {
    val pass = gatePassByToken(token)
    if (!pass.isActive) return GateScanResult(pass, outcome = null)
    val outcome = try {
        verifyGateScan(token)
    } catch (e: ApiException) {
        // With no readable answer the server may still have recorded the delivery, so don't claim it didn't.
        val unsure = e.code == ApiException.NETWORK || e.code == ApiException.UNEXPECTED
        if (unsure) GateOutcome(released = false, reason = GATE_UNCONFIRMED, message = "${e.message} Go back to see whether ${pass.number} was delivered.")
        else GateOutcome(released = false, message = e.message)
    }
    return GateScanResult(pass, outcome)
}
