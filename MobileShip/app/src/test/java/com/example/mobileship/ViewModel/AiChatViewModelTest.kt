package com.example.mobileship.presentation.aichat

import com.example.mobileship.domain.model.AiResponse
import com.example.mobileship.domain.model.ChatMessage
import com.example.mobileship.domain.model.CityNavigate
import com.example.mobileship.domain.model.DomainResult
import com.example.mobileship.domain.model.NetworkError
import com.example.mobileship.domain.model.Schedule
import com.example.mobileship.domain.repository.AiChatRepository
import com.example.mobileship.domain.repository.AiRepository
import com.example.mobileship.domain.repository.CityNavigationRepository
import com.example.mobileship.domain.repository.ScheduleRepository
import com.example.mobileship.domain.usecase.AskAiUseCase
import com.example.mobileship.domain.usecase.RouteUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.UnknownHostException

class AiChatViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var aiChatRepository: FakeAiChatRepository
    private lateinit var aiRepository: FakeAiRepository
    private lateinit var cityRepository: FakeCityRepository
    private lateinit var scheduleRepository: FakeScheduleRepository
    private lateinit var viewModel: AiChatViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        aiChatRepository = FakeAiChatRepository()
        aiRepository = FakeAiRepository()
        cityRepository = FakeCityRepository()
        scheduleRepository = FakeScheduleRepository()

        viewModel = createViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Создаёт ViewModel с тестовыми зависимостями
    private fun createViewModel(): AiChatViewModel {
        return AiChatViewModel(
            askAiUseCase = AskAiUseCase(aiRepository),
            routeUseCase = RouteUseCase(
                cityRepository,
                scheduleRepository
            ),
            scheduleRepository = scheduleRepository,
            aiChatRepository = aiChatRepository
        )
    }

    // Проверяет загрузку приветственного сообщения
    @Test
    fun loadGreetingMessage() = runTest(testDispatcher) {
        advanceUntilIdle()

        val messages = viewModel.uiState.value.messages

        assertTrue(messages.isNotEmpty())
        assertEquals(
            "Здравствуйте! Я ваш ИИ-консьерж. Чем могу помочь сегодня?",
            messages.first().text
        )
        assertFalse(messages.first().isFromUser)
    }

    // Проверяет загрузку сохранённой истории
    @Test
    fun loadChatHistory() = runTest(testDispatcher) {
        aiChatRepository.insertMessage(
            ChatMessage(
                id = 1L,
                message = "Привет",
                role = "user"
            )
        )

        viewModel = createViewModel()
        advanceUntilIdle()

        val messages = viewModel.uiState.value.messages

        assertTrue(messages.any { it.text == "Привет" })
        assertTrue(messages.any { it.isFromUser })
    }

    // Проверяет изменение текста ввода
    @Test
    fun changeInputText() = runTest(testDispatcher) {
        viewModel.onInputChange("Расскажи о городе")

        assertEquals(
            "Расскажи о городе",
            viewModel.uiState.value.inputText
        )
    }

    // Проверяет отправку пустого сообщения
    @Test
    fun ignoreBlankMessage() = runTest(testDispatcher) {
        advanceUntilIdle()

        viewModel.sendMessage("   ")
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(aiRepository.questions.isEmpty())
    }

    // Проверяет успешную отправку сообщения
    @Test
    fun sendMessageSuccessfully() = runTest(testDispatcher) {
        cityRepository.route.value = listOf(
            CityNavigate("1", "Москва", "current")
        )

        aiRepository.result = DomainResult.Success(
            AiResponse(
                role = "assistant",
                content = "Добро пожаловать в Москву!"
            )
        )

        advanceUntilIdle()

        viewModel.onInputChange("Расскажи о городе")
        viewModel.sendMessage()
        advanceUntilIdle()

        val messages = viewModel.uiState.value.messages

        assertTrue(messages.any {
            it.text == "Расскажи о городе" && it.isFromUser
        })

        assertTrue(messages.any {
            it.text == "Добро пожаловать в Москву!" && !it.isFromUser
        })

        assertEquals("Расскажи о городе", aiRepository.lastQuestion)
        assertEquals("Москва", aiRepository.lastCity)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
        assertEquals("", viewModel.uiState.value.inputText)
    }

    // Проверяет ошибку при отсутствии текущего города
    @Test
    fun handleMissingCurrentCity() = runTest(testDispatcher) {
        cityRepository.route.value = listOf(
            CityNavigate("1", "Москва", "passed")
        )

        advanceUntilIdle()

        viewModel.sendMessage("Где я нахожусь?")
        advanceUntilIdle()

        assertEquals(
            NetworkError.Unknown(
                "Не удалось определить текущий город. Попробуйте ещё раз."
            ),
            viewModel.uiState.value.error
        )
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(aiRepository.questions.isEmpty())
    }

    // Проверяет обработку отсутствия интернета
    @Test
    fun handleNoInternet() = runTest(testDispatcher) {
        cityRepository.route.value = listOf(
            CityNavigate("1", "Москва", "current")
        )

        aiRepository.throwable = UnknownHostException()

        advanceUntilIdle()

        viewModel.sendMessage("Нужна помощь")
        advanceUntilIdle()

        assertEquals(
            NetworkError.NoInternet,
            viewModel.uiState.value.error
        )
        assertFalse(viewModel.uiState.value.isLoading)
    }

    // Проверяет закрытие окна ошибки
    @Test
    fun dismissError() = runTest(testDispatcher) {
        cityRepository.route.value = emptyList()

        advanceUntilIdle()

        viewModel.sendMessage("Вопрос")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.error != null)

        viewModel.dismissError()

        assertNull(viewModel.uiState.value.error)
    }

    // Проверяет очистку истории чата
    @Test
    fun clearChatSuccessfully() = runTest(testDispatcher) {
        advanceUntilIdle()

        aiChatRepository.insertMessage(
            ChatMessage(
                message = "Старое сообщение",
                role = "user"
            )
        )

        advanceUntilIdle()

        viewModel.clearChat()
        advanceUntilIdle()

        val messages = viewModel.uiState.value.messages

        assertFalse(messages.any {
            it.text == "Старое сообщение"
        })

        assertTrue(messages.any {
            it.text == "Здравствуйте! Я ваш ИИ-консьерж. Чем могу помочь сегодня?"
        })

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("", viewModel.uiState.value.inputText)
    }

    // Проверяет повторную отправку после ошибки
    @Test
    fun retryLastMessage() = runTest(testDispatcher) {
        cityRepository.route.value = listOf(
            CityNavigate("1", "Москва", "current")
        )

        aiRepository.throwable = UnknownHostException()

        advanceUntilIdle()

        viewModel.sendMessage("Расскажи о Москве")
        advanceUntilIdle()

        assertEquals(
            NetworkError.NoInternet,
            viewModel.uiState.value.error
        )

        aiRepository.throwable = null
        aiRepository.result = DomainResult.Success(
            AiResponse(
                role = "assistant",
                content = "Москва — столица России"
            )
        )

        viewModel.retryLastMessage()
        advanceUntilIdle()

        val messages = viewModel.uiState.value.messages

        assertTrue(messages.any {
            it.text == "Москва — столица России"
        })

        assertEquals(
            1,
            messages.count { it.text == "Расскажи о Москве" }
        )

        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }

    // Проверяет Fake-репозиторий истории чата
    private class FakeAiChatRepository : AiChatRepository {

        private val messages = MutableStateFlow<List<ChatMessage>>(emptyList())

        private var nextId = 1L

        override fun getChatHistory(): Flow<List<ChatMessage>> {
            return messages.asStateFlow()
        }

        override suspend fun insertMessage(message: ChatMessage) {
            val savedMessage = message.copy(
                id = if (message.id == 0L) nextId++ else message.id
            )

            messages.value = messages.value + savedMessage
        }

        override suspend fun clearChat() {
            messages.value = emptyList()
        }
    }

    // Проверяет Fake-репозиторий запросов к ИИ
    private class FakeAiRepository : AiRepository {

        var result: DomainResult<AiResponse> =
            DomainResult.Success(
                AiResponse(
                    role = "assistant",
                    content = "Тестовый ответ"
                )
            )

        var throwable: Throwable? = null

        val questions = mutableListOf<String>()

        var lastQuestion: String? = null
        var lastCity: String? = null
        var lastSchedule: String? = null

        override suspend fun askAssistant(
            prompt: String,
            city: String,
            schedule: String
        ): DomainResult<AiResponse> {
            throwable?.let { throw it }

            questions.add(prompt)
            lastQuestion = prompt
            lastCity = city
            lastSchedule = schedule

            return result
        }
    }

    // Проверяет Fake-репозиторий маршрута
    private class FakeCityRepository : CityNavigationRepository {

        val route = MutableStateFlow<List<CityNavigate>>(emptyList())

        override fun getRoute(): Flow<List<CityNavigate>> = route

        override suspend fun updateNavigationState() = Unit
    }

    // Проверяет Fake-репозиторий расписания
    private class FakeScheduleRepository : ScheduleRepository {

        val schedule = MutableStateFlow<List<Schedule>>(emptyList())

        override fun getSchedule(): Flow<List<Schedule>> = schedule
    }
}
