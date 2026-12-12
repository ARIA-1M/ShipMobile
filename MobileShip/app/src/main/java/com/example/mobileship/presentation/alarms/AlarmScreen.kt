
package com.example.mobileship.presentation.alarm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.mobileship.domain.model.CabinStatus
import com.example.mobileship.presentation.alarms.AlarmViewModel
import com.example.mobileship.presentation.components.AppBackground
import com.example.mobileship.presentation.components.AppHeader

/**
 * Основной экран тревог.
 *
 * Отображает список кают с активными тревогами,
 * состояние загрузки и ошибки получения данных.
 */
@Composable
fun AlarmScreen(
    onBackClick: () -> Unit,
    viewModel: AlarmViewModel = hiltViewModel()
) {
    val cabins by viewModel.cabins.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val colors = MaterialTheme.colorScheme

    // Определяем, используется ли планшет.
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    AppBackground {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Заголовок экрана и кнопка возврата.
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                AppHeader(title = "Тревога")

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp)
                        .size(if (isTablet) 56.dp else 48.dp)
                        .clickable(
                            onClickLabel = "Вернуться назад"
                        ) {
                            onBackClick()
                        }
                        .semantics {
                            contentDescription = "Вернуться назад"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "<",
                        fontSize = if (isTablet) 34.sp else 28.sp,
                        color = colors.onSurface
                    )
                }
            }

            AlarmContent(
                cabins = cabins,
                isLoading = isLoading,
                isTablet = isTablet,
                errorMessage = errorMessage,
                onRetryClick = viewModel::retryLoadAlarms,
                onAcknowledgeClick = viewModel::acknowledgeAlarms
            )
        }
    }
}

/**
 * Содержимое экрана тревог.
 */
@Composable
private fun AlarmContent(
    cabins: List<CabinStatus>,
    isLoading: Boolean,
    isTablet: Boolean,
    errorMessage: String?,
    onRetryClick: () -> Unit,
    onAcknowledgeClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = if (isTablet) 24.dp else 14.dp,
                vertical = 8.dp
            )
    ) {
        Text(
            text = "Тревога",
            fontSize = if (isTablet) 30.sp else 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(if (isTablet) 24.dp else 18.dp))

        when {
            // Отображение загрузки.
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Отображение ошибки загрузки и кнопки повтора.
            errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            fontSize = if (isTablet) 22.sp else 16.sp,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )

                        Button(
                            onClick = onRetryClick,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Повторить",
                                fontSize = if (isTablet) 20.sp else 16.sp
                            )
                        }
                    }
                }
            }

            // Если активных тревог нет.
            cabins.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Активных тревог нет",
                            fontSize = if (isTablet) 26.sp else 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "На данный момент всё спокойно",
                            fontSize = if (isTablet) 20.sp else 14.sp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Если есть активные тревоги.
            else -> {
                AlarmCabinGrid(
                    cabins = cabins,
                    isTablet = isTablet,
                    modifier = Modifier.weight(1f)
                )

                Spacer(
                    modifier = Modifier.height(if (isTablet) 24.dp else 16.dp)
                )

                Button(
                    onClick = onAcknowledgeClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isTablet) 66.dp else 54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB52C27)
                    )
                ) {
                    Text(
                        text = "Принять сигнал",
                        fontSize = if (isTablet) 21.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

/**
 * Адаптивная сетка кают с тревогами.
 */
@Composable
private fun AlarmCabinGrid(
    cabins: List<CabinStatus>,
    isTablet: Boolean,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        // Количество колонок зависит от ширины экрана.
        val columnsCount = when {
            maxWidth >= 1000.dp -> 5
            maxWidth >= 600.dp -> 4
            else -> 3
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columnsCount),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(
                if (isTablet) 16.dp else 10.dp
            ),
            verticalArrangement = Arrangement.spacedBy(
                if (isTablet) 18.dp else 12.dp
            )
        ) {
            items(
                items = cabins,
                key = { it.id }
            ) { cabin ->
                AlarmCabinCard(
                    cabinNumber = cabin.cabinNumber,
                    isTablet = isTablet
                )
            }
        }
    }
}

/**
 * Карточка каюты с тревогой.
 */
@Composable
private fun AlarmCabinCard(
    cabinNumber: Int,
    isTablet: Boolean
) {
    val shape = RoundedCornerShape(17.dp)
    val number = cabinNumber.toString()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isTablet) 110.dp else 80.dp)
            .shadow(
                elevation = if (isTablet) 60.dp else 39.dp,
                shape = shape,
                ambientColor = Color(0xFFB52C27),
                spotColor = Color(0xFFB52C27)
            )
            .background(
                color = Color(0xFFECE9E5).copy(alpha = 0.72f),
                shape = shape
            )
            .border(
                width = if (isTablet) 3.dp else 2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE65A50),
                        Color(0xFF9E1717),
                        Color(0xFFD94B43)
                    )
                ),
                shape = shape
            )
            .semantics {
                contentDescription = "Тревога в каюте $number"
            },
        contentAlignment = Alignment.Center
    ) {
        // Свечение за номером.
        Box(
            modifier = Modifier
                .size(
                    width = if (isTablet) 170.dp else 105.dp,
                    height = if (isTablet) 100.dp else 58.dp
                )
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFB52C27).copy(alpha = 0.38f),
                            Color(0xFFB52C27).copy(alpha = 0.18f),
                            Color(0xFFB52C27).copy(alpha = 0f)
                        )
                    ),
                    shape = CircleShape
                )
        )

        Text(
            text = number,
            fontSize = if (isTablet) 30.sp else 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFB52C27)
        )
    }
}

/**
 * Предварительный просмотр экрана тревог.
 */
@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 360,
    heightDp = 760
)
@Composable
private fun AlarmScreenPreview() {
    val previewCabins = listOf(
        CabinStatus("1", 104, 1, "sos"),
        CabinStatus("2", 107, 1, "sos"),
        CabinStatus("3", 116, 1, "sos"),
        CabinStatus("4", 208, 2, "sos"),
        CabinStatus("5", 210, 2, "sos"),
        CabinStatus("6", 305, 3, "sos")
    )

    AppBackground {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            AppHeader(title = "Тревога")

            AlarmContent(
                cabins = previewCabins,
                isLoading = false,
                isTablet = false,
                errorMessage = null,
                onRetryClick = {},
                onAcknowledgeClick = {}
            )
        }
    }
}
