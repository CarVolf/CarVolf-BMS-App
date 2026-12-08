package com.carvolf.carvolfbms.app.modules.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.app.ui.followBranch
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.PartsPage
import com.carvolf.carvolfbms.shared.api.StockFilter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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

    private fun load(refreshing: Boolean = false, clear: Boolean = false) {
        val q = query
        val stock = _stock.value
        val category = _category.value
        loader.load(refreshing, clear) { api.parts(q, stock, category) }
    }
}
