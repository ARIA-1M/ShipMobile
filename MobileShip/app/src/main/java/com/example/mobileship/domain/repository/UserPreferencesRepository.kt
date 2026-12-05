package com.example.mobileship.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Интерфейс для работы с сохранёнными данными пользователя.
 */
interface UserPreferencesRepository {

    /** Получает роль сохранённого пользователя. */
    val userRole: Flow<String?>

    /** Получает номер каюты сохранённого пользователя. */
    val cabinNumber: Flow<Int?>

    /**
     * Сохраняет роль и номер каюты пользователя.
     * @param role роль пользователя.
     * @param cabinNumber номер каюты пользователя.
     */
    suspend fun saveUser(role: String, cabinNumber: Int? = null)

    /** Удаляет сохранённые данные пользователя. */
    suspend fun clearUser()
}