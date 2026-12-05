package figueroa.rene.biometricauth.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import figueroa.rene.biometricauth.data.AuthPreferencesRepository
import figueroa.rene.biometricauth.data.authenticate
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authPreferencesRepository: AuthPreferencesRepository
) : ViewModel() {
    var authStatus by mutableStateOf("")
    var currentUser by mutableStateOf("")
        private set
    var savedUser by mutableStateOf("")
        private set
    var biometricEnabled by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            authPreferencesRepository.preferences.collect { preferences ->
                savedUser = preferences.savedUser
                biometricEnabled = preferences.biometricEnabled
            }
        }
    }

    fun login(user: String,
        password: String,
        onRequestBiometric: () -> Unit,
        onSuccess: () -> Unit
    ) {
        if (user.isBlank() && password.isBlank() && biometricEnabled && savedUser.isNotBlank()) {
            authStatus = "Confirma tu identidad con biometría"
            onRequestBiometric()
            return
        }

        if (authenticate(user, password)) { val authenticatedUser = user.trim()
            currentUser = authenticatedUser
            authStatus = ""
            viewModelScope.launch {
                authPreferencesRepository.saveUser(authenticatedUser)
                onSuccess()
            }
        } else {
            authStatus = "Credenciales inválidas"
        }
    }

    fun onBiometricAuthenticated(onSuccess: () -> Unit) {
        if (biometricEnabled && savedUser.isNotBlank()) {
            currentUser = savedUser
            authStatus = ""
            onSuccess()
        } else {
            authStatus = "Inicia sesión con tus credenciales primero"
        }
    }

    fun updateBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            authPreferencesRepository.setBiometricEnabled(enabled)
        }
    }

    fun logout() {
        currentUser = ""
        authStatus = ""
    }
}
