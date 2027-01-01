package com.example.a0097_cekfakta.data.remote

import com.example.a0097_cekfakta.data.local.TokenManager
import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    private val gson = Gson()
    private val lock = Any()

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        val isAuthEndpoint = path.endsWith("/api/auth/login") ||
                path.endsWith("/api/auth/register") ||
                path.endsWith("/api/auth/refresh")

        if (isAuthEndpoint) {
            return chain.proceed(originalRequest)
        }

        val initialToken = tokenManager.getAccessToken()
        val request = if (!initialToken.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $initialToken")
                .build()
        } else {
            originalRequest
        }

        val response = chain.proceed(request)

        if (response.code == 401) {
            synchronized(lock) {
                val currentToken = tokenManager.getAccessToken()
                if (!currentToken.isNullOrBlank() && currentToken != initialToken) {
                    response.close()
                    val newRequest = originalRequest.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                    return chain.proceed(newRequest)
                }

                val refreshToken = tokenManager.getRefreshToken()
                if (refreshToken.isNullOrBlank()) {
                    tokenManager.clearTokens()
                    return response
                }

                val scheme = originalRequest.url.scheme
                val host = originalRequest.url.host
                val port = originalRequest.url.port
                val portStr = if (port != 80 && port != 443 && port != -1) ":$port" else ""
                val baseUrl = "$scheme://$host$portStr"

                val refreshSuccess = performTokenRefresh(baseUrl, refreshToken)

                if (refreshSuccess) {
                    response.close()
                    val newToken = tokenManager.getAccessToken()
                    if (!newToken.isNullOrBlank()) {
                        val retryRequest = originalRequest.newBuilder()
                            .header("Authorization", "Bearer $newToken")
                            .build()
                        return chain.proceed(retryRequest)
                    }
                } else {
                    tokenManager.clearTokens()
                }
            }
        }

        return response
    }

    private fun performTokenRefresh(baseUrl: String, refreshToken: String): Boolean {
        return try {
            val refreshUrl = if (baseUrl.endsWith("/")) "${baseUrl}api/auth/refresh" else "$baseUrl/api/auth/refresh"
            val jsonPayload = gson.toJson(mapOf("refresh_token" to refreshToken))
            val body = jsonPayload.toRequestBody("application/json".toMediaTypeOrNull())

            val refreshRequest = Request.Builder()
                .url(refreshUrl)
                .post(body)
                .build()

            val client = OkHttpClient.Builder().build()
            val refreshResponse = client.newCall(refreshRequest).execute()
            val responseBody = refreshResponse.body?.string()

            if (refreshResponse.isSuccessful && !responseBody.isNullOrBlank()) {
                val authResponse = gson.fromJson(responseBody, AuthResponseDto::class.java)
                val newAccessToken = authResponse?.resolvedAccessToken()
                val newRefreshToken = authResponse?.resolvedRefreshToken() ?: refreshToken
                val newUser = authResponse?.resolvedUser()

                if (!newAccessToken.isNullOrBlank()) {
                    tokenManager.saveTokens(
                        accessToken = newAccessToken,
                        refreshToken = newRefreshToken
                    )
                    tokenManager.saveRole(newUser?.role ?: tokenManager.getRole())
                    true
                } else {
                    false
                }
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }
}
