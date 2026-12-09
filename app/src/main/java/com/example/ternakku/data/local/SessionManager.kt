package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ternakku.data.remote.TokenHolder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "ternakku_session")

/**
 * Menyimpan JWT + identitas user memakai DataStore.
 * Token juga disalin ke TokenHolder agar bisa dibaca OkHttp interceptor.
 */
class SessionManager(private val context: Context) {

    private object Keys {
        val USER_ID = stringPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
        val TOKEN = stringPreferencesKey("token")
    }

    val tokenFlow: Flow<String?> = context.sessionDataStore.data.map { it[Keys.TOKEN] }

    val usernameFlow: Flow<String> = context.sessionDataStore.data.map { it[Keys.USERNAME].orEmpty() }

    suspend fun save(token: String, userId: String, username: String) {
        context.sessionDataStore.edit { preferences ->
            preferences[Keys.TOKEN] = token
            preferences[Keys.USER_ID] = userId
            preferences[Keys.USERNAME] = username
        }
        TokenHolder.set(token)
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
        TokenHolder.clear()
    }

    /** Dipanggil saat aplikasi dibuka: memuat token tersimpan ke memori. */
    suspend fun bootstrap(): String? {
        val preferences = context.sessionDataStore.data.first()
        val token = preferences[Keys.TOKEN]
        if (!token.isNullOrBlank()) TokenHolder.set(token)
        return token
    }

    suspend fun currentUsername(): String =
        context.sessionDataStore.data.first()[Keys.USERNAME].orEmpty()
}
