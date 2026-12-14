package com.example.mobileship.presentation.aichat

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.mobileship.domain.model.NetworkError
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AiChatScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private fun show(
        state: AiChatUiState = AiChatUiState(),
        onExit: () -> Unit = {},
        onInput: (String) -> Unit = {},
        onSend: () -> Unit = {},
        onSuggestion: (String) -> Unit = {},
        onRetry: () -> Unit = {},
        onDismiss: () -> Unit = {}
    ) {
        composeRule.setContent {
            MaterialTheme {
                AiChatContent(
                    uiState = state,
                    onExitClick = onExit,
                    onInputChange = onInput,
                    onSendMessage = onSend,
                    onSuggestionClick = onSuggestion,
                    onRetryClick = onRetry,
                    onDismissError = onDismiss
                )
            }
        }
    }

    @Test fun displaysInitialConversationAndSuggestions() {
        show()
        composeRule.onNodeWithText("CruiseMind").assertIsDisplayed()
        composeRule.onNodeWithText("ИИ-консьерж онлайн").assertIsDisplayed()
        composeRule.onNodeWithText(
            "Здравствуйте! Я ваш ИИ-консьерж. Чем могу помочь сегодня?"
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Что сейчас идёт?").assertIsDisplayed()
        composeRule.onNodeWithText("Куда сходить?").assertIsDisplayed()
    }

    @Test fun textInputIsAccepted() {
        var entered = ""
        show(onInput = { entered = it })
        composeRule.onNodeWithTag("ai_chat_input").performTextInput("Привет")
        composeRule.runOnIdle { assertEquals("Привет", entered) }
    }

    @Test fun sendButtonCallsCallback() {
        var sends = 0
        show(state = AiChatUiState(inputText = "Привет"), onSend = { sends++ })
        composeRule.onNodeWithTag("ai_chat_send_button").performClick()
        composeRule.runOnIdle { assertEquals(1, sends) }
    }

    @Test fun sendButtonIsAbsentWhenInputIsBlank() {
        show(state = AiChatUiState(inputText = ""))
        composeRule.onNodeWithTag("ai_chat_send_button").assertDoesNotExist()
    }

    @Test fun loadingStateIsVisible() {
        show(state = AiChatUiState(isLoading = true))
        composeRule.onNodeWithTag("ai_chat_loading").assertIsDisplayed()
    }

    @Test fun retryAndDismissAreAvailableForNetworkError() {
        var retries = 0
        var dismissals = 0
        show(
            state = AiChatUiState(error = NetworkError.Unknown("Сбой соединения")),
            onRetry = { retries++ },
            onDismiss = { dismissals++ }
        )
        composeRule.onNodeWithText("Сбой соединения").assertIsDisplayed()
        composeRule.onNodeWithText("Повторить").performClick()
        composeRule.onNodeWithText("Закрыть").performClick()
        composeRule.runOnIdle {
            assertEquals(1, retries)
            assertEquals(1, dismissals)
        }
    }

    @Test fun suggestionStartsSelectedQuestion() {
        var selected = ""
        show(onSuggestion = { selected = it })
        composeRule.onNodeWithText("Куда сходить?").performClick()
        composeRule.runOnIdle { assertEquals("Куда сходить?", selected) }
    }

    @Test fun backButtonReturnsToPreviousScreen() {
        var back = 0
        show(onExit = { back++ })
        composeRule.onNodeWithTag("ai_chat_back_button").performClick()
        composeRule.runOnIdle { assertEquals(1, back) }
    }

    @Test fun messageHistoryIsRendered() {
        val messages = listOf(
            AiChatMessage(11L, "Приветствие", false, ""),
            AiChatMessage(12L, "Покажите расписание", true, "12:30")
        )
        show(state = AiChatUiState(messages = messages))
        composeRule.onNodeWithText("Приветствие").assertIsDisplayed()
        composeRule.onNodeWithText("Покажите расписание").assertIsDisplayed()
        composeRule.onNodeWithText("12:30").assertIsDisplayed()
    }
}
