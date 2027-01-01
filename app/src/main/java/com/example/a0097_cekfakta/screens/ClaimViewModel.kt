package com.example.a0097_cekfakta.screens

import android.content.Context
import android.net.Uri
import android.util.Log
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
                Log.d("ClaimViewModel", "loadCategories code=${response.code()} body=$body")
                if (response.isSuccessful && body?.data != null) {
                    _uiState.value = _uiState.value.copy(categories = body.data)
                }
            } catch (e: Exception) {
                Log.e("ClaimViewModel", "loadCategories error", e)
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
                Log.d("ClaimViewModel", "loadClaims code=${response.code()} body=$body")
                val claimsList = body?.resolvedClaims() ?: emptyList()
                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        claims = claimsList,
                        errorMessage = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: "Gagal memuat klaim (${response.code()})"
                    )
                }
            } catch (e: Exception) {
                Log.e("ClaimViewModel", "loadClaims error", e)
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
                Log.d("ClaimViewModel", "loadMyClaims code=${response.code()} body=$body")
                val claimsList = body?.resolvedClaims() ?: emptyList()
                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        myClaims = claimsList,
                        errorMessage = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: "Gagal memuat klaim saya (${response.code()})"
                    )
                }
            } catch (e: Exception) {
                Log.e("ClaimViewModel", "loadMyClaims error", e)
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
                Log.d("ClaimViewModel", "loadClaimById code=${response.code()} body=$body")
                val claimItem = body?.resolvedClaim()
                if (response.isSuccessful && claimItem != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedClaim = claimItem,
                        errorMessage = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = body?.message ?: "Gagal memuat detail klaim (${response.code()})"
                    )
                }
            } catch (e: Exception) {
                Log.e("ClaimViewModel", "loadClaimById error", e)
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
                    } catch (e: Exception) {
                        Log.e("ClaimViewModel", "Failed to prepare screenshot part", e)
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
                Log.d("ClaimViewModel", "createClaim code=${response.code()} body=$body")

                val created = body?.resolvedClaim()
                if (response.isSuccessful) {
                    val msg = body?.message ?: "Klaim berhasil dikirim"
                    val currentClaims = _uiState.value.claims
                    val currentMyClaims = _uiState.value.myClaims
                    val updatedClaims = if (created != null) listOf(created) + currentClaims.filterNot { it.id == created.id } else currentClaims
                    val updatedMyClaims = if (created != null) listOf(created) + currentMyClaims.filterNot { it.id == created.id } else currentMyClaims

                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        claims = updatedClaims,
                        myClaims = updatedMyClaims,
                        selectedClaim = created ?: _uiState.value.selectedClaim,
                        infoMessage = msg,
                        successMessage = msg,
                        submitSuccess = true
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
                Log.e("ClaimViewModel", "createClaim error", e)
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
                Log.d("ClaimViewModel", "updateClaimStatus code=${response.code()} body=$body")
                val updated = body?.resolvedClaim()
                if (response.isSuccessful && updated != null) {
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
                Log.e("ClaimViewModel", "updateClaimStatus error", e)
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    errorMessage = e.localizedMessage ?: "Gagal terhubung ke server"
                )
            }
        }
    }
}
