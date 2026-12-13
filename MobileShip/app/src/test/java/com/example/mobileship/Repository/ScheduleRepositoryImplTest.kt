package com.example.mobileship.data.repository

import android.util.Log
import com.example.mobileship.data.remote.ShipApi
import com.example.mobileship.data.remote.dto.ScheduleDto
import com.example.mobileship.domain.model.Schedule
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

class ScheduleRepositoryImplTest {

    private val api: ShipApi = mockk()
    private lateinit var repository: ScheduleRepositoryImpl

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        coEvery { Log.d(any(), any()) } returns 0
        repository = ScheduleRepositoryImpl(api)
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    // Тест успешного получения расписания
    @Test
    fun getScheduleReturnsMappedData() = runTest {
        coEvery { api.getSchedule() } returns listOf(
            ScheduleDto(
                idSchedule = 1,
                title = "Экскурсия",
                date = "2026-12-13",
                startTime = "10:00",
                endTime = "11:00",
                location = "Главная палуба"
            )
        )

        val result = repository.getSchedule().toList()

        assertEquals(1, result.size)
        assertEquals(
            Schedule(
                id = "1",
                title = "Экскурсия",
                startTime = "10:00",
                endTime = "11:00",
                location = "Главная палуба",
                isNow = false
            ),
            result.first().first()
        )
    }

    // Тест получения пустого расписания
    @Test
    fun getScheduleReturnsEmptyList() = runTest {
        coEvery { api.getSchedule() } returns emptyList()

        val result = repository.getSchedule().toList()

        assertEquals(listOf(emptyList<Schedule>()), result)
    }

    // Тест обработки ошибки сети
    @Test
    fun getSchedulePropagatesNetworkError() = runTest {
        coEvery { api.getSchedule() } throws IOException("Нет сети")

        try {
            repository.getSchedule().toList()
            throw AssertionError("Ожидалась IOException")
        } catch (exception: IOException) {
            assertEquals("Нет сети", exception.message)
        }
    }
}