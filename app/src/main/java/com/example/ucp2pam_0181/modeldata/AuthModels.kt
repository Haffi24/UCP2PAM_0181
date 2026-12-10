package com.example.ucp2pam_0181.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class UserInfo(
    val id: String,
    val username: String,
    val email: String? = null
)

@Serializable
data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserInfo
)

@Serializable
data class RegisterResponse(
    val message: String,
    val data: UserInfo? = null
)