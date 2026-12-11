package com.carvolf.carvolfbms.app.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.api.CatalogueService
import com.carvolf.carvolfbms.shared.api.CreateJobCardBody
import com.carvolf.carvolfbms.shared.api.JobCardLineOptions
import com.carvolf.carvolfbms.shared.api.VehicleOption
import com.carvolf.carvolfbms.shared.create.DraftLine
import com.carvolf.carvolfbms.shared.create.EstimateLines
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
    val fuel: String = "",
    val source: String = "walk_in",
    val workRequested: String = "",
    val advisorId: String = "",
    val engineerId: String = "",
    val expectedDate: LocalDate? = null,
    /** Services, parts and charges, as on the estimate. Inventory parts reserve stock when the job card is created. */
    val lines: List<DraftLine> = emptyList(),
    /** amount (₹) or percent. */
    val discountMode: String = "amount",
    val discountValue: String = "",
    val withGst: Boolean = true,
    val notes: String = "",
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
    val lineErrors: Map<Long, String> = emptyMap(),
    /** The vehicle's open job: ask before opening a second one. */
    val openJob: String? = null,
    /** The new job card's id, once created. */
    val createdId: String? = null,
    val createdMessage: String? = null,
)

/** Create Job Card: find the vehicle, fill the visit and its lines, open the Job ID and its job card in one step (job_sheets, create). */
class CreateJobCardViewModel(private val api: ApiClient) : ViewModel() {
    private val _state = MutableStateFlow(JobCardCreateState())
    val state: StateFlow<JobCardCreateState> = _state
    private val optionsLoader = Loader<com.carvolf.carvolfbms.shared.api.JobCardFormOptions>(viewModelScope)
    val options = optionsLoader.state
    private var search: Job? = null
    /** The line catalogue at the chosen branch, cut to the parts that fit the picked vehicle. */
    private val linesLoader = Loader<JobCardLineOptions>(viewModelScope)
    val lineOptions = linesLoader.state
    private val keys = LineKeys()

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

    fun pick(vehicle: VehicleOption?) {
        val before = _state.value.form.vehicle
        _state.update {
            val odometer = vehicle?.lastOdometerKm?.toString().orEmpty()
            it.copy(
                form = it.form.copy(vehicle = vehicle, odometer = if (it.form.odometer.isEmpty()) odometer else it.form.odometer),
                fieldErrors = it.fieldErrors - "vehicleId",
            )
        }
        if (vehicle != null && vehicle.id != before?.id) loadLineOptions()
    }

    /** Parts fit by make and model, so the catalogue follows the vehicle. Lines already added stay. */
    fun loadLineOptions() {
        val vehicle = _state.value.form.vehicle ?: return
        linesLoader.load(clear = true) { api.createJobCardLineOptions(vehicle.id) }
    }

    fun addService(service: CatalogueService?) = lines { if (service != null) keys.serviceWithParts(it, service) else keys.service(it, null) }
    fun addPart(part: CataloguePart?) = lines { keys.part(it, part) }
    fun addCharge() = lines { keys.charge(it) }
    fun change(line: DraftLine) = _state.update { it.copy(form = it.form.copy(lines = it.form.lines.replace(line)), lineErrors = it.lineErrors - line.key) }
    fun remove(key: Long) = _state.update { it.copy(form = it.form.copy(lines = it.form.lines.without(key)), lineErrors = it.lineErrors - key) }

    private fun lines(change: (List<DraftLine>) -> List<DraftLine>) = _state.update { it.copy(form = it.form.copy(lines = change(it.form.lines)), error = null) }

    fun dismissOpenJob() = _state.update { it.copy(openJob = null) }

    /** [secondOpenJob]: the person confirmed opening another job for a vehicle that has one. */
    fun create(secondOpenJob: Boolean = false) {
        val s = _state.value
        if (s.saving) return
        val f = s.form
        val vehicle = f.vehicle
        if (vehicle == null) {
            _state.update { it.copy(error = "Find the vehicle first.", fieldErrors = mapOf("vehicleId" to "Find the vehicle by registration, mobile or owner name.")) }
            return
        }
        val lines = EstimateLines(f.lines)
        _state.update { it.copy(saving = true, error = null, fieldErrors = emptyMap(), lineErrors = emptyMap(), openJob = null) }
        viewModelScope.launch {
            try {
                val saved = api.createJobCard(
                    CreateJobCardBody(
                        vehicleId = vehicle.id,
                        odometerIn = f.odometer.trim(),
                        fuelIn = f.fuel,
                        source = f.source,
                        complaint = f.workRequested,
                        advisorStaffId = f.advisorId,
                        engineerStaffId = f.engineerId,
                        expectedDate = f.expectedDate?.toString().orEmpty(),
                        allowSecondOpenJob = secondOpenJob,
                        services = lines.services,
                        parts = lines.parts,
                        charges = lines.charges,
                        discountMode = f.discountMode,
                        // The discount section shows only with lines: a value left from removed lines isn't sent.
                        discountValue = if (f.lines.isEmpty()) "" else f.discountValue.trim(),
                        withGst = f.withGst,
                        notes = f.notes,
                    ),
                )
                val open = saved.data.openJob
                _state.update {
                    if (open != null) it.copy(saving = false, openJob = open.jobNumber)
                    else it.copy(saving = false, createdId = saved.data.id, createdMessage = saved.message)
                }
            } catch (e: ApiException) {
                // A dropped connection may still have created it: the person checks Job Cards before trying again.
                val message = if (e.code == ApiException.NETWORK) "The connection dropped. Check Job Cards for this vehicle before creating it again: it may have been created." else e.message
                _state.update {
                    it.copy(saving = false, error = message, fieldErrors = e.fieldErrors.mapValues { (_, v) -> v.first() }, lineErrors = lines.lineErrors(e.fieldErrors))
                }
            }
        }
    }
}
