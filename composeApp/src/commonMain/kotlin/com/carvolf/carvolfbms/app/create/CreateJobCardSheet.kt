package com.carvolf.carvolfbms.app.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.ButtonVariant
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmConfirmDialog
import com.carvolf.carvolfbms.app.ghostm.components.GmDateField
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmLoadingState
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmPlate
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmSpinner
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfbms.app.ghostm.components.GmKeyValue
import com.carvolf.carvolfbms.app.ui.Remote
import com.carvolf.carvolfbms.shared.api.JobCardFormOptions
import com.carvolf.carvolfbms.shared.api.JobCardLineOptions
import com.carvolf.carvolfbms.shared.create.LineKind
import com.carvolf.carvolfbms.shared.create.subtotalPaise
import com.carvolf.carvolfbms.shared.format.formatRupees
import com.carvolf.carvolfbms.shared.api.VehicleOption
import org.koin.compose.viewmodel.koinViewModel

/**
 * Create Job Card, as the web's, in a [GmFormSheet] over the screen it was started from: the vehicle, the visit,
 * then its services, parts and charges. Opens the Job ID and its job card at the chosen branch; inventory parts
 * reserve stock. [onCreated] gets the new job card's id.
 */
@Composable
fun CreateJobCardSheet(onDismiss: () -> Unit, onCreated: (id: String, message: String?) -> Unit) {
    CreateSheetScope { JobCardSheet(onDismiss, onCreated) }
}

@Composable
private fun JobCardSheet(onDismiss: () -> Unit, onCreated: (id: String, message: String?) -> Unit, viewModel: CreateJobCardViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val options by viewModel.options.collectAsStateWithLifecycle()
    val lineOptions by viewModel.lineOptions.collectAsStateWithLifecycle()
    LaunchedEffect(state.createdId) { state.createdId?.let { onCreated(it, state.createdMessage) } }
    val loaded = options.data

    GmFormSheet(
        "New Job Card",
        onDismiss = onDismiss,
        unsaved = with(state.form) { vehicle != null || odometer.isNotBlank() || workRequested.isNotBlank() || lines.isNotEmpty() }.let { if (it) "job card" else null },
        actions = if (loaded != null) ({
            GmButton("Create Job Card", onClick = { viewModel.create() }, size = ButtonSize.Large, loading = state.saving, modifier = Modifier.weight(1f))
        }) else null,
    ) {
        when {
            loaded == null && options.loading -> GmLoadingState()
            loaded == null -> GmErrorState(options.error ?: "Create Job Card couldn't be opened.", onRetry = viewModel::loadOptions)
            else -> Form(state, loaded, lineOptions, viewModel)
        }
    }

    state.openJob?.let { number ->
        GmConfirmDialog(
            title = "Open a second job?",
            description = "${state.form.vehicle?.registrationNo ?: "This vehicle"} already has an open job, $number. Open another job for it anyway?",
            confirmLabel = "Open Second Job",
            onConfirm = { viewModel.create(secondOpenJob = true) },
            onDismiss = viewModel::dismissOpenJob,
        )
    }
}

