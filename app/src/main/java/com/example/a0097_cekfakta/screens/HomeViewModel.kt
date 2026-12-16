package com.example.a0097_cekfakta.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0097_cekfakta.data.local.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
        viewModelScope.launch {
            combine(tokenManager.userNameFlow, tokenManager.roleFlow) { name, role ->
                Pair(name ?: "Pengguna", role ?: "USER")
            }.collect { (name, role) ->
                _uiState.update {
                    it.copy(
                        userName = name.ifBlank { "Pengguna" },
                        role = role.ifBlank { "USER" }
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearSession()
            _uiState.update { it.copy(isLoggedOut = true) }
        }
    }
}