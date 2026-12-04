package com.maximaozh.gymapp.ui.util

import com.maximaozh.gymapp.core.ServerConfig

/** Правила валидации из документации API (клиентская проверка до отправки). */
object Validators {

    private val loginRegex = Regex("^[a-zA-Z0-9!@#$%?]{3,50}$")
    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    private val nameRegex = Regex("^[A-Za-zА-Яа-яЁё\\-' ]+$")
    private const val PASSWORD_SPECIALS = "!@#$%?"

    /** Логин: 3–50 символов, латиница, цифры и !@#$%? */
    fun login(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Введите логин"
            !loginRegex.matches(v) -> "Логин: 3–50 символов, латиница, цифры и символы !@#$%?"
            else -> null
        }
    }

    /** Пароль: 8–64, заглавная, строчная, цифра, спецсимвол из !@#$%? */
    fun password(value: String): String? = when {
        value.length < 8 || value.length > 64 -> "Пароль: от 8 до 64 символов"
        !value.any { it.isUpperCase() } -> "Пароль: нужна заглавная буква"
        !value.any { it.isLowerCase() } -> "Пароль: нужна строчная буква"
        !value.any { it.isDigit() } -> "Пароль: нужна цифра"
        !value.any { it in PASSWORD_SPECIALS } -> "Пароль: нужен спецсимвол из !@#$%?"
        else -> null
    }

    /** Совпадение паролей при регистрации/установке пароля. */
    fun passwordConfirm(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "Повторите пароль"
        password != confirm -> "Пароли не совпадают"
        else -> null
    }

    /** E-mail: обязателен, до 300 символов, простой формат. */
    fun email(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Введите e-mail"
            v.length > 300 -> "E-mail: не длиннее 300 символов"
            !emailRegex.matches(v) -> "Некорректный e-mail"
            else -> null
        }
    }

    /** Телефон: необязателен; 10 цифр или 11 с 7/8 в начале. */
    fun phone(value: String?): String? {
        val v = value?.trim().orEmpty()
        if (v.isEmpty()) return null

        val digits = v.filter { it.isDigit() }
        val valid = digits.length == 10 ||
                (digits.length == 11 && (digits.startsWith("7") || digits.startsWith("8")))

        return if (valid) null else "Телефон: 10 цифр или 11 с 7/8, например +7 912 123-45-67"
    }

    /** Имя/фамилия/отчество: буквы, пробел, дефис, апостроф; до 100 символов. */
    fun name(value: String, field: String = "ФИО", required: Boolean = true): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> if (required) "Введите $field" else null
            v.length > 100 -> "$field: не длиннее 100 символов"
            !nameRegex.matches(v) -> "$field: только буквы, пробел, дефис и апостроф"
            else -> null
        }
    }

    /** Адрес сервера: должен разбираться как http(s)://host:port. */
    fun serverUrl(value: String): String? =
        if (ServerConfig.normalize(value) == null) {
            "Укажите корректный адрес, например 192.168.31.21:5175"
        } else {
            null
        }
}
