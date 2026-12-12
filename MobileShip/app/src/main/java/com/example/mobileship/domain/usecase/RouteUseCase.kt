package com.example.mobileship.domain.usecase

import com.example.mobileship.domain.model.CityNavigate
import com.example.mobileship.domain.repository.CityNavigationRepository
import com.example.mobileship.domain.repository.ScheduleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Use Case для формирования маршрута с актуальными статусами городов.
 * Определяет, какие города уже пройдены, какой является текущим,
 * а какие находятся впереди по маршруту.
 */
class RouteUseCase @Inject constructor(
    private val navigationRepository: CityNavigationRepository,
    private val scheduleRepository: ScheduleRepository
) {

    /**
     * Формирует список точек маршрута с соответствующими статусами.
     *
     * @return Flow со списком городов и их статусами:
     * passed — пройденный город;
     * current — текущий город;
     * upcoming — следующий город.
     *
     * При ошибке загрузки расписания ошибка передаётся дальше,
     * чтобы ViewModel могла показать сообщение пользователю.
     */
    operator fun invoke(): Flow<List<CityNavigate>> {
        return combine(
            navigationRepository.getRoute(),
            scheduleRepository.getSchedule()

        ) { route, schedule ->


            val pierEvent = schedule.find {
                it.location.contains("Причал", ignoreCase = true)
            }

            if (pierEvent == null) {
                route
            } else {

                // Определяем город, соответствующий событию причала
                val currentCityName = route.find { city ->
                    pierEvent.title.contains(city.name, ignoreCase = true)
                }?.name

                if (currentCityName == null) {
                    route
                } else {

                    // Определяем статусы городов относительно текущего
                    var isPassedCurrent = false

                    route.map { city ->
                        val condition = when {
                            city.name == currentCityName -> {
                                isPassedCurrent = true
                                "current"
                            }

                            !isPassedCurrent -> "passed"

                            else -> "upcoming"
                        }

                        city.copy(condition = condition)
                    }
                }
            }
        }
    }
}