package de.thm.mni.tuthor.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

val Context.dataStore by preferencesDataStore("auth_prefs")

private val TOKEN_KEY = stringPreferencesKey("jwt_token")

/**
 * Persistent storage for authentication tokens using Android DataStore Preferences.
 *
 * Handles secure storage, retrieval, and clearing of JWT tokens in the app's private storage.
 * Provides coroutine-based suspend functions for async DataStore operations.
 *
 * @param context Application context for accessing [dataStore]
 * @see Context.dataStore Extension property for DataStore instance
 */
class AuthStorage(
    context: Context
) {

    private val appContext = context.applicationContext

    suspend fun saveToken(token: String) {
        appContext.dataStore.edit { it[TOKEN_KEY] = token }
    }

    suspend fun getToken(): String? {
        return appContext.dataStore.data.first()[TOKEN_KEY]
    }

    suspend fun clearToken() {
        appContext.dataStore.edit { it.remove(TOKEN_KEY) }
    }
}
