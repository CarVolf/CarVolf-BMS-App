package com.carvolf.carvolfbms.app.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.CreateJobCardBody
import com.carvolf.carvolfbms.shared.api.JobCardFormOptions
import com.carvolf.carvolfbms.shared.api.VehicleOption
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

    /** Picking a vehicle fills the odometer with its last saved reading and asks again about a second open job. */
    fun pick(vehicle: VehicleOption?) = _state.update {
        val odometer = vehicle?.lastOdometerKm?.toString().orEmpty()
        it.copy(
            form = it.form.copy(vehicle = vehicle, odometer = if (it.form.odometer.isEmpty()) odometer else it.form.odometer, allowSecondOpenJob = false),
            fieldErrors = it.fieldErrors - "vehicleId",
            openJob = null,
            error = null,
        )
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
}
