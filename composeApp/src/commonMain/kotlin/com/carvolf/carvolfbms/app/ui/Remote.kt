package com.carvolf.carvolfbms.app.ui

import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Something read from the API: the last answer, whether a read is running, and the last error. */
data class Remote<T>(val data: T? = null, val loading: Boolean = true, val refreshing: Boolean = false, val error: String? = null) {
    companion object {
        /** Already there, as the demo's sample data. */
        fun <T> of(data: T) = Remote(data, loading = false)
    }
}

/**
 * Reads one thing for a view model. A new [load] cancels the one before it, so a slow answer for the old period or
 * filter can't overwrite the new one. [clear] drops what is shown (a new filter); a refresh keeps it.
 */
class Loader<T>(private val scope: CoroutineScope) {
    private val _state = MutableStateFlow(Remote<T>())
    val state: StateFlow<Remote<T>> = _state
    private var job: Job? = null

    fun load(refreshing: Boolean = false, clear: Boolean = false, fetch: suspend () -> T) {
        job?.cancel()
        _state.update { it.copy(data = if (clear) null else it.data, loading = !refreshing, refreshing = refreshing, error = null) }
        job = scope.launch {
            try {
                val data = fetch()
                _state.value = Remote(data, loading = false)
            } catch (e: ApiException) {
                _state.update { it.copy(loading = false, refreshing = false, error = e.message) }
            }
        }
    }
}

/**
 * Calls [load] with the signed-in garage and branch now, and again whenever Profile switches either: branch
 * screens must not keep showing the previous branch. [first] is true for the first call only.
 */
fun CoroutineScope.followBranch(auth: AuthRepository, load: (first: Boolean) -> Unit) = launch {
    var first = true
    auth.current.map { it?.garage?.id to it?.branch?.id }.distinctUntilChanged().collect {
        load(first)
        first = false
    }
}
