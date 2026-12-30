package com.example.a0097_cekfakta.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponseDto>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponseDto>

    @POST("api/auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<AuthResponseDto>

    @GET("api/auth/me")
    suspend fun getMe(): Response<ApiResponse<UserDto>>

    @GET("api/categories")
    suspend fun getCategories(): Response<ApiResponse<List<CategoryDto>>>

    @GET("api/claims")
    suspend fun getClaims(
        @Query("status") status: String? = null,
        @Query("categoryId") categoryId: Int? = null,
        @Query("query") query: String? = null
    ): Response<ApiResponse<List<ClaimDto>>>

    @GET("api/claims/me")
    suspend fun getMyClaims(): Response<ApiResponse<List<ClaimDto>>>

    @GET("api/claims/{id}")
    suspend fun getClaimById(@Path("id") id: Int): Response<ApiResponse<ClaimDto>>

    @POST("api/claims")
    suspend fun createClaim(@Body request: CreateClaimRequest): Response<ApiResponse<ClaimDto>>

    @PATCH("api/claims/{id}/status")
    suspend fun updateClaimStatus(
        @Path("id") id: Int,
        @Body request: UpdateClaimStatusRequest
    ): Response<ApiResponse<ClaimDto>>
}