package com.example.mobileship.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "user_prefs")

/**
 * Класс для управления сохранёнными данными пользователя через DataStore.
 */
class UserPreferences(private val context: Context) {

    private object Keys {
        val USER_ROLE = stringPreferencesKey("user_role")
        val CABIN_NUMBER = stringPreferencesKey("cabin_number")
    }

    /**
     * Получает роль сохранённого пользователя.
     */
    val userRole: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[Keys.USER_ROLE] }

    /**
     * Получает номер каюты сохранённого пользователя.
     */
    val cabinNumber: Flow<Int?> = context.dataStore.data
        .map { preferences ->
            preferences[Keys.CABIN_NUMBER]?.toIntOrNull()
        }

    /**
     * Сохраняет роль и номер каюты пользователя после успешного входа.
     */
    suspend fun saveUser(role: String, cabinNumber: Int? = null) {
        context.dataStore.edit { preferences ->
            preferences[Keys.USER_ROLE] = role

            if (cabinNumber != null) {
                preferences[Keys.CABIN_NUMBER] = cabinNumber.toString()
            } else {
                preferences.remove(Keys.CABIN_NUMBER)
            }
        }
    }

    /**
     * Удаляет сохранённые данные при выходе из аккаунта.
     */
    suspend fun clearUser() {
        context.dataStore.edit { preferences ->
            preferences.remove(Keys.USER_ROLE)
            preferences.remove(Keys.CABIN_NUMBER)
        }
    }
}
