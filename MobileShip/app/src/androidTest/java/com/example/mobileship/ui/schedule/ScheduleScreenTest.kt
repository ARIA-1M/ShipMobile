package com.example.mobileship.ui.schedule

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobileship.presentation.schedule.ScheduleScreen
import com.example.mobileship.presentation.schedule.ScheduleUiState
import com.example.mobileship.presentation.schedule.ScheduleViewModel
import com.example.mobileship.ui.theme.MobileShipTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScheduleScreenTest {
    @get:Rule val composeRule = createComposeRule()

    // Позволяет проверить экран расписания при успешной загрузке пустого списка.
    @Test
    fun showsScheduleHeader() {
        val viewModel = mockk<ScheduleViewModel>(relaxed = true)
        every { viewModel.uiState } returns MutableStateFlow(ScheduleUiState())
        composeRule.setContent { MobileShipTheme { ScheduleScreen(viewModel) } }
        composeRule.onNodeWithText("Расписание").assertExists()
    }

    // Позволяет проверить ошибку загрузки и кнопку повторного запроса.
    @Test
    fun showsScheduleError() {
        val viewModel = mockk<ScheduleViewModel>(relaxed = true)
        every { viewModel.uiState } returns MutableStateFlow(
            ScheduleUiState(error = "Не удалось получить расписание. Попробуйте снова.")
        )
        composeRule.setContent { MobileShipTheme { ScheduleScreen(viewModel) } }
        composeRule.onNodeWithText("Не удалось получить расписание. Попробуйте снова.").assertExists()
        composeRule.onNodeWithText("Повторить").assertExists()
    }
}
