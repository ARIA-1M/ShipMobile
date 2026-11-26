package com.example.mobileship.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.example.mobileship.domain.model.NetworkError

/**
 * Универсальное диалоговое окно для отображения сетевых ошибок.
 *
 * @param error Тип возникшей сетевой ошибки.
 * @param onRetry Действие при нажатии кнопки "Повторить".
 * @param onDismiss Действие при закрытии окна.
 */
@Composable
fun NetworkErrorDialog(
    error: NetworkError,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                text = "Ошибка",
                fontWeight = FontWeight.Bold
            )
        },

        text = {
            Text(
                text = error.toUserMessage()
            )
        },

        confirmButton = {
            Button(
                onClick = onRetry
            ) {
                Text("Повторить")
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Закрыть")
            }
        }
    )
}