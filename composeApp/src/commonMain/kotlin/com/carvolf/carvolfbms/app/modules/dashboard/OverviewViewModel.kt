package com.carvolf.carvolfbms.app.modules.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.app.ui.followBranch
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.Overview
import com.carvolf.carvolfbms.shared.api.OverviewPeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Dashboard tab (02.1) when signed in: GET /api/v1/overview for the chosen period at the chosen branch. */
class OverviewViewModel(private val api: ApiClient, auth: AuthRepository) : ViewModel() {
    private val _period = MutableStateFlow(OverviewPeriod.Month)
    val period: StateFlow<OverviewPeriod> = _period
    private val loader = Loader<Overview>(viewModelScope)
    val overview = loader.state

    init {
        viewModelScope.followBranch(auth) { first -> load(clear = !first) }
    }

    fun select(period: OverviewPeriod) {
        if (period == _period.value) return
        _period.value = period
        load()
    }

    fun refresh() = load(refreshing = true)

    private fun load(refreshing: Boolean = false, clear: Boolean = false) {
        val period = _period.value
        loader.load(refreshing, clear) { api.overview(period) }
    }
}
