package com.example.myapplication.data.remote.okhttp

import com.example.myapplication.data.auth.TokenStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokens: TokenStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val access = runBlocking { tokens.accessToken.first() }
        val req = if (!access.isNullOrBlank()) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $access")
                .build()
        } else chain.request()
        return chain.proceed(req)
    }
}
