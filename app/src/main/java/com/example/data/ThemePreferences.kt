package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "learn_visually_prefs")

class ThemePreferences(private val context: Context) {
    private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")
    private val languageKey = stringPreferencesKey("app_language_code")
    private val sessionKey = stringPreferencesKey("academic_session")
    private val classLevelKey = intPreferencesKey("selected_class_level")
    private val boardKey = stringPreferencesKey("selected_curriculum_board")
    private val masterSoundKey = booleanPreferencesKey("master_sound_enabled")
    private val sfxVolumeKey = floatPreferencesKey("sfx_volume")
    private val narrationVolumeKey = floatPreferencesKey("narration_volume")

    private fun completedKey(userId: String) = stringSetPreferencesKey("completed_topics_$userId")
    private fun bookmarkedKey(userId: String) = stringSetPreferencesKey("bookmarked_topics_$userId")
    private fun revisionKey(userId: String) = stringSetPreferencesKey("revision_topics_$userId")

    val darkModeFlow: Flow<Boolean> = context.settingsDataStore.data.map { prefs ->
        prefs[darkModeKey] ?: false
    }

    val languageFlow: Flow<AppLanguage> = context.settingsDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[languageKey] ?: AppLanguage.BILINGUAL.code)
    }

    val academicSessionFlow: Flow<String> = context.settingsDataStore.data.map { prefs ->
        prefs[sessionKey] ?: "2026–27"
    }

    val classLevelFlow: Flow<Int> = context.settingsDataStore.data.map { prefs ->
        prefs[classLevelKey] ?: 9
    }

    val boardFlow: Flow<CurriculumBoard> = context.settingsDataStore.data.map { prefs ->
        CurriculumBoard.fromId(prefs[boardKey] ?: CurriculumBoard.ICSE.id)
    }

    val audioPreferencesFlow: Flow<AudioPreferences> = context.settingsDataStore.data.map { prefs ->
        AudioPreferences(
            masterSoundEnabled = prefs[masterSoundKey] ?: true,
            sfxVolume = (prefs[sfxVolumeKey] ?: 0.35f).coerceIn(0f, 1f),
            narrationVolume = (prefs[narrationVolumeKey] ?: 0.90f).coerceIn(0f, 1f)
        )
    }

    fun progressFlow(userId: String): Flow<LearningProgressData> = context.settingsDataStore.data.map { prefs ->
        LearningProgressData(
            completedTopicIds = (prefs[completedKey(userId)] ?: emptySet()).map { normalizeProgressKey(it) }.toSet(),
            bookmarkedTopicIds = (prefs[bookmarkedKey(userId)] ?: emptySet()).map { normalizeProgressKey(it) }.toSet(),
            needsRevisionTopicIds = (prefs[revisionKey(userId)] ?: emptySet()).map { normalizeProgressKey(it) }.toSet()
        )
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

    suspend fun setBoard(board: CurriculumBoard) {
        context.settingsDataStore.edit { it[boardKey] = board.id }
    }

    suspend fun setMasterSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[masterSoundKey] = enabled }
    }

    suspend fun setSfxVolume(volume: Float) {
        context.settingsDataStore.edit { it[sfxVolumeKey] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setNarrationVolume(volume: Float) {
        context.settingsDataStore.edit { it[narrationVolumeKey] = volume.coerceIn(0f, 1f) }
    }

    suspend fun toggleBookmark(userId: String, progressKey: String) {
        val normalized = normalizeProgressKey(progressKey)
        val key = bookmarkedKey(userId)
        context.settingsDataStore.edit { prefs ->
            val current = (prefs[key] ?: emptySet()).map { normalizeProgressKey(it) }.toMutableSet()
            if (!current.add(normalized)) {
                current.remove(normalized)
            }
            prefs[key] = current
        }
    }

    suspend fun setTopicCompleted(userId: String, progressKey: String, completed: Boolean) {
        val normalized = normalizeProgressKey(progressKey)
        val key = completedKey(userId)
        context.settingsDataStore.edit { prefs ->
            val current = (prefs[key] ?: emptySet()).map { normalizeProgressKey(it) }.toMutableSet()
            if (completed) current.add(normalized) else current.remove(normalized)
            prefs[key] = current
        }
    }

    suspend fun setTopicNeedsRevision(userId: String, progressKey: String, needsRevision: Boolean) {
        val normalized = normalizeProgressKey(progressKey)
        val key = revisionKey(userId)
        context.settingsDataStore.edit { prefs ->
            val current = (prefs[key] ?: emptySet()).map { normalizeProgressKey(it) }.toMutableSet()
            if (needsRevision) current.add(normalized) else current.remove(normalized)
            prefs[key] = current
        }
    }

    suspend fun removeTopicProgress(userId: String, rawIds: Set<String>) {
        if (rawIds.isEmpty()) return
        val targets = rawIds.flatMap { setOf(it, normalizeProgressKey(it)) }.toSet()
        context.settingsDataStore.edit { prefs ->
            listOf(completedKey(userId), bookmarkedKey(userId), revisionKey(userId)).forEach { key ->
                val current = prefs[key] ?: return@forEach
                val updated = current.filterNot { it in targets || normalizeProgressKey(it) in targets }.toSet()
                prefs[key] = updated
            }
        }
    }
}
