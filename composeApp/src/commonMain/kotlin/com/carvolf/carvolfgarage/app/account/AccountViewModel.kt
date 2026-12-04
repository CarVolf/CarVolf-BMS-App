package com.carvolf.carvolfgarage.app.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfgarage.shared.api.ApiException
import com.carvolf.carvolfgarage.shared.api.Me
import com.carvolf.carvolfgarage.shared.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface AccountState {
    data object Loading : AccountState
    data class Ready(val me: Me) : AccountState
    data class Failed(val message: String) : AccountState
}

class AccountViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow<AccountState>(AccountState.Loading)
    val state: StateFlow<AccountState> = _state

    init {
        load()
    }

    fun load() = run { auth.me() }

    fun switchGarage(garageId: String) = run { auth.switchGarage(garageId) }

    fun switchBranch(branchId: String) = run { auth.switchBranch(branchId) }

    fun signOut() {
        viewModelScope.launch { auth.signOut() }
    }

    private fun run(block: suspend () -> Me) {
        _state.value = AccountState.Loading
        viewModelScope.launch {
            _state.value = try {
                AccountState.Ready(block())
            } catch (e: ApiException) {
                AccountState.Failed(e.message)
            }
        }
    }
}
