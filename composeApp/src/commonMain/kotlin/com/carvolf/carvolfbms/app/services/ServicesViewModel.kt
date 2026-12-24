package com.carvolf.carvolfbms.app.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.app.ui.followBranch
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.GarageService
import com.carvolf.carvolfbms.shared.api.GarageServices
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Rename Category, when open. */
data class RenameState(val from: String, val to: String = from, val saving: Boolean = false, val error: String? = null)

/** Settings → Services: the garage's own services, and every change to them but the form ([EditServiceViewModel]). */
class ServicesViewModel(private val api: ApiClient, private val auth: AuthRepository) : ViewModel() {
    private val loader = Loader<GarageServices>(viewModelScope)
    val services = loader.state

    /** A switch or delete is on its way: the row menus wait, so nothing is sent twice. */
    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy

    private val _rename = MutableStateFlow<RenameState?>(null)
    val rename: StateFlow<RenameState?> = _rename

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init {
        viewModelScope.followBranch(auth) { first -> load(clear = !first) }
    }

    fun refresh() = load(refreshing = true)

    fun setActive(service: GarageService, active: Boolean) = change { api.setServiceActive(service.id, active) }

    fun delete(service: GarageService) = change { api.deleteService(service.id) }

    fun deleteCategory(name: String) = change { api.deleteServiceCategory(name) }

    /** The form saved: say so and show it. */
    fun saved(message: String) {
        _messages.trySend(message)
        load()
    }

    fun openRename(category: String) { _rename.value = RenameState(category) }

    fun closeRename() { if (_rename.value?.saving != true) _rename.value = null }

    fun typeRename(text: String) = _rename.update { it?.copy(to = text, error = null) }

    fun saveRename() {
        val s = _rename.value ?: return
        if (s.saving) return
        val problem = if (s.to.isBlank()) "Enter the category name." else if (s.to.trim().length > 60) "Keep the category under 60 characters." else null
        if (problem != null) {
            _rename.value = s.copy(error = problem)
            return
        }
        _rename.value = s.copy(saving = true, error = null)
        viewModelScope.launch {
            try {
                val message = api.renameServiceCategory(s.from, s.to.trim())
                _rename.value = null
                saved(message ?: "Category renamed.")
            } catch (e: ApiException) {
                _rename.value = s.copy(saving = false, error = e.fieldErrors["to"]?.first() ?: e.message)
                if (e.status == 403) refused()
            }
        }
    }

    private fun change(request: suspend () -> String?) {
        if (_busy.value) return
        _busy.value = true
        viewModelScope.launch {
            try {
                request()?.let { _messages.send(it) }
            } catch (e: ApiException) {
                _messages.send(e.message)
                if (e.status == 403) refused()
            }
            _busy.value = false
            // After a refusal or a dropped connection too: the list may no longer be what the server has.
            load()
        }
    }

    private fun load(refreshing: Boolean = false, clear: Boolean = false) = loader.load(refreshing, clear) {
        try {
            api.garageServices()
        } catch (e: ApiException) {
            if (e.status == 403) refused()
            throw e
        }
    }

    /** Services was switched off, or this person's rights changed, while the app was open: read them again. */
    private suspend fun refused() {
        try {
            auth.me()
        } catch (_: ApiException) {
            // The refusal itself is already shown.
        }
    }
}
