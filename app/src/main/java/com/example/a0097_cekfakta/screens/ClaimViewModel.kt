package com.example.a0097_cekfakta.screens

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0097_cekfakta.data.local.TokenManager
import com.example.a0097_cekfakta.data.remote.ApiClient
import com.example.a0097_cekfakta.data.remote.ApiService
import com.example.a0097_cekfakta.data.remote.CategoryDto
import com.example.a0097_cekfakta.data.remote.ClaimDto
import com.example.a0097_cekfakta.data.remote.UpdateClaimStatusRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

data class ClaimUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val categories: List<CategoryDto> = emptyList(),
    val claims: List<ClaimDto> = emptyList(),
    val myClaims: List<ClaimDto> = emptyList(),
    val selectedClaim: ClaimDto? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val successMessage: String? = null,
    val submitSuccess: Boolean = false
)

class ClaimViewModel(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : ViewModel() {

    constructor(context: Context) : this(
        apiService = ApiClient.getApiService(context.applicationContext),
        tokenManager = TokenManager(context.applicationContext)
    )

    private val _uiState = MutableStateFlow(ClaimUiState())
    val uiState: StateFlow<ClaimUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            infoMessage = null,
            successMessage = null,
            submitSuccess = false
        )
    }

    fun loadCategories() {
        viewModelScope.launch {
            try {
                val response = apiService.getCategories()
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    _uiState.value = _uiState.value.copy(categories = body.data)
                }
            } catch (_: Exception) {
            }
        }
    }

    fun loadClaims(
        status: String? = null,
        categoryId: Int? = null,
        query: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = apiService.getClaims(
                    status = status?.takeIf { it.isNotBlank() },
                    categoryId = categoryId,
                    query = query?.trim()?.takeIf { it.isNotEmpty() }
                )
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        claims = body.data,
                        errorMessage = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: "Gagal memuat klaim (${response.code()})"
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

    fun loadMyClaims() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = apiService.getMyClaims()
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        myClaims = body.data,
                        errorMessage = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: "Gagal memuat klaim saya (${response.code()})"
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

    fun loadClaimById(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = apiService.getClaimById(id)
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedClaim = body.data,
                        errorMessage = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: "Gagal memuat detail klaim (${response.code()})"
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

    fun createClaim(
        title: String,
        claimText: String,
        categoryId: Int? = null,
        sourceUrl: String? = null,
        screenshot: String? = null,
        screenshotUrl: String? = null,
        context: Context? = null,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                errorMessage = null,
                infoMessage = null,
                successMessage = null,
                submitSuccess = false
            )
            try {
                val titleBody = title.trim().toRequestBody("text/plain".toMediaTypeOrNull())
                val textBody = claimText.trim().toRequestBody("text/plain".toMediaTypeOrNull())
                val catIdBody = categoryId?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())
                val sourceUrlBody = sourceUrl?.trim()?.takeIf { it.isNotEmpty() }?.toRequestBody("text/plain".toMediaTypeOrNull())

                val resolvedScreenshotUri = screenshot ?: screenshotUrl
                var screenshotPart: MultipartBody.Part? = null

                if (!resolvedScreenshotUri.isNullOrBlank() && context != null) {
                    try {
                        val uri = Uri.parse(resolvedScreenshotUri)
                        val contentResolver = context.contentResolver
                        val mimeType = contentResolver.getType(uri) ?: "image/*"
                        val inputStream = contentResolver.openInputStream(uri)
                        if (inputStream != null) {
                            val bytes = inputStream.readBytes()
                            inputStream.close()
                            val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
                            val fileName = "screenshot_${System.currentTimeMillis()}.jpg"
                            screenshotPart = MultipartBody.Part.createFormData("screenshot", fileName, requestBody)
                        }
                    } catch (_: Exception) {
                    }
                }

                val response = apiService.createClaim(
                    title = titleBody,
                    claimText = textBody,
                    categoryId = catIdBody,
                    sourceUrl = sourceUrlBody,
                    screenshot = screenshotPart
                )
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    val created = body.data
                    val msg = body.message ?: "Klaim berhasil dikirim"
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        claims = listOf(created) + _uiState.value.claims,
                        myClaims = listOf(created) + _uiState.value.myClaims,
                        selectedClaim = created,
                        infoMessage = msg,
                        successMessage = msg,
                        submitSuccess = true
                    )
                    onSuccess?.invoke()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = body?.message ?: "Gagal mengirim klaim (${response.code()})"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    errorMessage = e.localizedMessage ?: "Gagal terhubung ke server"
                )
            }
        }
    }

    fun updateClaimStatus(
        claimId: Int,
        status: String,
        verdict: String? = null,
        confidenceScore: Double? = null,
        explanation: String? = null,
        references: List<String>? = null,
        notes: String? = null,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                errorMessage = null,
                infoMessage = null,
                successMessage = null
            )
            try {
                val response = apiService.updateClaimStatus(
                    id = claimId,
                    request = UpdateClaimStatusRequest(
                        status = status,
                        verdict = verdict,
                        confidenceScore = confidenceScore,
                        explanation = explanation,
                        references = references,
                        notes = notes
                    )
                )
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    val updated = body.data
                    val msg = body.message ?: "Status klaim diperbarui"
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        claims = _uiState.value.claims.map { if (it.id == claimId) updated else it },
                        myClaims = _uiState.value.myClaims.map { if (it.id == claimId) updated else it },
                        selectedClaim = if (_uiState.value.selectedClaim?.id == claimId) updated else _uiState.value.selectedClaim,
                        infoMessage = msg,
                        successMessage = msg,
                        submitSuccess = true
                    )
                    onSuccess?.invoke()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = body?.message ?: "Gagal memperbarui status (${response.code()})"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    errorMessage = e.localizedMessage ?: "Gagal terhubung ke server"
                )
            }
        }
    }
}
