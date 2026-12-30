package com.example.a0097_cekfakta.ui.screens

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
import okhttp3.RequestBody.Companion.toRequestBody

data class ClaimUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val categories: List<CategoryDto> = emptyList(),
    val claims: List<ClaimDto> = emptyList(),
    val myClaims: List<ClaimDto> = emptyList(),
    val selectedClaim: ClaimDto? = null,
    val selectedStatus: String? = null,
    val selectedCategoryId: Int? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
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

    val isAdmin: Boolean
        get() = tokenManager.getRole().equals("ADMIN", ignoreCase = true)

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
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
                // Abaikan error sementara agar daftar klaim tetap bisa tampil
            }
        }
    }

    fun loadClaims(
        status: String? = _uiState.value.selectedStatus,
        categoryId: Int? = _uiState.value.selectedCategoryId,
        query: String = _uiState.value.searchQuery
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                selectedStatus = status,
                selectedCategoryId = categoryId,
                searchQuery = query,
                errorMessage = null
            )
            try {
                val response = apiService.getClaims(
                    status = status?.takeIf { it.isNotBlank() },
                    categoryId = categoryId,
                    query = query.trim().takeIf { it.isNotEmpty() }
                )
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        claims = body.data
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
                        myClaims = body.data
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

    fun loadClaimDetail(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = apiService.getClaimById(id)
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedClaim = body.data
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: "Detail klaim tidak ditemukan (${response.code()})"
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
        context: Context,
        title: String,
        claimText: String,
        categoryId: Int,
        sourceUrl: String? = null,
        screenshotUri: Uri? = null,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            try {
                val textMediaType = "text/plain".toMediaTypeOrNull()
                val titlePart = title.trim().toRequestBody(textMediaType)
                val claimTextPart = claimText.trim().toRequestBody(textMediaType)
                val categoryIdPart = categoryId.toString().toRequestBody(textMediaType)
                val sourceUrlPart = sourceUrl?.trim()?.takeIf { it.isNotEmpty() }?.toRequestBody(textMediaType)

                val screenshotPart = screenshotUri?.let { uri ->
                    buildScreenshotPart(context, uri)
                }

                val response = apiService.createClaim(
                    title = titlePart,
                    claimText = claimTextPart,
                    categoryId = categoryIdPart,
                    sourceUrl = sourceUrlPart,
                    screenshot = screenshotPart
                )
                val body = response.body()

                if (response.isSuccessful && body?.data != null) {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        successMessage = body.message ?: "Klaim berhasil diajukan"
                    )
                    loadClaims()
                    loadMyClaims()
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
                    errorMessage = e.localizedMessage ?: "Gagal mengunggah klaim"
                )
            }
        }
    }

    fun updateClaimStatus(
        id: Int,
        status: String,
        verdict: String? = null,
        confidenceScore: Double? = null,
        explanation: String? = null,
        references: List<String>? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            try {
                val response = apiService.updateClaimStatus(
                    id = id,
                    request = UpdateClaimStatusRequest(
                        status = status,
                        verdict = verdict,
                        confidenceScore = confidenceScore,
                        explanation = explanation,
                        references = references
                    )
                )
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        selectedClaim = body.data,
                        successMessage = body.message ?: "Status klaim diperbarui"
                    )
                    loadClaims()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = body?.message ?: "Gagal update status (${response.code()})"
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

    private fun buildScreenshotPart(context: Context, uri: Uri): MultipartBody.Part? {
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
        val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val extension = when {
            mimeType.contains("png") -> "png"
            mimeType.contains("webp") -> "webp"
            else -> "jpg"
        }
        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(
            name = "screenshot",
            filename = "claim_${System.currentTimeMillis()}.$extension",
            body = requestBody
        )
    }
}