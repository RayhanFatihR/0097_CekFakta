package com.example.a0097_cekfakta.screens

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0097_cekfakta.data.local.TokenManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isAuthenticated: Boolean = false,
    val userRole: String = "USER"
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application.applicationContext)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Kata sandi minimal 6 karakter") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            delay(800) // Simulasi request API sementara sebelum backend terhubung

            // Sementara: jika email mengandung "admin", masuk sebagai ADMIN (Fact-Checker)
            val simulatedRole = if (email.lowercase().contains("admin")) "ADMIN" else "USER"
            val simulatedName = email.substringBefore("@").replaceFirstChar { it.uppercase() }

            tokenManager.saveSession(
                accessToken = "dummy_access_token_jwt",
                refreshToken = "dummy_refresh_token_jwt",
                role = simulatedRole,
                userName = simulatedName
            )

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isAuthenticated = true,
                    userRole = simulatedRole
                )
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama lengkap wajib diisi") }
            return
        }
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Kata sandi minimal 6 karakter") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            delay(800) // Simulasi POST /api/auth/register

            _uiState.update {
                it.copy(
                    isLoading = false,
                    successMessage = "Registrasi berhasil! Silakan masuk dengan akun Anda."
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun resetAuthState() {
        _uiState.value = AuthUiState()
    }
}