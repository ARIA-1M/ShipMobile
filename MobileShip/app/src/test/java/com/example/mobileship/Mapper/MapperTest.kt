package com.example.mobileship.Mapper

import com.example.mobileship.data.remote.dto.AiResponseDto
import com.example.mobileship.data.remote.dto.CabinDto
import com.example.mobileship.data.remote.dto.ScheduleDto
import com.example.mobileship.data.local.mapper.toDomain as scheduleToDomain
import com.example.mobileship.data.local.mapper.toDomain as cabinToDomain
import com.example.mobileship.data.local.mapper.toDomain as aiToDomain

import org.junit.Assert.assertEquals
import org.junit.Test

class MapperTest {

    // Проверка преобразования DTO расписания в Domain-модель
    @Test
    fun scheduleDtoMapsCorrectly() {
        val dto = ScheduleDto(
            idSchedule = 1,
            title = "Обед",
            date = "2026-11-15",
            startTime = "12:00:00",
            endTime = "13:00:00",
            location = "Ресторан «Столица»"
        )

        val domain = dto.scheduleToDomain()

        assertEquals("1", domain.id)
        assertEquals("Обед", domain.title)
        assertEquals("12:00:00", domain.startTime)
        assertEquals("13:00:00", domain.endTime)
        assertEquals("Ресторан «Столица»", domain.location)
        assertEquals(false, domain.isNow)
    }

    // Проверка преобразования расписания с пустыми строковыми значениями
    @Test
    fun scheduleDtoMapsEmptyValues() {
        val dto = ScheduleDto(
            idSchedule = 0,
            title = "",
            date = "",
            startTime = "",
            endTime = "",
            location = ""
        )

        val domain = dto.scheduleToDomain()

        assertEquals("0", domain.id)
        assertEquals("", domain.title)
        assertEquals("", domain.startTime)
        assertEquals("", domain.endTime)
        assertEquals("", domain.location)
        assertEquals(false, domain.isNow)
    }

    // Проверка преобразования расписания с длинным названием
    @Test
    fun scheduleDtoMapsLongTitle() {
        val title = "Мероприятие ".repeat(100)

        val dto = ScheduleDto(
            idSchedule = 999,
            title = title,
            date = "2026-12-31",
            startTime = "23:00:00",
            endTime = "23:59:59",
            location = "Главный ресторан"
        )

        val domain = dto.scheduleToDomain()

        assertEquals("999", domain.id)
        assertEquals(title, domain.title)
        assertEquals("23:00:00", domain.startTime)
        assertEquals("23:59:59", domain.endTime)
    }

    // Проверка преобразования DTO каюты и определения палубы по номеру
    @Test
    fun cabinDtoMapsAndCalculatesDeck() {
        val dto = CabinDto(
            idCabin = 101,
            number = 301,
            deck = 9,
            statusName = "CLEANING"
        )

        val domain = dto.cabinToDomain()

        assertEquals("101", domain.id)
        assertEquals(301, domain.cabinNumber)
        assertEquals(3, domain.deck)
        assertEquals("CLEANING", domain.status)
    }

    // Проверка определения первой палубы по номеру каюты
    @Test
    fun cabinDtoCalculatesFirstDeck() {
        val dto = CabinDto(
            idCabin = 1,
            number = 101,
            deck = 5,
            statusName = "FREE"
        )

        val domain = dto.cabinToDomain()

        assertEquals("1", domain.id)
        assertEquals(101, domain.cabinNumber)
        assertEquals(1, domain.deck)
        assertEquals("FREE", domain.status)
    }

    // Проверка обработки нулевого номера каюты
    @Test
    fun cabinDtoCalculatesZeroDeck() {
        val dto = CabinDto(
            idCabin = 0,
            number = 0,
            deck = 1,
            statusName = ""
        )

        val domain = dto.cabinToDomain()

        assertEquals("0", domain.id)
        assertEquals(0, domain.cabinNumber)
        assertEquals(0, domain.deck)
        assertEquals("", domain.status)
    }

    // Проверка преобразования DTO ответа ИИ
    @Test
    fun aiResponseDtoMapsCorrectly() {
        val dto = AiResponseDto(
            role = "assistant",
            content = "Привет! Я ваш ИИ-консьерж."
        )

        val domain = dto.aiToDomain()

        assertEquals("assistant", domain.role)
        assertEquals("Привет! Я ваш ИИ-консьерж.", domain.content)
    }

    // Проверка преобразования ответа ИИ с пустыми значениями
    @Test
    fun aiResponseDtoMapsEmptyValues() {
        val dto = AiResponseDto(
            role = "",
            content = ""
        )

        val domain = dto.aiToDomain()

        assertEquals("", domain.role)
        assertEquals("", domain.content)
    }

    // Проверка преобразования длинного ответа ИИ
    @Test
    fun aiResponseDtoMapsLongContent() {
        val content = "Ответ ИИ. ".repeat(500)

        val dto = AiResponseDto(
            role = "assistant",
            content = content
        )

        val domain = dto.aiToDomain()

        assertEquals("assistant", domain.role)
        assertEquals(content, domain.content)
    }
}