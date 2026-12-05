package com.example.mobileship.presentation.statuscabins

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileship.domain.repository.CabinRepository
import com.example.mobileship.domain.usecase.FilterCabinUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import java.io.IOException
import javax.inject.Inject
import retrofit2.HttpException

/**
 * ViewModel экрана статусов кают.
 *
 * Получает каюты, требующие уборки, и активные сигналы тревоги.
 * Использует FilterCabinUseCase для фильтрации кают по палубе.
 * Обрабатывает состояния загрузки, ошибки и повторную загрузку данных.
 */
@HiltViewModel
class StatusCabinViewModel @Inject constructor(
    private val filterCabinUseCase: FilterCabinUseCase,
    private val cabinRepository: CabinRepository
) : ViewModel() {

    private val selectedDeck = MutableStateFlow<Int?>(null)

    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<StatusCabinUiState> =
        combine(selectedDeck, retryTrigger) { deck, _ -> deck }
            .flatMapLatest { deck ->
                combine(
                    filterCabinUseCase(deck),
                    cabinRepository.getActiveAlarms()
                ) { cabins, alarms ->

                    val cleaningCabins = cabins.filterNot {
                        isSos(it.status)
                    }

                    val result = (cleaningCabins + alarms)
                        .distinctBy { it.id }
                        .sortedBy { it.cabinNumber }

                    StatusCabinUiState(
                        cabins = result,
                        selectedDeck = deck,
                        isLoading = false,
                        error = null
                    )
                }
                    .onStart {
                        emit(
                            StatusCabinUiState(
                                cabins = uiState.value.cabins,
                                selectedDeck = deck,
                                isLoading = true
                            )
                        )
                    }
                    .catch { exception ->
                        if (exception is CancellationException) {
                            throw exception
                        }

                        emit(
                            StatusCabinUiState(
                                cabins = uiState.value.cabins,
                                selectedDeck = deck,
                                isLoading = false,
                                error = getNetworkErrorMessage(exception)
                            )
                        )
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = StatusCabinUiState()
            )

    /**
     * Выбирает палубу для фильтрации кают.
     *
     * @param deck Номер палубы или null для отображения всех палуб.
     */
    fun selectDeck(deck: Int?) {
        selectedDeck.value = deck
    }

    /**
     * Повторно запускает загрузку данных.
     */
    fun retryLoadData() {
        retryTrigger.value++
    }

    /**
     * Преобразует сетевые исключения в понятные сообщения.
     *
     * @param exception Возникшее исключение.
     * @return Сообщение об ошибке.
     */
    private fun getNetworkErrorMessage(exception: Throwable): String {
        return when (exception) {
            is IOException ->
                "Нет подключения к интернету. Проверьте соединение."

            is HttpException -> {
                when (exception.code()) {
                    in 500..599 ->
                        "Сервер временно недоступен. Попробуйте позже."

                    401, 403 ->
                        "Недостаточно прав для получения данных."

                    else ->
                        "Не удалось загрузить данные. Попробуйте ещё раз."
                }
            }

            else ->
                "Произошла ошибка. Попробуйте повторить загрузку."
        }
    }

    /**
     * Проверяет, является ли статус сигналом SOS.
     *
     * @param status Статус каюты.
     * @return true, если статус содержит сигнал SOS или тревогу.
     */
    private fun isSos(status: String): Boolean {
        val value = status.trim().lowercase()
        return value.contains("sos") || value.contains("тревог")
    }
}