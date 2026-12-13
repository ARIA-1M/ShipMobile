package com.example.mobileship.data.repository

import com.example.mobileship.data.remote.ShipApi
import com.example.mobileship.data.remote.dto.AiRequestDto
import com.example.mobileship.data.remote.dto.AiResponseDto
import com.example.mobileship.domain.model.AiResponse
import com.example.mobileship.domain.model.DomainResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class AiRepositoryImplTest {

    private val api = mockk<ShipApi>()
    private val repository = AiRepositoryImpl(api)

    // Тест успешного получения ответа ИИ
    @Test
    fun askAssistantReturnsSuccess() = runTest {
        coEvery { api.askAi(any()) } returns AiResponseDto(
            role = "assistant",
            content = "Здравствуйте!"
        )

        val result = repository.askAssistant(
            prompt = "Привет",
            city = "Кострома",
            schedule = "08:00-09:00: Завтрак"
        )

        assertEquals(
            DomainResult.Success(
                AiResponse(
                    role = "assistant",
                    content = "Здравствуйте!"
                )
            ),
            result
        )
    }

    // Тест передачи контекста города и расписания в запросе
    @Test
    fun askAssistantSendsCorrectRequest() = runTest {
        val requestSlot = slot<AiRequestDto>()

        coEvery { api.askAi(capture(requestSlot)) } returns AiResponseDto(
            role = "assistant",
            content = "Ответ"
        )

        repository.askAssistant(
            prompt = "Что посмотреть?",
            city = "Ярославль",
            schedule = "10:00-11:00: Экскурсия"
        )

        assertEquals("user", requestSlot.captured.messages.first().role)
        assertEquals("Что посмотреть?", requestSlot.captured.messages.first().content)
        assertEquals("Ярославль", requestSlot.captured.context.city)
        assertEquals("10:00-11:00: Экскурсия", requestSlot.captured.context.schedule)

        coVerify(exactly = 1) { api.askAi(any()) }
    }

    // Тест обработки отсутствия подключения к интернету
    @Test
    fun askAssistantReturnsNetworkError() = runTest {
        coEvery { api.askAi(any()) } throws IOException()

        val result = repository.askAssistant(
            prompt = "Привет",
            city = "Москва",
            schedule = ""
        )

        assertEquals(
            DomainResult.Error("Нет подключения к интернету."),
            result
        )
    }

    // Тест обработки ошибки сервера
    @Test
    fun askAssistantReturnsServerError() = runTest {
        val response = mockk<retrofit2.Response<Any>>()

        every { response.code() } returns 500
        every { response.message() } returns "Internal Server Error"

        val exception = retrofit2.HttpException(response)

        coEvery { api.askAi(any()) } throws exception

        val result = repository.askAssistant(
            prompt = "Привет",
            city = "Москва",
            schedule = ""
        )

        assertEquals(
            DomainResult.Error("Ошибка на сервере (500)"),
            result
        )
    }
}