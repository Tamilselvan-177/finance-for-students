package com.hackandslash.financeforstudent.ui.theme

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "finance_prefs")

object ThemePrefs {
    private val KEY_DARK = booleanPreferencesKey("dark_theme")

    fun themeFlow(context: Context): Flow<Boolean?> {
        return context.dataStore.data.map { prefs ->
            prefs[KEY_DARK]
        }
    }

    suspend fun setDarkTheme(context: Context, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DARK] = enabled
        }
    }
}

