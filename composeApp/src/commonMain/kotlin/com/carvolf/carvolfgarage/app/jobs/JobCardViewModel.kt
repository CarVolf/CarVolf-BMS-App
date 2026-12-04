package com.carvolf.carvolfgarage.app.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfgarage.shared.api.ApiClient
import com.carvolf.carvolfgarage.shared.api.ApiException
import com.carvolf.carvolfgarage.shared.api.JobCardDetail
import com.carvolf.carvolfgarage.shared.api.JobCardStep
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JobCardState(
    val detail: JobCardDetail? = null,
    val loading: Boolean = true,
    /** A step or task change is on its way to the server; buttons wait for it. */
    val busy: Boolean = false,
    val error: String? = null,
)

class JobCardViewModel(private val id: String, private val api: ApiClient) : ViewModel() {
    private val _state = MutableStateFlow(JobCardState())
    val state: StateFlow<JobCardState> = _state

    /** One-off confirmations and refusals from the server, shown as a snackbar. */
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val detail = api.jobCard(id)
                _state.update { it.copy(detail = detail, loading = false) }
            } catch (e: ApiException) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun step(step: JobCardStep) = change { api.jobCardStep(id, step) }

    fun setTask(taskId: String, status: String) = change { api.updateTask(id, taskId, status) }

    /** Status and stock change only when the server agrees: no optimistic update, reload after. */
    private fun change(request: suspend () -> String?) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            try {
                request()?.let { _messages.send(it) }
                _state.update { it.copy(detail = api.jobCard(id)) }
            } catch (e: ApiException) {
                _messages.send(e.message)
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }
}
