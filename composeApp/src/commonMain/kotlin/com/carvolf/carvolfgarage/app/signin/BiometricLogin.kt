package com.carvolf.carvolfgarage.app.signin

/** A short-lived credential returned only after device biometric authentication. */
data class BiometricCredentials(val email: String, val password: String)

/** Platform-backed, biometric-gated credential storage used for an explicit quick-login opt-in. */
interface BiometricLogin {
    fun isAvailable(): Boolean
    fun hasCredentials(): Boolean
    suspend fun saveCredentials(email: String, password: String): Boolean
    suspend fun authenticate(): BiometricCredentials?
    fun clear()
}

/** Used by previews and non-Android targets until a platform implementation is provided. */
object UnavailableBiometricLogin : BiometricLogin {
    override fun isAvailable() = false
    override fun hasCredentials() = false
    override suspend fun saveCredentials(email: String, password: String) = false
    override suspend fun authenticate(): BiometricCredentials? = null
    override fun clear() = Unit
}
