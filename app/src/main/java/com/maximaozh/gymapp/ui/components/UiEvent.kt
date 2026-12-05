package com.maximaozh.gymapp.ui.components

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.SharedFlow

/** Разовое событие экрана: показывается один раз и не живёт в состоянии. */
sealed interface UiEvent {

    /** Успешное действие (например, «ФИО обновлено»). */
    data class Message(val text: String) : UiEvent

    /** Ошибка действия: ответ сервера (400/404/409/…) или сбой сети. */
    data class Error(val text: String) : UiEvent
}

/** Подписка на разовые события ViewModel; показывает их Toast'ом. */
@Composable
fun UiEventsCollector(events: SharedFlow<UiEvent>) {
    val context = LocalContext.current
    LaunchedEffect(events) {
        events.collect { event ->
            val text = when (event) {
                is UiEvent.Message -> event.text
                is UiEvent.Error -> event.text
            }
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
        }
    }
}
