package com.example.mobileship.ViewModel

import com.example.mobileship.domain.model.CityNavigate
import com.example.mobileship.domain.usecase.RouteUseCase
import com.example.mobileship.fakes.FakeCityNavigationRepository
import com.example.mobileship.fakes.FakeScheduleRepository
import com.example.mobileship.presentation.home.HomeViewModel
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

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var navigationRepository: FakeCityNavigationRepository
    private lateinit var scheduleRepository: FakeScheduleRepository
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        navigationRepository = FakeCityNavigationRepository()
        scheduleRepository = FakeScheduleRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Проверка успешной загрузки маршрута
    @Test
    fun loadRouteSuccessfully() = runTest(testDispatcher) {
        navigationRepository.route = listOf(
            CityNavigate("1", "Москва", "passed"),
            CityNavigate("2", "Кострома", "passed")
        )

        viewModel = HomeViewModel(
            RouteUseCase(navigationRepository, scheduleRepository)
        )

        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.route.size)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    // Проверка загрузки пустого маршрута
    @Test
    fun loadEmptyRoute() = runTest(testDispatcher) {
        navigationRepository.route = emptyList()

        viewModel = HomeViewModel(
            RouteUseCase(navigationRepository, scheduleRepository)
        )

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.route.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    // Проверка изменения номера каюты
    @Test
    fun setCabinNumber() = runTest(testDispatcher) {
        viewModel = HomeViewModel(
            RouteUseCase(navigationRepository, scheduleRepository)
        )

        viewModel.setCabinNumber(305)

        assertEquals(305, viewModel.uiState.value.cabinNumber)
    }

    // Проверка обработки отсутствия интернета
    @Test
    fun handleNetworkError() = runTest(testDispatcher) {
        navigationRepository.error = IOException()

        viewModel = HomeViewModel(
            RouteUseCase(navigationRepository, scheduleRepository)
        )

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Нет подключения к интернету. Проверьте соединение и попробуйте снова.",
            viewModel.uiState.value.errorMessage
        )
    }

    // Проверка обработки ошибки сервера 5xx
    @Test
    fun handleServerError() = runTest(testDispatcher) {
        navigationRepository.error = createHttpException(500)

        viewModel = HomeViewModel(
            RouteUseCase(navigationRepository, scheduleRepository)
        )

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Сервер временно недоступен. Попробуйте позже.",
            viewModel.uiState.value.errorMessage
        )
    }

    // Проверка обработки ошибки клиента 4xx
    @Test
    fun handleClientError() = runTest(testDispatcher) {
        navigationRepository.error = createHttpException(404)

        viewModel = HomeViewModel(
            RouteUseCase(navigationRepository, scheduleRepository)
        )

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Не удалось загрузить маршрут. Попробуйте снова.",
            viewModel.uiState.value.errorMessage
        )
    }

    // Проверка обработки неизвестной ошибки
    @Test
    fun handleUnknownError() = runTest(testDispatcher) {
        navigationRepository.error = IllegalStateException("Test error")

        viewModel = HomeViewModel(
            RouteUseCase(navigationRepository, scheduleRepository)
        )

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Произошла ошибка при загрузке маршрута.",
            viewModel.uiState.value.errorMessage
        )
    }

    // Проверка повторной загрузки после ошибки
    @Test
    fun retryLoadingRoute() = runTest(testDispatcher) {
        navigationRepository.error = IOException()

        viewModel = HomeViewModel(
            RouteUseCase(navigationRepository, scheduleRepository)
        )

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.errorMessage != null)

        navigationRepository.error = null
        navigationRepository.route = listOf(
            CityNavigate("1", "Москва", "current")
        )

        viewModel.retryLoadData()

        advanceUntilIdle()

        assertEquals(
            "Москва",
            viewModel.uiState.value.route.first().name
        )
        assertNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    private fun createHttpException(code: Int): HttpException {
        val response = Response.error<Any>(
            code,
            "Test error".toResponseBody(null)
        )

        return HttpException(response)
    }
}