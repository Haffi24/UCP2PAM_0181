package com.example.ucp2pam_0181.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Hewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

@Serializable
data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan> = emptyList()
)

@Serializable
data class HewanSingleResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan? = null
)

@Serializable
data class DeleteHewanResponse(
    val success: Boolean,
    val message: String
)