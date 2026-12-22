package com.carvolf.carvolfbms.app.vehicles

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.create.BoundTextField
import com.carvolf.carvolfbms.app.create.CreateSheetScope
import com.carvolf.carvolfbms.app.create.VehicleFields
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.DigitsOnly
import com.carvolf.carvolfbms.app.ghostm.components.FieldKind
import com.carvolf.carvolfbms.app.ghostm.components.GmAlert
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmDateField
import com.carvolf.carvolfbms.app.ghostm.components.GmErrorState
import com.carvolf.carvolfbms.app.ghostm.components.GmFieldGroup
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmLoadingState
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.app.ghostm.components.GmSection
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.VehicleDetail
import com.carvolf.carvolfbms.shared.api.VehicleMaster
import com.carvolf.carvolfbms.shared.create.VehicleForm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** [form] is null until the vehicle master is read. */
data class EditVehicleState(
    val form: VehicleForm? = null,
    /** Something differs from the saved vehicle. */
    val changed: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    /** The server's message once saved. */
    val saved: String? = null,
)

/** Edit Vehicle (vehicles/edit): sends only what changed. The owner isn't edited here. */
class EditVehicleViewModel(private val vehicle: VehicleDetail, private val api: ApiClient) : ViewModel() {
    private val _state = MutableStateFlow(EditVehicleState())
    val state: StateFlow<EditVehicleState> = _state
    private val loader = Loader<VehicleMaster>(viewModelScope)
    val master = loader.state
    private var before = VehicleForm()

    init {
        load()
    }

    fun load() = loader.load {
        api.customerVehicleOptions().master.also { m ->
            before = VehicleForm.of(vehicle, m)
            _state.update { it.copy(form = before) }
        }
    }

    fun edit(change: (VehicleForm) -> VehicleForm) {
        val m = loader.state.value.data ?: return
        _state.update { s ->
            val form = change(s.form ?: return@update s)
            s.copy(form = form, changed = form.changesFrom(before, m).isNotEmpty())
        }
    }

    fun save() {
        val m = loader.state.value.data ?: return
        val s = _state.value
        val changes = s.form?.changesFrom(before, m).orEmpty()
        if (s.saving || changes.isEmpty()) return
        _state.value = s.copy(saving = true, error = null, fieldErrors = emptyMap())
        viewModelScope.launch {
            try {
                val answer = api.updateVehicle(vehicle.id, changes)
                val taken = answer.data.existing
                _state.update {
                    if (taken != null) it.copy(
                        saving = false, error = "Nothing was saved. Check the registration number.",
                        fieldErrors = mapOf("registrationNo" to "${taken.registrationNo} is already in your garage (${taken.make} ${taken.model})."),
                    )
                    else it.copy(saving = false, saved = answer.message ?: "Vehicle updated.")
                }
            } catch (e: ApiException) {
                _state.update { it.copy(saving = false, error = e.message, fieldErrors = e.fieldErrors.mapValues { (_, v) -> v.first() }) }
            }
        }
    }
}

/** Edit Vehicle over its page. [onSaved] gets the server's message. */
@Composable
fun EditVehicleSheet(vehicle: VehicleDetail, onDismiss: () -> Unit, onSaved: (String) -> Unit) {
    CreateSheetScope { Sheet(vehicle, onDismiss, onSaved) }
}

@Composable
private fun Sheet(vehicle: VehicleDetail, onDismiss: () -> Unit, onSaved: (String) -> Unit, viewModel: EditVehicleViewModel = koinViewModel { parametersOf(vehicle) }) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val master by viewModel.master.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { state.saved?.let(onSaved) }
    val form = state.form
    val lists = master.data
    GmFormSheet(
        "Edit Vehicle",
        onDismiss = onDismiss,
        subtitle = vehicle.registrationNo,
        unsaved = if (state.changed) "edit" else null,
        actions = if (form == null) null else ({
            GmButton("Save Changes", onClick = viewModel::save, size = ButtonSize.Large, loading = state.saving, enabled = state.changed, modifier = Modifier.weight(1f))
        }),
    ) {
        when {
            form != null && lists != null -> GmPageColumn {
                state.error?.let { GmAlert(it, tone = Tone.Error) }
                GmSection("Vehicle Information") { VehicleFields(form, state.fieldErrors, lists, editing = true, edit = viewModel::edit) }
                GmSection("Documents and Service") { Documents(form, state.fieldErrors, viewModel::edit) }
            }
            master.loading -> GmLoadingState()
            else -> GmErrorState(master.error ?: "Edit Vehicle couldn't be opened.", onRetry = viewModel::load)
        }
    }
}

@Composable
private fun Documents(f: VehicleForm, errors: Map<String, String>, edit: ((VehicleForm) -> VehicleForm) -> Unit) {
    GmFieldGroup {
        BoundTextField(f.insuranceProvider, { v -> edit { it.copy(insuranceProvider = v) } }, label = "Insurance Company", id = "ins", placeholder = "e.g. ICICI Lombard", optional = true, error = errors["insuranceProvider"])
        BoundTextField(f.insurancePolicyNo, { v -> edit { it.copy(insurancePolicyNo = v) } }, label = "Policy Number", id = "policy", kind = FieldKind.Code, optional = true, error = errors["insurancePolicyNo"])
        DateField(f.insuranceExpiry, "Insurance Expiry", errors["insuranceExpiry"]) { v -> edit { it.copy(insuranceExpiry = v) } }
        DateField(f.pucExpiry, "PUC Expiry", errors["pucExpiry"]) { v -> edit { it.copy(pucExpiry = v) } }
        DateField(f.rcExpiry, "RC Expiry", errors["rcExpiry"]) { v -> edit { it.copy(rcExpiry = v) } }
        DateField(f.warrantyExpiry, "Warranty Expiry", errors["warrantyExpiry"]) { v -> edit { it.copy(warrantyExpiry = v) } }
        DateField(f.nextServiceDue, "Next Service Date", errors["nextServiceDue"]) { v -> edit { it.copy(nextServiceDue = v) } }
        BoundTextField(
            f.nextServiceKm, { v -> edit { it.copy(nextServiceKm = v) } }, label = "Next Service Reading", id = "next-km", kind = FieldKind.Number,
            inputTransformation = DigitsOnly(7), placeholder = "e.g. 50000", suffix = "km", optional = true, error = errors["nextServiceKm"],
        )
        BoundTextField(f.notes, { v -> edit { it.copy(notes = v) } }, label = "Notes", id = "notes", optional = true, lines = 3, error = errors["notes"])
    }
}

@Composable
private fun DateField(value: String, label: String, error: String?, onPick: (String) -> Unit) {
    GmDateField(value.takeIf { it.isNotEmpty() }?.let(LocalDate::parse), { onPick(it.toString()) }, label = label, error = error)
}
