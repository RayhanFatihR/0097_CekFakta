package com.example.a0097_cekfakta.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // Auth
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthDataDto>>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthDataDto>>

    @POST("api/auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<ApiResponse<AuthDataDto>>

    @GET("api/auth/me")
    suspend fun getMe(): Response<ApiResponse<UserDto>>

    // Categories
    @GET("api/categories")
    suspend fun getCategories(): Response<ApiResponse<List<CategoryDto>>>

    @POST("api/categories")
    suspend fun createCategory(@Body request: CreateCategoryRequest): Response<ApiResponse<CategoryDto>>

    // Claims
    @GET("api/claims")
    suspend fun getClaims(
        @Query("status") status: String? = null,
        @Query("categoryId") categoryId: Int? = null,
        @Query("q") query: String? = null
    ): Response<ApiResponse<List<ClaimDto>>>

    @GET("api/claims/mine")
    suspend fun getMyClaims(): Response<ApiResponse<List<ClaimDto>>>

    @GET("api/claims/{id}")
    suspend fun getClaimById(@Path("id") id: Int): Response<ApiResponse<ClaimDto>>

    @Multipart
    @POST("api/claims")
    suspend fun createClaim(
        @Part("title") title: RequestBody,
        @Part("claimText") claimText: RequestBody,
        @Part("categoryId") categoryId: RequestBody,
        @Part("sourceUrl") sourceUrl: RequestBody? = null,
        @Part screenshot: MultipartBody.Part? = null
    ): Response<ApiResponse<ClaimDto>>

    @PATCH("api/claims/{id}/status")
    suspend fun updateClaimStatus(
        @Path("id") id: Int,
        @Body request: UpdateClaimStatusRequest
    ): Response<ApiResponse<ClaimDto>>
}