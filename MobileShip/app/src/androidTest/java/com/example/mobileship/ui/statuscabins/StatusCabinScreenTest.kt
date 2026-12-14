package com.example.mobileship.ui.statuscabins

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobileship.presentation.statuscabins.StatusCabinScreen
import com.example.mobileship.presentation.statuscabins.StatusCabinUiState
import com.example.mobileship.presentation.statuscabins.StatusCabinViewModel
import com.example.mobileship.ui.theme.MobileShipTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StatusCabinScreenTest {
    @get:Rule val composeRule = createComposeRule()

    // Позволяет проверить экран статусов при успешной загрузке пустого результата.
    @Test
    fun showsEmptyCabinState() {
        val viewModel = mockk<StatusCabinViewModel>(relaxed = true)

        every {
            viewModel.uiState
        } returns MutableStateFlow(
            StatusCabinUiState(
                cabins = emptyList(),
                isLoading = false
            )
        )

        composeRule.setContent {
            MobileShipTheme {
                StatusCabinScreen({}, viewModel)
            }
        }

        composeRule.onAllNodesWithText("Статусы кают")
            .assertCountEquals(2)

        composeRule.onNodeWithText("Нет данных о каютах")
            .assertExists()
    }

    // Позволяет проверить сообщение об ошибке загрузки статусов кают.
    @Test
    fun showsCabinLoadError() {
        val viewModel = mockk<StatusCabinViewModel>(relaxed = true)
        every { viewModel.uiState } returns MutableStateFlow(
            StatusCabinUiState(error = "Сервер временно недоступен", isLoading = false)
        )
        composeRule.setContent { MobileShipTheme { StatusCabinScreen({}, viewModel) } }
        composeRule.onNodeWithText("Сервер временно недоступен").assertExists()
        composeRule.onNodeWithText("Повторить").assertExists()
    }
}
