package com.example.mobileship.fakes.repository

import com.example.mobileship.domain.model.CabinStatus
import com.example.mobileship.domain.repository.CabinRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeCabinRepository : CabinRepository {

    var cabinsForCleaning = emptyList<CabinStatus>()
    var activeAlarms = emptyList<CabinStatus>()

    // Общая ошибка для обоих потоков
    var error: Throwable? = null

    override fun getCabinForCleaning(): Flow<List<CabinStatus>> = flow {
        error?.let { throw it }
        emit(cabinsForCleaning)
    }

    override fun getActiveAlarms(): Flow<List<CabinStatus>> = flow {
        error?.let { throw it }
        emit(activeAlarms)
    }
}