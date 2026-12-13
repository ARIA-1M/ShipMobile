package com.example.mobileship.data.repository

import com.example.mobileship.data.local.dao.CityNavigateDao
import com.example.mobileship.data.local.entity.CityNavigateEntity
import com.example.mobileship.domain.model.CityNavigate
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CityNavigationRepositoryImplTest {

    private val dao = mockk<CityNavigateDao>()
    private val repository = CityNavigationRepositoryImpl(dao)

    // Тест получения маршрута из базы данных
    @Test
    fun getRouteReturnsMappedData() = runTest {
        every { dao.getRoute() } returns flowOf(
            listOf(
                CityNavigateEntity("1", "Нижний Новгород", "current"),
                CityNavigateEntity("2", "Кострома", "upcoming")
            )
        )

        val result = repository.getRoute().first()

        assertEquals(
            listOf(
                CityNavigate("1", "Нижний Новгород", "current"),
                CityNavigate("2", "Кострома", "upcoming")
            ),
            result
        )
    }

    // Тест заполнения базы маршрутом при отсутствии данных
    @Test
    fun getRouteInsertsDefaultRouteWhenEmpty() = runTest {
        every { dao.getRoute() } returns flowOf(emptyList())
        coEvery { dao.insertRoute(any()) } returns Unit

        repository.getRoute().first()

        coVerify(exactly = 1) {
            dao.insertRoute(match { route ->
                route.size == 11 &&
                        route.first().name == "Нижний Новгород" &&
                        route.last().name == "Нижний Новгород"
            })
        }
    }

    // Тест отсутствия повторного заполнения непустого маршрута
    @Test
    fun getRouteDoesNotInsertWhenDataExists() = runTest {
        every { dao.getRoute() } returns flowOf(
            listOf(CityNavigateEntity("1", "Кострома", "current"))
        )

        val result = repository.getRoute().first()

        assertEquals(
            listOf(CityNavigate("1", "Кострома", "current")),
            result
        )

        coVerify(exactly = 0) { dao.insertRoute(any()) }
    }

    // Тест обновления состояния навигации
    @Test
    fun updateNavigationStateDoesNotCallDao() = runTest {
        repository.updateNavigationState()

        coVerify(exactly = 0) { dao.insertRoute(any()) }
        coVerify(exactly = 0) { dao.clearRoute() }
    }
}