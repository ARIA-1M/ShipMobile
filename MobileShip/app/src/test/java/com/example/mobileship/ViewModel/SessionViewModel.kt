package com.example.mobileship.presentation.navigation

import com.example.mobileship.fakes.FakeUserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SessionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: FakeUserPreferencesRepository
    private lateinit var viewModel: SessionViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeUserPreferencesRepository()
        viewModel = SessionViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Проверяет загрузку сохранённого пользователя
    @Test
    fun loadSavedUser() = runTest(testDispatcher) {
        repository.saveUser("user", 305)

        var result: SavedUser? = null

        viewModel.loadSavedUser {
            result = it
        }

        advanceUntilIdle()

        assertEquals(
            SavedUser(role = "user", cabinNumber = 305),
            result
        )
    }

    // Проверяет загрузку пользователя без номера каюты
    @Test
    fun loadUserWithoutCabin() = runTest(testDispatcher) {
        repository.saveUser("admin")

        var result: SavedUser? = null

        viewModel.loadSavedUser {
            result = it
        }

        advanceUntilIdle()

        assertEquals(
            SavedUser(role = "admin", cabinNumber = null),
            result
        )
    }

    // Проверяет отсутствие сохранённой сессии
    @Test
    fun loadEmptySession() = runTest(testDispatcher) {
        var result: SavedUser? = SavedUser("user", 305)

        viewModel.loadSavedUser {
            result = it
        }

        advanceUntilIdle()

        assertNull(result)
    }

    // Проверяет завершение выхода из аккаунта
    @Test
    fun logoutSuccessfully() = runTest(testDispatcher) {
        repository.saveUser("user", 305)

        var logoutFinished = false

        viewModel.logout {
            logoutFinished = true
        }

        advanceUntilIdle()

        assertTrue(logoutFinished)
        assertNull(repository.userRoleValue())
        assertNull(repository.cabinNumberValue())
    }

    // Проверяет выход из аккаунта без сохранённой сессии
    @Test
    fun logoutWithoutSession() = runTest(testDispatcher) {
        var logoutFinished = false

        viewModel.logout {
            logoutFinished = true
        }

        advanceUntilIdle()

        assertTrue(logoutFinished)
        assertNull(repository.userRoleValue())
        assertNull(repository.cabinNumberValue())
    }
}