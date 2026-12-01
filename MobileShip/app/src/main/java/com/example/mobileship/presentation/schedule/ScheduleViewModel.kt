package com.example.mobileship.presentation.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileship.domain.usecase.CurrentScheduleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/**
 * ViewModel экрана расписания
 * Загружает мероприятия, сортирует их по времени
 * и обрабатывает сетевые ошибки
 */
@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val currentScheduleUseCase: CurrentScheduleUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadSchedule()
    }

    /**
     * Загружает расписание через Use Case
     * При повторном запросе отменяет предыдущую загрузку,
     * чтобы избежать нескольких параллельных запросов
     */
    fun loadSchedule() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            currentScheduleUseCase()
                .onStart {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        error = null
                    )
                }
                .catch { exception ->

                    // Отмену корутины нельзя превращать в сетевую ошибку.
                    if (exception is CancellationException) {
                        throw exception
                    }

                    val errorMessage = when (exception) {
                        is IOException -> {
                            "Нет подключения к интернету. Проверьте соединение и попробуйте снова."
                        }

                        is HttpException -> {
                            when {
                                exception.code() >= 500 ->
                                    "Сервер временно недоступен. Попробуйте позже."

                                exception.code() == 401 ||
                                        exception.code() == 403 ->
                                    "Нет доступа к расписанию. Проверьте авторизацию."

                                else ->
                                    "Не удалось получить расписание. Попробуйте снова."
                            }
                        }

                        else -> {
                            "Произошла ошибка при загрузке расписания. Попробуйте снова."
                        }
                    }

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = errorMessage
                    )
                }
                .collect { events ->
                    _uiState.value = _uiState.value.copy(
                        events = events.sortedBy { it.startTime },
                        isLoading = false,
                        error = null
                    )
                }
        }
    }
}