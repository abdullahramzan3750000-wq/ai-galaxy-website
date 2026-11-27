package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ai_galaxy_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ANNUAL_BILLING = booleanPreferencesKey("annual_billing")
        val COMPARE_IDS = stringPreferencesKey("compare_ids")
        val DELETED_SEED_IDS = stringPreferencesKey("deleted_seed_ids")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        when (prefs[Keys.THEME_MODE]) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.SYSTEM.name -> ThemeMode.SYSTEM
            else -> ThemeMode.DARK
        }
    }

    val isAnnualBilling: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ANNUAL_BILLING] ?: true
    }

    val compareIds: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.COMPARE_IDS] ?: "chatgpt,google-gemini,claude"
        if (raw.isBlank()) emptyList() else raw.split(",").filter { it.isNotBlank() }.take(3)
    }

    val deletedSeedIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.DELETED_SEED_IDS] ?: ""
        if (raw.isBlank()) emptySet() else raw.split(",").filter { it.isNotBlank() }.toSet()
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAnnualBilling(annual: Boolean) {
        context.dataStore.edit { it[Keys.ANNUAL_BILLING] = annual }
    }

    suspend fun setCompareIds(ids: List<String>) {
        context.dataStore.edit { it[Keys.COMPARE_IDS] = ids.distinct().take(3).joinToString(",") }
    }

    suspend fun markSeedDeleted(toolId: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.DELETED_SEED_IDS] ?: "")
                .split(",")
                .filter { it.isNotBlank() }
                .toMutableSet()
            current.add(toolId)
            prefs[Keys.DELETED_SEED_IDS] = current.joinToString(",")
        }
    }

    suspend fun restoreSeedCatalog() {
        context.dataStore.edit { it.remove(Keys.DELETED_SEED_IDS) }
    }
}
