package com.example.mobileship.Repository

import android.util.Log
import com.example.mobileship.data.remote.ShipApi
import com.example.mobileship.data.remote.dto.CabinDto
import com.example.mobileship.data.remote.dto.CabinResponseDto
import com.example.mobileship.data.repository.CabinRepositoryImpl
import com.example.mobileship.domain.model.CabinStatus
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CabinRepositoryImplTest {

    private val api = mockk<ShipApi>()
    private lateinit var repository: CabinRepositoryImpl

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        repository = CabinRepositoryImpl(api)
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    // Тест успешного получения кают для уборки
    @Test
    fun getCabinForCleaningReturnsData() = runTest {
        val cabin = CabinDto(
            idCabin = 1,
            number = 305,
            deck = 3,
            statusName = "Требуется уборка"
        )

        coEvery { api.getCabins() } returns CabinResponseDto(
            total = 1,
            page = 1,
            limit = 100,
            data = listOf(cabin)
        )

        val result = repository.getCabinForCleaning().first()

        assertEquals(
            listOf(
                CabinStatus(
                    id = "1",
                    cabinNumber = 305,
                    deck = 3,
                    status = "Требуется уборка"
                )
            ),
            result
        )
    }

    // Тест получения пустого списка кают
    @Test
    fun getCabinForCleaningReturnsEmptyList() = runTest {
        coEvery { api.getCabins() } returns CabinResponseDto(
            total = 0,
            page = 1,
            limit = 100,
            data = emptyList()
        )

        val result = repository.getCabinForCleaning().first()

        assertEquals(emptyList<CabinStatus>(), result)
    }

    // Тест успешного получения активных тревог
    @Test
    fun getActiveAlarmsReturnsData() = runTest {
        val cabin = CabinDto(
            idCabin = 2,
            number = 412,
            deck = 4,
            statusName = "Тревога"
        )

        coEvery { api.getAlarms() } returns listOf(cabin)

        val result = repository.getActiveAlarms().first()

        assertEquals(
            listOf(
                CabinStatus(
                    id = "2",
                    cabinNumber = 412,
                    deck = 4,
                    status = "Тревога"
                )
            ),
            result
        )
    }

    // Тест получения пустого списка активных тревог
    @Test
    fun getActiveAlarmsReturnsEmptyList() = runTest {
        coEvery { api.getAlarms() } returns emptyList()

        val result = repository.getActiveAlarms().first()

        assertEquals(emptyList<CabinStatus>(), result)
    }

    // Тест передачи ошибки при загрузке кают
    @Test(expected = RuntimeException::class)
    fun getCabinForCleaningPropagatesError() = runTest {
        coEvery { api.getCabins() } throws RuntimeException("Ошибка сервера")

        repository.getCabinForCleaning().first()
    }

    // Тест передачи ошибки при загрузке тревог
    @Test(expected = RuntimeException::class)
    fun getActiveAlarmsPropagatesError() = runTest {
        coEvery { api.getAlarms() } throws RuntimeException("Ошибка сервера")

        repository.getActiveAlarms().first()
    }
}