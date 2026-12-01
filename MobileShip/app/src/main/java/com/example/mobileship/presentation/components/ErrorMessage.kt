package com.example.mobileship.presentation.components

import com.example.mobileship.domain.model.NetworkError

/**
 * Преобразует тип сетевой ошибки в понятное пользователю сообщение.
 * @return Текст сообщения об ошибке.
 */
fun NetworkError.toUserMessage(): String {
    return when (this) {

        // Сообщение при отсутствии интернета
        NetworkError.NoInternet ->
            "Нет подключения к интернету. Проверьте сеть и попробуйте снова."

        // Сообщение при ошибке сервера
        NetworkError.ServerError ->
            "Сервер временно недоступен. Попробуйте позже."

        // Сообщение при превышении времени ожидания
        NetworkError.Timeout ->
            "Сервер долго не отвечает. Попробуйте ещё раз."

        // Сообщение для остальных ошибок
        is NetworkError.Unknown -> message
    }
}