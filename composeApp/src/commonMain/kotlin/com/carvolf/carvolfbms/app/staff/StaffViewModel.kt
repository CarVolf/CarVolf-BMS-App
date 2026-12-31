package com.carvolf.carvolfbms.app.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.app.ui.followBranch
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.StaffPage
import com.carvolf.carvolfbms.shared.api.StaffStatusFilter
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** The Staff tab, as the web's Staff list. Garage-wide; it reloads when Profile switches garage. */
class StaffViewModel(private val api: ApiClient, auth: AuthRepository) : ViewModel() {
    private val _status = MutableStateFlow<StaffStatusFilter?>(null)
    val status: StateFlow<StaffStatusFilter?> = _status
    private var query = ""
    private var typing: Job? = null
    private val loader = Loader<StaffPage>(viewModelScope)
    val staff = loader.state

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

    fun select(status: StaffStatusFilter?) {
        if (status == _status.value) return
        _status.value = status
        load()
    }

    fun refresh() = load(refreshing = true)

    private fun load(refreshing: Boolean = false, clear: Boolean = false) {
        val q = query
        val status = _status.value
        loader.load(refreshing, clear) { api.staff(q, status) }
    }
}
