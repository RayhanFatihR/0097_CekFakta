package com.example.a0097_cekfakta.data.remote

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean? = null,
    val message: String? = null,
    val data: T? = null
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)

data class UserDto(
    val id: Int? = null,
    val name: String? = null,
    val email: String? = null,
    val role: String? = null
)

data class AuthDataDto(
    @SerializedName("access_token")
    val accessToken: String? = null,
    @SerializedName("refresh_token")
    val refreshToken: String? = null,
    val user: UserDto? = null
)

data class CategoryDto(
    val id: Int,
    val name: String,
    val description: String? = null
)

data class CreateCategoryRequest(
    val name: String,
    val description: String? = null
)

data class ClaimDto(
    val id: Int,
    val title: String? = null,
    val claimText: String? = null,
    val sourceUrl: String? = null,
    val screenshotUrl: String? = null,
    val status: String? = null,
    val verdict: String? = null,
    val confidenceScore: Double? = null,
    val explanation: String? = null,
    val references: List<String>? = null,
    val categoryId: Int? = null,
    val category: CategoryDto? = null,
    val user: UserDto? = null,
    val createdAt: String? = null
)

data class UpdateClaimStatusRequest(
    val status: String,
    val verdict: String? = null,
    val confidenceScore: Double? = null,
    val explanation: String? = null,
    val references: List<String>? = null
)