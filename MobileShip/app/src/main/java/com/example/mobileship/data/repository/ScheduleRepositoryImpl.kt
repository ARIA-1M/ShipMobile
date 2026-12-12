package com.example.mobileship.data.repository

import android.util.Log
import com.example.mobileship.data.local.mapper.toDomain
import com.example.mobileship.data.remote.ShipApi
import com.example.mobileship.domain.model.Schedule
import com.example.mobileship.domain.repository.ScheduleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Реализация репозитория расписания.
 * Получает данные с сервера и передаёт сетевые ошибки подписчику Flow.
 */
class ScheduleRepositoryImpl @Inject constructor(
    private val api: ShipApi
) : ScheduleRepository {

    /**
     * Загружает расписание с сервера.
     * Ошибки Retrofit/OkHttp не заменяются пустым списком:
     * их обрабатывает catch во ViewModel.
     */
    override fun getSchedule(): Flow<List<Schedule>> = flow {
        Log.d("ScheduleAPI", "Начинаем загрузку расписания")
        val response = api.getSchedule()
        Log.d("ScheduleAPI", "Успешный ответ. Получено событий: ${response.size}")
        emit(response.map { it.toDomain() })
    }
}