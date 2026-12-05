package com.maximaozh.gymapp.core

/**
 * Разовые события авторизации (SharedFlow, без хранения последнего значения).
 * UI подписывается один раз в AppNav и показывает уведомление.
 */
sealed interface AuthEvent {

    /** Пользователь вышел сам (кнопка «Выйти»). */
    data object LoggedOut : AuthEvent

    /** Сессия отозвана/просрочена: какой-то запрос вернул 401. */
    data object SessionExpired : AuthEvent
}
