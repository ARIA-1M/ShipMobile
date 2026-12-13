package com.example.mobileship.UseCase

import app.cash.turbine.test
import com.example.mobileship.domain.model.CityNavigate
import com.example.mobileship.domain.model.Schedule
import com.example.mobileship.domain.repository.CityNavigationRepository
import com.example.mobileship.domain.repository.ScheduleRepository
import com.example.mobileship.domain.usecase.CurrentPositionUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class CurrentPositionUseCaseTest {

    private lateinit var scheduleRepository: ScheduleRepository
    private lateinit var navigationRepository: CityNavigationRepository
    private lateinit var useCase: CurrentPositionUseCase

    private val testRoute = listOf(
        CityNavigate("1", "Нижний Новгород", "passed"),
        CityNavigate("2", "Кострома", "upcoming"),
        CityNavigate("3", "Ярославль", "upcoming")
    )

    @Before
    fun setup() {
        scheduleRepository = mockk()
        navigationRepository = mockk()
        useCase = CurrentPositionUseCase(
            scheduleRepository,
            navigationRepository
        )
    }

    // Проверяем определение текущего города по событию у причала
    @Test
    fun positionReturnsCorrectCity() = runTest {
        val schedule = listOf(
            Schedule("1", "Причал Кострома", "10:00", "12:00", "Причал", false)
        )

        every { navigationRepository.getRoute() } returns flowOf(testRoute)
        every { scheduleRepository.getSchedule() } returns flowOf(schedule)

        useCase().test {
            val result = awaitItem()

            assertEquals("Кострома", result.name)
            assertEquals("current", result.condition)

            awaitComplete()
        }
    }

    // Проверяем поиск текущего города без учёта регистра
    @Test
    fun positionFindsCityIgnoringCase() = runTest {
        val schedule = listOf(
            Schedule("1", "ПРИЧАЛ КОСТРОМА", "10:00", "12:00", "Причал", false)
        )

        every { navigationRepository.getRoute() } returns flowOf(testRoute)
        every { scheduleRepository.getSchedule() } returns flowOf(schedule)

        useCase().test {
            val result = awaitItem()

            assertEquals("Кострома", result.name)
            assertEquals("current", result.condition)

            awaitComplete()
        }
    }

    // Проверяем выбор первого города, если событие у причала отсутствует
    @Test
    fun positionWithoutPierReturnsFirstCity() = runTest {
        val schedule = listOf(
            Schedule("1", "Обед", "12:00", "13:00", "Ресторан", false)
        )

        every { navigationRepository.getRoute() } returns flowOf(testRoute)
        every { scheduleRepository.getSchedule() } returns flowOf(schedule)

        useCase().test {
            val result = awaitItem()

            assertEquals("Нижний Новгород", result.name)
            assertEquals("current", result.condition)

            awaitComplete()
        }
    }

    // Проверяем выбор первого города, если город из расписания не найден
    @Test
    fun positionWithoutMatchingCityReturnsFirst() = runTest {
        val schedule = listOf(
            Schedule("1", "Причал Санкт-Петербург", "10:00", "12:00", "Причал", false)
        )

        every { navigationRepository.getRoute() } returns flowOf(testRoute)
        every { scheduleRepository.getSchedule() } returns flowOf(schedule)

        useCase().test {
            val result = awaitItem()

            assertEquals("Нижний Новгород", result.name)
            assertEquals("current", result.condition)

            awaitComplete()
        }
    }

    // Проверяем резервное значение, если маршрут пустой
    @Test
    fun positionWithEmptyRouteReturnsUnknown() = runTest {
        val schedule = listOf(
            Schedule("1", "Причал Кострома", "10:00", "12:00", "Причал", false)
        )

        every { navigationRepository.getRoute() } returns flowOf(emptyList())
        every { scheduleRepository.getSchedule() } returns flowOf(schedule)

        useCase().test {
            val result = awaitItem()

            assertEquals("0", result.id)
            assertEquals("Неизвестно", result.name)
            assertEquals("current", result.condition)

            awaitComplete()
        }
    }

    // Проверяем резервное значение при пустом маршруте и расписании
    @Test
    fun positionWithEmptyDataReturnsUnknown() = runTest {
        every { navigationRepository.getRoute() } returns flowOf(emptyList())
        every { scheduleRepository.getSchedule() } returns flowOf(emptyList())

        useCase().test {
            val result = awaitItem()

            assertEquals("0", result.id)
            assertEquals("Неизвестно", result.name)
            assertEquals("current", result.condition)

            awaitComplete()
        }
    }

    // Проверяем передачу ошибки при загрузке расписания
    @Test
    fun positionWhenScheduleFailsReturnsError() = runTest {
        val exception = IOException("Нет подключения к интернету")

        every { navigationRepository.getRoute() } returns flowOf(testRoute)
        every {
            scheduleRepository.getSchedule()
        } returns flow {
            throw exception
        }

        useCase().test {
            val error = awaitError()

            assertTrue(error is IOException)
            assertEquals(exception.message, error.message)
        }
    }

    // Проверяем передачу ошибки при загрузке маршрута
    @Test
    fun positionWhenRouteFailsReturnsError() = runTest {
        val exception = IOException("Ошибка загрузки маршрута")

        every {
            navigationRepository.getRoute()
        } returns flow {
            throw exception
        }

        every {
            scheduleRepository.getSchedule()
        } returns flowOf(emptyList())

        useCase().test {
            val error = awaitError()

            assertTrue(error is IOException)
            assertEquals(exception.message, error.message)
        }
    }
}
