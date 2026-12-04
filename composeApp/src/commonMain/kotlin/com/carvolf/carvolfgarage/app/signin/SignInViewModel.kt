package com.carvolf.carvolfgarage.app.signin

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfgarage.shared.api.ApiException
import com.carvolf.carvolfgarage.shared.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignInState(
    val busy: Boolean = false,
    val error: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val biometricAvailable: Boolean = false,
    val biometricEnabled: Boolean = false,
)

class SignInViewModel(
    private val auth: AuthRepository,
    private val biometricLogin: BiometricLogin,
) : ViewModel() {
    private val _state = MutableStateFlow(
        SignInState(
            biometricAvailable = biometricLogin.isAvailable(),
            biometricEnabled = biometricLogin.hasCredentials(),
        ),
    )
    val state: StateFlow<SignInState> = _state

    val email = TextFieldState()

    /** Held as TextFieldState so the secure field never copies the password into plain Strings it keeps. */
    val password = TextFieldState()

    fun onEmailChanged() = _state.update { if (it.emailError == null && it.error == null) it else it.copy(emailError = null, error = null) }
    fun onPasswordChanged() = _state.update { if (it.passwordError == null && it.error == null) it else it.copy(passwordError = null, error = null) }

    fun setBiometricEnabled(enabled: Boolean) {
        _state.update { it.copy(biometricEnabled = enabled && it.biometricAvailable, error = null) }
    }

    fun signIn() {
        val current = _state.value
        if (current.busy) return
        val emailValue = email.text.toString().trim()
        val passwordValue = password.text.toString()
        val emailError = if (emailValue.isBlank()) "Enter your email." else null
        val passwordError = if (passwordValue.isEmpty()) "Enter your password." else null
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        _state.update { it.copy(busy = true, error = null, emailError = null, passwordError = null) }
        viewModelScope.launch {
            var credentialsSaved = false
            try {
                if (current.biometricEnabled) {
                    credentialsSaved = biometricLogin.saveCredentials(emailValue, passwordValue)
                    if (!credentialsSaved) _state.update { it.copy(biometricEnabled = false) }
                } else {
                    biometricLogin.clear()
                }

                auth.signIn(emailValue, passwordValue)
                password.clearText()
                _state.update {
                    it.copy(
                        busy = false,
                        error = null,
                        emailError = null,
                        passwordError = null,
                        biometricEnabled = credentialsSaved,
                    )
                }
            } catch (e: ApiException) {
                password.clearText()
                if (credentialsSaved && e.isUnauthorized) biometricLogin.clear()
                _state.update {
                    it.copy(
                        busy = false,
                        error = e.message,
                        emailError = e.fieldErrors["email"]?.firstOrNull(),
                        passwordError = e.fieldErrors["password"]?.firstOrNull(),
                        biometricEnabled = biometricLogin.hasCredentials(),
                    )
                }
            }
        }
    }

    fun signInWithBiometrics() {
        val current = _state.value
        if (current.busy || !current.biometricAvailable || !biometricLogin.hasCredentials()) return
        _state.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                val credentials = biometricLogin.authenticate()
                if (credentials == null) {
                    _state.update { it.copy(busy = false) }
                    return@launch
                }
                auth.signIn(credentials.email, credentials.password)
                _state.update { it.copy(busy = false, error = null, biometricEnabled = true) }
            } catch (e: ApiException) {
                if (e.isUnauthorized) biometricLogin.clear()
                _state.update {
                    it.copy(
                        busy = false,
                        error = e.message,
                        biometricEnabled = biometricLogin.hasCredentials(),
                    )
                }
            }
        }
    }

    fun disableBiometricLogin() {
        biometricLogin.clear()
        _state.update { it.copy(biometricEnabled = false, error = null) }
    }
}
