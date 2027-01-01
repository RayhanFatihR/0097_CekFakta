package com.example.a0097_cekfakta.ui.screens

import android.content.Context
import android.util.Log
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

    fun login(email: String, password: String, onSuccess: (String) -> Unit = {}) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                infoMessage = null
            )
            try {
                val response = apiService.login(
                    LoginRequest(email = email.trim(), password = password)
                )
                val body = response.body()
                Log.d("AuthViewModel", "login code=${response.code()} body=$body")
                val accessToken = body?.resolvedAccessToken()
                val refreshToken = body?.resolvedRefreshToken()
                val user = body?.resolvedUser()

                if (response.isSuccessful && !accessToken.isNullOrBlank()) {
                    tokenManager.saveTokens(
                        accessToken = accessToken,
                        refreshToken = refreshToken
                    )
                    tokenManager.saveRole(user?.role)

                    _uiState.value = AuthUiState(
                        isLoading = false,
                        isAuthenticated = true,
                        currentUser = user,
                        errorMessage = null,
                        infoMessage = null
                    )
                    onSuccess(user?.role.orEmpty())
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
                Log.e("AuthViewModel", "login exception", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isAuthenticated = false,
                    errorMessage = e.localizedMessage ?: "Gagal terhubung ke server"
                )
            }
        }
    }

    fun register(name: String, email: String, password: String, onSuccess: (() -> Unit)? = null) {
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
                Log.d("AuthViewModel", "register code=${response.code()} body=$body")
                val accessToken = body?.resolvedAccessToken()
                val refreshToken = body?.resolvedRefreshToken()
                val user = body?.resolvedUser()

                if (response.isSuccessful) {
                    if (!accessToken.isNullOrBlank()) {
                        tokenManager.saveTokens(
                            accessToken = accessToken,
                            refreshToken = refreshToken
                        )
                        tokenManager.saveRole(user?.role)
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = !accessToken.isNullOrBlank(),
                        currentUser = user,
                        infoMessage = body?.message ?: "Registrasi berhasil, silakan login"
                    )
                    onSuccess?.invoke()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: "Registrasi gagal (${response.code()})"
                    )
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "register exception", e)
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
                Log.d("AuthViewModel", "fetchCurrentUser code=${response.code()} body=$body")
                if (response.isSuccessful && body?.data != null) {
                    tokenManager.saveRole(body.data.role)
                    _uiState.value = _uiState.value.copy(
                        isAuthenticated = true,
                        currentUser = body.data
                    )
                } else if (response.code() == 401) {
                    refreshSession()
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "fetchCurrentUser exception", e)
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
                val body = response.body()
                Log.d("AuthViewModel", "refreshSession code=${response.code()} body=$body")
                val accessToken = body?.resolvedAccessToken()
                val newRefreshToken = body?.resolvedRefreshToken() ?: refreshToken
                val user = body?.resolvedUser() ?: _uiState.value.currentUser

                if (response.isSuccessful && !accessToken.isNullOrBlank()) {
                    tokenManager.saveTokens(
                        accessToken = accessToken,
                        refreshToken = newRefreshToken
                    )
                    tokenManager.saveRole(user?.role ?: tokenManager.getRole())
                    _uiState.value = _uiState.value.copy(
                        isAuthenticated = true,
                        currentUser = user
                    )
                    onResult?.invoke(true)
                } else {
                    logout()
                    onResult?.invoke(false)
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "refreshSession exception", e)
                onResult?.invoke(false)
            }
        }
    }

    fun logout() {
        tokenManager.clearTokens()
        _uiState.value = AuthUiState(isAuthenticated = false)
    }
}
