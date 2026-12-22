package com.carvolf.carvolfbms.app.create

import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.CustomerVehicleBody
import com.carvolf.carvolfbms.shared.api.CustomerVehicleOptions
import com.carvolf.carvolfbms.shared.api.DuplicateCustomer
import com.carvolf.carvolfbms.shared.api.ExistingVehicle
import com.carvolf.carvolfbms.shared.api.NewCustomerBody
import com.carvolf.carvolfbms.shared.api.OwnerOption
import com.carvolf.carvolfbms.shared.api.VehicleOption
import com.carvolf.carvolfbms.shared.create.VehicleForm
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Register Vehicle, as typed: the vehicle, then its owner (an existing customer or a new one). Empty text means not given. */
data class RegisterForm(
    val vehicle: VehicleForm = VehicleForm(),
    /** An existing customer who owns it; null with [newCustomer] for someone new. */
    val owner: OwnerOption? = null,
    val newCustomer: Boolean = false,
    val type: String = "individual",
    val name: String = "",
    val companyName: String = "",
    val gstin: String = "",
    val phone: String = "",
    val whatsappSame: Boolean = true,
    val whatsapp: String = "",
    val email: String = "",
    val channel: String = "whatsapp",
    val address: String = "",
    val stateId: String? = null,
    val cityId: String? = null,
    val pincode: String = "",
)

data class RegisterState(
    val form: RegisterForm = RegisterForm(),
    val saving: Boolean = false,
    val error: String? = null,
    /** Keyed as the server sends them: vehicle.make, customer.phone… */
    val fieldErrors: Map<String, String> = emptyMap(),
    /** Customers already using the new customer's mobile; nothing was created. */
    val duplicates: List<DuplicateCustomer>? = null,
    /** The registration is already in the garage; nothing was created. */
    val existing: ExistingVehicle? = null,
    /** The search for an existing customer to own it. */
    val ownerQuery: String = "",
    val ownerResults: List<OwnerOption>? = null,
    val ownerSearching: Boolean = false,
    val ownerSearchError: String? = null,
)

/**
 * Registers a vehicle, as the web's form: used by Add Vehicle and by Register Vehicle inside New Job Card, each in its
 * view model's [scope]. [onRegistered] gets the new vehicle and the server's message.
 */
class VehicleRegistrar(
    private val api: ApiClient,
    private val scope: CoroutineScope,
    private val onRegistered: (vehicle: VehicleOption, message: String?) -> Unit,
) {
    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state
    private val loader = Loader<CustomerVehicleOptions>(scope)
    val options = loader.state
    private var ownerSearch: Job? = null

    /** A blank form, with [registrationNo] filled in; reads the vehicle master the first time. */
    fun start(registrationNo: String = "") {
        if (loader.state.value.data == null) loadOptions()
        ownerSearch?.cancel()
        _state.value = RegisterState(form = RegisterForm(vehicle = VehicleForm(registrationNo = registrationNo)))
    }

    fun loadOptions() = loader.load { api.customerVehicleOptions() }

    fun edit(change: (RegisterForm) -> RegisterForm) = _state.update { it.copy(form = change(it.form), duplicates = null, existing = null) }

    fun editVehicle(change: (VehicleForm) -> VehicleForm) = edit { it.copy(vehicle = change(it.vehicle)) }

    /** The owner: an existing customer, or null to search again. */
    fun chooseOwner(owner: OwnerOption?) = _state.update {
        it.copy(form = it.form.copy(owner = owner, newCustomer = false), duplicates = null).withoutOwnerSearch()
    }

    fun startNewCustomer() = _state.update {
        it.copy(form = it.form.copy(owner = null, newCustomer = true), duplicates = null).withoutOwnerSearch()
    }

    /** A customer already using the mobile: register the vehicle to them instead of adding someone new. */
    fun useDuplicate(c: DuplicateCustomer) {
        chooseOwner(OwnerOption(c.id, c.name, c.code, _state.value.form.phone))
        register()
    }

    fun fail(message: String) = _state.update { it.copy(error = message) }

    /** Searches customers by mobile or name after a short pause in typing, from two characters, as the web's. */
    fun searchOwners(query: String) {
        _state.update { it.copy(ownerQuery = query) }
        ownerSearch?.cancel()
        if (query.trim().length < 2) {
            _state.update { it.copy(ownerResults = null, ownerSearching = false, ownerSearchError = null) }
            return
        }
        ownerSearch = scope.launch {
            delay(300)
            _state.update { it.copy(ownerSearching = true, ownerSearchError = null) }
            try {
                val found = api.searchOwners(query.trim())
                _state.update { it.copy(ownerResults = found, ownerSearching = false) }
            } catch (e: ApiException) {
                _state.update { it.copy(ownerSearching = false, ownerSearchError = e.message) }
            }
        }
    }

    private fun RegisterState.withoutOwnerSearch(): RegisterState {
        ownerSearch?.cancel()
        return copy(ownerQuery = "", ownerResults = null, ownerSearching = false, ownerSearchError = null)
    }

    /** Saves the vehicle (and a new customer). [allowDuplicatePhone] after the person confirms. */
    fun register(allowDuplicatePhone: Boolean = false) {
        val s = _state.value
        val master = loader.state.value.data?.master ?: return
        if (s.saving) return
        val f = s.form
        if (f.owner == null && !f.newCustomer) {
            _state.value = s.copy(error = "Choose the owner: search an existing customer, or add a new one.", fieldErrors = mapOf("owner" to "Choose the owner."))
            return
        }
        val body = CustomerVehicleBody(
            existingCustomerId = f.owner?.id.orEmpty(),
            vehicle = f.vehicle.toNewVehicle(master),
            customer = if (f.owner == null) NewCustomerBody(
                type = f.type, name = f.name.trim(), companyName = f.companyName.trim(), gstin = f.gstin.trim(), phone = f.phone.trim(),
                whatsappSame = f.whatsappSame, whatsapp = if (f.whatsappSame) "" else f.whatsapp.trim(), email = f.email.trim(),
                preferredChannel = f.channel, addressLine1 = f.address.trim(), stateId = f.stateId.orEmpty(), cityId = f.cityId.orEmpty(),
                pincode = f.pincode.trim(),
            ) else null,
            allowDuplicatePhone = allowDuplicatePhone,
        )
        _state.value = s.copy(saving = true, error = null, fieldErrors = emptyMap(), duplicates = null, existing = null)
        scope.launch {
            try {
                val saved = api.registerVehicle(body)
                val d = saved.data
                val vehicle = d.asVehicleOption()
                _state.update {
                    it.copy(
                        saving = false, duplicates = d.duplicates, existing = d.existing,
                        error = if (d.duplicates == null && d.existing == null && vehicle == null) "The vehicle couldn't be read back. Search for it." else null,
                    )
                }
                if (vehicle != null) onRegistered(vehicle, saved.message)
            } catch (e: ApiException) {
                val message = if (e.code == ApiException.NETWORK) "The connection dropped. Search for this vehicle before registering it again: it may have been added." else e.message
                _state.update { it.copy(saving = false, error = message, fieldErrors = e.fieldErrors.mapValues { (_, v) -> v.first() }) }
            }
        }
    }
}
