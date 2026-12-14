package com.example.mobileship.ui.home

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobileship.presentation.home.HomeScreen
import com.example.mobileship.presentation.home.HomeUiState
import com.example.mobileship.presentation.navigation.HomeTab
import com.example.mobileship.ui.theme.MobileShipTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule val composeRule = createComposeRule()

    // Позволяет проверить успешное отображение главного экрана и каюты.
    @Test
    fun showsCabinOnHome() {
        composeRule.setContent {
            MobileShipTheme {
                HomeScreen(HomeUiState(cabinNumber = 315), false, {}, HomeTab.Home, {}, {}, {})
            }
        }
        composeRule.onNodeWithText("Главная страница").assertExists()
        composeRule.onNodeWithText("315", substring = true).assertExists()
    }

    // Позволяет проверить сообщение об ошибке маршрута и доступность повтора.
    @Test
    fun showsRouteErrorAndRetry() {
        composeRule.setContent {
            MobileShipTheme {
                HomeScreen(
                    HomeUiState(errorMessage = "Маршрут недоступен"),
                    false, {}, HomeTab.Home, {}, {}, {}
                )
            }
        }
        composeRule.onNodeWithText("Маршрут недоступен").assertExists()
        composeRule.onNodeWithText("Повторить").assertExists()
    }
}
