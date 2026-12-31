package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tounsifit_prefs")

data class UserAppPreferences(
    val isDarkMode: Boolean? = null,
    val language: AppLanguage = AppLanguage.EN,
    val onboardedUids: Set<String> = emptySet()
)

class PreferencesRepository(private val context: Context) {

    private val darkModeKey = stringPreferencesKey("dark_mode_override")
    private val languageKey = stringPreferencesKey("app_language")
    private val onboardedUidsKey = stringSetPreferencesKey("onboarded_uids")

    val preferencesFlow: Flow<UserAppPreferences> = context.dataStore.data.map { prefs ->
        val darkOverride = when (prefs[darkModeKey]) {
            "dark" -> true
            "light" -> false
            else -> null
        }
        val lang = when (prefs[languageKey]) {
            "fr" -> AppLanguage.FR
            "ar" -> AppLanguage.AR
            else -> AppLanguage.EN
        }
        UserAppPreferences(
            isDarkMode = darkOverride,
            language = lang,
            onboardedUids = prefs[onboardedUidsKey] ?: emptySet()
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[darkModeKey] = if (enabled) "dark" else "light"
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[languageKey] = language.code
        }
    }

    suspend fun markOnboardingCompleted(uid: String) {
        if (uid.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = prefs[onboardedUidsKey] ?: emptySet()
            prefs[onboardedUidsKey] = current + uid
        }
    }
}
