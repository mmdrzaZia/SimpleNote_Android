package com.example.myapplication.data.remote.dto

data class TokenObtainPairRequest(val username: String, val password: String)
data class TokenObtainPair(val access: String, val refresh: String)

data class TokenRefreshRequest(val refresh: String)
data class TokenRefresh(val access: String)

data class RegisterRequest(
    val username: String,
    val password: String,
    val email: String,
    val first_name: String? = null,
    val last_name: String? = null
)
data class RegisterResponse(
    val id: Int,
    val username: String,
    val email: String
)
