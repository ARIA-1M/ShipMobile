package com.example.mobileship.UseCase

import com.example.mobileship.domain.model.DomainResult
import com.example.mobileship.domain.model.User
import com.example.mobileship.domain.usecase.LoginUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var useCase: LoginUseCase

    @Before
    fun setup() {
        useCase = LoginUseCase()
    }

    // Проверка: Если QR-код пустой, возвращается ошибка
    @Test
    fun loginWithEmptyQrReturnsError() {
        val result = useCase("")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "QR-код не может быть пустым",
            (result as DomainResult.Error).message
        )
    }

    // Проверка: Если QR-код верный, возвращается успех и данные пользователя
    @Test
    fun loginWithValidQrReturnsSuccess() {
        val expectedUser = User(
            role = "user",
            cabinNumber = 304
        )

        val result = useCase("role=user; cabin=304")

        assertTrue(result is DomainResult.Success)
        assertEquals(
            expectedUser,
            (result as DomainResult.Success).data
        )
    }

    // Проверка: Если роль неизвестна, возвращается ошибка
    @Test
    fun loginWithUnknownRoleReturnsError() {
        val result = useCase("role=guest; cabin=304")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "Неизвестная роль пользователя",
            (result as DomainResult.Error).message
        )
    }

    // Проверка: Если у пассажира отсутствует номер каюты, возвращается ошибка
    @Test
    fun loginWithoutCabinNumberReturnsError() {
        val result = useCase("role=user")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "Номер каюты не найден или указан неверно",
            (result as DomainResult.Error).message
        )
    }
}
