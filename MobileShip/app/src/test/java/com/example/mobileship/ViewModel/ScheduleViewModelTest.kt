package com.example.mobileship.presentation.schedule

import com.example.mobileship.domain.model.Schedule
import com.example.mobileship.domain.usecase.CurrentScheduleUseCase
import com.example.mobileship.fakes.FakeScheduleRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ScheduleViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: FakeScheduleRepository
    private lateinit var viewModel: ScheduleViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeScheduleRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Создаёт тестовое мероприятие
    private fun createSchedule(
        id: String,
        title: String,
        startTime: String,
        endTime: String
    ): Schedule {
        return Schedule(
            id = id,
            title = title,
            startTime = startTime,
            endTime = endTime,
            location = "Главный зал",
            isNow = false
        )
    }

    // Создаёт HTTP-ошибку для тестирования
    private fun createHttpException(code: Int): HttpException {
        return HttpException(
            Response.error<Any>(
                code,
                "Test error".toResponseBody(null)
            )
        )
    }

    // Проверяет загрузку и сортировку мероприятий
    @Test
    fun loadScheduleSuccessfully() = runTest(testDispatcher) {
        repository.schedule = listOf(
            createSchedule("2", "Обед", "13:00", "14:00"),
            createSchedule("1", "Завтрак", "08:00", "09:00")
        )

        viewModel = ScheduleViewModel(
            CurrentScheduleUseCase(repository)
        )

        advanceUntilIdle()

        val events = viewModel.uiState.value.events

        assertEquals(2, events.size)
        assertEquals("Завтрак", events[0].title)
        assertEquals("Обед", events[1].title)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }

    // Проверяет загрузку пустого расписания
    @Test
    fun loadEmptySchedule() = runTest(testDispatcher) {
        repository.schedule = emptyList()

        viewModel = ScheduleViewModel(
            CurrentScheduleUseCase(repository)
        )

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.events.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }

    // Проверяет состояние загрузки до получения данных
    @Test
    fun showLoadingState() = runTest(testDispatcher) {
        val loadingGate = CompletableDeferred<Unit>()

        repository.scheduleFlow = flow {
            loadingGate.await()
            emit(
                listOf(
                    createSchedule("1", "Завтрак", "08:00", "09:00")
                )
            )
        }

        viewModel = ScheduleViewModel(
            CurrentScheduleUseCase(repository)
        )

        runCurrent()

        assertTrue(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)

        loadingGate.complete(Unit)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(1, viewModel.uiState.value.events.size)
    }

    // Проверяет обработку ошибки отсутствия сети
    @Test
    fun handleNetworkError() = runTest(testDispatcher) {
        repository.error = java.io.IOException("Нет сети")

        viewModel = ScheduleViewModel(
            CurrentScheduleUseCase(repository)
        )

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Нет подключения к интернету. Проверьте соединение и попробуйте снова.",
            viewModel.uiState.value.error
        )
    }

    // Проверяет обработку ошибки сервера
    @Test
    fun handleServerError() = runTest(testDispatcher) {
        repository.error = createHttpException(500)

        viewModel = ScheduleViewModel(
            CurrentScheduleUseCase(repository)
        )

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Сервер временно недоступен. Попробуйте позже.",
            viewModel.uiState.value.error
        )
    }

    // Проверяет обработку ошибки авторизации
    @Test
    fun handleAccessError() = runTest(testDispatcher) {
        repository.error = createHttpException(401)

        viewModel = ScheduleViewModel(
            CurrentScheduleUseCase(repository)
        )

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Нет доступа к расписанию. Проверьте авторизацию.",
            viewModel.uiState.value.error
        )
    }

    // Проверяет обработку другой HTTP-ошибки
    @Test
    fun handleOtherHttpError() = runTest(testDispatcher) {
        repository.error = createHttpException(404)

        viewModel = ScheduleViewModel(
            CurrentScheduleUseCase(repository)
        )

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Не удалось получить расписание. Попробуйте снова.",
            viewModel.uiState.value.error
        )
    }

    // Проверяет обработку неизвестной ошибки
    @Test
    fun handleUnknownError() = runTest(testDispatcher) {
        repository.error = IllegalStateException("Неизвестная ошибка")

        viewModel = ScheduleViewModel(
            CurrentScheduleUseCase(repository)
        )

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Произошла ошибка при загрузке расписания. Попробуйте снова.",
            viewModel.uiState.value.error
        )
    }
}