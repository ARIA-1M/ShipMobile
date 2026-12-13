package com.example.mobileship.presentation.statuscabins

import com.example.mobileship.domain.model.CabinStatus
import com.example.mobileship.domain.usecase.FilterCabinUseCase
import com.example.mobileship.fakes.FakeCabinRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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

class StatusCabinViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: FakeCabinRepository
    private lateinit var viewModel: StatusCabinViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeCabinRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Создаёт тестовую каюту
    private fun createCabin(
        id: String,
        number: Int,
        deck: Int,
        status: String
    ): CabinStatus {
        return CabinStatus(
            id = id,
            cabinNumber = number,
            deck = deck,
            status = status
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

    // Создаёт ViewModel и запускает сбор состояния
    private fun createViewModel(scope: CoroutineScope) {
        viewModel = StatusCabinViewModel(
            filterCabinUseCase = FilterCabinUseCase(repository),
            cabinRepository = repository
        )

        scope.launch(testDispatcher) {
            viewModel.uiState.collect {}
        }
    }

    // Проверяет объединение и сортировку кают
    @Test
    fun loadCabinsSuccessfully() = runTest(testDispatcher) {
        repository.cabinsForCleaning = listOf(
            createCabin("2", 205, 2, "DIRTY"),
            createCabin("1", 101, 1, "CLEAN")
        )
        repository.activeAlarms = listOf(
            createCabin("3", 103, 1, "SOS")
        )

        createViewModel(backgroundScope)
        advanceUntilIdle()

        val cabins = viewModel.uiState.value.cabins

        assertEquals(3, cabins.size)
        assertEquals(101, cabins[0].cabinNumber)
        assertEquals(103, cabins[1].cabinNumber)
        assertEquals(205, cabins[2].cabinNumber)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }

    // Проверяет загрузку пустого списка
    @Test
    fun loadEmptyCabins() = runTest(testDispatcher) {
        createViewModel(backgroundScope)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.cabins.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }

    // Проверяет фильтрацию по выбранной палубе
    @Test
    fun filterCabinsByDeck() = runTest(testDispatcher) {
        repository.cabinsForCleaning = listOf(
            createCabin("1", 101, 1, "DIRTY"),
            createCabin("2", 205, 2, "DIRTY"),
            createCabin("3", 306, 3, "DIRTY")
        )

        createViewModel(backgroundScope)
        advanceUntilIdle()

        viewModel.selectDeck(2)
        advanceUntilIdle()

        val cabins = viewModel.uiState.value.cabins

        assertEquals(1, cabins.size)
        assertEquals(205, cabins.first().cabinNumber)
        assertEquals(2, viewModel.uiState.value.selectedDeck)
    }

    // Проверяет отображение кают всех палуб
    @Test
    fun showCabinsFromAllDecks() = runTest(testDispatcher) {
        repository.cabinsForCleaning = listOf(
            createCabin("1", 101, 1, "DIRTY"),
            createCabin("2", 205, 2, "DIRTY")
        )

        createViewModel(backgroundScope)
        advanceUntilIdle()

        viewModel.selectDeck(2)
        advanceUntilIdle()

        viewModel.selectDeck(null)
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.cabins.size)
        assertNull(viewModel.uiState.value.selectedDeck)
    }

    // Проверяет исключение SOS из списка уборки
    @Test
    fun excludeSosFromCleaning() = runTest(testDispatcher) {
        repository.cabinsForCleaning = listOf(
            createCabin("1", 101, 1, "DIRTY"),
            createCabin("2", 102, 1, "SOS")
        )

        createViewModel(backgroundScope)
        advanceUntilIdle()

        val cabins = viewModel.uiState.value.cabins

        assertEquals(1, cabins.size)
        assertEquals("1", cabins.first().id)
    }

    // Проверяет удаление кают с одинаковым ID
    @Test
    fun removeDuplicateCabins() = runTest(testDispatcher) {
        repository.cabinsForCleaning = listOf(
            createCabin("1", 101, 1, "DIRTY")
        )
        repository.activeAlarms = listOf(
            createCabin("1", 101, 1, "SOS")
        )

        createViewModel(backgroundScope)
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.cabins.size)
    }

    // Проверяет обработку ошибки сети
    @Test
    fun handleNetworkError() = runTest(testDispatcher) {
        repository.error = java.io.IOException()

        createViewModel(backgroundScope)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "Нет подключения к интернету. Проверьте соединение.",
            viewModel.uiState.value.error
        )
    }

    // Проверяет повторную загрузку после ошибки
    @Test
    fun retryLoadingData() = runTest(testDispatcher) {
        repository.error = java.io.IOException()

        createViewModel(backgroundScope)
        advanceUntilIdle()

        assertEquals(
            "Нет подключения к интернету. Проверьте соединение.",
            viewModel.uiState.value.error
        )

        repository.error = null
        repository.cabinsForCleaning = listOf(
            createCabin("1", 101, 1, "DIRTY")
        )

        viewModel.retryLoadData()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
        assertEquals(1, viewModel.uiState.value.cabins.size)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
