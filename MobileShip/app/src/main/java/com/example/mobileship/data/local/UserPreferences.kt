package com.example.mobileship.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.mobileship.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "user_prefs"
)

/**
 * Реализация хранилища пользовательских данных через DataStore.
 */
class UserPreferences(
    private val context: Context
) : UserPreferencesRepository {

    private object Keys {
        val USER_ROLE = stringPreferencesKey("user_role")
        val CABIN_NUMBER = stringPreferencesKey("cabin_number")
    }

    /** Получает роль сохранённого пользователя. */
    override val userRole: Flow<String?> =
        context.dataStore.data.map { preferences ->
            preferences[Keys.USER_ROLE]
        }

    /** Получает номер каюты сохранённого пользователя. */
    override val cabinNumber: Flow<Int?> =
        context.dataStore.data.map { preferences ->
            preferences[Keys.CABIN_NUMBER]?.toIntOrNull()
        }

    /**
     * Сохраняет роль и номер каюты пользователя.
     */
    override suspend fun saveUser(
        role: String,
        cabinNumber: Int?
    ) {
        context.dataStore.edit { preferences ->
            preferences[Keys.USER_ROLE] = role

            if (cabinNumber != null) {
                preferences[Keys.CABIN_NUMBER] = cabinNumber.toString()
            } else {
                preferences.remove(Keys.CABIN_NUMBER)
            }
        }
    }

    /** Удаляет сохранённые данные пользователя. */
    override suspend fun clearUser() {
        context.dataStore.edit { preferences ->
            preferences.remove(Keys.USER_ROLE)
            preferences.remove(Keys.CABIN_NUMBER)
        }
    }
}