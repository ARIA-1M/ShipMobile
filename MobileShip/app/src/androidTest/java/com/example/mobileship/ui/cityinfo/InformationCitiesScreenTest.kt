package com.example.mobileship.ui.cityinfo

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobileship.domain.model.CityInfo
import com.example.mobileship.presentation.cities.InformationCitiesScreen
import com.example.mobileship.presentation.informationcities.InformationCitiesUiState
import com.example.mobileship.ui.theme.MobileShipTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InformationCitiesScreenTest {
    @get:Rule val composeRule = createComposeRule()

    // Позволяет проверить отображение подробной информации о городе.
    @Test
    fun showsCityDetails() {
        val city = CityInfo("1", "Кострома", "Описание города", 267000, 1152, "")
        composeRule.setContent {
            MobileShipTheme { InformationCitiesScreen(InformationCitiesUiState(city = city), {}) }
        }
        composeRule.onNodeWithText("Кострома").assertExists()
    }

    // Позволяет проверить сообщение при ошибке загрузки информации о городе.
    @Test
    fun showsCityLoadError() {
        composeRule.setContent {
            MobileShipTheme {
                InformationCitiesScreen(InformationCitiesUiState(error = "Город не найден"), {})
            }
        }
        composeRule.onNodeWithText("Город не найден").assertExists()
    }
}
