package com.carvolf.carvolfgarage.app.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfgarage.shared.api.ApiClient
import com.carvolf.carvolfgarage.shared.api.ApiException
import com.carvolf.carvolfgarage.shared.api.JobCardPage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class JobScope { Mine, All }

data class JobCardsState(
    val scope: JobScope = JobScope.Mine,
    val page: JobCardPage? = null,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
)

/** Jobs tab: the person's own open job cards ("My Jobs") or every open one at the branch. */
class JobCardsViewModel(private val api: ApiClient) : ViewModel() {
    private val _state = MutableStateFlow(JobCardsState())
    val state: StateFlow<JobCardsState> = _state

    init {
        load()
    }

    fun select(scope: JobScope) {
        if (scope == _state.value.scope) return
        _state.update { it.copy(scope = scope, page = null) }
        load()
    }

    fun refresh() = load(refreshing = true)

    /** Back on the list (e.g. after changing a job card): reload without a spinner, keeping the rows shown. */
    fun reloadQuietly() {
        val current = _state.value
        if (current.page == null || current.loading || current.refreshing) return
        viewModelScope.launch {
            try {
                val scope = current.scope
                val page = api.jobCards(tab = "all", assignedToMe = scope == JobScope.Mine)
                _state.update { if (it.scope == scope) it.copy(page = page, error = null) else it }
            } catch (e: ApiException) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    private fun load(refreshing: Boolean = false) {
        val scope = _state.value.scope
        _state.update { it.copy(loading = !refreshing, refreshing = refreshing, error = null) }
        viewModelScope.launch {
            try {
                val page = api.jobCards(tab = "all", assignedToMe = scope == JobScope.Mine)
                _state.update { if (it.scope == scope) it.copy(page = page, loading = false, refreshing = false) else it }
            } catch (e: ApiException) {
                _state.update { it.copy(loading = false, refreshing = false, error = e.message) }
            }
        }
    }
}
