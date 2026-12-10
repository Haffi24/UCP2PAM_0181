package com.example.ucp2pam_0181.apiservice

import com.example.ucp2pam_0181.modeldata.DeleteHewanResponse
import com.example.ucp2pam_0181.modeldata.HewanListResponse
import com.example.ucp2pam_0181.modeldata.HewanRequest
import com.example.ucp2pam_0181.modeldata.HewanSingleResponse
import com.example.ucp2pam_0181.modeldata.LoginRequest
import com.example.ucp2pam_0181.modeldata.LoginResponse
import com.example.ucp2pam_0181.modeldata.RegisterRequest
import com.example.ucp2pam_0181.modeldata.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TernakApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @GET("hewan")
    suspend fun getAllHewan(): HewanListResponse

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanSingleResponse

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): HewanSingleResponse

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): HewanSingleResponse

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): DeleteHewanResponse
}