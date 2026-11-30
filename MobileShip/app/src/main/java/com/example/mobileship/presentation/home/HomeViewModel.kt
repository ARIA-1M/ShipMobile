package com.example.mobileship.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileship.data.local.UserPreferences
import com.example.mobileship.domain.usecase.RouteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val routeUseCase: RouteUseCase,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadData()
    }

    /**
     * Устанавливает номер каюты пользователя.
     */
    fun setCabinNumber(cabinNumber: Int) {
        _uiState.update {
            it.copy(cabinNumber = cabinNumber)
        }
    }

    /**
     * Загружает маршрут круиза.
     */
    private fun loadData() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            routeUseCase()
                .onStart {
                    _uiState.update {
                        it.copy(
                            isLoading = true,
                            errorMessage = null
                        )
                    }
                }
                .catch { exception ->
                    if (exception is CancellationException) {
                        throw exception
                    }

                    val message = when (exception) {
                        is IOException ->
                            "Нет подключения к интернету. Проверьте соединение и попробуйте снова."

                        is HttpException ->
                            if (exception.code() >= 500) {
                                "Сервер временно недоступен. Попробуйте позже."
                            } else {
                                "Не удалось загрузить маршрут. Попробуйте снова."
                            }

                        else ->
                            "Произошла ошибка при загрузке маршрута."
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = message
                        )
                    }
                }
                .collect { routeList ->
                    _uiState.update {
                        it.copy(
                            route = routeList,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    /**
     * Повторная загрузка маршрута после ошибки.
     */
    fun retryLoadData() {
        loadData()
    }
}