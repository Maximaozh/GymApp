package com.maximaozh.gymapp.data.localdata

/** Коды действий для локального журнала + человекочитаемые названия. */
enum class LocalActionType(val code: String, val title: String) {
    CLIENT_CREATED("client_created", "Создан клиент"),
    FULL_NAME_UPDATED("full_name_updated", "Изменено ФИО"),
    CONTACTS_UPDATED("contacts_updated", "Изменены контакты"),
    CONTACTS_CONFIRMED("contacts_confirmed", "Подтверждены контакты"),
    ROLE_CHANGED("role_changed", "Смена роли"),
    STATUS_CHANGED("status_changed", "Смена статуса"),
    MEMBERSHIP_CREATED("membership_created", "Создан абонемент"),
    MEMBERSHIP_EXTENDED("membership_extended", "Продлён абонемент"),
    VISIT_CHECKED_IN("visit_checked_in", "Отмечено посещение"),
    PASSWORD_CHANGED("password_changed", "Установлен пароль"),
    NOTE_CREATED("note_created", "Добавлена заметка"),
    NOTE_UPDATED("note_updated", "Изменена заметка"),
    NOTE_DELETED("note_deleted", "Удалена заметка");

    companion object {
        fun titleOf(code: String): String = entries.firstOrNull { it.code == code }?.title ?: code
    }
}
