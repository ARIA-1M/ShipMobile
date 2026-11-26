package com.example.mobileship.domain.model

/**
 * Универсальная модель результата сетевого запроса.
 * @param T Тип данных, которые возвращает запрос.
 */
sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val error: NetworkError) : NetworkResult<Nothing>()
    data object Loading : NetworkResult<Nothing>()
}