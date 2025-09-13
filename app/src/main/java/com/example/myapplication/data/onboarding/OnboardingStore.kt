package com.example.myapplication.data.onboarding

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.onboardingDataStore by preferencesDataStore(name = "onboarding_prefs")

class OnboardingStore(private val context: Context) {
    companion object {
        private val SEEN = booleanPreferencesKey("seen_onboarding")
    }

    suspend fun hasSeen(): Boolean =
        context.onboardingDataStore.data.map { it[SEEN] ?: false }.first()

    suspend fun setSeen(seen: Boolean = true) {
        context.onboardingDataStore.edit { it[SEEN] = seen }
    }
}
