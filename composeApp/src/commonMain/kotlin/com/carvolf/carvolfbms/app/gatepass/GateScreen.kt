package com.carvolf.carvolfbms.app.gatepass

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.ButtonWithIconPadding
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import com.carvolf.carvolfbms.app.design.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.DigitsOnly
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.NumberPlate
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.UpperCase
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.Widths
import com.carvolf.carvolfbms.app.design.theme.mono
import com.carvolf.carvolfbms.app.ui.formatDateTime
import com.carvolf.carvolfbms.shared.api.GateOutcome
import com.carvolf.carvolfbms.shared.api.GatePassLookup
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The GP Scanner (delivery, edit): one vehicle at a time, as the web's gate view. Scan the QR on the printed
 * pass, or enter the pass number and the receiver's OTP; check the plate and ID; release. [startNumber] opens
 * it on a pass from the Gate Pass list.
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

    AppScreen(
        topBar = { ScreenTopBar("GP Scanner", onBack = onBack) },
        bottomBar = {
            when {
                outcome != null -> ActionBar {
                    val fill = Modifier.weight(1f)
                    if (!outcome.released) OutlinedButton(onClick = viewModel::dismissOutcome, modifier = fill) { Text("Back") }
                    Button(onClick = viewModel::nextVehicle, modifier = fill) { Text("Next Vehicle") }
                }
                pass != null -> ActionBar {
                    val fill = Modifier.weight(1f)
                    val canRelease = pass.isActive && !(state.mode == GateMode.Otp && pass.otpLocked)
                    if (canRelease) {
                        OutlinedButton(onClick = viewModel::nextVehicle, enabled = !state.busy, modifier = fill) { Text("Cancel") }
                        Button(onClick = viewModel::release, enabled = !state.busy, modifier = fill) {
                            if (state.busy) CircularProgressIndicator(Modifier.size(ButtonDefaults.IconSize), strokeWidth = 2.dp, color = LocalContentColor.current)
                            else Text("Release Vehicle")
                        }
                    } else {
                        Button(onClick = viewModel::nextVehicle, modifier = fill) { Text("Next Vehicle") }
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

/** The sticky bar under the gate's steps: its buttons share the width equally, the main action last. */
@Composable
private fun ActionBar(content: @Composable RowScope.() -> Unit) {
    BottomAppBar {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), content = content)
    }
}

/** Nothing on screen yet: the camera, and the pass number for release by OTP. */
@Composable
private fun Find(state: GateState, viewModel: GateViewModel) {
    val colorScheme = MaterialTheme.colorScheme
    ScreenColumn(maxWidth = Widths.form) {
        state.notice?.let { InlineAlert(it, tone = Tone.Error) }
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f).clip(MaterialTheme.shapes.medium)
                .border(Dp.Hairline, colorScheme.outlineVariant, MaterialTheme.shapes.medium),
            contentAlignment = Alignment.Center,
        ) {
            QrScanner(onScanned = viewModel::onScanned, modifier = Modifier.fillMaxSize()) { reason ->
                InlineAlert(reason, tone = Tone.Info)
            }
            if (state.busy) CircularProgressIndicator()
        }
        Text("Hold the QR on the printed gate pass inside the frame.", style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant)
        SectionCard(title = "Pass Number and OTP", description = "If the QR won't scan, find the pass by its number, then ask the receiver for the OTP.") {
            OutlinedTextField(
                state = viewModel.number,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Gate Pass Number") },
                placeholder = { Text("GP-0077") },
                supportingText = state.numberError?.let { { Text(it) } },
                isError = state.numberError != null,
                keyboardOptions = FieldKind.Code.keyboardOptions.copy(imeAction = ImeAction.Search),
                onKeyboardAction = KeyboardActionHandler { viewModel.find() },
                inputTransformation = UpperCase,
                lineLimits = TextFieldLineLimits.SingleLine,
            )
            OutlinedButton(
                onClick = viewModel::find,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.busy,
                contentPadding = ButtonWithIconPadding,
            ) {
                if (state.busy) {
                    CircularProgressIndicator(Modifier.size(ButtonDefaults.IconSize), strokeWidth = 2.dp, color = LocalContentColor.current)
                } else {
                    Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Find Pass")
                }
            }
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
    val colorScheme = MaterialTheme.colorScheme
    ScreenColumn(maxWidth = Widths.form) {
        blockedMessage(pass)?.let { InlineAlert(it, tone = Tone.Error, title = "Don't Release") }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            NumberPlate(pass.registrationNo, large = true)
            Text(pass.number, style = MaterialTheme.typography.bodyMedium.mono(), color = colorScheme.onSurfaceVariant)
        }
        SectionCard {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                KeyValueRow("Vehicle", listOfNotNull(pass.vehicle, pass.colour).joinToString(" · "))
                KeyValueRow("Owner", pass.customerName)
                KeyValueRow("Receiver", "${pass.receiverName} · ${RELATIONS[pass.relation] ?: pass.relation}")
                KeyValueRow(
                    "Check ID",
                    pass.idProofType?.let { type -> (ID_PROOFS[type] ?: type) + (pass.idProofLast4?.let { " ending $it" } ?: "") } ?: "Not recorded",
                )
                KeyValueRow("Mobile", formatMobile(pass.receiverPhone), numeric = true)
                KeyValueRow("Job ID", pass.jobNumber, mono = true)
            }
        }
        if (pass.isActive) {
            Text("Match the registration plate and the receiver's ID before releasing.", style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant)
            if (state.mode == GateMode.Otp) {
                if (pass.otpLocked) {
                    InlineAlert("Too many wrong OTPs for ${pass.number}. The service desk must issue a new gate pass, or scan the printed QR.", tone = Tone.Error)
                } else {
                    val helper = "${pass.otpAttemptsLeft} ${if (pass.otpAttemptsLeft == 1) "attempt" else "attempts"} left · valid until ${formatDateTime(pass.otpExpiresAt) ?: "—"}"
                    OutlinedTextField(
                        state = otp,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("OTP from the Receiver *") },
                        placeholder = { Text("6 digits") },
                        supportingText = { Text(state.otpError ?: helper) },
                        isError = state.otpError != null,
                        keyboardOptions = FieldKind.Number.keyboardOptions.copy(imeAction = ImeAction.Done),
                        onKeyboardAction = KeyboardActionHandler { onRelease() },
                        inputTransformation = DigitsOnly(max = 6),
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                }
            } else {
                InlineAlert("QR verified for ${pass.number}. Release when the plate and ID match.", tone = Tone.Info)
            }
        }
    }
}

@Composable
private fun Outcome(outcome: GateOutcome, pass: GatePassLookup?) {
    ScreenColumn(maxWidth = Widths.form) {
        if (outcome.released) {
            val vehicle = pass?.registrationNo ?: outcome.jobNumber
            InlineAlert(
                "$vehicle · ${outcome.number} verified by ${if (outcome.method == "otp") "OTP" else "QR scan"}. The visit is closed.",
                tone = Tone.Success,
                title = "Vehicle Released",
            )
        } else {
            InlineAlert(outcome.message ?: "The vehicle wasn't released. Send the customer to the service desk.", tone = Tone.Error, title = "Not Released")
        }
        pass?.let { NumberPlate(it.registrationNo, large = true) }
    }
}
