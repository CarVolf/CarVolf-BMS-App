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
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmCard
import com.carvolf.carvolfbms.app.ghostm.components.GmCheckbox
import com.carvolf.carvolfbms.app.ghostm.components.GmDateField
import com.carvolf.carvolfbms.app.ghostm.components.GmDivider
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmListRow
import com.carvolf.carvolfbms.app.ghostm.components.GmLoadingState
import com.carvolf.carvolfbms.app.ghostm.components.GmOption
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmPlate
import com.carvolf.carvolfbms.app.ghostm.components.GmRadioGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmSearchField
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.components.GmSelectField
import com.carvolf.carvolfbms.app.ghostm.components.GmSpinner
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.gatepass.formatMobile
import com.carvolf.carvolfbms.app.ui.Remote
import com.carvolf.carvolfbms.shared.api.CustomerVehicleOptions
import com.carvolf.carvolfbms.shared.api.JobCardFormOptions
import com.carvolf.carvolfbms.shared.api.OwnerOption
import com.carvolf.carvolfbms.shared.api.VehicleOption
import com.carvolf.carvolfbms.shared.create.BROUGHT_BY_RELATIONS
import com.carvolf.carvolfbms.shared.create.Party
import com.carvolf.carvolfbms.shared.create.ownerOf
import com.carvolf.carvolfbms.shared.create.partyChoices
import com.carvolf.carvolfbms.shared.create.partyLabel
import com.carvolf.carvolfbms.shared.create.sharesMobile
import org.koin.compose.viewmodel.koinViewModel

/**
 * Create Job Card, as the web's, in a [GmFormSheet] over the screen it was started from: the vehicle and who the visit
 * is for, then the visit and notes. Opens the Job ID and its job card at the chosen branch; services, parts and charges
 * are added on the job card afterwards. [onCreated] gets the new job card's id and the server's "Job Card … created."
 * message. [canFindCustomer] (vehicles/view) offers a customer other than the owner; [canChangeOwner] (vehicles/edit)
 * allows "Sold to …".
 */
@Composable
fun CreateJobCardSheet(
    onDismiss: () -> Unit,
    onCreated: (id: String, message: String?) -> Unit,
    canFindCustomer: Boolean = true,
    canChangeOwner: Boolean = false,
    canRegisterVehicle: Boolean = false,
    canCreateCustomer: Boolean = false,
) {
    CreateSheetScope { JobCardSheet(onDismiss, onCreated, Rights(canFindCustomer, canChangeOwner, canRegisterVehicle, canCreateCustomer)) }
}

/** [registerVehicle]: vehicles/create; [createCustomer]: customers/create, for a new owner when registering. */
private data class Rights(val findCustomer: Boolean, val changeOwner: Boolean, val registerVehicle: Boolean = false, val createCustomer: Boolean = false)

@Composable
private fun JobCardSheet(onDismiss: () -> Unit, onCreated: (id: String, message: String?) -> Unit, rights: Rights, viewModel: CreateJobCardViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val options by viewModel.options.collectAsStateWithLifecycle()
    val registerOptions by viewModel.registrar.options.collectAsStateWithLifecycle()
    val register by viewModel.registrar.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.createdId) { state.createdId?.let { onCreated(it, state.createdMessage) } }
    val loaded = options.data

    GmFormSheet(
        "New Job Card",
        onDismiss = onDismiss,
        unsaved = with(state.form) { vehicle != null || odometer.isNotBlank() || workRequested.isNotBlank() || notes.isNotBlank() }.let { if (it) "job card" else null },
        actions = when {
            loaded == null -> null
            // Registering: the sheet's one primary button saves the vehicle; the job card comes after.
            state.registering -> ({
                GmButton("Register Vehicle", onClick = { viewModel.registrar.register() }, size = ButtonSize.Large, loading = register.saving, enabled = registerOptions.data != null, modifier = Modifier.weight(1f))
            })
            else -> ({
                GmButton("Create Job Card", onClick = viewModel::create, size = ButtonSize.Large, loading = state.saving, modifier = Modifier.weight(1f))
            })
        },
    ) {
        when {
            loaded == null && options.loading -> GmLoadingState()
            loaded == null -> GmErrorState(options.error ?: "Create Job Card couldn't be opened.", onRetry = viewModel::loadOptions)
            else -> Form(state, loaded, rights, register, registerOptions, viewModel)
        }
    }
}

