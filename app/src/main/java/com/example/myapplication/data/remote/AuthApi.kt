package com.example.myapplication.data.remote

import com.example.myapplication.data.remote.dto.RegisterRequest
import com.example.myapplication.data.remote.dto.RegisterResponse
import com.example.myapplication.data.remote.dto.TokenObtainPair
import com.example.myapplication.data.remote.dto.TokenObtainPairRequest
import com.example.myapplication.data.remote.dto.TokenRefresh
import com.example.myapplication.data.remote.dto.TokenRefreshRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/token/")
    suspend fun token(@Body body: TokenObtainPairRequest): TokenObtainPair

    @POST("api/auth/token/refresh/")
    suspend fun refresh(@Body body: TokenRefreshRequest): TokenRefresh

    @POST("api/auth/register/")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse
}
