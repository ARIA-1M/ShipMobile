package com.example.mobileship.fakes

import com.example.mobileship.domain.model.CityInfo
import com.example.mobileship.domain.model.DomainResult
import com.example.mobileship.domain.repository.CityInfoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeCityInfoRepository : CityInfoRepository {

    var cities = emptyList<CityInfo>()

    var error: Throwable? = null

    // Позволяет приостанавливать загрузку в тестах
    var citiesFlow: Flow<List<CityInfo>>? = null

    override fun getCities(): Flow<List<CityInfo>> {
        return citiesFlow ?: flow {
            error?.let { throw it }
            emit(cities)
        }
    }

    override suspend fun getDetailsCities(cityId: String): DomainResult<CityInfo> {
        val city = cities.find { it.id == cityId }

        return if (city != null) {
            DomainResult.Success(city)
        } else {
            DomainResult.Error("Город не найден")
        }
    }
}