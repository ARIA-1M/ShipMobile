package com.example.mobileship.domain.repository

import com.example.mobileship.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow

/**
 * Интерфейс репозитория для работы с историей ИИ-чата.
 *
 * Domain определяет операции, но не знает,
 * где и каким способом хранятся сообщения.
 */
interface AiChatRepository {

    /**
     * Получает историю сообщений.
     */
    fun getChatHistory(): Flow<List<ChatMessage>>

    /**
     * Сохраняет сообщение в истории.
     */
    suspend fun insertMessage(message: ChatMessage)

    /**
     * Удаляет всю историю сообщений.
     */
    suspend fun clearChat()
}
