package com.carvolf.carvolfbms.app.vehicles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.app.ui.followBranch
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.VehiclePage
import com.carvolf.carvolfbms.shared.api.VehicleStatusFilter
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * The Vehicles tab, as the web's Vehicles list: GET /api/v1/vehicles, or POST /api/v1/vehicles/search while a search
 * is typed (owner names and mobiles stay out of URLs). Garage-wide; it reloads when Profile switches garage.
 */
class VehiclesViewModel(private val api: ApiClient, auth: AuthRepository) : ViewModel() {
    private val _status = MutableStateFlow<VehicleStatusFilter?>(null)
    val status: StateFlow<VehicleStatusFilter?> = _status
    private var query = ""
    private var typing: Job? = null
    private val loader = Loader<VehiclePage>(viewModelScope)
    val vehicles = loader.state

    init {
        viewModelScope.followBranch(auth) { first -> load(clear = !first) }
    }

    /** Waits a moment after typing stops, so each keystroke isn't a request. */
    fun search(text: String) {
        val trimmed = text.trim()
        if (trimmed == query) return
        query = trimmed
        typing?.cancel()
        typing = viewModelScope.launch {
            delay(350)
            load()
        }
    }

    fun select(status: VehicleStatusFilter?) {
        if (status == _status.value) return
        _status.value = status
        load()
    }

    fun refresh() = load(refreshing = true)

    /** Back on the list (after adding or editing a vehicle): reload, keeping the rows shown. */
    fun reloadQuietly() {
        val now = vehicles.value
        if (now.data != null && !now.loading && !now.refreshing) load()
    }

    private fun load(refreshing: Boolean = false, clear: Boolean = false) {
        val q = query
        val status = _status.value
        loader.load(refreshing, clear) { api.vehicles(q, status) }
    }
}
