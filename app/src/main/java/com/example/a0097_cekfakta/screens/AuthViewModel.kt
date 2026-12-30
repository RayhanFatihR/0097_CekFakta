package com.example.a0097_cekfakta.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0097_cekfakta.data.local.TokenManager
import com.example.a0097_cekfakta.data.remote.ApiClient
import com.example.a0097_cekfakta.data.remote.ApiService
import com.example.a0097_cekfakta.data.remote.LoginRequest
import com.example.a0097_cekfakta.data.remote.RefreshTokenRequest
import com.example.a0097_cekfakta.data.remote.RegisterRequest
import com.example.a0097_cekfakta.data.remote.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val currentUser: UserDto? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class AuthViewModel(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : ViewModel() {

    constructor(context: Context) : this(
        apiService = ApiClient.getApiService(context.applicationContext),
        tokenManager = TokenManager(context.applicationContext)
    )

    private val _uiState = MutableStateFlow(
        AuthUiState(isAuthenticated = !tokenManager.getAccessToken().isNullOrBlank())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, infoMessage = null)
    }

    fun consumeAuthNavigation() {
        _uiState.value = _uiState.value.copy(errorMessage = null, infoMessage = null)
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                infoMessage = null
            )
            try {
                val response = apiService.login(LoginRequest(email = email.trim(), password = password))
                val body = response.body()
                val authData = body?.data

                if (response.isSuccessful && !authData?.accessToken.isNullOrBlank()) {
                    tokenManager.saveTokens(
                        accessToken = authData.accessToken,
                        refreshToken = authData.refreshToken
                    )
                    tokenManager.saveRole(authData.user?.role)

                    _uiState.value = AuthUiState(
                        isLoading = false,
                        isAuthenticated = true,
                        currentUser = authData.user,
                        errorMessage = null,
                        infoMessage = null
                    )
                } else if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = false,
                        errorMessage = "Login sukses tetapi token tidak ditemukan di response server (cek format JSON/DTO)"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = false,
                        errorMessage = body?.message ?: "Login gagal (${response.code()})"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isAuthenticated = false,
                    errorMessage = e.localizedMessage ?: "Gagal terhubung ke server"
                )
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                infoMessage = null
            )
            try {
                val response = apiService.register(
                    RegisterRequest(
                        name = name.trim(),
                        email = email.trim(),
                        password = password
                    )
                )
                val body = response.body()
                val authData = body?.data

                if (response.isSuccessful) {
                    if (!authData?.accessToken.isNullOrBlank()) {
                        tokenManager.saveTokens(
                            accessToken = authData.accessToken,
                            refreshToken = authData.refreshToken
                        )
                        tokenManager.saveRole(authData.user?.role)
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = !authData?.accessToken.isNullOrBlank(),
                        currentUser = authData?.user,
                        infoMessage = body?.message ?: "Registrasi berhasil, silakan login"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: "Registrasi gagal (${response.code()})"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Gagal terhubung ke server"
                )
            }
        }
    }

    fun fetchCurrentUser() {
        viewModelScope.launch {
            try {
                val response = apiService.getMe()
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    tokenManager.saveRole(body.data.role)
                    _uiState.value = _uiState.value.copy(
                        isAuthenticated = true,
                        currentUser = body.data
                    )
                } else if (response.code() == 401) {
                    refreshSession()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun refreshSession(onResult: ((Boolean) -> Unit)? = null) {
        val refreshToken = tokenManager.getRefreshToken()
        if (refreshToken.isNullOrBlank()) {
            logout()
            onResult?.invoke(false)
            return
        }

        viewModelScope.launch {
            try {
                val response = apiService.refreshToken(RefreshTokenRequest(refreshToken))
                val authData = response.body()?.data
                if (response.isSuccessful && !authData?.accessToken.isNullOrBlank()) {
                    tokenManager.saveTokens(
                        accessToken = authData.accessToken,
                        refreshToken = authData.refreshToken ?: refreshToken
                    )
                    tokenManager.saveRole(authData.user?.role ?: tokenManager.getRole())
                    _uiState.value = _uiState.value.copy(
                        isAuthenticated = true,
                        currentUser = authData.user ?: _uiState.value.currentUser
                    )
                    onResult?.invoke(true)
                } else {
                    logout()
                    onResult?.invoke(false)
                }
            } catch (_: Exception) {
                onResult?.invoke(false)
            }
        }
    }

    fun logout() {
        tokenManager.clearTokens()
        _uiState.value = AuthUiState(isAuthenticated = false)
    }
}