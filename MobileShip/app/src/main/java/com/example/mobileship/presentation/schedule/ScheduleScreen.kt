package com.example.mobileship.presentation.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.mobileship.domain.model.Schedule
import com.example.mobileship.presentation.components.AppBackground
import com.example.mobileship.presentation.components.AppCard
import com.example.mobileship.presentation.components.AppHeader

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    /**
     * Получаем текущие размеры экрана.
     * При повороте устройства Configuration обновляется.
     */
    val configuration = LocalConfiguration.current

    val isTablet = configuration.screenWidthDp >= 600

    val isLandscape =
        configuration.screenWidthDp > configuration.screenHeightDp

    /**
     * Увеличенная разметка для планшета
     * и горизонтальной ориентации.
     */
    val isLargeLayout = isTablet || isLandscape

    /**
     * Размеры элементов для телефона и большого экрана.
     */
    val horizontalPadding = if (isLargeLayout) 32.dp else 14.dp
    val eventSpacing = if (isLargeLayout) 14.dp else 9.dp

    val shipTitleSize = if (isLargeLayout) 23.sp else 16.sp
    val shipWelcomeSize = if (isLargeLayout) 14.sp else 9.sp
    val shipDetailsSize = if (isLargeLayout) 14.sp else 9.sp

    AppBackground {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            /**
             * Верхняя панель расписания.
             */
            AppHeader(
                title = "Расписание"
            )

            /**
             * Ограничиваем ширину содержимого на планшете,
             * чтобы карточки не растягивались слишком сильно.
             */
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = horizontalPadding)
                        .then(
                            if (isTablet) {
                                Modifier
                            } else {
                                Modifier
                            }
                        ),
                    verticalArrangement = Arrangement.spacedBy(eventSpacing)
                ) {

                    /**
                     * Карточка теплохода.
                     */
                    item {
                        AppCard(
                            modifier = Modifier
                                .padding(
                                    top = if (isLargeLayout) 20.dp else 12.dp,
                                    bottom = 5.dp
                                )
                                .border(
                                    width = if (isLargeLayout) 2.dp else 1.5.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(
                                        if (isLargeLayout) 30.dp else 24.dp
                                    )
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = if (isLargeLayout) 24.dp else 0.dp,
                                        vertical = if (isLargeLayout) 12.dp else 0.dp
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "ЗОЛОТОЕ КОЛЬЦО",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = shipTitleSize,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(
                                    modifier = Modifier.height(
                                        if (isLargeLayout) 8.dp else 3.dp
                                    )
                                )

                                Text(
                                    text = "Команда т/х «Золотое кольцо» приветствует Вас!",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = shipWelcomeSize,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(
                                    modifier = Modifier.height(
                                        if (isLargeLayout) 18.dp else 12.dp
                                    )
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Капитан: Гогин А. А.",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = shipDetailsSize
                                    )

                                    Text(
                                        text = "Директор круиза: Кривин Н. В.",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = shipDetailsSize,
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                    }

                    /**
                     * Индикатор первоначальной загрузки.
                     */
                    if (uiState.isLoading && uiState.events.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(
                                        if (isLargeLayout) 350.dp else 250.dp
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(
                                        if (isLargeLayout) 52.dp else 40.dp
                                    )
                                )
                            }
                        }
                    }

                    /**
                     * Ошибка загрузки.
                     * Если мероприятия уже загружены, сохраняем их
                     * и показываем сообщение отдельно.
                     */
                    if (uiState.error != null) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        if (isLargeLayout) 32.dp else 24.dp
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = uiState.error ?: "Ошибка загрузки",
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center,
                                    fontSize = if (isLargeLayout) 18.sp else 14.sp
                                )

                                TextButton(
                                    onClick = {
                                        viewModel.loadSchedule()
                                    }
                                ) {
                                    Text(
                                        text = "Повторить",
                                        fontSize = if (isLargeLayout) 17.sp else 14.sp
                                    )
                                }
                            }
                        }
                    }

                    /**
                     * Пустое расписание.
                     */
                    if (
                        !uiState.isLoading &&
                        uiState.error == null &&
                        uiState.events.isEmpty()
                    ) {
                        item {
                            Text(
                                text = "Мероприятий пока нет",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                                fontSize = if (isLargeLayout) 18.sp else 14.sp
                            )
                        }
                    }

                    /**
                     * Список мероприятий.
                     */
                    items(
                        items = uiState.events,
                        key = { it.id }
                    ) { event ->
                        ScheduleEventItem(
                            event = event,
                            isLargeLayout = isLargeLayout
                        )
                    }

                    item {
                        Spacer(
                            modifier = Modifier.height(
                                if (isLargeLayout) 24.dp else 12.dp
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Карточка отдельного мероприятия.
 *
 * На планшете и в горизонтальной ориентации
 * увеличиваются время, заголовок, описание и отступы.
 */
@Composable
private fun ScheduleEventItem(
    event: Schedule,
    isLargeLayout: Boolean
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface
    val secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant

    val timeWidth = if (isLargeLayout) 76.dp else 48.dp
    val timeFontSize = if (isLargeLayout) 18.sp else 13.sp
    val titleFontSize = if (isLargeLayout) 19.sp else 13.sp
    val locationFontSize = if (isLargeLayout) 16.sp else 11.sp
    val intervalFontSize = if (isLargeLayout) 15.sp else 10.sp

    val cardPaddingHorizontal = if (isLargeLayout) 20.dp else 12.dp
    val cardPaddingVertical = if (isLargeLayout) 16.dp else 10.dp

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {

        /**
         * Время начала мероприятия.
         */
        Text(
            text = event.startTime.take(5),
            modifier = Modifier
                .width(timeWidth)
                .padding(top = if (isLargeLayout) 18.dp else 12.dp),
            color = primaryColor,
            fontSize = timeFontSize,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.width(
                if (isLargeLayout) 12.dp else 7.dp
            )
        )

        /**
         * Карточка мероприятия.
         */
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(
                    if (isLargeLayout) 20.dp else 14.dp
                ))
                .background(MaterialTheme.colorScheme.surface)
                .then(
                    if (event.isNow) {
                        Modifier.border(
                            width = if (isLargeLayout) 2.dp else 1.5.dp,
                            color = primaryColor,
                            shape = RoundedCornerShape(
                                if (isLargeLayout) 20.dp else 14.dp
                            )
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(
                    horizontal = cardPaddingHorizontal,
                    vertical = cardPaddingVertical
                )
        ) {

            /**
             * Метка текущего мероприятия.
             */
            if (event.isNow) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(
                                if (isLargeLayout) 12.dp else 9.dp
                            )
                            .clip(CircleShape)
                            .background(primaryColor)
                    )

                    Spacer(
                        modifier = Modifier.width(6.dp)
                    )

                    Row(
                        modifier = Modifier
                            .background(
                                color = primaryColor,
                                shape = RoundedCornerShape(50)
                            )
                            .padding(
                                horizontal = if (isLargeLayout) 16.dp else 12.dp,
                                vertical = if (isLargeLayout) 7.dp else 4.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(
                                    if (isLargeLayout) 11.dp else 9.dp
                                )
                                .background(
                                    color = Color.White,
                                    shape = CircleShape
                                )
                        )

                        Text(
                            text = "Идёт сейчас",
                            color = Color.White,
                            fontSize = if (isLargeLayout) 14.sp else 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(
                        if (isLargeLayout) 10.dp else 5.dp
                    )
                )
            }

            /**
             * Название мероприятия.
             */
            Text(
                text = event.title,
                color = textColor,
                fontSize = titleFontSize,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(
                    if (isLargeLayout) 7.dp else 4.dp
                )
            )

            /**
             * Место проведения.
             */
            Text(
                text = event.location,
                color = secondaryColor,
                fontSize = locationFontSize
            )

            Spacer(
                modifier = Modifier.height(
                    if (isLargeLayout) 7.dp else 4.dp
                )
            )

            /**
             * Время проведения мероприятия.
             */
            Text(
                text = "${event.startTime.take(5)} – ${event.endTime.take(5)}",
                color = secondaryColor,
                fontSize = intervalFontSize
            )
        }
    }
}
