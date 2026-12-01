package com.example.mobileship.data.di

import com.example.mobileship.domain.model.NetworkError
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Класс для обработки сетевых исключений.
 * Преобразует технические ошибки в понятные типы NetworkError.
 */
class NetworkErrorHandler {

    /**
     * Определяет тип ошибки по возникшему исключению.
     * @param exception Исключение, возникшее при сетевом запросе.
     * @return Соответствующий тип сетевой ошибки.
     */
    fun handle(exception: Exception): NetworkError {
        return when (exception) {
            is UnknownHostException -> NetworkError.NoInternet
            is SocketTimeoutException -> NetworkError.Timeout
            is IOException -> NetworkError.NoInternet

            is HttpException -> {
                if (exception.code() in 500..599) {
                    NetworkError.ServerError
                } else {
                    NetworkError.Unknown("Ошибка запроса")
                }
            }

            else -> NetworkError.Unknown(
                "Произошла неизвестная ошибка"
            )
        }
    }
}