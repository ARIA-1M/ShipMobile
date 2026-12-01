package com.example.mobileship.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobileship.presentation.components.AppBackground
import com.example.mobileship.presentation.components.AppHeader
import com.example.mobileship.presentation.home.components.CabinCard
import com.example.mobileship.presentation.home.components.RouteCard
import com.example.mobileship.presentation.home.components.WelcomeSection
import com.example.mobileship.presentation.navigation.HomeTab

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    isDarkTheme: Boolean,
    onThemeClick: () -> Unit,
    selectedTab: HomeTab,
    onTabSelected: (HomeTab) -> Unit,
    onRetry: () -> Unit,
    onLogoutClick: () -> Unit
) {
    AppBackground {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            /**
             * Верхняя панель главного экрана.
             */
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                AppHeader(
                    title = "Главная страница"
                )

                /**
                 * Кнопка выхода из текущего пользователя.
                 */
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp)
                        .size(48.dp)
                        .clickable(
                            onClickLabel = "Выйти из аккаунта",
                            onClick = onLogoutClick
                        )
                        .semantics {
                            contentDescription = "Выйти из аккаунта"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Text(
                        text = "<",
                        fontSize = 28.sp,
                        color = androidx.compose.material3.MaterialTheme
                            .colorScheme.onSurface
                    )
                }
            }

            /**
             * Определяем доступную ширину экрана.
             * Если ширина 600 dp или больше — используем планшетную компоновку.
             */
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val isTablet = maxWidth >= 600.dp

                if (isTablet) {
                    /**
                     * Планшетная версия:
                     * приветствие и каюта слева,
                     * маршрут справа.
                     */
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1100.dp)
                            .align(Alignment.TopCenter)
                            .padding(
                                horizontal = 32.dp,
                                vertical = 20.dp
                            ),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.85f)
                                .fillMaxHeight()
                        ) {
                            WelcomeSection(
                                uiState = uiState,
                                isDarkTheme = isDarkTheme,
                                onThemeClick = onThemeClick
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            CabinCard(
                                cabinNumber = uiState.cabinNumber.toString()
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1.15f)
                                .fillMaxHeight()
                        ) {
                            RouteContent(
                                uiState = uiState,
                                onRetry = onRetry,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                } else {
                    /**
                     * Телефонная версия.
                     * Сохраняем вертикальное расположение элементов.
                     */
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                horizontal = 14.dp,
                                vertical = 12.dp
                            )
                    ) {
                        WelcomeSection(
                            uiState = uiState,
                            isDarkTheme = isDarkTheme,
                            onThemeClick = onThemeClick
                        )

                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )

                        CabinCard(
                            cabinNumber = uiState.cabinNumber.toString()
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            RouteContent(
                                uiState = uiState,
                                onRetry = onRetry,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Общий блок содержимого маршрута.
 */
@Composable
private fun RouteContent(
    uiState: HomeUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.isLoading -> {
                RouteLoading(
                    modifier = Modifier.fillMaxSize()
                )
            }

            uiState.errorMessage != null -> {
                RouteError(
                    message = uiState.errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                RouteCard(
                    route = uiState.route,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * Отображает сообщение об ошибке загрузки маршрута
 * и кнопку для повторного запроса.
 */
@Composable
private fun RouteError(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        androidx.compose.material3.Text(
            text = message,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        androidx.compose.material3.Button(
            onClick = onRetry
        ) {
            androidx.compose.material3.Text("Повторить")
        }
    }
}

/**
 * Индикатор загрузки маршрута.
 */
@Composable
private fun RouteLoading(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()

        Spacer(modifier = Modifier.height(12.dp))

        androidx.compose.material3.Text(
            text = "Загружаем маршрут...",
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
        )
    }
}