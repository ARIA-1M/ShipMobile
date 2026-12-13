package com.example.mobileship.data.repository

import com.example.mobileship.data.local.dao.CityInfoDao
import com.example.mobileship.data.local.entity.CityInfoEntity
import com.example.mobileship.domain.model.CityInfo
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CityInfoRepositoryImplTest {

    private val dao = mockk<CityInfoDao>()
    private val repository = CityInfoRepositoryImpl(dao)

    // Тест получения списка городов
    @Test
    fun getCitiesReturnsMappedData() = runTest {
        every { dao.getCities() } returns flowOf(
            listOf(
                CityInfoEntity(
                    idCity = "1",
                    name = "Кострома",
                    population = 256000,
                    yearFoundation = 1152,
                    description = "Описание города",
                    imageUrl = "kostroma"
                )
            )
        )

        val result = repository.getCities().first()

        assertEquals(
            listOf(
                CityInfo(
                    id = "1",
                    name = "Кострома",
                    description = "Описание города",
                    population = 256000,
                    yearFoundation = 1152,
                    imageUrl = "kostroma"
                )
            ),
            result
        )
    }

    // Тест получения пустого списка городов
    @Test
    fun getCitiesReturnsEmptyList() = runTest {
        every { dao.getCities() } returns flowOf(emptyList())
        coEvery { dao.insertCities(any()) } returns Unit

        val result = repository.getCities().first()

        assertEquals(emptyList<CityInfo>(), result)
    }

    // Тест заполнения базы городами при отсутствии данных
    @Test
    fun getCitiesInsertsDefaultCitiesWhenEmpty() = runTest {
        every { dao.getCities() } returns flowOf(emptyList())
        coEvery { dao.insertCities(any()) } returns Unit

        repository.getCities().first()

        coVerify(exactly = 1) {
            dao.insertCities(match { cities ->
                cities.size == 10 &&
                        cities.first().name == "Нижний Новгород" &&
                        cities.last().name == "Павлово"
            })
        }
    }

    // Тест отсутствия повторного заполнения непустой базы
    @Test
    fun getCitiesDoesNotInsertWhenDataExists() = runTest {
        every { dao.getCities() } returns flowOf(
            listOf(
                CityInfoEntity(
                    idCity = "1",
                    name = "Кострома",
                    population = 256000,
                    yearFoundation = 1152,
                    description = "Описание города",
                    imageUrl = "kostroma"
                )
            )
        )

        repository.getCities().first()

        coVerify(exactly = 0) { dao.insertCities(any()) }
    }
}