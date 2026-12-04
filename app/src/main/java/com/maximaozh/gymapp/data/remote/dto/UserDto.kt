package com.maximaozh.gymapp.data.remote.dto

/** Модель из GET /api/users, GET /api/users/{userId}. */
data class UserListItem(
    val id: Int = 0,
    val firstName: String = "",
    val lastName: String = "",
    val patronymic: String? = null,
    val login: String = "",
    val email: String = "",
    val isEmailConfirmed: Boolean = false,
    val phoneNumber: String? = null,
    val isPhoneNumberConfirmed: Boolean = false,
    val isActive: Boolean = true,
    val role: String = "",
    val createdAt: String? = null,
    val lockedUntil: String? = null,
) {
    /** «Фамилия Имя Отчество» без лишних пробелов. */
    val fullName: String
        get() = listOfNotNull(lastName, firstName, patronymic)
            .filter { it.isNotBlank() }
            .joinToString(" ")
}

/** PUT /api/users/{userId}/full-name (все поля необязательны, но хотя бы одно). */
data class UpdateFullNameRequest(
    val firstName: String? = null,
    val lastName: String? = null,
    val patronymic: String? = null,
)

/** PUT /api/users/{userId}/contacts (нужно хотя бы одно поле). */
data class UpdateContactsRequest(
    val email: String? = null,
    val phoneNumber: String? = null,
)

/** PUT /api/users/{userId}/contacts-confirmation (Администратор). */
data class ContactsConfirmationRequest(
    val confirmEmail: Boolean? = null,
    val confirmPhone: Boolean? = null,
)

/** PUT /api/users/{userId}/role (Администратор, targetRoleId > 1). */
data class ChangeRoleRequest(
    val targetRoleId: Int,
)

/** PUT /api/users/{userId}/status (Администратор). */
data class ChangeStatusRequest(
    val isActive: Boolean,
)
