package com.example.a0097_cekfakta.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.a0097_cekfakta.data.local.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HomeUiState(
    val userName: String = "Pengguna",
    val role: String = "USER",
    val isLoggedOut: Boolean = false
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application.applicationContext)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refreshSessionState()
    }

    fun refreshSessionState(userName: String? = null) {
        val savedRole = tokenManager.getRole().orEmpty()
        val hasToken = !tokenManager.getAccessToken().isNullOrBlank()

        _uiState.update { current ->
            current.copy(
                userName = userName?.takeIf { it.isNotBlank() } ?: current.userName,
                role = savedRole.ifBlank { "USER" },
                isLoggedOut = !hasToken
            )
        }
    }

    fun logout() {
        tokenManager.clearTokens()
        _uiState.value = HomeUiState(isLoggedOut = true)
    }
}