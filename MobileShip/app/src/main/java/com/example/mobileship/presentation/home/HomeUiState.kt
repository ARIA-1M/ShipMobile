package com.example.mobileship.presentation.home

import com.example.mobileship.domain.model.CityNavigate

/**
 * Состояние главного экрана.
 * Содержит данные о каюте пользователя, маршруте круиза,
 * состоянии загрузки и возможной сетевой ошибке.
 */
data class HomeUiState(
    val cabinNumber: Int = 0,
    val userRole: String = "пассажир",
    val route: List<CityNavigate> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)