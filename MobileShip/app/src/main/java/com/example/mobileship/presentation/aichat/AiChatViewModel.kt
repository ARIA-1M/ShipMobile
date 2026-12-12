package com.example.mobileship.presentation.aichat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileship.domain.model.ChatMessage
import com.example.mobileship.domain.model.DomainResult
import com.example.mobileship.domain.model.NetworkError
import com.example.mobileship.domain.repository.AiChatRepository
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
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

/**
 * ViewModel для экрана чата с ИИ.
 *
 * Управляет историей сообщений и отправляет запросы к нейросети.
 * Не зависит от Data-слоя и Room.
 */
@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val askAiUseCase: AskAiUseCase,
    private val routeUseCase: RouteUseCase,
    private val scheduleRepository: ScheduleRepository,
    private val aiChatRepository: AiChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiChatUiState())
    val uiState: StateFlow<AiChatUiState> = _uiState.asStateFlow()

    private var pendingQuestion: String? = null

    private val greeting =
        "Здравствуйте! Я ваш ИИ-консьерж. Чем могу помочь сегодня?"

    init {
        loadChatHistory()
    }

    /**
     * Загружает историю сообщений.
     * Если история пуста, добавляет приветствие.
     */
    private fun loadChatHistory() {
        viewModelScope.launch {
            try {
                val history = aiChatRepository.getChatHistory().first()

                if (history.isEmpty()) {
                    aiChatRepository.insertMessage(
                        ChatMessage(
                            message = greeting,
                            role = "assistant"
                        )
                    )
                }

                aiChatRepository.getChatHistory().collect { messages ->
                    val uiMessages = messages.map { message ->
                        AiChatMessage(
                            id = message.id,
                            text = message.message,
                            isFromUser = message.role == "user",
                            time = ""
                        )
                    }

                    _uiState.update {
                        it.copy(messages = uiMessages)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError(
                    NetworkError.Unknown(
                        e.message ?: "Не удалось загрузить историю чата"
                    )
                )
            }
        }
    }

    /**
     * Обновляет текст в поле ввода.
     */
    fun onInputChange(value: String) {
        _uiState.update {
            it.copy(
                inputText = value,
                error = null
            )
        }
    }

    /**
     * Отправляет сообщение пользователя ИИ.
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
     * Повторяет отправку последнего вопроса.
     * Не сохраняет вопрос пользователя повторно.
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
     * Формирует контекст и выполняет запрос к ИИ.
     */
    private suspend fun processQuestion(
        question: String,
        saveUserMessage: Boolean
    ) {
        try {
            if (saveUserMessage) {
                aiChatRepository.insertMessage(
                    ChatMessage(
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
                    aiChatRepository.insertMessage(
                        ChatMessage(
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
        } catch (e: SocketTimeoutException) {
            showError(NetworkError.Timeout)
        } catch (e: UnknownHostException) {
            showError(NetworkError.NoInternet)
        } catch (e: IOException) {
            showError(NetworkError.NoInternet)
        } catch (e: HttpException) {
            if (e.code() in 500..599) {
                showError(NetworkError.ServerError)
            } else {
                showError(
                    NetworkError.Unknown("Ошибка запроса")
                )
            }
        } catch (e: Exception) {
            showError(
                NetworkError.Unknown(
                    e.message ?: "Произошла неизвестная ошибка"
                )
            )
        }
    }

    /**
     * Показывает ошибку и завершает загрузку.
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
     * Закрывает окно ошибки.
     */
    fun dismissError() {
        _uiState.update {
            it.copy(error = null)
        }
    }

    /**
     * Очищает историю и добавляет приветственное сообщение.
     */
    fun clearChat() {
        viewModelScope.launch {
            try {
                pendingQuestion = null

                aiChatRepository.clearChat()

                aiChatRepository.insertMessage(
                    ChatMessage(
                        message = greeting,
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
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError(
                    NetworkError.Unknown(
                        e.message ?: "Не удалось очистить историю чата"
                    )
                )
            }
        }
    }
}