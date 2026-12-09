package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.ServiceLocator
import com.example.ternakku.data.remote.ApiResult
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val info: String? = null,
    val loggedIn: Boolean = false,
    val registered: Boolean = false,
)

class AuthViewModel : ViewModel() {

    private val repository = ServiceLocator.authRepository

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(error = "Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(loading = true, error = null)
            when (val result = repository.login(email, password)) {
                is ApiResult.Success -> uiState = uiState.copy(loading = false, loggedIn = true)
                is ApiResult.Error -> uiState = uiState.copy(loading = false, error = result.message)
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        val validationError = when {
            username.length < 3 -> "Username minimal 3 karakter"
            username.contains(" ") -> "Username tidak boleh mengandung spasi"
            !email.contains("@") -> "Format email tidak valid"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }

        if (validationError != null) {
            uiState = uiState.copy(error = validationError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(loading = true, error = null)
            when (val result = repository.register(username, email, password)) {
                is ApiResult.Success -> uiState = uiState.copy(loading = false, registered = true, info = result.data)
                is ApiResult.Error -> uiState = uiState.copy(loading = false, error = result.message)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            uiState = AuthUiState()
        }
    }

    fun consumeError() {
        uiState = uiState.copy(error = null)
    }

    fun consumeNavigation() {
        uiState = uiState.copy(loggedIn = false, registered = false, info = null)
    }
}
