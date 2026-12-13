package com.example.mobileship.presentation.informationcities

import androidx.lifecycle.SavedStateHandle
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

class InformationCitiesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: FakeCityInfoRepository
    private lateinit var viewModel: InformationCitiesViewModel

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

    // Создаёт SavedStateHandle с идентификатором города
    private fun createSavedStateHandle(
        cityId: String
    ): SavedStateHandle {
        return SavedStateHandle(mapOf("cityId" to cityId))
    }

    // Проверяет успешную загрузку информации о городе
    @Test
    fun loadCitySuccessfully() = runTest(testDispatcher) {
        repository.cities = listOf(
            createCity("1", "Москва"),
            createCity("2", "Казань")
        )

        viewModel = InformationCitiesViewModel(
            repository,
            createSavedStateHandle("1")
        )

        advanceUntilIdle()

        assertEquals("1", viewModel.uiState.value.city?.id)
        assertEquals("Москва", viewModel.uiState.value.city?.name)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }

    // Проверяет отсутствие города с указанным идентификатором
    @Test
    fun handleCityNotFound() = runTest(testDispatcher) {
        repository.cities = listOf(
            createCity("1", "Москва")
        )

        viewModel = InformationCitiesViewModel(
            repository,
            createSavedStateHandle("999")
        )

        advanceUntilIdle()

        assertNull(viewModel.uiState.value.city)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Информация о городе не найдена",
            viewModel.uiState.value.error
        )
    }

    // Проверяет обработку отсутствующего идентификатора
    @Test
    fun handleMissingCityId() = runTest(testDispatcher) {
        viewModel = InformationCitiesViewModel(
            repository,
            SavedStateHandle()
        )

        assertNull(viewModel.uiState.value.city)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Не указан идентификатор города",
            viewModel.uiState.value.error
        )
    }

    // Проверяет обработку ошибки репозитория
    @Test
    fun handleRepositoryError() = runTest(testDispatcher) {
        repository.error = java.io.IOException("Нет подключения к сети")

        viewModel = InformationCitiesViewModel(
            repository,
            createSavedStateHandle("1")
        )

        advanceUntilIdle()

        assertNull(viewModel.uiState.value.city)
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

        viewModel = InformationCitiesViewModel(
            repository,
            createSavedStateHandle("1")
        )

        advanceUntilIdle()

        assertNull(viewModel.uiState.value.city)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Не удалось загрузить информацию о городе",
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

        viewModel = InformationCitiesViewModel(
            repository,
            createSavedStateHandle("1")
        )

        // Запускает корутину до ожидания данных
        runCurrent()

        assertTrue(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
        assertNull(viewModel.uiState.value.city)

        // Разрешает Fake-репозиторию вернуть данные
        loadingGate.complete(Unit)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Москва", viewModel.uiState.value.city?.name)
        assertNull(viewModel.uiState.value.error)
    }
}