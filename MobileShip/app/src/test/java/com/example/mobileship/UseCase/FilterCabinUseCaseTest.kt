package com.example.mobileship.UseCase

import app.cash.turbine.test
import com.example.mobileship.domain.model.CabinStatus
import com.example.mobileship.domain.repository.CabinRepository
import com.example.mobileship.domain.usecase.FilterCabinUseCase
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

class FilterCabinUseCaseTest {

    private lateinit var cabinRepository: CabinRepository
    private lateinit var useCase: FilterCabinUseCase

    private val testCabins = listOf(
        CabinStatus("1", 101, 1, "CLEANING"),
        CabinStatus("2", 201, 2, "READY"),
        CabinStatus("3", 202, 2, "CLEANING"),
        CabinStatus("4", 301, 3, "READY")
    )

    @Before
    fun setup() {
        cabinRepository = mockk()
        useCase = FilterCabinUseCase(cabinRepository)
    }

    // Проверяем, что при отсутствии выбранной палубы возвращаются все каюты
    @Test
    fun filterCabinsWithNullDeckReturnsAll() = runTest {
        every {
            cabinRepository.getCabinForCleaning()
        } returns flowOf(testCabins)

        useCase(null).test {
            assertEquals(testCabins, awaitItem())
            awaitComplete()
        }
    }

    // Проверяем, что фильтр возвращает только каюты выбранной палубы
    @Test
    fun filterCabinsWithDeckTwoReturnsDeckTwo() = runTest {
        every {
            cabinRepository.getCabinForCleaning()
        } returns flowOf(testCabins)

        useCase(2).test {
            val result = awaitItem()

            assertEquals(2, result.size)
            assertTrue(result.all { it.deck == 2 })
            assertEquals(
                listOf(201, 202),
                result.map { it.cabinNumber }
            )

            awaitComplete()
        }
    }

    // Проверяем фильтрацию кают первой палубы
    @Test
    fun filterCabinsWithDeckOneReturnsDeckOne() = runTest {
        every {
            cabinRepository.getCabinForCleaning()
        } returns flowOf(testCabins)

        useCase(1).test {
            val result = awaitItem()

            assertEquals(1, result.size)
            assertEquals(101, result.first().cabinNumber)

            awaitComplete()
        }
    }

    // Проверяем фильтрацию кают третьей палубы
    @Test
    fun filterCabinsWithDeckThreeReturnsDeckThree() = runTest {
        every {
            cabinRepository.getCabinForCleaning()
        } returns flowOf(testCabins)

        useCase(3).test {
            val result = awaitItem()

            assertEquals(1, result.size)
            assertEquals(301, result.first().cabinNumber)

            awaitComplete()
        }
    }

    // Проверяем, что при отсутствии кают на выбранной палубе возвращается пустой список
    @Test
    fun filterCabinsWithDeckReturnsEmptyList() = runTest {
        every {
            cabinRepository.getCabinForCleaning()
        } returns flowOf(testCabins)

        useCase(5).test {
            assertTrue(awaitItem().isEmpty())
            awaitComplete()
        }
    }

    // Проверяем корректную обработку пустого списка кают
    @Test
    fun filterEmptyCabinListReturnsEmptyList() = runTest {
        every {
            cabinRepository.getCabinForCleaning()
        } returns flowOf(emptyList())

        useCase(null).test {
            assertTrue(awaitItem().isEmpty())
            awaitComplete()
        }
    }

    // Проверяем, что ошибка репозитория передаётся подписчику Flow
    @Test
    fun filterCabinsWhenRepositoryPropagatesException() = runTest {
        val expectedException = IOException("Нет подключения к интернету")

        every {
            cabinRepository.getCabinForCleaning()
        } returns flow {
            throw expectedException
        }

        useCase().test {
            val error = awaitError()

            assertTrue(error is IOException)
            assertEquals(
                "Нет подключения к интернету",
                error.message
            )
        }
    }
}
