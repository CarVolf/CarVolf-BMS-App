package com.carvolf.carvolfbms.app.gatepass

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.GateOutcome
import com.carvolf.carvolfbms.shared.api.GatePassLookup
import com.carvolf.carvolfbms.shared.api.GatePassQr
import com.carvolf.carvolfbms.shared.api.GateScanResult
import com.carvolf.carvolfbms.shared.api.deliverByScan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** How the pass on screen was found: its QR (release on the token) or its number (release on the OTP). */
sealed interface GateMode {
    data class Scan(val token: String) : GateMode
    data object Otp : GateMode
}

data class GateState(
    val pass: GatePassLookup? = null,
    val mode: GateMode? = null,
    val outcome: GateOutcome? = null,
    /** A lookup or release is in flight. */
    val busy: Boolean = false,
    /** Why the last scan or search found nothing (shown above the scanner). */
    val notice: String? = null,
    val numberError: String? = null,
    val otpError: String? = null,
)

/**
 * The GP Scanner (delivery, edit). Scanning the printed QR delivers the vehicle at once, with no second press (the
 * web's /delivery/gate asks for one); the result shows the plate and receiver to check. A pass found by its number
 * is released on the receiver's OTP.
 */
class GateViewModel(private val api: ApiClient, startNumber: String? = null) : ViewModel() {
    val number = TextFieldState(startNumber.orEmpty())
    val otp = TextFieldState()

    private val _state = MutableStateFlow(GateState())
    val state: StateFlow<GateState> = _state

    /** The last QR text handled, so a code held in front of the camera isn't looked up again and again. */
    private var lastScanned: String? = null

    init {
        if (!startNumber.isNullOrBlank()) find()
    }

    /** Text from a QR the camera saw. Ignored while a pass is on screen or a request is in flight. */
    fun onScanned(text: String) {
        val s = _state.value
        if (s.busy || s.pass != null || s.outcome != null || text == lastScanned) return
        lastScanned = text
        val token = GatePassQr.tokenFrom(text)
        if (token == null) {
            _state.update { it.copy(notice = "This QR code isn't a CarVolf gate pass. Scan the QR on the printed pass.") }
            return
        }
        lookUp(GateMode.Scan(token)) { api.deliverByScan(token) }
    }

    /** Find Pass: look the pass up by its printed number, for release by OTP. */
    fun find() {
        val entered = GatePassQr.normaliseNumber(number.text.toString())
        if (entered.isEmpty()) {
            _state.update { it.copy(numberError = "Enter the gate pass number.") }
            return
        }
        if (_state.value.busy) return
        lookUp(GateMode.Otp) { GateScanResult(api.gatePassByNumber(entered), outcome = null) }
    }

    fun release() {
        val s = _state.value
        val pass = s.pass ?: return
        if (s.busy || !pass.isActive) return
        when (val mode = s.mode) {
            is GateMode.Scan -> verify { api.verifyGateScan(mode.token) }
            GateMode.Otp -> {
                val code = otp.text.toString().trim()
                if (!GatePassQr.isOtp(code)) {
                    _state.update { it.copy(otpError = "Enter the 6-digit OTP.") }
                    return
                }
                otp.clearText()
                verify { api.verifyGateOtp(pass.id, code) }
            }
            null -> Unit
        }
    }

    /** Back from a refusal to the pass, e.g. to try the OTP again. It only reads the pass: trying again is a press. */
    fun dismissOutcome() {
        val outcome = _state.value.outcome ?: return
        if (outcome.released) return nextVehicle()
        // A refusal may have changed the pass (attempts left, now locked or used): read it again.
        val s = _state.value
        _state.update { it.copy(outcome = null) }
        val pass = s.pass ?: return
        val mode = s.mode ?: return
        lookUp(mode) {
            GateScanResult(if (mode is GateMode.Scan) api.gatePassByToken(mode.token) else api.gatePassByNumber(pass.number), outcome = null)
        }
    }

    /** Clear the screen for the next vehicle and start scanning again. */
    fun nextVehicle() {
        number.clearText()
        otp.clearText()
        // After a delivery the same pass is often still in front of the camera: don't read it again as "already used".
        if (_state.value.outcome?.released != true) lastScanned = null
        _state.value = GateState()
    }

    fun clearNotice() = _state.update { it.copy(notice = null, numberError = null) }

    fun clearOtpError() {
        if (_state.value.otpError != null) _state.update { it.copy(otpError = null) }
    }

    private fun lookUp(mode: GateMode, request: suspend () -> GateScanResult) {
        _state.update { it.copy(busy = true, notice = null, numberError = null, otpError = null) }
        viewModelScope.launch {
            try {
                val result = request()
                _state.update { it.copy(busy = false, pass = result.pass, mode = mode, outcome = result.outcome) }
            } catch (e: ApiException) {
                // Not found and other refusals go above the scanner, which keeps scanning; a number error stays on the field.
                _state.update {
                    it.copy(
                        busy = false,
                        pass = null,
                        mode = null,
                        notice = if (mode is GateMode.Scan || e.code != "not_found") e.message else null,
                        numberError = if (mode == GateMode.Otp && e.code == "not_found") e.message else null,
                    )
                }
                // Let the same QR be tried again once the guard has seen the message.
                if (mode is GateMode.Scan && e.code == ApiException.NETWORK) lastScanned = null
            }
        }
    }

    private fun verify(request: suspend () -> GateOutcome) {
        _state.update { it.copy(busy = true, otpError = null) }
        viewModelScope.launch {
            try {
                val outcome = request()
                _state.update { it.copy(busy = false, outcome = outcome) }
            } catch (e: ApiException) {
                // Rate limits and permission refusals arrive as errors: show them like a refusal at the gate.
                _state.update { it.copy(busy = false, outcome = GateOutcome(released = false, message = e.message)) }
            }
        }
    }
}
