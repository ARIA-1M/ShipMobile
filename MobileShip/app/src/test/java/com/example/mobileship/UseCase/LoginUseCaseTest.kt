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

    // Проверяем, что пустой QR-код возвращает ошибку
    @Test
    fun loginWithEmptyQrReturnsError() {
        val result = useCase("")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "QR-код не может быть пустым",
            (result as DomainResult.Error).message
        )
    }

    // Проверяем, что QR-код из пробелов также считается пустым
    @Test
    fun loginWithBlankQrReturnsError() {
        val result = useCase("   ")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "QR-код не может быть пустым",
            (result as DomainResult.Error).message
        )
    }

    // Проверяем успешную авторизацию пользователя с номером каюты
    @Test
    fun loginWithValidUserQrReturnsSuccess() {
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

    // Проверяем успешную авторизацию администратора без номера каюты
    @Test
    fun loginWithValidAdminQrReturnsSuccess() {
        val expectedUser = User(
            role = "admin",
            cabinNumber = null
        )

        val result = useCase("role=admin")

        assertTrue(result is DomainResult.Success)
        assertEquals(
            expectedUser,
            (result as DomainResult.Success).data
        )
    }

    // Проверяем успешную авторизацию менеджера без номера каюты
    @Test
    fun loginWithValidManagerQrReturnsSuccess() {
        val expectedUser = User(
            role = "manager",
            cabinNumber = null
        )

        val result = useCase("role=manager")

        assertTrue(result is DomainResult.Success)
        assertEquals(
            expectedUser,
            (result as DomainResult.Success).data
        )
    }

    // Проверяем, что регистр роли не влияет на результат авторизации
    @Test
    fun loginWithUppercaseRoleReturnsSuccess() {
        val result = useCase("role=ADMIN")

        assertTrue(result is DomainResult.Success)
        assertEquals(
            "admin",
            (result as DomainResult.Success).data.role
        )
    }

    // Проверяем, что неизвестная роль возвращает ошибку
    @Test
    fun loginWithUnknownRoleReturnsError() {
        val result = useCase("role=guest; cabin=304")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "Неизвестная роль пользователя",
            (result as DomainResult.Error).message
        )
    }

    // Проверяем, что отсутствие роли в QR-коде возвращает ошибку
    @Test
    fun loginWithoutRoleReturnsError() {
        val result = useCase("cabin=304")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "Роль не найдена в QR-коде",
            (result as DomainResult.Error).message
        )
    }

    // Проверяем, что для пользователя обязательно указывать номер каюты
    @Test
    fun loginWithoutCabinNumberReturnsError() {
        val result = useCase("role=user")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "Номер каюты не найден или указан неверно",
            (result as DomainResult.Error).message
        )
    }

    // Проверяем, что текст вместо номера каюты считается некорректным
    @Test
    fun loginWithInvalidCabinNumberReturnsError() {
        val result = useCase("role=user; cabin=abc")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "Номер каюты не найден или указан неверно",
            (result as DomainResult.Error).message
        )
    }

    // Проверяем, что нулевой номер каюты считается некорректным
    @Test
    fun loginWithZeroCabinNumberReturnsError() {
        val result = useCase("role=user; cabin=0")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "Номер каюты не найден или указан неверно",
            (result as DomainResult.Error).message
        )
    }

    // Проверяем, что отрицательный номер каюты считается некорректным
    @Test
    fun loginWithNegativeCabinNumberReturnsError() {
        val result = useCase("role=user; cabin=-10")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "Номер каюты не найден или указан неверно",
            (result as DomainResult.Error).message
        )
    }

    // Проверяем обработку QR-кода с пробелами вокруг значений
    @Test
    fun loginWithSpacesAroundValuesReturnsSuccess() {
        val result = useCase(" role = user ; cabin = 304 ")

        assertTrue(result is DomainResult.Success)
        assertEquals(
            User(role = "user", cabinNumber = 304),
            (result as DomainResult.Success).data
        )
    }
}
