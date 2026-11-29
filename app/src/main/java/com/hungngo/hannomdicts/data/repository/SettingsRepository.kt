package com.hungngo.hannomdicts.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

/**
 * SettingsRepository — DataStore-backed user preferences.
 *
 * All preferences are non-nullable with safe defaults.
 * Consumes should collect the flow; writes are suspend functions.
 */
@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val store = context.dataStore

    // Keys
    private object Keys {
        val PRIORITY_LANG = stringPreferencesKey("priority_lang")
        val SHOW_ON_KUN = booleanPreferencesKey("show_on_kun")
        val RADICAL_COLORING = booleanPreferencesKey("radical_coloring")
        val STROKE_SPEED = floatPreferencesKey("stroke_speed")
        val THEME = stringPreferencesKey("theme")
        val CORE_DB_READY = booleanPreferencesKey("core_db_ready")
    }

    // =========================================================================
    // Flows
    // =========================================================================

    val priorityLang: Flow<String> = store.data.map {
        it[Keys.PRIORITY_LANG] ?: "han_viet"
    }

    /** Whether to show On/Kun readings section by default (Japanese tab). */
    val showOnKun: Flow<Boolean> = store.data.map {
        it[Keys.SHOW_ON_KUN] ?: false
    }

    /** Whether to color-code radicals during stroke animation. */
    val radicalColoring: Flow<Boolean> = store.data.map {
        it[Keys.RADICAL_COLORING] ?: true
    }

    /** Stroke animation speed multiplier (0.5 / 1.0 / 1.5). */
    val strokeSpeed: Flow<Float> = store.data.map {
        it[Keys.STROKE_SPEED] ?: 1.0f
    }

    /** Theme: "light" | "dark" | "system" | "amoled" */
    val theme: Flow<String> = store.data.map {
        it[Keys.THEME] ?: "system"
    }

    /** True once the user has imported a valid core_dict.db. */
    val coreDbReady: Flow<Boolean> = store.data.map {
        it[Keys.CORE_DB_READY] ?: false
    }

    // =========================================================================
    // Setters
    // =========================================================================

    suspend fun setPriorityLang(lang: String) = store.edit { it[Keys.PRIORITY_LANG] = lang }
    suspend fun setShowOnKun(enabled: Boolean) = store.edit { it[Keys.SHOW_ON_KUN] = enabled }
    suspend fun setRadicalColoring(enabled: Boolean) = store.edit { it[Keys.RADICAL_COLORING] = enabled }
    suspend fun setStrokeSpeed(speed: Float) = store.edit { it[Keys.STROKE_SPEED] = speed }
    suspend fun setTheme(theme: String) = store.edit { it[Keys.THEME] = theme }
    suspend fun setCoreDbReady(ready: Boolean) = store.edit { it[Keys.CORE_DB_READY] = ready }
}
