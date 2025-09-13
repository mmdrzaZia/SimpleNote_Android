package com.example.myapplication.data.auth

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.tokenDataStore by preferencesDataStore(name = "auth_prefs")

class TokenStore(private val context: Context) {

    companion object {
        private val ACCESS = stringPreferencesKey("access")
        private val REFRESH = stringPreferencesKey("refresh")
        private val LAST_ROUTE = stringPreferencesKey("last_route")

        private val ONBOARDING_SEEN = booleanPreferencesKey("onboarding_seen")
    }

    val accessToken: Flow<String?> = context.tokenDataStore.data.map { it[ACCESS] }
    val refreshToken: Flow<String?> = context.tokenDataStore.data.map { it[REFRESH] }
    val onboardingSeen: Flow<Boolean> = context.tokenDataStore.data.map { it[ONBOARDING_SEEN] ?: false }

    suspend fun save(access: String, refresh: String?) {
        context.tokenDataStore.edit { prefs ->
            prefs[ACCESS] = access
            if (refresh != null) prefs[REFRESH] = refresh
        }
    }

    suspend fun updateAccess(access: String) {
        context.tokenDataStore.edit { it[ACCESS] = access }
    }

    suspend fun saveAccess(access: String) {
        context.tokenDataStore.edit { it[ACCESS] = access }
    }

    suspend fun clear() {
        context.tokenDataStore.edit { it.clear() }
    }

    suspend fun getAccess(): String = accessToken.first().orEmpty()
    suspend fun getRefresh(): String = refreshToken.first().orEmpty()
    suspend fun hasAnyToken(): Boolean =
        getAccess().isNotBlank() || getRefresh().isNotBlank()

    suspend fun putLastRoute(route: String) {
        context.tokenDataStore.edit { it[LAST_ROUTE] = route }
    }

    suspend fun getLastRoute(): String? =
        context.tokenDataStore.data.map { it[LAST_ROUTE] }.first()

    suspend fun getOnboardingSeen(): Boolean = onboardingSeen.first()
    suspend fun setOnboardingSeen(seen: Boolean) {
        context.tokenDataStore.edit { it[ONBOARDING_SEEN] = seen }
    }
}
