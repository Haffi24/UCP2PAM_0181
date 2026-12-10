package com.example.ucp2pam_0181.apiservice

import com.example.ucp2pam_0181.repositori.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = sessionManager.getToken()

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        if (!token.isNullOrBlank() && !originalRequest.url.encodedPath.contains("/auth/")) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())

        if ((response.code == 401 || response.code == 403) &&
            !originalRequest.url.encodedPath.contains("/auth/")
        ) {
            sessionManager.clearSession()
        }

        return response
    }
}