@Composable
private fun Form(state: JobCardCreateState, options: JobCardFormOptions, rights: Rights, register: RegisterState, registerOptions: Remote<CustomerVehicleOptions>, viewModel: CreateJobCardViewModel) {
    val f = state.form
    val errors = state.fieldErrors
    val staff = listOf(GmOption("", "Not assigned")) + options.staff.map { GmOption(it.id, it.name) }
    GmPageColumn {
        state.error?.let { GmAlert(it, tone = Tone.Error) }
        state.notice?.let { GmAlert(it, tone = Tone.Success) }
        if (state.registering) {
            // As the web: Find Vehicle stays a step away, and the visit waits until the vehicle exists.
            GmButton("Back to Vehicle Search", onClick = viewModel::closeRegister, variant = ButtonVariant.Ghost)
            RegisterVehicleForm(register, registerOptions, rights.findCustomer, rights.createCustomer, viewModel.registrar, useExistingLabel = "Use This Vehicle", onUseExisting = viewModel::useExisting)
            return@GmPageColumn
        }
        GmSection("Vehicle") {
            val vehicle = f.vehicle
            if (vehicle != null) {
                GmCard(compact = true) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                            GmPlate(vehicle.registrationNo)
                            Text("${vehicle.make} ${vehicle.model}", style = GmType.bodyLarge, color = GmTheme.colors.textPrimary)
                            Text("Current owner: ${vehicle.customerName} · ${vehicle.customerPhone}", style = GmType.body, color = GmTheme.colors.textMuted)
                        }
                        GmButton("Change", onClick = { viewModel.pick(null) }, variant = ButtonVariant.Ghost)
                    }
                }
                // As on the web: warn as soon as the vehicle is picked, and confirm a second job before creating.
                (vehicle.openJob?.jobNumber ?: state.openJob)?.let { number ->
                    GmAlert("${vehicle.registrationNo} already has an open job, $number. Continue only if this is a separate visit.", tone = Tone.Warning)
                    GmCheckbox(f.allowSecondOpenJob, { v -> viewModel.edit { it.copy(allowSecondOpenJob = v) } }, label = "Start a second job for this vehicle")
                }
                VisitCustomer(state, vehicle, rights, viewModel)
                f.customer?.let { Ownership(f, vehicle, it, rights, errors, viewModel) }
            } else {
                VehicleSearch(state, onQuery = viewModel::search, onPick = viewModel::pick, error = errors["vehicleId"], onRegister = if (rights.registerVehicle) viewModel::openRegister else null)
            }
        }
        GmSection("Visit") {
            GmFieldGroup {
                BoundTextField(
                    f.odometer, { v -> viewModel.edit { it.copy(odometer = v) } }, label = "Odometer (km)", id = f.vehicle?.id ?: "odo",
                    kind = FieldKind.Number, inputTransformation = DigitsOnly(7), placeholder = "45210", required = true,
                    helper = f.vehicle?.lastOdometerKm?.let { "Last saved: $it km" }, error = errors["odometerIn"],
                )
                GmSelectField(
                    options.sources.map { GmOption(it.key, it.label) },
                    f.source, { v -> viewModel.edit { it.copy(source = v) } }, label = "Source", required = true, error = errors["source"],
                )
                BoundTextField(
                    f.workRequested, { v -> viewModel.edit { it.copy(workRequested = v) } }, label = "Work Requested", optional = true,
                    placeholder = "Periodic service at 45,000 km",
                    helper = "One point per line, in the customer's words. Each becomes a task on the Job Card.", lines = 3, error = errors["complaint"],
                )
                GmSelectField(staff, f.advisorId, { v -> viewModel.edit { it.copy(advisorId = v) } }, label = "Service Advisor", error = errors["advisorStaffId"])
                GmSelectField(staff, f.engineerId, { v -> viewModel.edit { it.copy(engineerId = v) } }, label = "Assigned Engineer", error = errors["engineerStaffId"])
                GmDateField(f.expectedDate, { v -> viewModel.edit { it.copy(expectedDate = v) } }, label = "Expected Delivery", error = errors["expectedDate"])
            }
        }
        GmFieldGroup {
            BoundTextField(
                f.notes, { v -> viewModel.edit { it.copy(notes = v) } }, label = "Notes", optional = true, lines = 3,
                placeholder = "Customer will collect after 6 pm. Keep the old brake pads.",
                helper = "Instructions for the workshop. Shown on the Job Card.", error = errors["notes"],
            )
        }
        Text("Add services, parts, charges and inspection points on the Job Card once it's created.", style = GmType.caption, color = GmTheme.colors.textMuted)
    }
}

