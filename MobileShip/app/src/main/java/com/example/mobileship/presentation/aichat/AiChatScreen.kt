package com.example.mobileship.presentation.aichat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.mobileship.presentation.components.AppBackground
import com.example.mobileship.presentation.components.AppHeader
import com.example.mobileship.presentation.components.NetworkErrorDialog

@Composable
fun AiChatScreen(
    onExitClick: () -> Unit,
    viewModel: AiChatViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    AiChatContent(
        uiState = state,
        onExitClick = onExitClick,
        onInputChange = viewModel::onInputChange,
        onSendMessage = viewModel::sendMessage,
        onSuggestionClick = { suggestion ->
            viewModel.sendMessage(suggestion)
        },
        onRetryClick = viewModel::retryLastMessage,
        onDismissError = viewModel::dismissError
    )
}

@Composable
fun AiChatContent(
    uiState: AiChatUiState,
    onExitClick: () -> Unit,
    onInputChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onRetryClick: () -> Unit,
    onDismissError: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val scheduleSuggestion = "Что сейчас идёт?"
    val placesSuggestion = "Куда сходить?"
    val weatherSuggestion = "Какая сегодня погода?"

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .testTag("ai_chat_screen")
        ) {
            // Позволяет проверить верхнюю панель чата.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .background(colors.surface)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Позволяет проверить и нажать кнопку возврата.
                IconButton(
                    onClick = onExitClick,
                    modifier = Modifier
                        .testTag("ai_chat_back_button")
                        .semantics {
                            contentDescription = "Вернуться на предыдущий экран"
                        }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = colors.onSurface
                    )
                }

                AppHeader("ИИ-консьерж")

                Spacer(modifier = Modifier.width(48.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    // Позволяет проверить карточку ИИ-консьержа.
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_chat_brand_card")
                            .background(
                                colors.surface,
                                RoundedCornerShape(20.dp)
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✦",
                                color = colors.onPrimary,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "CruiseMind",
                                modifier = Modifier.testTag("ai_chat_brand_title"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )

                            Text(
                                text = "ИИ-консьерж онлайн",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Позволяет проверить список сообщений чата.
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("ai_chat_messages"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.messages,
                            key = { it.id }
                        ) { message ->
                            MessageBubble(message)
                        }

                        if (uiState.messages.size == 1) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .padding(start = 20.dp)
                                        .testTag("ai_chat_suggestions"),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SuggestionChip(
                                        text = scheduleSuggestion,
                                        modifier = Modifier.testTag(
                                            "ai_chat_suggestion_schedule"
                                        )
                                    ) {
                                        onSuggestionClick(scheduleSuggestion)
                                    }

                                    SuggestionChip(
                                        text = placesSuggestion,
                                        modifier = Modifier.testTag(
                                            "ai_chat_suggestion_places"
                                        )
                                    ) {
                                        onSuggestionClick(placesSuggestion)
                                    }

                                    SuggestionChip(
                                        text = weatherSuggestion,
                                        modifier = Modifier.testTag(
                                            "ai_chat_suggestion_weather"
                                        )
                                    ) {
                                        onSuggestionClick(weatherSuggestion)
                                    }
                                }
                            }
                        }

                        if (uiState.isLoading) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                        .testTag("ai_chat_loading"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .testTag("ai_chat_loading_indicator"),
                                        color = colors.primary,
                                        strokeWidth = 2.dp
                                    )

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Text(
                                        text = "CruiseMind печатает...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Позволяет проверить поле ввода и отправку сообщения.
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_chat_input_container")
                            .background(colors.surface, CircleShape)
                            .padding(
                                start = 16.dp,
                                end = 8.dp,
                                top = 7.dp,
                                bottom = 7.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = uiState.inputText,
                            onValueChange = onInputChange,
                            modifier = Modifier
                                .weight(1f)
                                .padding(
                                    horizontal = 4.dp,
                                    vertical = 10.dp
                                )
                                .testTag("ai_chat_input")
                                .semantics {
                                    contentDescription = "Поле ввода сообщения"
                                },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = colors.onSurface
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Send
                            ),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    onSendMessage()
                                }
                            ),
                            decorationBox = { innerTextField ->
                                Box {
                                    if (uiState.inputText.isEmpty()) {
                                        Text(
                                            text = "Спросите что-нибудь...",
                                            color = colors.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }

                                    innerTextField()
                                }
                            }
                        )

                        // Позволяет проверить доступность кнопки отправки.
                        IconButton(
                            onClick = onSendMessage,
                            enabled = uiState.inputText.isNotBlank() &&
                                    !uiState.isLoading,
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    color = colors.primary,
                                    shape = CircleShape
                                )
                                .testTag("ai_chat_send_button")
                                .semantics {
                                    contentDescription = "Отправить сообщение"
                                }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = colors.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    uiState.error?.let { error ->
        NetworkErrorDialog(
            error = error,
            onRetry = onRetryClick,
            onDismiss = onDismissError
        )
    }
}

@Composable
private fun MessageBubble(message: AiChatMessage) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_chat_message_${message.id}"),
        horizontalArrangement = if (message.isFromUser) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (message.isFromUser) 18.dp else 4.dp,
                        bottomEnd = if (message.isFromUser) 4.dp else 18.dp
                    )
                )
                .background(
                    if (message.isFromUser) {
                        colors.primary
                    } else {
                        colors.surface
                    }
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = message.text,
                color = if (message.isFromUser) {
                    colors.onPrimary
                } else {
                    colors.onSurface
                },
                style = MaterialTheme.typography.bodyLarge
            )

            if (message.time.isNotEmpty()) {
                Text(
                    text = message.time,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (message.isFromUser) {
                        colors.onPrimary.copy(alpha = 0.8f)
                    } else {
                        colors.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun SuggestionChip(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        color = Color(0xFFB9E5D3),
        shape = CircleShape,
        border = BorderStroke(1.dp, Color(0xFF00A66C))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 7.dp
            ),
            color = Color(0xFF009B68),
            style = MaterialTheme.typography.labelLarge
        )
    }
}