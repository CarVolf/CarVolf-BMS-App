package com.carvolf.carvolfbms.app.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.CreateJobCardBody
import com.carvolf.carvolfbms.shared.api.CustomerVehicleBody
import com.carvolf.carvolfbms.shared.api.CustomerVehicleOptions
import com.carvolf.carvolfbms.shared.api.DuplicateCustomer
import com.carvolf.carvolfbms.shared.api.ExistingVehicle
import com.carvolf.carvolfbms.shared.api.NewCustomerBody
import com.carvolf.carvolfbms.shared.api.NewVehicleBody
import com.carvolf.carvolfbms.shared.api.JobCardFormOptions
import com.carvolf.carvolfbms.shared.api.OwnerOption
import com.carvolf.carvolfbms.shared.api.VehicleOption
import com.carvolf.carvolfbms.shared.create.BroughtBy
import com.carvolf.carvolfbms.shared.create.Party
import com.carvolf.carvolfbms.shared.create.checkParty
import com.carvolf.carvolfbms.shared.create.defaultParty
import com.carvolf.carvolfbms.shared.create.ownerOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** What Create Job Card holds as typed. Empty text means not chosen. */
data class JobCardForm(
    val vehicle: VehicleOption? = null,
    val odometer: String = "",
    val source: String = "walk_in",
    val workRequested: String = "",
    val advisorId: String = "",
    val engineerId: String = "",
    val expectedDate: LocalDate? = null,
    val notes: String = "",
    /** "Start a second job for this vehicle", ticked when the vehicle already has an open job. */
    val allowSecondOpenJob: Boolean = false,
    /** The customer for this visit: the owner when the vehicle is picked, null while searching for someone else. */
    val customer: OwnerOption? = null,
    /** How [customer] relates to the vehicle; null until chosen (the owner starts as Same Owner). */
    val party: Party? = null,
    /** New Owner: "Make … the owner of …" ticked. */
    val confirmedNewOwner: Boolean = false,
    val broughtBy: BroughtBy = BroughtBy(),
)

/** Register Vehicle, as typed: the vehicle, then its owner (an existing customer or a new one). Empty text means not given. */
data class RegisterForm(
    val registrationNo: String = "",
    /** Typing the brand and model by hand, for one not in the Vehicle Master. */
    val manual: Boolean = false,
    val makeId: String? = null,
    val make: String = "",
    val modelId: String? = null,
    val model: String = "",
    val variantId: String? = null,
    val variant: String = "",
    val fuel: String = "",
    val transmission: String = "",
    val colour: String = "",
    val year: String = "",
    val odometer: String = "",
    val vin: String = "",
    val engineNo: String = "",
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
    val open: Boolean = false,
    val form: RegisterForm = RegisterForm(),
    val saving: Boolean = false,
    val error: String? = null,
    /** Keyed as the server sends them: vehicle.make, customer.phone… */
    val fieldErrors: Map<String, String> = emptyMap(),
    /** Customers already using the new customer's mobile; nothing was created. */
    val duplicates: List<DuplicateCustomer>? = null,
    /** The registration is already in the garage; nothing was created. */
    val existing: ExistingVehicle? = null,
)

data class JobCardCreateState(
    val form: JobCardForm = JobCardForm(),
    val query: String = "",
    val results: List<VehicleOption>? = null,
    val searching: Boolean = false,
    val searchError: String? = null,
    val saving: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    /** An open job the server found that the search result didn't show (one opened meanwhile). */
    val openJob: String? = null,
    /** Customer for this visit, searching for someone other than the owner. */
    val ownerQuery: String = "",
    val ownerResults: List<OwnerOption>? = null,
    val ownerSearching: Boolean = false,
    val ownerSearchError: String? = null,
    val register: RegisterState = RegisterState(),
    /** "RJ14-UF-9666 added for Ravi Sharma.", after Register Vehicle. */
    val notice: String? = null,
    /** The new job card's id, once created. */
    val createdId: String? = null,
    val createdMessage: String? = null,
)

/**
 * Create Job Card, as the web's: find the vehicle, fill the visit, open the Job ID and its job card in one step
 * (job_sheets, create). Services, parts and charges are added on the job card afterwards, as on the web.
 */
