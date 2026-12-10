package com.example.ucp2pam_0181.repositori

import com.example.ucp2pam_0181.apiservice.TernakApiService
import com.example.ucp2pam_0181.modeldata.Hewan
import com.example.ucp2pam_0181.modeldata.HewanRequest
import com.example.ucp2pam_0181.modeldata.LoginRequest
import com.example.ucp2pam_0181.modeldata.LoginResponse
import com.example.ucp2pam_0181.modeldata.RegisterRequest
import com.example.ucp2pam_0181.modeldata.RegisterResponse
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

interface TernakRepository {
    suspend fun login(email: String, password: String): LoginResponse
    suspend fun register(username: String, email: String, password: String): RegisterResponse
    suspend fun getAllHewan(): List<Hewan>
    suspend fun getHewanById(id: Int): Hewan
    suspend fun createHewan(request: HewanRequest): Hewan
    suspend fun updateHewan(id: Int, request: HewanRequest): Hewan
    suspend fun deleteHewan(id: Int): String
}

class NetworkTernakRepository(
    private val apiService: TernakApiService,
    private val sessionManager: SessionManager
) : TernakRepository {

    override suspend fun login(email: String, password: String): LoginResponse {
        try {
            val response = apiService.login(LoginRequest(email = email.trim(), password = password))
            sessionManager.saveSession(
                token = response.token,
                userId = response.user.id,
                username = response.user.username
            )
            return response
        } catch (e: Exception) {
            throw Exception(parseErrorMessage(e))
        }
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): RegisterResponse {
        try {
            return apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
        } catch (e: Exception) {
            throw Exception(parseErrorMessage(e))
        }
    }

    override suspend fun getAllHewan(): List<Hewan> {
        try {
            return apiService.getAllHewan().data
        } catch (e: Exception) {
            throw Exception(parseErrorMessage(e))
        }
    }

    override suspend fun getHewanById(id: Int): Hewan {
        try {
            val response = apiService.getHewanById(id)
            return response.data ?: throw Exception("Data hewan tidak ditemukan")
        } catch (e: Exception) {
            throw Exception(parseErrorMessage(e))
        }
    }

    override suspend fun createHewan(request: HewanRequest): Hewan {
        try {
            val response = apiService.createHewan(request)
            return response.data ?: throw Exception("Gagal menyimpan data hewan")
        } catch (e: Exception) {
            throw Exception(parseErrorMessage(e))
        }
    }

    override suspend fun updateHewan(id: Int, request: HewanRequest): Hewan {
        try {
            val response = apiService.updateHewan(id, request)
            return response.data ?: throw Exception("Gagal memperbarui data hewan")
        } catch (e: Exception) {
            throw Exception(parseErrorMessage(e))
        }
    }

    override suspend fun deleteHewan(id: Int): String {
        try {
            return apiService.deleteHewan(id).message
        } catch (e: Exception) {
            throw Exception(parseErrorMessage(e))
        }
    }

    private fun parseErrorMessage(e: Exception): String {
        return when (e) {
            is HttpException -> {
                val errorBody = e.response()?.errorBody()?.string()
                if (!errorBody.isNullOrBlank()) {
                    try {
                        val json = JSONObject(errorBody)
                        if (json.has("message")) {
                            json.getString("message")
                        } else if (json.has("errors")) {
                            val errors = json.getJSONArray("errors")
                            if (errors.length() > 0) {
                                errors.getJSONObject(0).optString("msg", "Input tidak valid")
                            } else {
                                "Validasi gagal (${e.code()})"
                            }
                        } else {
                            "Kesalahan server (${e.code()})"
                        }
                    } catch (_: Exception) {
                        "Kesalahan server (${e.code()})"
                    }
                } else {
                    when (e.code()) {
                        401 -> "Sesi tidak valid atau email/password salah"
                        403 -> "Akses ditolak, token kadaluarsa"
                        404 -> "Data tidak ditemukan"
                        else -> "Kesalahan HTTP ${e.code()}"
                    }
                }
            }
            is IOException -> "Gagal terhubung ke server. Pastikan backend berjalan & internet aktif."
            else -> e.message ?: "Terjadi kesalahan tidak terduga"
        }
    }
}