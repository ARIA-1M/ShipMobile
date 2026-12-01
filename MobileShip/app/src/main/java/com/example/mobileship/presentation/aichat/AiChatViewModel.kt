package com.example.mobileship.presentation.aichat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileship.data.di.NetworkErrorHandler
import com.example.mobileship.data.local.dao.AiChatDao
import com.example.mobileship.data.local.entity.AiChatEntity
import com.example.mobileship.domain.model.DomainResult
import com.example.mobileship.domain.model.NetworkError
import com.example.mobileship.domain.repository.ScheduleRepository
import com.example.mobileship.domain.usecase.AskAiUseCase
import com.example.mobileship.domain.usecase.RouteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel для экрана чата с ИИ
 * Управляет историей сообщений и отправляет запросы к нейросети
 */
@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val askAiUseCase: AskAiUseCase,
    private val routeUseCase: RouteUseCase,
    private val scheduleRepository: ScheduleRepository,
    private val aiChatDao: AiChatDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiChatUiState())
    val uiState: StateFlow<AiChatUiState> = _uiState.asStateFlow()
    private val networkErrorHandler = NetworkErrorHandler()
    private var pendingQuestion: String? = null

    init {
        loadChatHistory()
    }

    /**
     * Загружает историю сообщений из базы данных
     * Если история пуста добавляет приветственное сообщение
     */
    private fun loadChatHistory() {
        viewModelScope.launch {
            val history = aiChatDao.getChatHistory().first()

            if (history.isEmpty()) {
                aiChatDao.insertMessage(
                    AiChatEntity(
                        message = "Здравствуйте! Я ваш ИИ-консьерж. Чем могу помочь сегодня?",
                        role = "assistant"
                    )
                )
            }

            aiChatDao.getChatHistory().collect { entities ->
                val messages = entities.map { entity ->
                    AiChatMessage(
                        id = entity.idMessage.toLong(),
                        text = entity.message,
                        isFromUser = entity.role == "user",
                        time = ""
                    )
                }

                _uiState.update {
                    it.copy(messages = messages)
                }
            }
        }
    }

    /**
     * Обновляет текст в поле ввода
     * @param value Новый текст
     */
    fun onInputChange(value: String) {
        _uiState.update {
            it.copy(inputText = value, error = null)
        }
    }

    /**
     * Отправляет сообщение пользователя в ИИ
     * Собирает контекст (город и расписание) и сохраняет ответ
     * @param text Текст сообщения
     */
    fun sendMessage(text: String = _uiState.value.inputText) {
        val question = text.trim()

        if (question.isBlank() || _uiState.value.isLoading) return

        pendingQuestion = question

        _uiState.update {
            it.copy(
                inputText = "",
                isLoading = true,
                error = null
            )
        }

        viewModelScope.launch {
            processQuestion(
                question = question,
                saveUserMessage = true
            )
        }
    }

    /**
     * Повторяет отправку последнего сообщения после ошибки
     * Не добавляет повторное сообщение пользователя в базу данных
     */
    fun retryLastMessage() {
        val question = pendingQuestion ?: return

        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                error = null
            )
        }

        viewModelScope.launch {
            processQuestion(
                question = question,
                saveUserMessage = false
            )
        }
    }

    /**
     * Выполняет запрос к ИИ
     * При необходимости сохраняет сообщение пользователя
     *
     * @param question Текст вопроса
     * @param saveUserMessage Нужно ли сохранять вопрос в истории
     */
    private suspend fun processQuestion(
        question: String,
        saveUserMessage: Boolean
    ) {
        try {
            if (saveUserMessage) {
                aiChatDao.insertMessage(
                    AiChatEntity(
                        message = question,
                        role = "user"
                    )
                )
            }

            val route = routeUseCase().first()

            val currentCity = route.firstOrNull {
                it.condition == "current"
            }?.name

            if (currentCity == null) {
                showError(
                    NetworkError.Unknown(
                        "Не удалось определить текущий город. Попробуйте ещё раз."
                    )
                )
                return
            }

            val schedule = scheduleRepository.getSchedule().first()

            val scheduleText = schedule.joinToString("\n") { event ->
                "${event.startTime}-${event.endTime}: ${event.title}, место: ${event.location}"
            }

            when (
                val result = askAiUseCase(
                    question,
                    currentCity,
                    scheduleText
                )
            ) {
                is DomainResult.Success -> {
                    aiChatDao.insertMessage(
                        AiChatEntity(
                            message = result.data.content,
                            role = "assistant"
                        )
                    )

                    pendingQuestion = null

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                }

                is DomainResult.Error -> {
                    showError(
                        NetworkError.Unknown(result.message)
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            showError(networkErrorHandler.handle(e))
        }
    }

    /**
     * Показывает ошибку на экране и завершает состояние загрузки
     *
     * @param error Тип возникшей ошибки
     */
    private fun showError(error: NetworkError) {
        _uiState.update {
            it.copy(
                isLoading = false,
                error = error
            )
        }
    }

    /**
     * Закрывает окно ошибки
     */
    fun dismissError() {
        _uiState.update {
            it.copy(error = null)
        }
    }

    /**
     * Очищает историю чата и добавляет приветственное сообщение
     */
    fun clearChat() {
        viewModelScope.launch {
            pendingQuestion = null

            aiChatDao.clearChat()

            aiChatDao.insertMessage(
                AiChatEntity(
                    message = "Здравствуйте! Я ваш ИИ-консьерж. Чем могу помочь сегодня?",
                    role = "assistant"
                )
            )

            _uiState.update {
                it.copy(
                    inputText = "",
                    error = null,
                    isLoading = false
                )
            }
        }
    }

    /**
     * Возвращает текущее время в формате ЧЧ:ММ
     * @return Строка с текущим временем
     */
    private fun currentTime(): String {
        return SimpleDateFormat(
            "HH:mm",
            Locale.getDefault()
        ).format(Date())
    }
}