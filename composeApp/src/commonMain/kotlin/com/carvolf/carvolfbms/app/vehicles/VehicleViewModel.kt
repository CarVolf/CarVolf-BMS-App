package com.carvolf.carvolfbms.app.vehicles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.VehicleDetail

/** The vehicle page, as the web's: GET /api/v1/vehicles/{id}. */
class VehicleViewModel(private val id: String, private val api: ApiClient) : ViewModel() {
    private val loader = Loader<VehicleDetail>(viewModelScope)
    val vehicle = loader.state

    init {
        load()
    }

    fun load() = loader.load { api.vehicle(id) }

    fun refresh() = loader.load(refreshing = true) { api.vehicle(id) }
}
