package com.carvolf.carvolfbms.app.create

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.BottomAppBar
import com.carvolf.carvolfbms.app.design.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import com.carvolf.carvolfbms.app.design.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carvolf.carvolfbms.app.design.components.AppScreen
import com.carvolf.carvolfbms.app.design.components.CheckboxRow
import com.carvolf.carvolfbms.app.design.components.ConfirmDialog
import com.carvolf.carvolfbms.app.design.components.DateField
import com.carvolf.carvolfbms.app.design.components.DigitsOnly
import com.carvolf.carvolfbms.app.design.components.ErrorState
import com.carvolf.carvolfbms.app.design.components.FieldKind
import com.carvolf.carvolfbms.app.design.components.InlineAlert
import com.carvolf.carvolfbms.app.design.components.KeyValueRow
import com.carvolf.carvolfbms.app.design.components.LoadingState
import com.carvolf.carvolfbms.app.design.components.NumberPlate
import com.carvolf.carvolfbms.app.design.components.Option
import com.carvolf.carvolfbms.app.design.components.PageSection
import com.carvolf.carvolfbms.app.design.components.ScreenColumn
import com.carvolf.carvolfbms.app.design.components.ScreenTopBar
import com.carvolf.carvolfbms.app.design.components.SectionCard
import com.carvolf.carvolfbms.app.design.components.SelectField
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.ui.Remote
import com.carvolf.carvolfbms.shared.api.JobCardFormOptions
import com.carvolf.carvolfbms.shared.api.JobCardLineOptions
import com.carvolf.carvolfbms.shared.create.LineKind
import com.carvolf.carvolfbms.shared.create.subtotalPaise
import com.carvolf.carvolfbms.shared.format.formatRupees
import com.carvolf.carvolfbms.shared.api.VehicleOption
import org.koin.compose.viewmodel.koinViewModel

/**
 * Create Job Card, as the web's: the vehicle, the visit, then its services, parts and charges. Opens the Job ID and
 * its job card at the chosen branch; inventory parts reserve stock. [onCreated] gets the new job card's id.
 */
