package com.carvolf.carvolfbms.app.gatepass

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmActionBar
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ghostm.components.GmPage
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmPlate
import com.carvolf.carvolfbms.app.ghostm.components.GmSpinner
import com.carvolf.carvolfbms.app.ghostm.components.GmTextField
import com.carvolf.carvolfbms.app.ghostm.components.GmTopBar
import com.carvolf.carvolfbms.app.ghostm.components.UpperCase
import com.carvolf.carvolfbms.app.ghostm.tokens.GmLayout
import com.carvolf.carvolfbms.app.ghostm.tokens.GmRadius
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmStroke
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.formatDateTime
import com.carvolf.carvolfbms.shared.api.GATE_UNCONFIRMED
import com.carvolf.carvolfbms.shared.api.GateOutcome
import com.carvolf.carvolfbms.shared.api.GatePassLookup
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The GP Scanner (delivery, edit): one vehicle at a time. Scanning the QR on the printed pass delivers the vehicle;
 * or enter the pass number and the receiver's OTP, check the plate and ID, and release. [startNumber] opens it on
 * a pass from the Gate Pass list.
 */
@Composable
fun GateScreen(
    onBack: () -> Unit,
    startNumber: String? = null,
    viewModel: GateViewModel = koinViewModel(key = "gate:${startNumber.orEmpty()}") { parametersOf(startNumber.orEmpty()) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { snapshotFlow { viewModel.otp.text.toString() }.collect { viewModel.clearOtpError() } }
    val pass = state.pass
    val outcome = state.outcome

    GmPage(
        topBar = { GmTopBar("GP Scanner", onBack = onBack) },
        bottomBar = {
            when {
                outcome != null -> GmActionBar {
                    val fill = Modifier.weight(1f)
                    if (!outcome.released) GmButton("Back", onClick = viewModel::dismissOutcome, variant = ButtonVariant.Outline, size = ButtonSize.Large, modifier = fill)
                    GmButton("Next Vehicle", onClick = viewModel::nextVehicle, size = ButtonSize.Large, modifier = fill)
                }
                pass != null -> GmActionBar {
                    val fill = Modifier.weight(1f)
                    val canRelease = pass.isActive && !(state.mode == GateMode.Otp && pass.otpLocked)
                    if (canRelease) {
                        GmButton("Cancel", onClick = viewModel::nextVehicle, variant = ButtonVariant.Outline, size = ButtonSize.Large, enabled = !state.busy, modifier = fill)
                        GmButton("Release Vehicle", onClick = viewModel::release, size = ButtonSize.Large, loading = state.busy, modifier = fill)
                    } else {
                        GmButton("Next Vehicle", onClick = viewModel::nextVehicle, size = ButtonSize.Large, modifier = fill)
                    }
                }
            }
        },
    ) {
        when {
            outcome != null -> Outcome(outcome, pass)
            pass != null -> PassDetails(pass, state, viewModel.otp, onRelease = viewModel::release)
            else -> Find(state, viewModel)
        }
    }
}

/** Nothing on screen yet: the camera, and the pass number for release by OTP. */
@Composable
private fun Find(state: GateState, viewModel: GateViewModel) {
    val colors = GmTheme.colors
    GmPageColumn(maxWidth = GmLayout.formMaxWidth) {
        state.notice?.let { GmAlert(it, tone = Tone.Error) }
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f).clip(GmRadius.cardShape)
                .border(GmStroke.hairline, colors.border, GmRadius.cardShape),
            contentAlignment = Alignment.Center,
        ) {
            QrScanner(onScanned = viewModel::onScanned, modifier = Modifier.fillMaxSize()) { reason ->
                GmAlert(reason, tone = Tone.Info)
            }
            if (state.busy) GmSpinner()
        }
        Text("Check the plate and the receiver's ID, then scan the QR on the printed gate pass. The vehicle is marked delivered straight away.", style = GmType.bodySmall, color = colors.textMuted)
        GmCard(title = "Pass Number and OTP", description = "If the QR won't scan, find the pass by its number, then ask the receiver for the OTP.") {
            GmTextField(
                viewModel.number,
                label = "Gate Pass Number",
                kind = FieldKind.Code,
                inputTransformation = UpperCase,
                placeholder = "GP-0077",
                error = state.numberError,
                imeAction = ImeAction.Search,
                onImeAction = viewModel::find,
            )
            GmButton("Find Pass", onClick = viewModel::find, variant = ButtonVariant.Outline, leadingIcon = GmIcons.Search, loading = state.busy, fullWidth = true)
        }
    }
}

