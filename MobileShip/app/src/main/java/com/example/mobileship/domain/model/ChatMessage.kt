package com.example.mobileship.domain.model

/**
 * Доменная модель сообщения истории ИИ-чата.
 * Не зависит от Room и других деталей хранения.
 */
data class ChatMessage(
    val id: Long = 0,
    val message: String,
    val role: String
)
