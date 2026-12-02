package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.golazoDataStore: DataStore<Preferences> by preferencesDataStore(name = "golazo_manager_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACTIVE_CAREER_ID = stringPreferencesKey("active_career_id")
    }

    val themeMode: Flow<ThemeMode> = context.golazoDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        enumValues<ThemeMode>().firstOrNull { it.name == raw } ?: ThemeMode.DARK
    }

    val activeCareerId: Flow<String?> = context.golazoDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_CAREER_ID]
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.golazoDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setActiveCareerId(careerId: String?) {
        context.golazoDataStore.edit { prefs ->
            if (careerId.isNullOrBlank()) {
                prefs.remove(Keys.ACTIVE_CAREER_ID)
            } else {
                prefs[Keys.ACTIVE_CAREER_ID] = careerId
            }
        }
    }
}
