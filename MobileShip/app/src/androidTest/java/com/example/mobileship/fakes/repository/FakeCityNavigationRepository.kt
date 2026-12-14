package com.example.mobileship.fakes.repository

import com.example.mobileship.domain.model.CityNavigate
import com.example.mobileship.domain.repository.CityNavigationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeCityNavigationRepository : CityNavigationRepository {

    var route = emptyList<CityNavigate>()
    var error: Throwable? = null

    override fun getRoute(): Flow<List<CityNavigate>> = flow {
        error?.let { throw it }
        emit(route)
    }

    override suspend fun updateNavigationState() = Unit
}