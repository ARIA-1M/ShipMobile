
package com.example.mobileship.presentation.alarms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileship.domain.hardware.AlarmSoundManager
import com.example.mobileship.domain.model.CabinStatus
import com.example.mobileship.domain.repository.CabinRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

/**
 * ViewModel экрана тревог.
 *
 * Отвечает за загрузку активных тревог, отображение состояния загрузки
 * и ошибок, повторную загрузку данных, а также управление звуковым
 * сигналом при появлении новых тревог и их принятии пользователем.
 *
 * @property cabinRepository репозиторий для получения активных тревог.
 * @property alarmSoundManager компонент управления звуковым сигналом тревоги.
 */
@HiltViewModel
class AlarmViewModel @Inject constructor(
    private val cabinRepository: CabinRepository,
    private val alarmSoundManager: AlarmSoundManager
) : ViewModel() {

    private val _cabins = MutableStateFlow<List<CabinStatus>>(emptyList())
    val cabins: StateFlow<List<CabinStatus>> = _cabins.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    private var loadJob: Job? = null
    private val acknowledgedAlarmIds = mutableSetOf<String>()
    private var previousAlarmIds = emptySet<String>()

    init {
        loadAlarms()
    }

    /**
     * Загружает активные тревоги из репозитория.
     *
     * Перед началом новой загрузки отменяет предыдущую задачу.
     * При успешном получении данных обновляет список кают и проверяет,
     * появились ли новые тревоги, для которых необходимо включить звук.
     * При ошибке сохраняет подходящее сообщение для отображения на экране.
     *
     * Метод является внутренним и вызывается при создании ViewModel
     * и при повторной загрузке данных.
     */
    private fun loadAlarms() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            cabinRepository.getActiveAlarms()
                .catch { exception ->
                    if (exception is CancellationException) {
                        throw exception
                    }

                    val message = when (exception) {
                        is SocketTimeoutException ->
                            "Время ожидания ответа истекло. Попробуйте снова."

                        is IOException ->
                            "Нет подключения к интернету. Проверьте соединение и попробуйте снова"

                        is HttpException ->
                            if (exception.code() >= 500) {
                                "Сервер временно недоступен. Попробуйте позже."
                            } else {
                                "Не удалось загрузить тревоги. Попробуйте снова."
                            }

                        else ->
                            "Произошла ошибка при загрузке тревог."
                    }

                    _isLoading.value = false
                    _errorMessage.value = message
                }
                .collect { alarms ->
                    val currentAlarmIds = alarms.map { it.id }.toSet()

                    // Удаляем подтверждения для тревог, которые уже исчезли.
                    acknowledgedAlarmIds.retainAll(currentAlarmIds)

                    // Находим тревоги, которых не было в предыдущем списке.
                    val newAlarmIds = currentAlarmIds - previousAlarmIds

                    // Обновляем состояние экрана.
                    _cabins.value = alarms
                    _isLoading.value = false
                    _errorMessage.value = null

                    // Включаем звук при появлении новых тревог.
                    // При первой загрузке звук включается, если тревоги уже есть.
                    if (
                        newAlarmIds.isNotEmpty() ||
                        (previousAlarmIds.isEmpty() && currentAlarmIds.isNotEmpty())
                    ) {
                        alarmSoundManager.startAlarm()
                    }

                    // Если активных тревог больше нет, выключаем звук.
                    if (currentAlarmIds.isEmpty()) {
                        alarmSoundManager.stopAlarm()
                    }

                    previousAlarmIds = currentAlarmIds
                }
        }
    }

    /**
     * Повторно загружает активные тревоги.
     *
     * Вызывается при нажатии пользователем кнопки «Повторить»
     * после возникновения ошибки загрузки.
     *
     * @return Unit. Запускает новую задачу загрузки, если загрузка
     * в данный момент не выполняется.
     */
    fun retryLoadAlarms() {
        if (!_isLoading.value) {
            loadAlarms()
        }
    }

    /**
     * Подтверждает принятие активных тревог пользователем.
     *
     * Сохраняет идентификаторы текущих тревог как принятые
     * и выключает звуковой сигнал. Список активных тревог
     * при этом не очищается.
     *
     * @return Unit.
     */
    fun acknowledgeAlarms() {
        acknowledgedAlarmIds.addAll(
            _cabins.value.map { it.id }
        )

        alarmSoundManager.stopAlarm()
    }

    /**
     * Освобождает ресурсы при уничтожении ViewModel.
     *
     * Отменяет выполняющуюся загрузку и останавливает звуковой сигнал.
     *
     * @return Unit.
     */
    override fun onCleared() {
        loadJob?.cancel()
        alarmSoundManager.stopAlarm()
        super.onCleared()
    }
}
