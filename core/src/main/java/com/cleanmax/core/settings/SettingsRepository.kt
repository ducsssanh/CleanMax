package com.cleanmax.core.settings

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cleanMaxDataStore by preferencesDataStore(name = "cleanmax_settings")

class SettingsRepository(context: Context) {
    private val dataStore = context.applicationContext.cleanMaxDataStore
    @Volatile
    var currentSelectedTreeUri: String? = null
        private set

    val selectedTreeUri: Flow<String?> = dataStore.data.map { preferences ->
        preferences[Keys.SelectedTreeUri].also { currentSelectedTreeUri = it }
    }

    val scanRootPath: Flow<String> = dataStore.data.map { preferences ->
        preferences[Keys.ScanRootPath] ?: Environment.getExternalStorageDirectory().absolutePath
    }

    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[Keys.OnboardingCompleted] ?: false
    }

    suspend fun setSelectedTreeUri(uri: Uri?) {
        dataStore.edit { preferences ->
            if (uri == null) {
                preferences.remove(Keys.SelectedTreeUri)
            } else {
                preferences[Keys.SelectedTreeUri] = uri.toString()
            }
        }
    }

    suspend fun setScanRootPath(path: String) {
        dataStore.edit { preferences ->
            preferences[Keys.ScanRootPath] = path
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.OnboardingCompleted] = completed
        }
    }

    private object Keys {
        val SelectedTreeUri = stringPreferencesKey("selected_tree_uri")
        val ScanRootPath = stringPreferencesKey("scan_root_path")
        val OnboardingCompleted = booleanPreferencesKey("onboarding_completed")
    }
}
