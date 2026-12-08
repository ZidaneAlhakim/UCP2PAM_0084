package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.local.TokenManager
import com.example.ternakku.repository.TernakRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val message: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(
    private val repository: TernakRepository,
    tokenManager: TokenManager
) : ViewModel() {

    var uiState: AuthUiState by mutableStateOf(AuthUiState.Idle)
        private set

    var emailInput by mutableStateOf("")
    var passwordInput by mutableStateOf("")
    var usernameInput by mutableStateOf("")

    val savedToken: StateFlow<String?> = tokenManager.tokenFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val savedUsername: StateFlow<String?> = tokenManager.usernameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun resetState() {
        uiState = AuthUiState.Idle
    }

    fun login(onSuccess: () -> Unit) {
        if (emailInput.isBlank() || passwordInput.isBlank()) {
            uiState = AuthUiState.Error("Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            uiState = AuthUiState.Loading
            val result = repository.login(emailInput.trim(), passwordInput)
            result.fold(
                onSuccess = {
                    uiState = AuthUiState.Success(it.message)
                    passwordInput = ""
                    onSuccess()
                },
                onFailure = {
                    uiState = AuthUiState.Error(it.message ?: "Login gagal")
                }
            )
        }
    }

    fun register(onSuccess: () -> Unit) {
        if (usernameInput.isBlank() || emailInput.isBlank() || passwordInput.isBlank()) {
            uiState = AuthUiState.Error("Semua field wajib diisi")
            return
        }
        if (usernameInput.contains(" ")) {
            uiState = AuthUiState.Error("Username tidak boleh mengandung spasi")
            return
        }
        if (passwordInput.length < 8) {
            uiState = AuthUiState.Error("Password minimal 8 karakter")
            return
        }
        viewModelScope.launch {
            uiState = AuthUiState.Loading
            val result = repository.register(usernameInput.trim(), emailInput.trim(), passwordInput)
            result.fold(
                onSuccess = { msg ->
                    uiState = AuthUiState.Success(msg)
                    passwordInput = ""
                    onSuccess()
                },
                onFailure = {
                    uiState = AuthUiState.Error(it.message ?: "Registrasi gagal")
                }
            )
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            emailInput = ""
            passwordInput = ""
            usernameInput = ""
            uiState = AuthUiState.Idle
            onLoggedOut()
        }
    }
}