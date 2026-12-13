
package com.example.mobileship.UseCase

import com.example.mobileship.domain.model.AiResponse
import com.example.mobileship.domain.model.DomainResult
import com.example.mobileship.domain.repository.AiRepository
import com.example.mobileship.domain.usecase.AskAiUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AskAiUseCaseTest {

    private lateinit var aiRepository: AiRepository
    private lateinit var useCase: AskAiUseCase

    @Before
    fun setup() {
        aiRepository = mockk()
        useCase = AskAiUseCase(aiRepository)
    }

    // Проверяем, что пустой вопрос возвращает ошибку без обращения к репозиторию
    @Test
    fun askAiWithEmptyQuestionReturnsError() = runTest {
        val result = useCase("", "Ярославль", "")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "Вопрос не может быть пустым",
            (result as DomainResult.Error).message
        )

        coVerify(exactly = 0) {
            aiRepository.askAssistant(any(), any(), any())
        }
    }

    // Проверяем, что вопрос из пробелов также считается пустым
    @Test
    fun askAiWithBlankQuestionReturnsError() = runTest {
        val result = useCase("   ", "Ярославль", "")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            "Вопрос не может быть пустым",
            (result as DomainResult.Error).message
        )

        coVerify(exactly = 0) {
            aiRepository.askAssistant(any(), any(), any())
        }
    }

    // Проверяем успешную отправку вопроса с городом и расписанием
    @Test
    fun askAiReturnsSuccess() = runTest {
        val expectedResponse = AiResponse("assistant", "Привет!")
        val question = "Как дела?"
        val city = "Ярославль"
        val schedule = "10:00-12:00: Экскурсия"

        coEvery {
            aiRepository.askAssistant(question, city, schedule)
        } returns DomainResult.Success(expectedResponse)

        val result = useCase(question, city, schedule)

        assertTrue(result is DomainResult.Success)
        assertEquals(
            expectedResponse,
            (result as DomainResult.Success).data
        )

        coVerify(exactly = 1) {
            aiRepository.askAssistant(question, city, schedule)
        }
    }

    // Проверяем, что пустое расписание передается репозиторию без изменений
    @Test
    fun askAiWithSchedulePassesScheduleRepository() = runTest {
        val response = AiResponse("assistant", "Расписание отсутствует")

        coEvery {
            aiRepository.askAssistant("Что сегодня?", "Кострома", "")
        } returns DomainResult.Success(response)

        val result = useCase("Что сегодня?", "Кострома", "")

        assertTrue(result is DomainResult.Success)

        coVerify(exactly = 1) {
            aiRepository.askAssistant("Что сегодня?", "Кострома", "")
        }
    }

    // Проверяем, что ошибка репозитория возвращается вызывающему коду
    @Test
    fun askAiWhenRepositoryReturnsError() = runTest {
        val expectedMessage = "Сервис ИИ временно недоступен"

        coEvery {
            aiRepository.askAssistant(any(), any(), any())
        } returns DomainResult.Error(expectedMessage)

        val result = useCase("Помоги", "Ярославль", "10:00 Экскурсия")

        assertTrue(result is DomainResult.Error)
        assertEquals(
            expectedMessage,
            (result as DomainResult.Error).message
        )
    }
}
