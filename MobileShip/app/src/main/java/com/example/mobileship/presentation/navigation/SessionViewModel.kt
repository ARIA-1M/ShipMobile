package com.example.mobileship.presentation.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileship.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Данные сохранённой пользовательской сессии.
 */
data class SavedUser(
    val role: String,
    val cabinNumber: Int?
)

/**
 * ViewModel для проверки и завершения пользовательской сессии.
 */
@HiltViewModel
class SessionViewModel @Inject constructor(
    private val userPreferences: UserPreferencesRepository
) : ViewModel() {

    /**
     * Получает сохранённые данные пользователя.
     */
    fun loadSavedUser(onResult: (SavedUser?) -> Unit) {
        viewModelScope.launch {
            val savedUser = combine(
                userPreferences.userRole,
                userPreferences.cabinNumber
            ) { role, cabinNumber ->

                if (role.isNullOrBlank()) {
                    null
                } else {
                    SavedUser(
                        role = role,
                        cabinNumber = cabinNumber
                    )
                }
            }.first()

            onResult(savedUser)
        }
    }

    /**
     * Завершает сессию и удаляет сохранённые данные пользователя.
     */
    fun logout(onLogoutFinished: () -> Unit) {
        viewModelScope.launch {
            userPreferences.clearUser()
            onLogoutFinished()
        }
    }
}