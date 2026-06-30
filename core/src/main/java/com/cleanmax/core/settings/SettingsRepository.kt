package com.cleanmax.core.settings

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cleanMaxDataStore by preferencesDataStore(name = "cleanmax_settings")

class SettingsRepository(context: Context) {
    private val dataStore = context.applicationContext.cleanMaxDataStore

    val selectedTreeUri: Flow<String?> = dataStore.data.map { preferences ->
        preferences[Keys.SelectedTreeUri]
    }

    val scanRootPath: Flow<String> = dataStore.data.map { preferences ->
        preferences[Keys.ScanRootPath] ?: Environment.getExternalStorageDirectory().absolutePath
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

    private object Keys {
        val SelectedTreeUri = stringPreferencesKey("selected_tree_uri")
        val ScanRootPath = stringPreferencesKey("scan_root_path")
    }
}
