package com.example.mobileship.ViewModel

import com.example.mobileship.domain.model.CabinStatus
import com.example.mobileship.fakes.FakeCabinRepository
import com.example.mobileship.hardware.FakeAlarmSoundManager
import com.example.mobileship.presentation.alarms.AlarmViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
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
import java.io.IOException
import java.net.SocketTimeoutException

@OptIn(ExperimentalCoroutinesApi::class)
class AlarmViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var cabinRepository: FakeCabinRepository
    private lateinit var soundManager: FakeAlarmSoundManager
    private lateinit var viewModel: AlarmViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        cabinRepository = FakeCabinRepository()
        soundManager = FakeAlarmSoundManager()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Проверка успешной загрузки тревог
    @Test
    fun loadAlarmsSuccessfully() = runTest(testDispatcher) {
        cabinRepository.activeAlarms = listOf(
            CabinStatus("1", 101, 1, "ALARM"),
            CabinStatus("2", 202, 2, "ALARM")
        )

        viewModel = AlarmViewModel(cabinRepository, soundManager)

        advanceUntilIdle()

        assertEquals(2, viewModel.cabins.value.size)
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.errorMessage.value)
        assertTrue(soundManager.isPlaying)
        assertEquals(1, soundManager.startCalls)
    }

    // Проверка загрузки пустого списка тревог
    @Test
    fun loadEmptyAlarms() = runTest(testDispatcher) {
        cabinRepository.activeAlarms = emptyList()

        viewModel = AlarmViewModel(cabinRepository, soundManager)

        advanceUntilIdle()

        assertTrue(viewModel.cabins.value.isEmpty())
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.errorMessage.value)
        assertFalse(soundManager.isPlaying)
        assertEquals(1, soundManager.stopCalls)
    }

    // Проверка обработки тайм-аута
    @Test
    fun handleTimeoutError() = runTest(testDispatcher) {
        cabinRepository.error = SocketTimeoutException()

        viewModel = AlarmViewModel(cabinRepository, soundManager)

        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertEquals(
            "Время ожидания ответа истекло. Попробуйте снова.",
            viewModel.errorMessage.value
        )
    }

    // Проверка обработки отсутствия интернета
    @Test
    fun handleNetworkError() = runTest(testDispatcher) {
        cabinRepository.error = IOException()

        viewModel = AlarmViewModel(cabinRepository, soundManager)

        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertEquals(
            "Нет подключения к интернету. Проверьте соединение и попробуйте снова",
            viewModel.errorMessage.value
        )
    }

    // Проверка обработки ошибки сервера
    @Test
    fun handleServerError() = runTest(testDispatcher) {
        cabinRepository.error = createHttpException(500)

        viewModel = AlarmViewModel(cabinRepository, soundManager)

        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertEquals(
            "Сервер временно недоступен. Попробуйте позже.",
            viewModel.errorMessage.value
        )
    }

    // Проверка обработки ошибки клиента
    @Test
    fun handleClientError() = runTest(testDispatcher) {
        cabinRepository.error = createHttpException(404)

        viewModel = AlarmViewModel(cabinRepository, soundManager)

        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertEquals(
            "Не удалось загрузить тревоги. Попробуйте снова.",
            viewModel.errorMessage.value
        )
    }

    // Проверка обработки неизвестной ошибки
    @Test
    fun handleUnknownError() = runTest(testDispatcher) {
        cabinRepository.error = IllegalStateException("Test error")

        viewModel = AlarmViewModel(cabinRepository, soundManager)

        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertEquals(
            "Произошла ошибка при загрузке тревог.",
            viewModel.errorMessage.value
        )
    }

    // Проверка повторной загрузки после ошибки
    @Test
    fun retryLoadingAlarms() = runTest(testDispatcher) {
        cabinRepository.error = IOException()

        viewModel = AlarmViewModel(cabinRepository, soundManager)

        advanceUntilIdle()

        assertTrue(viewModel.errorMessage.value != null)

        cabinRepository.error = null
        cabinRepository.activeAlarms = listOf(
            CabinStatus("1", 101, 1, "ALARM")
        )

        viewModel.retryLoadAlarms()

        advanceUntilIdle()

        assertEquals(1, viewModel.cabins.value.size)
        assertNull(viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
        assertTrue(soundManager.isPlaying)
    }

    // Проверка подтверждения тревог пользователем
    @Test
    fun acknowledgeAlarms() = runTest(testDispatcher) {
        cabinRepository.activeAlarms = listOf(
            CabinStatus("1", 101, 1, "ALARM"),
            CabinStatus("2", 202, 2, "ALARM")
        )

        viewModel = AlarmViewModel(cabinRepository, soundManager)

        advanceUntilIdle()

        assertTrue(soundManager.isPlaying)

        viewModel.acknowledgeAlarms()

        assertFalse(soundManager.isPlaying)
        assertEquals(1, soundManager.stopCalls)

        // Подтверждение не удаляет тревоги из списка
        assertEquals(2, viewModel.cabins.value.size)
    }

    // Проверка создания HTTP-ошибки для тестов
    private fun createHttpException(code: Int): HttpException {
        val response = Response.error<Any>(
            code,
            "Test error".toResponseBody(null)
        )

        return HttpException(response)
    }
}