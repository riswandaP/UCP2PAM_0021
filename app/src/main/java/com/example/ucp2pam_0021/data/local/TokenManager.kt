package com.example.ucp2pam_0021.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session")

class TokenManager(private val context: Context) {

    private companion object {
        val TOKEN_KEY = stringPreferencesKey("token")
        val USERNAME_KEY = stringPreferencesKey("username")
    }

    val token: Flow<String?> = context.sessionDataStore.data.map { it[TOKEN_KEY] }

    val username: Flow<String?> = context.sessionDataStore.data.map { it[USERNAME_KEY] }

    suspend fun saveSession(token: String, username: String) {
        context.sessionDataStore.edit {
            it[TOKEN_KEY] = token
            it[USERNAME_KEY] = username
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { it.clear() }
    }
}