class CreateJobCardViewModel(private val api: ApiClient) : ViewModel() {
    private val _state = MutableStateFlow(JobCardCreateState())
    val state: StateFlow<JobCardCreateState> = _state
    private val optionsLoader = Loader<JobCardFormOptions>(viewModelScope)
    val options = optionsLoader.state
    private var search: Job? = null
    private var ownerSearch: Job? = null
    private val registerLoader = Loader<CustomerVehicleOptions>(viewModelScope)
    val registerOptions = registerLoader.state

    init {
        loadOptions()
    }

    fun loadOptions() = optionsLoader.load {
        api.jobCardFormOptions().also { o ->
            // The signed-in person is the advisor unless they choose someone else, as on the web.
            _state.update { s -> if (s.form.advisorId.isEmpty()) s.copy(form = s.form.copy(advisorId = o.defaultAdvisorId.orEmpty())) else s }
        }
    }

    fun edit(change: (JobCardForm) -> JobCardForm) = _state.update { it.copy(form = change(it.form)) }

    /** Searches after a short pause in typing, from two characters. */
    fun search(query: String) {
        _state.update { it.copy(query = query) }
        search?.cancel()
        if (query.trim().length < 2) {
            _state.update { it.copy(results = null, searching = false, searchError = null) }
            return
        }
        search = viewModelScope.launch {
            delay(300)
            _state.update { it.copy(searching = true, searchError = null) }
            try {
                val found = api.searchVehicles(query.trim())
                _state.update { it.copy(results = found, searching = false) }
            } catch (e: ApiException) {
                _state.update { it.copy(searching = false, searchError = e.message) }
            }
        }
    }

    /**
     * Picking a vehicle fills the odometer with its last saved reading, asks again about a second open job, and starts
     * the visit on its owner, as on the web.
     */
    fun pick(vehicle: VehicleOption?) = _state.update {
        val odometer = vehicle?.lastOdometerKm?.toString().orEmpty()
        val form = it.form.copy(vehicle = vehicle, odometer = if (it.form.odometer.isEmpty()) odometer else it.form.odometer, allowSecondOpenJob = false)
        it.copy(
            form = withCustomer(form, vehicle?.let(::ownerOf)),
            fieldErrors = it.fieldErrors - "vehicleId",
            openJob = null,
            error = null,
        ).withoutOwnerSearch()
    }

    /** The customer for this visit; null opens the search for someone else. The owner defaults to Same Owner. */
    fun chooseCustomer(customer: OwnerOption?) = _state.update {
        it.copy(form = withCustomer(it.form, customer), fieldErrors = it.fieldErrors - PARTY_ERRORS).withoutOwnerSearch()
    }

    fun chooseParty(party: Party) = _state.update {
        it.copy(form = it.form.copy(party = party, confirmedNewOwner = false), fieldErrors = it.fieldErrors - PARTY_ERRORS)
    }

    fun confirmNewOwner(confirmed: Boolean) = _state.update {
        it.copy(form = it.form.copy(confirmedNewOwner = confirmed), fieldErrors = it.fieldErrors - "confirm")
    }

    fun editBroughtBy(change: (BroughtBy) -> BroughtBy) = _state.update { it.copy(form = it.form.copy(broughtBy = change(it.form.broughtBy))) }

