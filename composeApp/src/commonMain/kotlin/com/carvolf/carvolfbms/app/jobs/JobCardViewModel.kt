package com.carvolf.carvolfbms.app.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.shared.api.AddLineBody
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.EngineerOptions
import com.carvolf.carvolfbms.shared.api.JobCardDetail
import com.carvolf.carvolfbms.shared.api.JobCardLineOptions
import com.carvolf.carvolfbms.shared.api.JobCardStep
import com.carvolf.carvolfbms.shared.api.PhotoUpload
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The add forms the job card opens as bottom sheets. */
enum class JobCardSheet { Request, Service, Part, Charge, InspectionPoint, Engineer }

/** An open add form: whether it is saving and the server's refusal, with field errors under the server's keys. */
data class SheetState(
    val sheet: JobCardSheet,
    val saving: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
)

data class JobCardState(
    val detail: JobCardDetail? = null,
    val loading: Boolean = true,
    /** A step, task or line change is on its way to the server; buttons wait for it. */
    val busy: Boolean = false,
    val error: String? = null,
    val sheet: SheetState? = null,
    /** The inspection point's photo, scaled down and ready to upload. Kept here so a rotation doesn't lose it. */
    val photo: PhotoUpload? = null,
)

class JobCardViewModel(private val id: String, private val api: ApiClient) : ViewModel() {
    private val _state = MutableStateFlow(JobCardState())
    val state: StateFlow<JobCardState> = _state

    /** One-off confirmations and refusals from the server, shown as a snackbar. */
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    /** The service and part catalogue for Add Service and Add Part, read when the job card opens and again for each Add Service. */
    private val lineOptionsLoader = Loader<JobCardLineOptions>(viewModelScope)
    val lineOptions = lineOptionsLoader.state

    /** Every part, for Add Part's Show All Parts: read the first time it is turned on. */
    private val allPartsLoader = Loader<JobCardLineOptions>(viewModelScope)
    val allParts = allPartsLoader.state

    /** The staff Assign Engineer offers, read the first time it opens. */
    private val engineersLoader = Loader<EngineerOptions>(viewModelScope)
    val engineers = engineersLoader.state

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val detail = api.jobCard(id)
                _state.update { it.copy(detail = detail, loading = false) }
                // Whether the garage has services on decides the Add Service button, so read the catalogue now.
                if (detail.actions.editLines && lineOptions.value.data == null) loadLineOptions()
            } catch (e: ApiException) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun step(step: JobCardStep) = change { api.jobCardStep(id, step) }

    fun setTask(taskId: String, status: String) = change { api.updateTask(id, taskId, status) }

    fun removeLine(lineId: String) = change { api.removeLine(id, lineId) }

    fun removeInspectionPoint(pointId: String) = change { api.removeInspectionPoint(id, pointId) }

    fun open(sheet: JobCardSheet) {
        _state.update { it.copy(sheet = SheetState(sheet), photo = if (sheet == JobCardSheet.InspectionPoint) null else it.photo) }
        // Read again for each Add Service: the garage may have changed its services (Settings → Services) since.
        if (sheet == JobCardSheet.Service || (sheet == JobCardSheet.Part && lineOptions.value.data == null)) loadLineOptions()
        if (sheet == JobCardSheet.Engineer && engineers.value.data == null) loadEngineers()
    }

    fun loadEngineers() = engineersLoader.load { api.engineerOptions() }

    fun loadLineOptions() = lineOptionsLoader.load { api.jobCardLineOptions(id) }

    fun loadAllParts() = allPartsLoader.load { api.jobCardLineOptions(id, allParts = true) }

    fun close() = _state.update { it.copy(sheet = null, photo = null) }

    fun setPhoto(photo: PhotoUpload?) = _state.update { s -> s.copy(photo = photo, sheet = s.sheet?.let { it.copy(fieldErrors = it.fieldErrors - "photo") }) }

    /** The photo couldn't be taken or read: say why under the photo buttons. */
    fun photoProblem(message: String) = _state.update { s -> s.copy(sheet = s.sheet?.let { it.copy(fieldErrors = it.fieldErrors + ("photo" to message)) }) }

    /** The person typed again after a refusal: the field's error no longer applies. */
    fun clearFieldError(key: String) = _state.update { s -> s.copy(sheet = s.sheet?.let { it.copy(fieldErrors = it.fieldErrors - key) }) }

    fun addRequest(text: String) = submit { api.addRequest(id, text) }

    fun assignEngineer(staffId: String) = submit { api.assignEngineer(id, staffId) }

    fun addLine(line: AddLineBody) = submit { api.addLine(id, line) }

    fun addInspectionPoint(title: String, result: String, note: String) {
        val photo = _state.value.photo
        submit { api.addInspectionPoint(id, title, result, note, photo) }
    }

    /**
     * An add form's request. Success closes the form and reloads the job card. A refusal keeps the form open with
     * the server's reason. A dropped connection closes it and reloads, because the server may have saved it: the
     * person checks the job card before trying again, so a retry can't add the line, and reserve stock, twice.
     */
    private fun submit(request: suspend () -> String?) {
        val open = _state.value.sheet ?: return
        if (open.saving || _state.value.busy) return
        _state.update { it.copy(busy = true, sheet = open.copy(saving = true, error = null, fieldErrors = emptyMap())) }
        viewModelScope.launch {
            try {
                request()?.let { _messages.send(it) }
                _state.update { it.copy(sheet = null, photo = null) }
                reload()
            } catch (e: ApiException) {
                if (e.code == ApiException.NETWORK) {
                    _state.update { it.copy(sheet = null) }
                    _messages.send(CHECK_AFTER_DROP)
                    reload()
                } else {
                    val fields = e.fieldErrors.mapValues { (_, v) -> v.first() }
                    // A field the form doesn't show (a service's part, say) would leave nothing highlighted: say it in the alert.
                    val hidden = fields.filterKeys { it !in shownFields(open.sheet) }.values.firstOrNull()
                    _state.update { s ->
                        s.copy(sheet = s.sheet?.copy(saving = false, error = listOfNotNull(e.message, hidden).joinToString(" "), fieldErrors = fields))
                    }
                }
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }

    /** Status and stock change only when the server agrees: no optimistic update, reload after. */
    private fun change(request: suspend () -> String?) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            try {
                request()?.let { _messages.send(it) }
                reload()
            } catch (e: ApiException) {
                _messages.send(if (e.code == ApiException.NETWORK) CHECK_AFTER_DROP else e.message)
                // After a dropped connection the change may have gone through: show what the server has now.
                if (e.code == ApiException.NETWORK) reload()
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }

    private suspend fun reload() {
        try {
            _state.update { it.copy(detail = api.jobCard(id)) }
        } catch (e: ApiException) {
            _messages.send(e.message)
        }
    }

    /** The field errors each add form shows under its fields, by the server's keys. */
    private fun shownFields(sheet: JobCardSheet): Set<String> = when (sheet) {
        JobCardSheet.Request -> setOf("text")
        JobCardSheet.Service -> setOf("unitPrice", "discount")
        JobCardSheet.Part -> setOf("partId", "description", "quantity", "unitPrice", "discount", "taxRate")
        JobCardSheet.Charge -> setOf("description", "unitPrice", "discount", "taxRate")
        JobCardSheet.InspectionPoint -> setOf("title", "result", "note", "photo")
        JobCardSheet.Engineer -> setOf("engineerStaffId")
    }

    private companion object {
        const val CHECK_AFTER_DROP = "The connection dropped. The job card has been reloaded: check whether your change is on it before trying again."
    }
}
