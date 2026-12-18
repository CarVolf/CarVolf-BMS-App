package com.carvolf.carvolfbms.app.modules.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.app.ui.followBranch
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.CreatePartBody
import com.carvolf.carvolfbms.shared.api.PartsPage
import com.carvolf.carvolfbms.shared.api.StockFilter
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Parts Catalogue (13.2) when signed in: GET /api/v1/parts with stock at the chosen branch. Typing waits a moment
 * before asking, so each keystroke isn't a request.
 */
class PartsViewModel(private val api: ApiClient, auth: AuthRepository) : ViewModel() {
    private val _stock = MutableStateFlow<StockFilter?>(null)
    val stock: StateFlow<StockFilter?> = _stock
    private val _category = MutableStateFlow<String?>(null)
    val category: StateFlow<String?> = _category
    private var query = ""
    private var typing: Job? = null
    private val loader = Loader<PartsPage>(viewModelScope)
    val parts = loader.state

    init {
        viewModelScope.followBranch(auth) { first -> load(clear = !first) }
    }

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

    fun selectStock(stock: StockFilter?) {
        if (stock == _stock.value) return
        _stock.value = stock
        load()
    }

    fun selectCategory(category: String?) {
        if (category == _category.value) return
        _category.value = category
        load()
    }

    fun refresh() = load(refreshing = true)

    private val _addPart = MutableStateFlow<AddPartState?>(null)
    /** The Add Part form, when open: whether it is saving and the server's refusal, with field errors by field. */
    val addPart: StateFlow<AddPartState?> = _addPart
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    fun openAddPart() { _addPart.value = AddPartState() }

    fun closeAddPart() { if (_addPart.value?.saving != true) _addPart.value = null }

    fun clearFieldError(key: String) = _addPart.update { it?.copy(fieldErrors = it.fieldErrors - key) }

    /**
     * Saves the part. Success closes the form and reloads the list. A refusal keeps the form open with the server's
     * reason. A dropped connection closes it and reloads, because the server may have saved it: a retry could add
     * the part, and its opening stock, twice.
     */
    fun createPart(body: CreatePartBody) {
        val open = _addPart.value ?: return
        if (open.saving) return
        _addPart.value = open.copy(saving = true, error = null, fieldErrors = emptyMap())
        viewModelScope.launch {
            try {
                val saved = api.createPart(body)
                _addPart.value = null
                _messages.send(saved.message ?: "${body.name} added.")
                load(refreshing = true)
            } catch (e: ApiException) {
                if (e.code == ApiException.NETWORK) {
                    _addPart.value = null
                    _messages.send("The connection dropped. Check the list before adding the part again.")
                    load(refreshing = true)
                } else {
                    val fields = e.fieldErrors.mapValues { (_, v) -> v.first() }
                    // A field the form doesn't show would leave nothing highlighted: say it in the alert.
                    val hidden = fields.filterKeys { it !in AddPartState.FIELDS }.values.firstOrNull()
                    _addPart.value = open.copy(saving = false, error = listOfNotNull(e.message, hidden).joinToString(" "), fieldErrors = fields)
                }
            }
        }
    }

    private fun load(refreshing: Boolean = false, clear: Boolean = false) {
        val q = query
        val stock = _stock.value
        val category = _category.value
        loader.load(refreshing, clear) { api.parts(q, stock, category) }
    }
}

data class AddPartState(val saving: Boolean = false, val error: String? = null, val fieldErrors: Map<String, String> = emptyMap()) {
    companion object {
        /** The server's field keys the phone's form shows. */
        val FIELDS = setOf("name", "partNumber", "type", "unit", "taxRate", "sellingPrice", "purchasePrice", "openingStock")
    }
}
