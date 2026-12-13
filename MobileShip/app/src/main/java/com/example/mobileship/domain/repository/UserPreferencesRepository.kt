package com.example.mobileship.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Интерфейс для работы с сохраненными данными пользователя.
 */
interface UserPreferencesRepository {

    /** Получает роль сохраненного пользователя. */
    val userRole: Flow<String?>

    /** Получает номер каюты сохраненного пользователя. */
    val cabinNumber: Flow<Int?>

    /**
     * Сохраняет роль и номер каюты пользователя.
     * @param role роль пользователя.
     * @param cabinNumber номер каюты пользователя.
     */
    suspend fun saveUser(role: String, cabinNumber: Int? = null)

    /** Удаляет сохраненные данные пользователя. */
    suspend fun clearUser()
}