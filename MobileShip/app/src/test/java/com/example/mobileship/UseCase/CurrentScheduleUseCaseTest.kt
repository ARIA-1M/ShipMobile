package com.example.mobileship.UseCase

import app.cash.turbine.test
import com.example.mobileship.domain.model.Schedule
import com.example.mobileship.domain.repository.ScheduleRepository
import com.example.mobileship.domain.usecase.CurrentScheduleUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class CurrentScheduleUseCaseTest {

    private lateinit var scheduleRepository: ScheduleRepository
    private lateinit var useCase: CurrentScheduleUseCase

    @Before
    fun setup() {
        scheduleRepository = mockk()
        useCase = CurrentScheduleUseCase(scheduleRepository)
    }

    // Проверяем получение списка мероприятий из репозитория
    @Test
    fun scheduleReturnsEvents() = runTest {
        val events = listOf(
            Schedule("1", "Обед", "12:00", "13:00", "Ресторан", false)
        )

        every { scheduleRepository.getSchedule() } returns flowOf(events)

        useCase().test {
            val result = awaitItem()

            assertEquals(1, result.size)
            assertEquals("Обед", result[0].title)

            awaitComplete()
        }
    }

    // Проверяем отметку мероприятия, интервал которого охватывает весь день
    @Test
    fun scheduleMarksCurrentEvent() = runTest {
        val events = listOf(
            Schedule("1", "Обед", "00:00", "23:59", "Ресторан", false)
        )

        every { scheduleRepository.getSchedule() } returns flowOf(events)

        useCase().test {
            val result = awaitItem()

            assertTrue(result[0].isNow)

            awaitComplete()
        }
    }

    // Проверяем, что прошедшее мероприятие не отмечается текущим
    @Test
    fun scheduleMarksPastEventAsNotCurrent() = runTest {
        val events = listOf(
            Schedule("1", "Завтрак", "00:00", "00:01", "Ресторан", true)
        )

        every { scheduleRepository.getSchedule() } returns flowOf(events)

        useCase().test {
            val result = awaitItem()

            assertFalse(result[0].isNow)

            awaitComplete()
        }
    }

    // Проверяем, что исходный список не изменяется
    @Test
    fun scheduleKeepsOriginalEvents() = runTest {
        val event = Schedule(
            "1",
            "Экскурсия",
            "00:00",
            "23:59",
            "Ярославль",
            false
        )

        every { scheduleRepository.getSchedule() } returns flowOf(listOf(event))

        useCase().test {
            val result = awaitItem()

            assertEquals(event.id, result[0].id)
            assertEquals(event.title, result[0].title)
            assertEquals(event.startTime, result[0].startTime)
            assertEquals(event.endTime, result[0].endTime)
            assertEquals(event.location, result[0].location)

            awaitComplete()
        }
    }

    // Проверяем обработку пустого расписания
    @Test
    fun scheduleWithEmptyListReturnsEmpty() = runTest {
        every {
            scheduleRepository.getSchedule()
        } returns flowOf(emptyList())

        useCase().test {
            assertTrue(awaitItem().isEmpty())
            awaitComplete()
        }
    }

    // Проверяем обработку нескольких мероприятий
    @Test
    fun scheduleProcessesMultipleEvents() = runTest {
        val events = listOf(
            Schedule("1", "Завтрак", "00:00", "00:01", "Ресторан", false),
            Schedule("2", "Обед", "00:00", "23:59", "Ресторан", false),
            Schedule("3", "Ужин", "00:00", "00:01", "Ресторан", false)
        )

        every { scheduleRepository.getSchedule() } returns flowOf(events)

        useCase().test {
            val result = awaitItem()

            assertEquals(3, result.size)
            assertFalse(result[0].isNow)
            assertTrue(result[1].isNow)
            assertFalse(result[2].isNow)

            awaitComplete()
        }
    }

    // Проверяем передачу ошибки репозитория подписчику Flow
    @Test
    fun scheduleWhenRepositoryFailsReturnsError() = runTest {
        val exception = IOException("Нет подключения к интернету")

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
}