@Composable
private fun VehicleSearch(state: JobCardCreateState, onQuery: (String) -> Unit, onPick: (VehicleOption) -> Unit, error: String?, onRegister: (() -> Unit)?) {
    val query = rememberTextFieldState(state.query)
    LaunchedEffect(query) { snapshotFlow { query.text.toString() }.collect(onQuery) }
    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
        GmSearchField(query, placeholder = "MH 12 AB 3456 or 98290 12345")
        if (error != null) Text(error, style = GmType.caption, color = GmTheme.colors.errorText)
        val results = state.results
        when {
            state.searching -> GmSpinner()
            state.searchError != null -> GmAlert(state.searchError, tone = Tone.Error)
            results == null -> Text(
                "Registration number, VIN, owner's mobile or owner's name. A mobile lists every vehicle that customer owns.",
                style = GmType.caption, color = GmTheme.colors.textMuted,
            )
            results.isEmpty() -> Text(
                if (onRegister != null) "No vehicle matches. Register it below." else "No vehicle matches. Registering a new vehicle needs the Vehicles create right.",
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
        // As the web: a vehicle not in the garage is registered here, with its owner, then picked.
        if (onRegister != null) GmButton("Register New Vehicle", onClick = onRegister, variant = ButtonVariant.Outline)
    }
}

/** Step 2, as the web's: the customer for this visit, the owner unless the person searches for someone else. */
@Composable
private fun VisitCustomer(state: JobCardCreateState, vehicle: VehicleOption, rights: Rights, viewModel: CreateJobCardViewModel) {
    val customer = state.form.customer
    val colors = GmTheme.colors
    if (customer != null) {
        val owner = customer.id == vehicle.customerId
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                Text("Customer for this visit: ${if (owner) "The owner" else customer.name}", style = GmType.body, color = colors.textPrimary)
                if (!owner) Text(listOf(customer.code, formatMobile(customer.phone)).filter { it.isNotBlank() }.joinToString(" · "), style = GmType.caption, color = colors.textMuted)
            }
            if (rights.findCustomer) GmButton(if (owner) "Different Customer" else "Change", onClick = { viewModel.chooseCustomer(null) }, variant = ButtonVariant.Ghost)
        }
        return
    }
    val query = rememberTextFieldState(state.ownerQuery)
    LaunchedEffect(query) { snapshotFlow { query.text.toString() }.collect(viewModel::searchOwners) }
    Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
        Text("Find Customer", style = GmType.label, color = colors.textPrimary)
        GmSearchField(query, placeholder = "98290 12345 or Ravi Sharma")
        state.fieldErrors["customer"]?.let { Text(it, style = GmType.caption, color = colors.errorText) }
        Text("Mobile number or name. Customers sharing a number are all listed: check the name before choosing.", style = GmType.caption, color = colors.textMuted)
        GmButton("Use Current Owner", onClick = { viewModel.chooseCustomer(ownerOf(vehicle)) }, variant = ButtonVariant.Outline)
        val results = state.ownerResults
        when {
            state.ownerSearching -> GmSpinner()
            state.ownerSearchError != null -> GmAlert(state.ownerSearchError, tone = Tone.Error)
            results == null -> Unit
            results.isEmpty() -> Text("No customer matches.", style = GmType.body, color = colors.textMuted)
            else -> {
                if (sharesMobile(results)) GmAlert("Several customers share this mobile number. Choose the right person by name and customer ID.", tone = Tone.Warning)
                GmCard(contentPadding = false) {
                    results.forEachIndexed { i, c ->
                        if (i > 0) GmDivider()
                        GmListRow(
                            title = c.name,
                            description = listOf(c.code, formatMobile(c.phone)).filter { it.isNotBlank() }.joinToString(" · "),
                            onClick = { viewModel.chooseCustomer(c) },
                        )
                    }
                }
            }
        }
    }
}

