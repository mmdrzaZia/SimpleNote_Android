package com.example.myapplication.data.remote.okhttp

import com.example.myapplication.data.auth.TokenStore
import com.example.myapplication.data.remote.AuthApi
import com.example.myapplication.data.remote.dto.TokenRefreshRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenRefreshAuthenticator @Inject constructor(
    private val tokens: TokenStore,
    private val authApi: AuthApi
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null

        val refresh = runBlocking { tokens.refreshToken.first() } ?: return null
        val newAccess = try {
            runBlocking { authApi.refresh(TokenRefreshRequest(refresh)).access }
        } catch (_: Exception) {
            runBlocking { tokens.clear() }
            return null
        }
        runBlocking { tokens.updateAccess(newAccess) }

        return response.request.newBuilder()
            .header("Authorization", "Bearer $newAccess")
            .build()
    }

    private fun responseCount(r: Response): Int {
        var res: Response? = r
        var count = 1
        while (res?.priorResponse != null) { count++; res = res.priorResponse }
        return count
    }
}
