package com.example.a0097_cekfakta.data.remote

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class RefreshTokenRequest(
    @SerializedName(value = "refresh_token", alternate = ["refreshToken"])
    val refreshToken: String
)

data class UserDto(
    val id: Int? = null,
    val name: String? = null,
    val email: String? = null,
    val role: String? = null
)

data class AuthDataDto(
    @SerializedName(value = "access_token", alternate = ["accessToken", "token"])
    val accessToken: String? = null,
    @SerializedName(value = "refresh_token", alternate = ["refreshToken"])
    val refreshToken: String? = null,
    val user: UserDto? = null
)

data class AuthResponseDto(
    val success: Boolean? = null,
    val message: String? = null,
    @SerializedName(value = "access_token", alternate = ["accessToken", "token"])
    val accessToken: String? = null,
    @SerializedName(value = "refresh_token", alternate = ["refreshToken"])
    val refreshToken: String? = null,
    val user: UserDto? = null,
    val data: AuthDataDto? = null
) {
    fun resolvedAccessToken(): String? = accessToken ?: data?.accessToken
    fun resolvedRefreshToken(): String? = refreshToken ?: data?.refreshToken
    fun resolvedUser(): UserDto? = user ?: data?.user
}

data class ApiResponse<T>(
    val success: Boolean? = null,
    val message: String? = null,
    val data: T? = null
)