@Composable
private fun Form(state: JobCardCreateState, options: JobCardFormOptions, lineOptions: Remote<JobCardLineOptions>, viewModel: CreateJobCardViewModel) {
    val f = state.form
    val errors = state.fieldErrors
    val staff = listOf(GmOption("", "Not assigned")) + options.staff.map { GmOption(it.id, it.name) }
    GmPageColumn {
        state.error?.let { GmAlert(it, tone = Tone.Error) }
        GmSection("Vehicle") {
            val vehicle = f.vehicle
            if (vehicle != null) {
                GmCard(compact = true) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                            GmPlate(vehicle.registrationNo)
                            Text("${vehicle.make} ${vehicle.model}", style = GmType.bodyLarge, color = GmTheme.colors.textPrimary)
                            Text("${vehicle.customerName} · ${vehicle.customerPhone}", style = GmType.body, color = GmTheme.colors.textMuted)
                            vehicle.openJob?.let { Text("Open job ${it.jobNumber}", style = GmType.caption, color = GmTheme.colors.warningText) }
                        }
                        GmButton("Change", onClick = { viewModel.pick(null) }, variant = ButtonVariant.Ghost)
                    }
                }
            } else {
                VehicleSearch(state, onQuery = viewModel::search, onPick = viewModel::pick, error = errors["vehicleId"])
            }
        }
        GmSection("Visit") {
            GmFieldGroup {
                BoundTextField(
                    f.odometer, { v -> viewModel.edit { it.copy(odometer = v) } }, label = "Odometer", id = f.vehicle?.id ?: "odo",
                    kind = FieldKind.Number, inputTransformation = DigitsOnly(7), suffix = "km", required = true, error = errors["odometerIn"],
                )
                GmSelectField(
                    listOf(GmOption("", "Not recorded")) + options.fuelLevels.map { GmOption(it.key, it.label) },
                    f.fuel, { v -> viewModel.edit { it.copy(fuel = v) } }, label = "Fuel level", error = errors["fuelIn"],
                )
                GmSelectField(
                    options.sources.map { GmOption(it.key, it.label) },
                    f.source, { v -> viewModel.edit { it.copy(source = v) } }, label = "Source", required = true, error = errors["source"],
                )
                BoundTextField(
                    f.workRequested, { v -> viewModel.edit { it.copy(workRequested = v) } }, label = "Work requested", optional = true,
                    helper = "One point per line. Each becomes a task on the job card.", lines = 3, error = errors["complaint"],
                )
                GmSelectField(staff, f.advisorId, { v -> viewModel.edit { it.copy(advisorId = v) } }, label = "Service advisor", error = errors["advisorStaffId"])
                GmSelectField(staff, f.engineerId, { v -> viewModel.edit { it.copy(engineerId = v) } }, label = "Assigned engineer", error = errors["engineerStaffId"])
                GmDateField(f.expectedDate, { v -> viewModel.edit { it.copy(expectedDate = v) } }, label = "Expected delivery", error = errors["expectedDate"])
            }
        }
        GmSection("Services, Parts and Charges", description = "Optional. More can be added on the job card until work is complete.") {
            val catalogue = lineOptions.data
            when {
                f.vehicle == null -> Text("Find the vehicle first: parts are shown for its make and model.", style = GmType.body, color = GmTheme.colors.textMuted)
                catalogue == null && lineOptions.loading -> GmSpinner()
                catalogue == null -> GmAlert(lineOptions.error ?: "The catalogue couldn't be loaded.", tone = Tone.Error, action = { GmButton("Retry", onClick = viewModel::loadLineOptions, variant = ButtonVariant.Ghost, size = ButtonSize.Small) })
                else -> LinesEditor(
                    lines = f.lines,
                    services = catalogue.services,
                    parts = catalogue.parts,
                    errors = state.lineErrors,
                    withQuantity = { it == LineKind.Part },
                    onAddService = viewModel::addService,
                    onAddPart = viewModel::addPart,
                    onAddCharge = viewModel::addCharge,
                    onChange = viewModel::change,
                    onRemove = viewModel::remove,
                    error = errors["services"],
                    allowServices = catalogue.servicesEnabled,
                )
            }
        }
        if (f.lines.isNotEmpty()) GmSection("Discount and GST") {
            GmFieldGroup {
                Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.control), verticalAlignment = Alignment.Top) {
                    GmSelectField(DISCOUNT_MODES, f.discountMode, { v -> viewModel.edit { it.copy(discountMode = v) } }, label = "Discount", modifier = Modifier.weight(1f))
                    BoundTextField(
                        f.discountValue, { v -> viewModel.edit { it.copy(discountValue = v) } }, label = "Value", optional = true,
                        kind = FieldKind.Decimal, inputTransformation = DecimalOnly, error = errors["discountValue"], modifier = Modifier.weight(1f),
                    )
                }
                GmCheckbox(f.withGst, { v -> viewModel.edit { it.copy(withGst = v) } }, label = "Charge GST", description = "Without GST every line is charged at 0%.")
                BoundTextField(f.notes, { v -> viewModel.edit { it.copy(notes = v) } }, label = "Notes", optional = true, lines = 3, error = errors["notes"])
            }
            subtotalPaise(f.lines)?.let { GmKeyValue("Subtotal before discount and GST", formatRupees(it)) }
        }
    }
}

private val DISCOUNT_MODES = listOf(GmOption("amount", "₹ Amount"), GmOption("percent", "% Percent"))

@Composable
private fun VehicleSearch(state: JobCardCreateState, onQuery: (String) -> Unit, onPick: (VehicleOption) -> Unit, error: String?) {
    val query = rememberTextFieldState(state.query)
    LaunchedEffect(query) { snapshotFlow { query.text.toString() }.collect(onQuery) }
    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
        GmSearchField(query, placeholder = "Registration, mobile or owner name")
        if (error != null) Text(error, style = GmType.caption, color = GmTheme.colors.errorText)
        val results = state.results
        when {
            state.searching -> GmSpinner()
            state.searchError != null -> GmAlert(state.searchError, tone = Tone.Error)
            results == null -> Text("Type at least two characters.", style = GmType.caption, color = GmTheme.colors.textMuted)
            results.isEmpty() -> Text(
                "No vehicle matches. Add the vehicle and its owner on the web, then search again.",
                style = GmType.body, color = GmTheme.colors.textMuted,
            )
            else -> GmCard(contentPadding = false) {
                results.forEachIndexed { i, v ->
                    if (i > 0) GmDivider()
                    GmListRow(
                        title = v.registrationNo,
                        description = "${v.make} ${v.model} · ${v.customerName}",
                        meta = v.openJob?.let { "Open job ${it.jobNumber}" },
                        onClick = { onPick(v) },
                    )
                }
            }
        }
    }
}
