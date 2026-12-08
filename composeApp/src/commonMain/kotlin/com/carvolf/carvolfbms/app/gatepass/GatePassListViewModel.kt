package com.carvolf.carvolfbms.app.gatepass

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.DeliveryPage
import com.carvolf.carvolfbms.shared.api.DeliveryTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GatePassListState(
    val tab: DeliveryTab = DeliveryTab.GatePassIssued,
    val page: DeliveryPage? = null,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
)

/** Gate Pass section: vehicles at the branch with a gate pass issued, ready for one, or both (delivery, view). */
class GatePassListViewModel(private val api: ApiClient) : ViewModel() {
    private val _state = MutableStateFlow(GatePassListState())
    val state: StateFlow<GatePassListState> = _state

    init {
        load()
    }

    fun select(tab: DeliveryTab) {
        if (tab == _state.value.tab) return
        _state.update { it.copy(tab = tab, page = null) }
        load()
    }

    fun refresh() = load(refreshing = true)

    /** Back on the list (after a release at the gate): reload without a spinner, keeping the rows shown. */
    fun reloadQuietly() {
        val current = _state.value
        if (current.page == null || current.loading || current.refreshing) return
        viewModelScope.launch {
            try {
                val page = api.deliveries(current.tab)
                _state.update { if (it.tab == current.tab) it.copy(page = page, error = null) else it }
            } catch (e: ApiException) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }

    private fun load(refreshing: Boolean = false) {
        val tab = _state.value.tab
        _state.update { it.copy(loading = !refreshing, refreshing = refreshing, error = null) }
        viewModelScope.launch {
            try {
                val page = api.deliveries(tab)
                _state.update { if (it.tab == tab) it.copy(page = page, loading = false, refreshing = false) else it }
            } catch (e: ApiException) {
                _state.update { it.copy(loading = false, refreshing = false, error = e.message) }
            }
        }
    }
}
