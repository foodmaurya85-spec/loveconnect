package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "loveconnect_ui_prefs")

class UserPreferencesDataStore(private val context: Context) {
    private object Keys {
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val ONBOARDING_WELCOME_SEEN = booleanPreferencesKey("onboarding_welcome_seen")
    }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE_ENABLED] ?: true
    }

    val welcomeSeenFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_WELCOME_SEEN] ?: false
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE_ENABLED] = enabled
        }
    }

    suspend fun setWelcomeSeen(seen: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_WELCOME_SEEN] = seen
        }
    }
}
