package com.example.ucp2pam_0181.repositori

import android.content.Context
import com.example.ucp2pam_0181.apiservice.AuthInterceptor
import com.example.ucp2pam_0181.apiservice.TernakApiService
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val sessionManager: SessionManager
    val ternakRepository: TernakRepository
}

class DefaultContainerApp(context: Context) : ContainerApp {
    companion object {
        private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"
    }

    override val sessionManager: SessionManager by lazy {
        SessionManager(context)
    }

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    private val okHttpClient: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val apiService: TernakApiService by lazy {
        retrofit.create(TernakApiService::class.java)
    }

    override val ternakRepository: TernakRepository by lazy {
        NetworkTernakRepository(
            apiService = apiService,
            sessionManager = sessionManager
        )
    }
}