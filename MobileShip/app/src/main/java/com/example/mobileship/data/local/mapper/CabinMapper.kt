package com.example.mobileship.data.local.mapper

import com.example.mobileship.data.remote.dto.CabinDto
import com.example.mobileship.domain.model.CabinStatus

/**
 * Маппер для преобразования данных модели каюты
 */
fun CabinDto.toDomain(): CabinStatus {
    return CabinStatus(
        id = idCabin.toString(),
        cabinNumber = number ?: 0,
        deck = number?.toString()?.firstOrNull()?.digitToIntOrNull() ?: 1,
        status = statusName
    )
}