package com.example.mobileship.data.local.airesponse

import com.example.mobileship.data.local.dao.AiChatDao
import com.example.mobileship.data.local.entity.AiChatEntity
import com.example.mobileship.domain.model.ChatMessage
import com.example.mobileship.domain.repository.AiChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Реализация репозитория истории ИИ-чата.
 *
 * Здесь находится взаимодействие с Room
 * и преобразование Entity в Domain-модель.
 */
class AiChatRepositoryImpl @Inject constructor(
    private val aiChatDao: AiChatDao
) : AiChatRepository {

    override fun getChatHistory(): Flow<List<ChatMessage>> {
        return aiChatDao.getChatHistory().map { entities ->
            entities.map { entity ->
                ChatMessage(
                    id = entity.idMessage.toLong(),
                    message = entity.message,
                    role = entity.role
                )
            }
        }
    }

    override suspend fun insertMessage(message: ChatMessage) {
        aiChatDao.insertMessage(
            AiChatEntity(
                message = message.message,
                role = message.role
            )
        )
    }

    override suspend fun clearChat() {
        aiChatDao.clearChat()
    }
}
