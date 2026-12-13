package com.example.mobileship.ViewModel

import com.example.mobileship.domain.model.User
import com.example.mobileship.domain.usecase.LoginUseCase
import com.example.mobileship.fakes.FakeUserPreferencesRepository
import com.example.mobileship.hardware.FakeCameraPermissionChecker
import com.example.mobileship.presentation.authorization.AuthorizationViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

@OptIn(ExperimentalCoroutinesApi::class)
class AuthorizationViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var cameraPermissionChecker: FakeCameraPermissionChecker
    private lateinit var userPreferences: FakeUserPreferencesRepository
    private lateinit var viewModel: AuthorizationViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        cameraPermissionChecker = FakeCameraPermissionChecker()
        userPreferences = FakeUserPreferencesRepository()

        viewModel = AuthorizationViewModel(
            LoginUseCase(),
            cameraPermissionChecker,
            userPreferences
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Проверка наличия разрешения камеры
    @Test
    fun cameraPermissionGranted() {
        cameraPermissionChecker.setPermissionGranted(true)

        assertTrue(viewModel.hasCameraPermission())
    }

    // Проверка отсутствия разрешения камеры
    @Test
    fun cameraPermissionDenied() {
        cameraPermissionChecker.setPermissionGranted(false)

        assertFalse(viewModel.hasCameraPermission())
    }

    // Проверка успешной авторизации пользователя
    @Test
    fun authorizeUserSuccessfully() = runTest(testDispatcher) {
        var authorizedUser: User? = null
        var errorMessage: String? = null

        viewModel.onQrCodeScanned(
            qrCode = "role=user;cabin=305",
            onSuccess = { authorizedUser = it },
            onError = { errorMessage = it }
        )

        advanceUntilIdle()

        assertEquals(User("user", 305), authorizedUser)
        assertNull(errorMessage)
        assertEquals("user", userPreferences.userRoleValue())
        assertEquals(305, userPreferences.cabinNumberValue())
    }

    // Проверка авторизации администратора
    @Test
    fun authorizeAdminSuccessfully() = runTest(testDispatcher) {
        var authorizedUser: User? = null
        var errorMessage: String? = null

        viewModel.onQrCodeScanned(
            qrCode = "role=admin",
            onSuccess = { authorizedUser = it },
            onError = { errorMessage = it }
        )

        advanceUntilIdle()

        assertEquals(User("admin", null), authorizedUser)
        assertNull(errorMessage)
        assertEquals("admin", userPreferences.userRoleValue())
        assertNull(userPreferences.cabinNumberValue())
    }

    // Проверка обработки некорректного QR-кода
    @Test
    fun handleInvalidQrCode() = runTest(testDispatcher) {
        var authorizedUser: User? = null
        var errorMessage: String? = null

        viewModel.onQrCodeScanned(
            qrCode = "",
            onSuccess = { authorizedUser = it },
            onError = { errorMessage = it }
        )

        advanceUntilIdle()

        assertNull(authorizedUser)
        assertEquals("QR-код не может быть пустым", errorMessage)
        assertNull(userPreferences.userRoleValue())
    }

    // Проверка ошибки при сохранении пользователя
    @Test
    fun handleSaveUserError() = runTest(testDispatcher) {
        userPreferences.shouldThrowError = true

        var authorizedUser: User? = null
        var errorMessage: String? = null

        viewModel.onQrCodeScanned(
            qrCode = "role=user;cabin=305",
            onSuccess = { authorizedUser = it },
            onError = { errorMessage = it }
        )

        advanceUntilIdle()

        assertNull(authorizedUser)
        assertEquals(
            "Ошибка сохранения пользователя",
            errorMessage
        )
        assertNull(userPreferences.userRoleValue())
    }

    // Проверка авторизации без номера каюты для администратора
    @Test
    fun authorizeManagerSuccessfully() = runTest(testDispatcher) {
        var authorizedUser: User? = null
        var errorMessage: String? = null

        viewModel.onQrCodeScanned(
            qrCode = "role=manager",
            onSuccess = { authorizedUser = it },
            onError = { errorMessage = it }
        )

        advanceUntilIdle()

        assertEquals(User("manager", null), authorizedUser)
        assertNull(errorMessage)
        assertEquals("manager", userPreferences.userRoleValue())
    }
}