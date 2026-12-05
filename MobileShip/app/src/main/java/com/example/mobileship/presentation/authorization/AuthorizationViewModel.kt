package com.example.mobileship.presentation.authorization

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileship.domain.hardware.CameraPermissionChecker
import com.example.mobileship.domain.model.DomainResult
import com.example.mobileship.domain.model.User
import com.example.mobileship.domain.repository.UserPreferencesRepository
import com.example.mobileship.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для экрана авторизации.
 *
 * Выполняет вход пользователя по QR-коду
 * и сохраняет данные успешной авторизации.
 */
@HiltViewModel
class AuthorizationViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val cameraPermissionChecker: CameraPermissionChecker,
    private val userPreferences: UserPreferencesRepository
) : ViewModel() {

    /**
     * Проверяет наличие разрешения на использование камеры.
     */
    fun hasCameraPermission(): Boolean {
        return cameraPermissionChecker.hasPermission()
    }

    /**
     * Обрабатывает отсканированный QR-код.
     *
     * При успешной авторизации сначала сохраняет роль и номер каюты
     * пользователя в DataStore, а затем вызывает обработчик успеха.
     *
     * @param qrCode данные отсканированного QR-кода.
     * @param onSuccess вызывается при успешной авторизации.
     * @param onError вызывается при возникновении ошибки.
     */
    fun onQrCodeScanned(
        qrCode: String,
        onSuccess: (User) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                when (val result = loginUseCase(qrCode)) {
                    is DomainResult.Success -> {
                        val user = result.data

                        userPreferences.saveUser(
                            role = user.role,
                            cabinNumber = user.cabinNumber
                        )

                        onSuccess(user)
                    }

                    is DomainResult.Error -> {
                        onError(result.message)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(
                    e.message ?: "Не удалось выполнить авторизацию"
                )
            }
        }
    }
}