    /** Searches customers by mobile or name after a short pause in typing, from two characters, as the web's. */
    fun searchOwners(query: String) {
        _state.update { it.copy(ownerQuery = query) }
        ownerSearch?.cancel()
        if (query.trim().length < 2) {
            _state.update { it.copy(ownerResults = null, ownerSearching = false, ownerSearchError = null) }
            return
        }
        ownerSearch = viewModelScope.launch {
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

    private fun withCustomer(form: JobCardForm, customer: OwnerOption?): JobCardForm {
        val vehicle = form.vehicle ?: return form.copy(customer = null, party = null, confirmedNewOwner = false, broughtBy = BroughtBy())
        return form.copy(customer = customer, party = defaultParty(vehicle, customer), confirmedNewOwner = false, broughtBy = BroughtBy())
    }

    private fun JobCardCreateState.withoutOwnerSearch(): JobCardCreateState {
        ownerSearch?.cancel()
        return copy(ownerQuery = "", ownerResults = null, ownerSearching = false, ownerSearchError = null)
    }

    fun create() {
        val s = _state.value
        if (s.saving) return
        val f = s.form
        val vehicle = f.vehicle
        if (vehicle == null) {
            _state.update { it.copy(error = "Find the vehicle first.", fieldErrors = mapOf("vehicleId" to "Find the vehicle by registration, mobile or owner name.")) }
            return
        }
        // The customer and ownership steps sit outside the form's fields: check them first, as the web does.
        val visit = checkParty(vehicle, f.customer, f.party, f.confirmedNewOwner, f.broughtBy)
        val party = visit.fields
        if (party == null) {
            _state.update { it.copy(error = "Finish the customer and ownership steps.", fieldErrors = visit.errors) }
            return
        }
        _state.update { it.copy(saving = true, error = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            try {
                val saved = api.createJobCard(
                    CreateJobCardBody(
                        vehicleId = vehicle.id,
                        odometerIn = f.odometer.trim(),
                        source = f.source,
                        complaint = f.workRequested,
                        advisorStaffId = f.advisorId,
                        engineerStaffId = f.engineerId,
                        expectedDate = f.expectedDate?.toString().orEmpty(),
                        allowSecondOpenJob = f.allowSecondOpenJob,
                        // Lines are added on the job card once it's created, as on the web.
                        services = emptyList(),
                        parts = emptyList(),
                        charges = emptyList(),
                        discountMode = "amount",
                        discountValue = "",
                        withGst = true,
                        notes = f.notes,
                        party = party.party,
                        expectedOwnerId = party.expectedOwnerId,
                        partyCustomerId = party.partyCustomerId,
                        broughtByName = party.broughtByName,
                        broughtByPhone = party.broughtByPhone,
                        broughtByRelation = party.broughtByRelation,
                        broughtByAuthorized = party.broughtByAuthorized,
                    ),
                )
                val open = saved.data.openJob
                _state.update {
                    if (open != null) it.copy(
                        saving = false,
                        openJob = open.jobNumber,
                        error = "This vehicle already has an open job, ${open.jobNumber}. Confirm below to start another.",
                    )
                    else it.copy(saving = false, createdId = saved.data.id, createdMessage = saved.message)
                }
            } catch (e: ApiException) {
                // A dropped connection may still have created it: the person checks Job Cards before trying again.
                val message = if (e.code == ApiException.NETWORK) "The connection dropped. Check Job Cards for this vehicle before creating it again: it may have been created." else e.message
                _state.update {
                    it.copy(saving = false, error = message, fieldErrors = e.fieldErrors.mapValues { (_, v) -> v.first() })
                }
            }
        }
    }

    // ---------- Register Vehicle ----------

    /** Opens Register Vehicle with what was searched as the registration, as the web's form below the search. */
    fun openRegister() {
        if (registerLoader.state.value.data == null) loadRegisterOptions()
        _state.update {
            val typed = it.query.trim().uppercase()
            it.copy(register = RegisterState(open = true, form = RegisterForm(registrationNo = typed))).withoutOwnerSearch()
        }
    }

    fun loadRegisterOptions() = registerLoader.load { api.customerVehicleOptions() }

    fun closeRegister() = _state.update { it.copy(register = RegisterState()).withoutOwnerSearch() }

    fun editRegister(change: (RegisterForm) -> RegisterForm) = _state.update {
        it.copy(register = it.register.copy(form = change(it.register.form), duplicates = null, existing = null))
    }

    fun pickMake(id: String) = editRegister { it.copy(makeId = id, modelId = null, variantId = null, variant = "") }

    fun pickModel(id: String) = editRegister { it.copy(modelId = id, variantId = null, variant = "") }

    /** A Vehicle Master variant fills the fuel and transmission, as on the web. */
    fun pickVariant(id: String) {
        val v = registerLoader.state.value.data?.master?.variants?.firstOrNull { it.id == id } ?: return
        editRegister { it.copy(variantId = v.id, variant = v.name, fuel = v.fuel.ifEmpty { it.fuel }, transmission = v.transmission.ifEmpty { it.transmission }) }
    }

    /** The owner: an existing customer, or null to search again. */
    fun chooseOwner(owner: OwnerOption?) = _state.update {
        it.copy(register = it.register.copy(form = it.register.form.copy(owner = owner, newCustomer = false), duplicates = null)).withoutOwnerSearch()
    }

    fun startNewCustomer() = _state.update {
        it.copy(register = it.register.copy(form = it.register.form.copy(owner = null, newCustomer = true), duplicates = null)).withoutOwnerSearch()
    }

    /** A customer already using the mobile: register the vehicle to them instead of adding someone new. */
    fun useDuplicate(c: DuplicateCustomer) {
        val phone = _state.value.register.form.phone
        chooseOwner(OwnerOption(c.id, c.name, c.code, phone))
        register()
    }

    /** The registration is already in the garage: find it and pick it for the job card. */
    fun useExisting() {
        val existing = _state.value.register.existing ?: return
        viewModelScope.launch {
            try {
                val found = api.searchVehicles(existing.registrationNo).firstOrNull { it.id == existing.id }
                if (found != null) {
                    _state.update { it.copy(register = RegisterState()) }
                    pick(found)
                } else {
                    _state.update { it.copy(register = it.register.copy(error = "Search for ${existing.registrationNo} instead.")) }
                }
            } catch (e: ApiException) {
                _state.update { it.copy(register = it.register.copy(error = e.message)) }
            }
        }
    }

    /** Saves the vehicle (and a new customer), then picks it for the job card. [allowDuplicatePhone] after the person confirms. */
    fun register(allowDuplicatePhone: Boolean = false) {
        val r = _state.value.register
        if (r.saving) return
        val f = r.form
        val master = registerLoader.state.value.data?.master
        if (f.owner == null && !f.newCustomer) {
            _state.update { it.copy(register = r.copy(error = "Choose the owner: search an existing customer, or add a new one.", fieldErrors = mapOf("owner" to "Choose the owner."))) }
            return
        }
        val make = if (f.manual) f.make else master?.makes?.firstOrNull { it.id == f.makeId }?.name.orEmpty()
        val model = if (f.manual) f.model else master?.models?.firstOrNull { it.id == f.modelId }?.name.orEmpty()
        val body = CustomerVehicleBody(
            existingCustomerId = f.owner?.id.orEmpty(),
            vehicle = NewVehicleBody(
                registrationNo = f.registrationNo.trim(), make = make.trim(), model = model.trim(),
                variant = f.variant.trim(), variantId = if (f.manual) "" else f.variantId.orEmpty(),
                fuel = f.fuel, transmission = f.transmission, colour = f.colour.trim(), year = f.year.trim(),
                odometerKm = f.odometer.trim(), vin = f.vin.trim(), engineNo = f.engineNo.trim(),
            ),
            customer = if (f.owner == null) NewCustomerBody(
                type = f.type, name = f.name.trim(), companyName = f.companyName.trim(), gstin = f.gstin.trim(), phone = f.phone.trim(),
                whatsappSame = f.whatsappSame, whatsapp = if (f.whatsappSame) "" else f.whatsapp.trim(), email = f.email.trim(),
                preferredChannel = f.channel, addressLine1 = f.address.trim(), stateId = f.stateId.orEmpty(), cityId = f.cityId.orEmpty(),
                pincode = f.pincode.trim(),
            ) else null,
            allowDuplicatePhone = allowDuplicatePhone,
        )
        _state.update { it.copy(register = r.copy(saving = true, error = null, fieldErrors = emptyMap(), duplicates = null, existing = null)) }
        viewModelScope.launch {
            try {
                val saved = api.registerVehicle(body)
                val d = saved.data
                val vehicle = d.asVehicleOption()
                when {
                    d.duplicates != null -> _state.update { it.copy(register = it.register.copy(saving = false, duplicates = d.duplicates)) }
                    d.existing != null -> _state.update { it.copy(register = it.register.copy(saving = false, existing = d.existing)) }
                    vehicle != null -> {
                        _state.update { it.copy(register = RegisterState(), notice = saved.message ?: "${vehicle.registrationNo} added for ${vehicle.customerName}.") }
                        pick(vehicle)
                    }
                    else -> _state.update { it.copy(register = it.register.copy(saving = false, error = "The vehicle couldn't be read back. Search for it.")) }
                }
            } catch (e: ApiException) {
                val message = if (e.code == ApiException.NETWORK) "The connection dropped. Search for this vehicle before registering it again: it may have been added." else e.message
                _state.update {
                    it.copy(register = it.register.copy(saving = false, error = message, fieldErrors = e.fieldErrors.mapValues { (_, v) -> v.first() }))
                }
            }
        }
    }
}

/** The step errors [checkParty] reports, cleared when the person changes those steps. */
private val PARTY_ERRORS = setOf("customer", "party", "confirm", "partyCustomerId", "broughtByName", "broughtByPhone", "broughtByRelation")
