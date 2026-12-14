package com.example.mobileship.ui.splash

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobileship.presentation.splash.SplashScreen
import com.example.mobileship.ui.theme.MobileShipTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SplashScreenTest {
    @get:Rule val composeRule = createComposeRule()

    // Позволяет проверить отображение заставки и индикатора загрузки.
    @Test
    fun showsBrandAndLoading() {
        composeRule.setContent { MobileShipTheme { SplashScreen {} } }
        composeRule.onNodeWithText("CruiseMind").assertExists()
        composeRule.onNodeWithText("Загрузка", substring = true).assertExists()
    }

    // Позволяет проверить переход после успешного завершения загрузки.
    @Test
    fun callsFinishAfterLoading() {
        var calls = 0
        composeRule.setContent { MobileShipTheme { SplashScreen { calls++ } } }
        composeRule.waitUntil(timeoutMillis = 4_000) { calls == 1 }
        assertEquals(1, calls)
    }
}
