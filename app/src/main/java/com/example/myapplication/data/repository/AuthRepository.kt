package com.example.myapplication.data.repository

import com.example.myapplication.data.auth.TokenStore
import com.example.myapplication.data.remote.ApiService
import com.example.myapplication.data.remote.dto.RegisterRequest
import com.example.myapplication.data.remote.dto.TokenObtainPairRequest
import com.example.myapplication.data.remote.dto.TokenRefreshRequest
import com.example.myapplication.data.remote.dto.UserProfileDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

data class UserProfile(
    val name: String,
    val email: String
)

@Singleton
class AuthRepository @Inject constructor(
    @Named("publicApi") private val publicApi: ApiService,  // token/refresh/register
    @Named("authedApi") private val authedApi: ApiService,  // authorized endpoints (e.g., /me)
    private val tokens: TokenStore
) {
    private val _user = MutableStateFlow<UserProfile?>(null)
    val user: StateFlow<UserProfile?> get() = _user

    suspend fun login(username: String, password: String) {
        try {
            val res = publicApi.token(TokenObtainPairRequest(username, password))
            tokens.save(res.access, res.refresh)

            val me = runCatching { authedApi.me() }.getOrNull()
            _user.value = me?.toUserProfile() ?: UserProfile(name = username, email = "")
        } catch (t: Throwable) {
            throw IllegalStateException("username or password is incorrect")
        }
    }

    suspend fun refreshToken() {
        val refresh = tokens.getRefresh()
        if (refresh.isBlank()) return
        val res = publicApi.refresh(TokenRefreshRequest(refresh))
        tokens.saveAccess(res.access)
    }

    suspend fun register(
        username: String,
        email: String,
        password: String,
        first: String?,
        last: String?
    ) {
        try {
            publicApi.register(RegisterRequest(username, password, email, first, last))
            _user.value = UserProfile(name = username, email = email)
        } catch (t: Throwable) {
            throw IllegalStateException("you can't register. the user already exist or you fill your information wrong")
        }
    }

    suspend fun logout() {
        tokens.clear()
        _user.value = null
    }

    suspend fun loadProfileIfPossible() {
        val hasAccess = tokens.getAccess().isNotBlank()
        if (!hasAccess) return
        val me = runCatching { authedApi.me() }.getOrNull()
        if (me != null) _user.value = me.toUserProfile()
    }

    suspend fun ensureSession(): Boolean {
        if (tokens.getAccess().isNotBlank()) {
            loadProfileIfPossible()
            return true
        }
        val refresh = tokens.getRefresh()
        if (refresh.isBlank()) return false

        val ok = runCatching {
            val res = publicApi.refresh(TokenRefreshRequest(refresh))
            tokens.saveAccess(res.access)
        }.isSuccess

        if (ok) loadProfileIfPossible()
        return ok
    }

    suspend fun putLastRoute(route: String) = tokens.putLastRoute(route)
    suspend fun getLastRoute(): String? = tokens.getLastRoute()

    suspend fun changePassword(current: String, new: String): Result<Unit> {
        return runCatching {
            val res = authedApi.changePassword(
                com.example.myapplication.data.remote.dto.ChangePasswordRequest(
                    old_password = current,
                    new_password = new
                )
            )
            if (!res.isSuccessful) {
                throw IllegalStateException("your oldPassword is incorrect or your new password need another characters")
            }
            Unit
        }
    }

    private fun UserProfileDto.toUserProfile(): UserProfile {
        val displayName = when {
            !first_name.isNullOrBlank() || !last_name.isNullOrBlank() ->
                listOfNotNull(first_name, last_name).joinToString(" ")
            !username.isNullOrBlank() -> username
            else -> email ?: ""
        }
        return UserProfile(
            name = displayName,
            email = email.orEmpty()
        )
    }

    suspend fun shouldShowOnboarding(): Boolean = tokens.getOnboardingSeen().not()
    suspend fun setOnboardingSeen() = tokens.setOnboardingSeen(true)
}