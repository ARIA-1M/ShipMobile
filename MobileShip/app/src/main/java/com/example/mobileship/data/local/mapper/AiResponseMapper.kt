package com.example.mobileship.data.local.mapper

import com.example.mobileship.data.remote.dto.AiResponseDto
import com.example.mobileship.domain.model.AiResponse

/**
 * Маппер для преобразования данных модели ИИ
 */
fun AiResponseDto.toDomain(): AiResponse {
    return AiResponse(role, content)
}