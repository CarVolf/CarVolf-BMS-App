package com.carvolf.carvolfbms.app.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.api.CatalogueService
import com.carvolf.carvolfbms.shared.api.CreateEstimateBody
import com.carvolf.carvolfbms.shared.api.EstimateFormOptions
import com.carvolf.carvolfbms.shared.api.EstimateJob
import com.carvolf.carvolfbms.shared.create.DraftLine
import com.carvolf.carvolfbms.shared.create.EstimateLines
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstimateCreateState(
    val job: EstimateJob? = null,
    val lines: List<DraftLine> = emptyList(),
    /** amount (₹) or percent. */
    val discountMode: String = "amount",
    val discountValue: String = "",
    val withGst: Boolean = true,
    val notes: String = "",
    val saving: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val lineErrors: Map<Long, String> = emptyMap(),
    /** The server's confirmation once saved. */
    val saved: String? = null,
)

/** Create Estimate: pick an open job at the branch, then its services, parts and charges (estimates, create). */
class CreateEstimateViewModel(private val api: ApiClient) : ViewModel() {
    private val _state = MutableStateFlow(EstimateCreateState())
    val state: StateFlow<EstimateCreateState> = _state
    private val jobsLoader = Loader<List<EstimateJob>>(viewModelScope)
    val jobs = jobsLoader.state
    private val optionsLoader = Loader<EstimateFormOptions>(viewModelScope)
    val options = optionsLoader.state
    private val keys = LineKeys()

    init {
        loadJobs()
    }

    fun loadJobs(refreshing: Boolean = false) = jobsLoader.load(refreshing = refreshing) { api.estimateJobs() }

    fun pick(job: EstimateJob?) {
        _state.update { EstimateCreateState(job = job) }
        if (job != null) loadOptions()
    }

    fun loadOptions() {
        val job = _state.value.job ?: return
        optionsLoader.load(clear = true) { api.estimateFormOptions(job.id) }
    }

    fun addService(service: CatalogueService?) = _state.update { it.copy(lines = keys.service(it.lines, service), error = null) }
    fun addPart(part: CataloguePart?) = _state.update { it.copy(lines = keys.part(it.lines, part), error = null) }
    fun addCharge() = _state.update { it.copy(lines = keys.charge(it.lines), error = null) }
    fun change(line: DraftLine) = _state.update { it.copy(lines = it.lines.replace(line), lineErrors = it.lineErrors - line.key) }
    fun remove(key: Long) = _state.update { it.copy(lines = it.lines.without(key), lineErrors = it.lineErrors - key) }
    fun edit(change: (EstimateCreateState) -> EstimateCreateState) = _state.update(change)

    /** [send]: Save & Send, which needs estimates edit; otherwise a draft. */
    fun save(send: Boolean) {
        val s = _state.value
        val job = s.job ?: return
        if (s.saving) return
        val lines = EstimateLines(s.lines)
        _state.update { it.copy(saving = true, error = null, fieldErrors = emptyMap(), lineErrors = emptyMap()) }
        viewModelScope.launch {
            try {
                val saved = api.createEstimate(
                    CreateEstimateBody(
                        jobId = job.id,
                        services = lines.services,
                        parts = lines.parts,
                        charges = lines.charges,
                        discountMode = s.discountMode,
                        discountValue = s.discountValue.trim(),
                        withGst = s.withGst,
                        notes = s.notes,
                        intent = if (send) "send" else "draft",
                    ),
                )
                _state.update { it.copy(saving = false, saved = saved.message ?: "${saved.data.number} saved.") }
            } catch (e: ApiException) {
                _state.update {
                    it.copy(
                        saving = false,
                        error = e.message,
                        fieldErrors = e.fieldErrors.mapValues { (_, v) -> v.first() },
                        lineErrors = lines.lineErrors(e.fieldErrors),
                    )
                }
            }
        }
    }
}
