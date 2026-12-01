
package com.example.mobileship.presentation.statuscabins

import com.example.mobileship.domain.model.CabinStatus

/**
 * Состояние экрана статусов кают.
 *
 * @property cabins Список кают.
 * @property selectedDeck Выбранная палуба.
 * @property isLoading Флаг загрузки данных.
 * @property error Сообщение о сетевой ошибке.
 */
data class StatusCabinUiState(
    val cabins: List<CabinStatus> = emptyList(),
    val selectedDeck: Int? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)
