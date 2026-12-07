package com.carvolf.carvolfbms.ui.signin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.api.ApiException
import com.carvolf.carvolfbms.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignInState(
    val email: String = "",
    val busy: Boolean = false,
    val error: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
)

class SignInViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(SignInState())
    val state: StateFlow<SignInState> = _state

    /** Kept out of [state] and out of saved state, so it never lands in a Bundle; cleared after every attempt. */
    var password by mutableStateOf("")
        private set

    fun onEmail(value: String) = _state.update { it.copy(email = value, emailError = null, error = null) }
    fun onPassword(value: String) {
        password = value
        _state.update { if (it.passwordError == null && it.error == null) it else it.copy(passwordError = null, error = null) }
    }

    fun signIn() {
        val current = _state.value
        if (current.busy) return
        val emailError = if (current.email.isBlank()) "Enter your email." else null
        val passwordError = if (password.isEmpty()) "Enter your password." else null
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        _state.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                auth.signIn(current.email, password)
                // Signed in: App() switches to the home screen. Don't keep the password in memory.
                password = ""
                _state.value = SignInState()
            } catch (e: ApiException) {
                password = ""
                _state.update {
                    it.copy(
                        busy = false,
                        error = e.message,
                        emailError = e.fieldErrors["email"]?.firstOrNull(),
                        passwordError = e.fieldErrors["password"]?.firstOrNull(),
                    )
                }
            }
        }
    }
}
