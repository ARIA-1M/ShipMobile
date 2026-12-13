package com.example.mobileship.presentation.cities

import com.example.mobileship.domain.model.CityInfo
import com.example.mobileship.fakes.FakeCityInfoRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CitiesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: FakeCityInfoRepository
    private lateinit var viewModel: CitiesViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeCityInfoRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Создаёт тестовый город
    private fun createCity(
        id: String,
        name: String
    ): CityInfo {
        return CityInfo(
            id = id,
            name = name,
            description = "Описание города",
            population = 1000000,
            yearFoundation = 1147,
            imageUrl = "https://example.com/city.jpg"
        )
    }

    // Проверяет успешную загрузку городов
    @Test
    fun loadCitiesSuccessfully() = runTest(testDispatcher) {
        repository.cities = listOf(
            createCity("1", "Москва"),
            createCity("2", "Казань")
        )

        viewModel = CitiesViewModel(repository)

        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.cities.size)
        assertEquals("Москва", viewModel.uiState.value.cities[0].name)
        assertEquals("Казань", viewModel.uiState.value.cities[1].name)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }

    // Проверяет загрузку пустого списка городов
    @Test
    fun loadEmptyCities() = runTest(testDispatcher) {
        repository.cities = emptyList()

        viewModel = CitiesViewModel(repository)

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.cities.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }

    // Проверяет обработку ошибки репозитория
    @Test
    fun handleRepositoryError() = runTest(testDispatcher) {
        repository.error = java.io.IOException("Нет подключения к сети")

        viewModel = CitiesViewModel(repository)

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.cities.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Нет подключения к сети",
            viewModel.uiState.value.error
        )
    }

    // Проверяет ошибку без текста
    @Test
    fun handleErrorWithoutMessage() = runTest(testDispatcher) {
        repository.error = java.io.IOException()

        viewModel = CitiesViewModel(repository)

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.cities.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Не удалось загрузить города",
            viewModel.uiState.value.error
        )
    }

    // Проверяет состояние загрузки до получения данных
    @Test
    fun showLoadingState() = runTest(testDispatcher) {
        val loadingGate = CompletableDeferred<Unit>()

        repository.citiesFlow = flow {
            loadingGate.await()
            emit(listOf(createCity("1", "Москва")))
        }

        viewModel = CitiesViewModel(repository)

        // Запускает корутину ViewModel до ожидания данных
        runCurrent()

        assertTrue(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)

        // Разрешает Fake-репозиторию вернуть данные
        loadingGate.complete(Unit)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(1, viewModel.uiState.value.cities.size)
        assertEquals("Москва", viewModel.uiState.value.cities.first().name)
        assertNull(viewModel.uiState.value.error)
    }
}