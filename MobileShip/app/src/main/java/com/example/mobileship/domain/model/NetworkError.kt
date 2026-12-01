package com.example.mobileship.domain.model

/**
 * Модель ошибок, которые могут возникнуть
 * при выполнении сетевых запросов.
 */
sealed class NetworkError {
    data object NoInternet : NetworkError()
    data object ServerError : NetworkError()
    data object Timeout : NetworkError()
    data class Unknown(val message: String) : NetworkError()
}