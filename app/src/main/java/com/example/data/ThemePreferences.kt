package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "learn_visually_prefs")

class ThemePreferences(private val context: Context) {
    private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")
    private val languageKey = stringPreferencesKey("app_language_code")
    private val sessionKey = stringPreferencesKey("academic_session")
    private val classLevelKey = intPreferencesKey("selected_class_level")

    val darkModeFlow: Flow<Boolean> = context.settingsDataStore.data.map { prefs ->
        prefs[darkModeKey] ?: false
    }

    val languageFlow: Flow<AppLanguage> = context.settingsDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[languageKey] ?: AppLanguage.ENGLISH.code)
    }

    val academicSessionFlow: Flow<String> = context.settingsDataStore.data.map { prefs ->
        prefs[sessionKey] ?: "2026–27"
    }

    val classLevelFlow: Flow<Int> = context.settingsDataStore.data.map { prefs ->
        prefs[classLevelKey] ?: 9
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { it[darkModeKey] = enabled }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[languageKey] = language.code }
    }

    suspend fun setAcademicSession(session: String) {
        context.settingsDataStore.edit { it[sessionKey] = session }
    }

    suspend fun setClassLevel(classLevel: Int) {
        context.settingsDataStore.edit { it[classLevelKey] = classLevel }
    }
}
