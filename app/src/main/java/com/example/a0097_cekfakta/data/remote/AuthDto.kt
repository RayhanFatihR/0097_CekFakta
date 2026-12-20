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
    @SerializedName("refresh_token")
    val refreshToken: String
)

data class AuthUserDto(
    val id: Int? = null,
    val name: String = "",
    val email: String = "",
    val role: String = "USER"
)

data class AuthResponse(
    val success: Boolean = true,
    val message: String? = null,
    @SerializedName("access_token")
    val accessToken: String = "",
    @SerializedName("refresh_token")
    val refreshToken: String = "",
    val user: AuthUserDto? = null
)