private val RELATIONS = mapOf(
    "owner" to "Owner", "family" to "Family Member", "driver" to "Driver",
    "company_representative" to "Company Representative", "other" to "Other",
)
private val ID_PROOFS = mapOf(
    "driving_licence" to "Driving Licence", "aadhaar" to "Aadhaar", "pan" to "PAN", "voter_id" to "Voter ID",
    "passport" to "Passport", "company_id" to "Company ID", "other" to "Other",
)

/** Why a pass found at the gate can't be released (the web's gate view words). Null for an active pass. */
internal fun blockedMessage(p: GatePassLookup): String? = when (p.state) {
    "used" -> "${p.number} was already used${formatDateTime(p.verifiedAt)?.let { " on $it" } ?: ""}."
    "revoked" -> "${p.number} was cancelled. Ask the service desk for the current gate pass."
    "not_ready" -> "${p.jobNumber} isn't cleared for delivery. Send the customer to the service desk."
    else -> null
}

/** "+91 98220 12345", as the web shows Indian mobiles. */
internal fun formatMobile(phone: String): String {
    val digits = phone.filter { it.isDigit() }
    val local = when {
        digits.length == 12 && digits.startsWith("91") -> digits.drop(2)
        digits.length == 10 -> digits
        else -> return phone
    }
    return "+91 ${local.take(5)} ${local.drop(5)}"
}

@Composable
private fun PassDetails(pass: GatePassLookup, state: GateState, otp: TextFieldState, onRelease: () -> Unit) {
    val colors = GmTheme.colors
    GmPageColumn(maxWidth = GmLayout.formMaxWidth) {
        blockedMessage(pass)?.let { GmAlert(it, tone = Tone.Error, title = "Don't Release") }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            GmPlate(pass.registrationNo, large = true)
            Text(pass.number, style = GmType.code, color = colors.textMuted)
        }
        ReceiverCard(pass)
        if (pass.isActive) {
            Text("Match the registration plate and the receiver's ID before releasing.", style = GmType.bodySmall, color = colors.textMuted)
            if (state.mode == GateMode.Otp) {
                if (pass.otpLocked) {
                    GmAlert("Too many wrong OTPs for ${pass.number}. The service desk must issue a new gate pass, or scan the printed QR.", tone = Tone.Error)
                } else {
                    GmTextField(
                        otp,
                        label = "OTP from the Receiver",
                        kind = FieldKind.Number,
                        inputTransformation = DigitsOnly(max = 6),
                        placeholder = "6 digits",
                        helper = "${pass.otpAttemptsLeft} ${if (pass.otpAttemptsLeft == 1) "attempt" else "attempts"} left · valid until ${formatDateTime(pass.otpExpiresAt) ?: "—"}",
                        error = state.otpError,
                        required = true,
                        imeAction = ImeAction.Done,
                        onImeAction = onRelease,
                    )
                }
            } else {
                GmAlert("${pass.number} hasn't been delivered yet. Release when the plate and ID match.", tone = Tone.Info)
            }
        }
    }
}

/** Who may take which vehicle: what the guard checks against the plate and the receiver's ID. */
@Composable
private fun ReceiverCard(pass: GatePassLookup) {
    GmCard {
        Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            GmKeyValue("Vehicle", listOfNotNull(pass.vehicle, pass.colour).joinToString(" · "))
            GmKeyValue("Owner", pass.customerName)
            GmKeyValue("Receiver", "${pass.receiverName} · ${RELATIONS[pass.relation] ?: pass.relation}")
            GmKeyValue(
                "Check ID",
                pass.idProofType?.let { type -> (ID_PROOFS[type] ?: type) + (pass.idProofLast4?.let { " ending $it" } ?: "") } ?: "Not recorded",
            )
            GmKeyValue("Mobile", formatMobile(pass.receiverPhone), numeric = true)
            GmKeyValue("Job ID", pass.jobNumber, mono = true)
        }
    }
}

@Composable
private fun Outcome(outcome: GateOutcome, pass: GatePassLookup?) {
    GmPageColumn(maxWidth = GmLayout.formMaxWidth) {
        if (outcome.released) {
            val vehicle = pass?.registrationNo ?: outcome.jobNumber
            GmAlert(
                "$vehicle · ${outcome.number} verified by ${if (outcome.method == "otp") "OTP" else "QR scan"}. The visit is closed.",
                tone = Tone.Success,
                title = "Vehicle Delivered",
            )
        } else {
            GmAlert(
                outcome.message ?: "The vehicle wasn't released. Send the customer to the service desk.",
                tone = Tone.Error,
                title = if (outcome.reason == GATE_UNCONFIRMED) "Not Confirmed" else "Not Released",
            )
        }
        pass?.let {
            GmPlate(it.registrationNo, large = true)
            ReceiverCard(it)
        }
    }
}
