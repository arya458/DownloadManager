package io.github.arya458.downloadmanager.data.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {

    val firstRun: Flow<Boolean> = context.dataStore.data.map {
        it[FIRST_RUN_KEY] ?: true
    }

    val isPathSelected: Flow<Boolean?> = context.dataStore.data.map {
        Log.d("DownloadManagerApp", "isPathSelected: ${it[DOWNLOAD_PATH_KEY]}")
        it[DOWNLOAD_PATH_KEY] != null
    }


    val theme: Flow<Int> = context.dataStore.data.map {
        it[THEME_KEY] ?: 0
    }

    val numParts: Flow<Int> = context.dataStore.data.map {
        it[NUM_PARTS_KEY] ?: 4
    }

    val downloadPath: Flow<String?> = context.dataStore.data.map {
        it[DOWNLOAD_PATH_KEY]
    }

    suspend fun setFirstRun(firstRun: Boolean) {
        context.dataStore.edit {
            it[FIRST_RUN_KEY] = firstRun
        }
    }

    suspend fun setTheme(theme: Int) {
        context.dataStore.edit {
            it[THEME_KEY] = theme
        }
    }

    suspend fun setNumParts(numParts: Int) {
        context.dataStore.edit {
            it[NUM_PARTS_KEY] = numParts
        }
    }

    suspend fun setDownloadPath(path: String) {
        context.dataStore.edit {
            it[DOWNLOAD_PATH_KEY] = path
        }
    }

    companion object {
        private val FIRST_RUN_KEY = booleanPreferencesKey("first_run")
        private val THEME_KEY = intPreferencesKey("theme")
        private val NUM_PARTS_KEY = intPreferencesKey("num_parts")
        private val DOWNLOAD_PATH_KEY = stringPreferencesKey("download_path")
    }
}