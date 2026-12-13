package com.example.mobileship.fakes

import com.example.mobileship.domain.model.Schedule
import com.example.mobileship.domain.repository.ScheduleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeScheduleRepository : ScheduleRepository {

    var schedule = emptyList<Schedule>()

    var shouldThrowError = false

    var error: Throwable? = null

    var scheduleFlow: Flow<List<Schedule>>? = null

    override fun getSchedule(): Flow<List<Schedule>> {
        return scheduleFlow ?: flow {
            error?.let { throw it }

            if (shouldThrowError) {
                throw java.io.IOException()
            }

            emit(schedule)
        }
    }
}