@Composable
fun CreateJobCardScreen(onBack: () -> Unit, onCreated: (id: String, message: String?) -> Unit, viewModel: CreateJobCardViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val options by viewModel.options.collectAsStateWithLifecycle()
    val lineOptions by viewModel.lineOptions.collectAsStateWithLifecycle()
    LaunchedEffect(state.createdId) { state.createdId?.let { onCreated(it, state.createdMessage) } }
    val loaded = options.data

    AppScreen(
        topBar = { ScreenTopBar("New Job Card", onBack = onBack) },
        bottomBar = {
            if (loaded != null) BottomAppBar {
                Button(onClick = { viewModel.create() }, enabled = !state.saving, modifier = Modifier.weight(1f)) {
                    if (state.saving) CircularProgressIndicator(Modifier.size(ButtonDefaults.IconSize), strokeWidth = 2.dp, color = LocalContentColor.current)
                    else Text("Create Job Card")
                }
            }
        },
    ) {
        when {
            loaded == null && options.loading -> LoadingState()
            loaded == null -> ErrorState(options.error ?: "Create Job Card couldn't be opened.", onRetry = viewModel::loadOptions)
            else -> Form(state, loaded, lineOptions, viewModel)
        }
    }

    state.openJob?.let { number ->
        ConfirmDialog(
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
    val staff = listOf(Option("", "Not assigned")) + options.staff.map { Option(it.id, it.name) }
    ScreenColumn {
        state.error?.let { InlineAlert(it, tone = Tone.Error) }
        PageSection("Vehicle") {
            val vehicle = f.vehicle
            if (vehicle != null) {
                SectionCard(compact = true) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            NumberPlate(vehicle.registrationNo)
                            Text("${vehicle.make} ${vehicle.model}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text("${vehicle.customerName} · ${vehicle.customerPhone}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            vehicle.openJob?.let { Text("Open job ${it.jobNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.carVolf.warningText) }
                        }
                        TextButton(onClick = { viewModel.pick(null) }) { Text("Change") }
                    }
                }
            } else {
                VehicleSearch(state, onQuery = viewModel::search, onPick = viewModel::pick, error = errors["vehicleId"])
            }
        }
        PageSection("Visit") {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                BoundTextField(
                    f.odometer, { v -> viewModel.edit { it.copy(odometer = v) } }, label = "Odometer", id = f.vehicle?.id ?: "odo",
                    kind = FieldKind.Number, inputTransformation = DigitsOnly(7), suffix = "km", required = true, error = errors["odometerIn"],
                )
                SelectField(
                    listOf(Option("", "Not recorded")) + options.fuelLevels.map { Option(it.key, it.label) },
                    f.fuel, { v -> viewModel.edit { it.copy(fuel = v) } }, label = "Fuel level", error = errors["fuelIn"],
                )
                SelectField(
                    options.sources.map { Option(it.key, it.label) },
                    f.source, { v -> viewModel.edit { it.copy(source = v) } }, label = "Source", required = true, error = errors["source"],
                )
                BoundTextField(
                    f.workRequested, { v -> viewModel.edit { it.copy(workRequested = v) } }, label = "Work requested", optional = true,
                    helper = "One point per line. Each becomes a task on the job card.", lines = 3, error = errors["complaint"],
                )
                SelectField(staff, f.advisorId, { v -> viewModel.edit { it.copy(advisorId = v) } }, label = "Service advisor", error = errors["advisorStaffId"])
                SelectField(staff, f.engineerId, { v -> viewModel.edit { it.copy(engineerId = v) } }, label = "Assigned engineer", error = errors["engineerStaffId"])
                DateField(f.expectedDate, { v -> viewModel.edit { it.copy(expectedDate = v) } }, label = "Expected delivery", error = errors["expectedDate"])
            }
        }
        PageSection("Services, Parts and Charges", description = "Optional. More can be added on the job card until work is complete.") {
            val catalogue = lineOptions.data
            when {
                f.vehicle == null -> Text("Find the vehicle first: parts are shown for its make and model.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                catalogue == null && lineOptions.loading -> CircularProgressIndicator()
                catalogue == null -> InlineAlert(lineOptions.error ?: "The catalogue couldn't be loaded.", tone = Tone.Error, action = { TextButton(onClick = viewModel::loadLineOptions) { Text("Retry") } })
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
        if (f.lines.isNotEmpty()) PageSection("Discount and GST") {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.field)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.Top) {
                    SelectField(DISCOUNT_MODES, f.discountMode, { v -> viewModel.edit { it.copy(discountMode = v) } }, label = "Discount", modifier = Modifier.weight(1f))
                    BoundTextField(
                        f.discountValue, { v -> viewModel.edit { it.copy(discountValue = v) } }, label = "Value", optional = true,
                        kind = FieldKind.Decimal, inputTransformation = DecimalOnly, error = errors["discountValue"], modifier = Modifier.weight(1f),
                    )
                }
                CheckboxRow(f.withGst, { v -> viewModel.edit { it.copy(withGst = v) } }, label = "Charge GST", description = "Without GST every line is charged at 0%.")
                BoundTextField(f.notes, { v -> viewModel.edit { it.copy(notes = v) } }, label = "Notes", optional = true, lines = 3, error = errors["notes"])
            }
            subtotalPaise(f.lines)?.let { KeyValueRow("Subtotal before discount and GST", formatRupees(it)) }
        }
    }
}

private val DISCOUNT_MODES = listOf(Option("amount", "₹ Amount"), Option("percent", "% Percent"))

@Composable
private fun VehicleSearch(state: JobCardCreateState, onQuery: (String) -> Unit, onPick: (VehicleOption) -> Unit, error: String?) {
    val query = rememberTextFieldState(state.query)
    LaunchedEffect(query) { snapshotFlow { query.text.toString() }.collect(onQuery) }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        OutlinedTextField(
            state = query,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Registration, mobile or owner name") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = if (query.text.isNotEmpty()) ({ IconButton(onClick = { query.clearText() }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") } }) else null,
            keyboardOptions = FieldKind.Search.keyboardOptions,
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        val results = state.results
        when {
            state.searching -> CircularProgressIndicator()
            state.searchError != null -> InlineAlert(state.searchError, tone = Tone.Error)
            results == null -> Text("Type at least two characters.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            results.isEmpty() -> Text(
                "No vehicle matches. Add the vehicle and its owner on the web, then search again.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            else -> SectionCard(contentPadding = false) {
                results.forEachIndexed { i, v ->
                    if (i > 0) HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(v.registrationNo, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = {
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Text("${v.make} ${v.model} · ${v.customerName}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                v.openJob?.let {
                                    Text("Open job ${it.jobNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                            }
                        },
                        modifier = Modifier.clickable(onClick = { onPick(v) }),
                    )
                }
            }
        }
    }
}
