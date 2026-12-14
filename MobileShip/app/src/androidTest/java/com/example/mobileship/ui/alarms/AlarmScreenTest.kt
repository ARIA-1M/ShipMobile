package com.example.mobileship.ui.alarms

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobileship.domain.model.CabinStatus
import com.example.mobileship.fakes.hardware.FakeAlarmSoundManager
import com.example.mobileship.fakes.repository.FakeCabinRepository
import com.example.mobileship.presentation.alarm.AlarmScreen
import com.example.mobileship.presentation.alarms.AlarmViewModel
import com.example.mobileship.ui.theme.MobileShipTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AlarmScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    // Позволяет проверить экран тревог, когда активных сигналов нет.
    @Test
    fun showsNoActiveAlarms() {
        val repository = FakeCabinRepository()
        val soundManager = FakeAlarmSoundManager()
        val viewModel = AlarmViewModel(repository, soundManager)

        composeRule.setContent {
            MobileShipTheme {
                AlarmScreen(
                    onBackClick = {},
                    viewModel = viewModel
                )
            }
        }

        composeRule.onAllNodesWithText("Тревога")
            .assertCountEquals(2)

        composeRule.onNodeWithText("Активных тревог нет")
            .assertExists()

        composeRule.runOnIdle {
            assertFalse(soundManager.isPlaying)
        }
    }

    // Позволяет проверить отображение активной тревоги с номером каюты.
    @Test
    fun showsActiveAlarmAndCabinNumber() {
        val repository = FakeCabinRepository().apply {
            activeAlarms = listOf(CabinStatus("alarm-1", 315, 3, "Тревога"))
        }
        val soundManager = FakeAlarmSoundManager()
        val viewModel = AlarmViewModel(repository, soundManager)

        composeRule.setContent {
            MobileShipTheme { AlarmScreen(onBackClick = {}, viewModel = viewModel) }
        }

        composeRule.onNodeWithText("315").assertExists()
        composeRule.onNodeWithText("Принять сигнал").assertExists()
        composeRule.runOnIdle { assertTrue(soundManager.isPlaying) }
    }

    // Позволяет проверить, что кнопка принятия сигнала останавливает звук.
    @Test
    fun acknowledgeButtonStopsAlarmSound() {
        val repository = FakeCabinRepository().apply {
            activeAlarms = listOf(CabinStatus("alarm-2", 208, 2, "Тревога"))
        }
        val soundManager = FakeAlarmSoundManager()
        val viewModel = AlarmViewModel(repository, soundManager)

        composeRule.setContent {
            MobileShipTheme { AlarmScreen(onBackClick = {}, viewModel = viewModel) }
        }

        composeRule.onNodeWithText("Принять сигнал").performClick()
        composeRule.runOnIdle { assertFalse(soundManager.isPlaying) }
    }
}
