package com.example.a0097_cekfakta.screens

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryOption(
    val id: Int,
    val name: String
)

data class ClaimUiState(
    val categories: List<CategoryOption> = listOf(
        CategoryOption(1, "Kesehatan"),
        CategoryOption(2, "Politik & Pemerintahan"),
        CategoryOption(3, "Teknologi & Sosial Media"),
        CategoryOption(4, "Ekonomi & Keuangan"),
        CategoryOption(5, "Lainnya")
    ),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isSubmitted: Boolean = false
)

class ClaimViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ClaimUiState())
    val uiState: StateFlow<ClaimUiState> = _uiState.asStateFlow()

    fun submitClaim(
        title: String,
        claimText: String,
        sourceUrl: String,
        categoryId: Int?,
        screenshotUri: Uri?
    ) {
        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Judul klaim wajib diisi") }
            return
        }
        if (claimText.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Isi klaim / narasi berita wajib diisi") }
            return
        }
        if (categoryId == null) {
            _uiState.update { it.copy(errorMessage = "Pilih kategori berita terlebih dahulu") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            delay(800) // Simulasi POST /api/claims (dengan multipart screenshotUri jika ada)

            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    isSubmitted = true
                )
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetSubmitState() {
        _uiState.update { it.copy(isSubmitted = false, errorMessage = null) }
    }
}