package com.example.mobileship.ui.cities

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobileship.domain.model.CityInfo
import com.example.mobileship.presentation.cities.CitiesScreen
import com.example.mobileship.ui.theme.MobileShipTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CitiesScreenTest {
    @get:Rule val composeRule = createComposeRule()

    // Позволяет проверить отображение списка городов при наличии данных.
    @Test
    fun showsCitiesList() {
        val city = CityInfo("1", "Кострома", "Описание", 267000, 1152, "")
        composeRule.setContent { MobileShipTheme { CitiesScreen(listOf(city), {}) } }
        composeRule.onNodeWithText("Города маршрута").assertExists()
        composeRule.onNodeWithText("Кострома").assertExists()
    }

    // Позволяет проверить корректное отображение экрана при пустом списке.
    @Test
    fun showsEmptyCitiesScreen() {
        composeRule.setContent { MobileShipTheme { CitiesScreen(emptyList(), {}) } }
        composeRule.onNodeWithText("Города маршрута").assertExists()
        composeRule.onNodeWithText("Золотое кольцо").assertExists()
    }
}
