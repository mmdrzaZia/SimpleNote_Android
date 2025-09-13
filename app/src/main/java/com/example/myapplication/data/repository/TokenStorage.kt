package com.example.myapplication.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

@Singleton
class TokenStorage @Inject constructor(
    private val context: Context
) {
    companion object {
        private val KEY_ACCESS = stringPreferencesKey("access_token")
        private val KEY_REFRESH = stringPreferencesKey("refresh_token")
    }

    suspend fun save(access: String, refresh: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACCESS] = access
            prefs[KEY_REFRESH] = refresh
        }
    }

    suspend fun saveAccess(access: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACCESS] = access
        }
    }

    suspend fun getAccess(): String {
        val prefs = context.dataStore.data.first()
        return prefs[KEY_ACCESS] ?: ""
    }

    suspend fun getRefresh(): String {
        val prefs = context.dataStore.data.first()
        return prefs[KEY_REFRESH] ?: ""
    }
}
