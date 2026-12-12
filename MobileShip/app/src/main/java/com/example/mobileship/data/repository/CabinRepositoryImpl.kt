package com.example.mobileship.data.repository

import android.util.Log
import com.example.mobileship.data.local.mapper.toDomain
import com.example.mobileship.data.remote.ShipApi
import com.example.mobileship.domain.model.CabinStatus
import com.example.mobileship.domain.repository.CabinRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Реализация репозитория статусов кают.
 * Сетевые ошибки передаются подписчику Flow для отображения в UI.
 */
class CabinRepositoryImpl @Inject constructor(
    private val api: ShipApi
) : CabinRepository {

    /** Загружает каюты, требующие уборки, не скрывая сетевые ошибки. */
    override fun getCabinForCleaning(): Flow<List<CabinStatus>> = flow {
        val response = api.getCabins()
        emit(response.data.map { it.toDomain() })
    }

    /** Загружает активные тревоги, не подменяя ошибку пустым списком. */
    override fun getActiveAlarms(): Flow<List<CabinStatus>> = flow {
        Log.d("CABIN_API", "Отправляем запрос: GET api/cabin/alarms")
        val response = api.getAlarms()
        Log.d("CABIN_API", "Успешный ответ: $response")
        emit(response.map { it.toDomain() })
    }
}