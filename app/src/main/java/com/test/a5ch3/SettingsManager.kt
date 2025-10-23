package com.test.a5ch3

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsManager(private val context: Context) {
    companion object {
        private val BBSMENU_URL = stringPreferencesKey("bbsmenu_url")
    }

    val bbsMenuUrl: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[BBSMENU_URL] ?: "http://bbs.eddibb.cc"
    }

    suspend fun saveBbsMenuUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[BBSMENU_URL] = url
        }
    }
}