/** Step 3, as the web's: how [customer] relates to the vehicle, and who brought it when it isn't the owner. */
@Composable
private fun Ownership(f: JobCardForm, vehicle: VehicleOption, customer: OwnerOption, rights: Rights, errors: Map<String, String>, viewModel: CreateJobCardViewModel) {
    val owner = customer.id == vehicle.customerId
    GmRadioGroup(
        partyChoices(vehicle, customer).map { p ->
            GmOption(
                p, partyLabel(p, vehicle, customer),
                description = if (p == Party.NewOwner && !rights.changeOwner) "Changing a vehicle's owner needs the Vehicles edit right." else null,
                enabled = p != Party.NewOwner || rights.changeOwner,
            )
        },
        f.party, viewModel::chooseParty, label = "Who brought the vehicle", required = true,
        error = errors["party"] ?: errors["partyCustomerId"],
    )
    when (f.party) {
        Party.NewOwner -> GmCheckbox(
            f.confirmedNewOwner, viewModel::confirmNewOwner,
            label = "Make ${customer.name} the owner of ${vehicle.registrationNo}",
            description = "${vehicle.customerName} is kept in the ownership history. Earlier job cards and invoices don't change.",
            error = errors["confirm"],
        )
        Party.BroughtBy -> GmFieldGroup {
            if (owner) {
                BoundTextField(
                    f.broughtBy.name, { v -> viewModel.editBroughtBy { it.copy(name = v) } }, label = "Name", id = "brought-name",
                    kind = FieldKind.Name, placeholder = "Suresh Kumar", required = true, error = errors["broughtByName"],
                )
                BoundTextField(
                    f.broughtBy.phone, { v -> viewModel.editBroughtBy { it.copy(phone = v) } }, label = "Mobile Number", id = "brought-phone",
                    kind = FieldKind.Phone, inputTransformation = DigitsOnly(10), prefix = "+91", placeholder = "98290 12345", required = true,
                    error = errors["broughtByPhone"],
                )
            }
            GmSelectField(
                BROUGHT_BY_RELATIONS.map { (key, label) -> GmOption(key, label) },
                f.broughtBy.relation.ifEmpty { null }, { v -> viewModel.editBroughtBy { it.copy(relation = v) } },
                label = "Relationship With Owner", required = true, error = errors["broughtByRelation"],
            )
            GmCheckbox(f.broughtBy.authorized, { v -> viewModel.editBroughtBy { it.copy(authorized = v) } }, label = "Authorised by owner")
            Text("${vehicle.customerName} stays the owner and is billed.", style = GmType.caption, color = GmTheme.colors.textMuted)
        }
        else -> Unit
    }
}
