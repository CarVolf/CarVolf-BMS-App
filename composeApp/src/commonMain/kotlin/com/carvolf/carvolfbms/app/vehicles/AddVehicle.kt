package com.carvolf.carvolfbms.app.vehicles

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.create.CreateSheetScope
import com.carvolf.carvolfbms.app.create.RegisterForm
import com.carvolf.carvolfbms.app.create.RegisterVehicleForm
import com.carvolf.carvolfbms.app.create.VehicleRegistrar
import com.carvolf.carvolfbms.app.ghostm.components.ButtonSize
import com.carvolf.carvolfbms.app.ghostm.components.GmButton
import com.carvolf.carvolfbms.app.ghostm.components.GmFormSheet
import com.carvolf.carvolfbms.app.ghostm.components.GmPageColumn
import com.carvolf.carvolfbms.shared.api.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.compose.viewmodel.koinViewModel

/** The vehicle just added: its id and the server's message. */
data class AddedVehicle(val id: String, val message: String?)

/** Add Vehicle: the vehicle and its owner, an existing customer or a new one (vehicles/create). */
class AddVehicleViewModel(api: ApiClient) : ViewModel() {
    private val _added = MutableStateFlow<AddedVehicle?>(null)
    val added: StateFlow<AddedVehicle?> = _added
    val registrar = VehicleRegistrar(api, viewModelScope) { vehicle, message ->
        _added.value = AddedVehicle(vehicle.id, message ?: "${vehicle.registrationNo} added.")
    }

    init {
        registrar.start()
    }
}

/**
 * Add Vehicle over the current screen. [onOpen] opens a vehicle's page: the one just added, with the server's message,
 * or, without one, the vehicle that already has the registration.
 */
@Composable
fun AddVehicleSheet(onDismiss: () -> Unit, onOpen: (id: String, message: String?) -> Unit, canCreateCustomer: Boolean) {
    CreateSheetScope { Sheet(onDismiss, onOpen, canCreateCustomer) }
}

@Composable
private fun Sheet(onDismiss: () -> Unit, onOpen: (id: String, message: String?) -> Unit, canCreateCustomer: Boolean, viewModel: AddVehicleViewModel = koinViewModel()) {
    val registrar = viewModel.registrar
    val state by registrar.state.collectAsStateWithLifecycle()
    val options by registrar.options.collectAsStateWithLifecycle()
    val added by viewModel.added.collectAsStateWithLifecycle()
    LaunchedEffect(added) { added?.let { onOpen(it.id, it.message) } }
    GmFormSheet(
        "Add Vehicle",
        onDismiss = onDismiss,
        unsaved = if (state.form != RegisterForm()) "vehicle" else null,
        actions = if (options.data == null) null else ({
            GmButton("Add Vehicle", onClick = { registrar.register() }, size = ButtonSize.Large, loading = state.saving, modifier = Modifier.weight(1f))
        }),
    ) {
        val form = @Composable {
            RegisterVehicleForm(
                state, options, canFindCustomer = true, canCreateCustomer = canCreateCustomer, registrar = registrar,
                useExistingLabel = "Open This Vehicle", onUseExisting = { onOpen(it.id, null) },
            )
        }
        // Loading and error fill the sheet; only the form scrolls.
        if (options.data == null) form() else GmPageColumn { form() }
    }
}
