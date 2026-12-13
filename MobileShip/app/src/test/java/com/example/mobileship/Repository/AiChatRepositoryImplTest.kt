package com.example.mobileship.data.repository

import com.example.mobileship.data.local.dao.AiChatDao
import com.example.mobileship.data.local.entity.AiChatEntity
import com.example.mobileship.domain.model.ChatMessage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AiChatRepositoryImplTest {

    private val dao = mockk<AiChatDao>()
    private val repository = AiChatRepositoryImpl(dao)

    // Тест получения истории чата
    @Test
    fun getChatHistoryReturnsMappedMessages() = runTest {
        every { dao.getChatHistory() } returns flowOf(
            listOf(
                AiChatEntity(
                    idMessage = 1,
                    message = "Привет",
                    role = "user"
                ),
                AiChatEntity(
                    idMessage = 2,
                    message = "Здравствуйте",
                    role = "assistant"
                )
            )
        )

        val result = repository.getChatHistory().first()

        assertEquals(
            listOf(
                ChatMessage(1L, "Привет", "user"),
                ChatMessage(2L, "Здравствуйте", "assistant")
            ),
            result
        )
    }

    // Тест получения пустой истории чата
    @Test
    fun getChatHistoryReturnsEmptyList() = runTest {
        every { dao.getChatHistory() } returns flowOf(emptyList())

        val result = repository.getChatHistory().first()

        assertEquals(emptyList<ChatMessage>(), result)
    }

    // Тест сохранения сообщения в истории
    @Test
    fun insertMessageSavesEntity() = runTest {
        coEvery { dao.insertMessage(any()) } returns Unit

        repository.insertMessage(
            ChatMessage(
                id = 0L,
                message = "Привет",
                role = "user"
            )
        )

        coVerify {
            dao.insertMessage(
                AiChatEntity(
                    message = "Привет",
                    role = "user"
                )
            )
        }
    }

    // Тест очистки истории чата
    @Test
    fun clearChatCallsDao() = runTest {
        coEvery { dao.clearChat() } returns Unit

        repository.clearChat()

        coVerify(exactly = 1) { dao.clearChat() }
    }
}