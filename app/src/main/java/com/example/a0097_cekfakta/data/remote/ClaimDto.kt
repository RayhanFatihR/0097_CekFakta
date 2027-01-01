package com.example.a0097_cekfakta.data.remote

import com.google.gson.annotations.SerializedName

data class UserResponseDto(
    val success: Boolean? = null,
    val message: String? = null,
    val data: UserDto? = null
)

data class CategoriesResponseDto(
    val success: Boolean? = null,
    val message: String? = null,
    val data: List<CategoryDto>? = null
)

data class CategoryResponseDto(
    val success: Boolean? = null,
    val message: String? = null,
    val data: CategoryDto? = null
)

data class ClaimsResponseDto(
    val success: Boolean? = null,
    val message: String? = null,
    @SerializedName(value = "data", alternate = ["claims", "items"])
    val data: List<ClaimDto>? = null
) {
    fun resolvedClaims(): List<ClaimDto> = data ?: emptyList()
}

data class ClaimResponseDto(
    val success: Boolean? = null,
    val message: String? = null,
    @SerializedName(value = "data", alternate = ["claim", "item"])
    val data: ClaimDto? = null
) {
    fun resolvedClaim(): ClaimDto? = data
}

data class CategoryDto(
    val id: Int = 0,
    val name: String = "",
    val slug: String? = null,
    val description: String? = null
)

data class ClaimDto(
    val id: Int? = null,
    val title: String? = null,
    @SerializedName(value = "claimText", alternate = ["claim_text"])
    val claimText: String? = null,
    val content: String? = null,
    val description: String? = null,
    @SerializedName(value = "sourceUrl", alternate = ["source_url"])
    val sourceUrl: String? = null,
    val screenshot: String? = null,
    val status: String? = null,
    val verdict: String? = null,
    @SerializedName(value = "confidenceScore", alternate = ["confidence_score"])
    val confidenceScore: Double? = null,
    val explanation: String? = null,
    val references: List<String>? = null,
    val notes: String? = null,
    @SerializedName(value = "categoryId", alternate = ["category_id"])
    val categoryId: Int? = null,
    val category: CategoryDto? = null,
    @SerializedName(value = "userId", alternate = ["user_id"])
    val userId: Int? = null,
    val user: UserDto? = null,
    @SerializedName(value = "createdAt", alternate = ["created_at"])
    val createdAt: String? = null,
    @SerializedName(value = "updatedAt", alternate = ["updated_at"])
    val updatedAt: String? = null
)

data class CreateCategoryRequest(
    val name: String,
    val description: String? = null
)

data class CreateClaimRequest(
    val title: String,
    @SerializedName(value = "claimText", alternate = ["claim_text", "content"])
    val claimText: String,
    @SerializedName(value = "categoryId", alternate = ["category_id"])
    val categoryId: Int? = null,
    @SerializedName(value = "sourceUrl", alternate = ["source_url"])
    val sourceUrl: String? = null,
    val screenshot: String? = null
)

data class UpdateClaimStatusRequest(
    val status: String,
    val verdict: String? = null,
    @SerializedName(value = "confidenceScore", alternate = ["confidence_score"])
    val confidenceScore: Double? = null,
    val explanation: String? = null,
    val references: List<String>? = null,
    val notes: String? = null
)
