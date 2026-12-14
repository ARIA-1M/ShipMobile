package com.example.mobileship.fakes.repository

import com.example.mobileship.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeUserPreferencesRepository : UserPreferencesRepository {

    private val _userRole = MutableStateFlow<String?>(null)
    private val _cabinNumber = MutableStateFlow<Int?>(null)

    override val userRole: Flow<String?> = _userRole
    override val cabinNumber: Flow<Int?> = _cabinNumber

    var shouldThrowError = false

    // Сохраняет роль и номер каюты пользователя
    override suspend fun saveUser(role: String, cabinNumber: Int?) {
        if (shouldThrowError) {
            throw IllegalStateException("Ошибка сохранения пользователя")
        }

        _userRole.value = role
        _cabinNumber.value = cabinNumber
    }

    // Удаляет сохранённые данные пользователя
    override suspend fun clearUser() {
        _userRole.value = null
        _cabinNumber.value = null
    }

    // Возвращает сохранённую роль для проверки в тестах
    fun userRoleValue(): String? = _userRole.value

    // Возвращает сохранённый номер каюты для проверки в тестах
    fun cabinNumberValue(): Int? = _cabinNumber.value
}