package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.onboardingDataStore by preferencesDataStore(name = "pracchii_prefs")

class OnboardingPrefs(private val context: Context) {
    private val onboardingSeenKey = booleanPreferencesKey("onboarding_seen")

    val hasSeenOnboarding: Flow<Boolean> = context.onboardingDataStore.data.map { prefs ->
        prefs[onboardingSeenKey] ?: false
    }

    suspend fun markOnboardingSeen() {
        context.onboardingDataStore.edit { prefs ->
            prefs[onboardingSeenKey] = true
        }
    }
}
