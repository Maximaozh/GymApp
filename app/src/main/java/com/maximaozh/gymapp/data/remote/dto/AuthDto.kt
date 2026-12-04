package com.maximaozh.gymapp.data.remote.dto

/** POST /api/auth/login (400/401/403/423). */
data class LoginRequest(
    val login: String,
    val password: String,
)

data class LoginResponse(
    val token: String = "",
    val expiresAt: String? = null,
    val sessionId: Int? = null,
    val user: AuthUserDto? = null,
)

data class AuthUserDto(
    val id: Int = 0,
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val role: String = "",
)

/** POST /api/auth/register (Администратор/Работник). Роль всегда «Клиент». */
data class RegisterRequest(
    val firstName: String,
    val lastName: String,
    val patronymic: String? = null,
    val email: String,
    val phoneNumber: String? = null,
    val login: String,
    val password: String,
)

/** Ответ POST /api/auth/register: { "userId": 42 }. */
data class RegisterResponse(
    val userId: Int = 0,
)

/** POST /api/password/ForgotPassword (анонимно, 202). */
data class ForgotPasswordRequest(
    val login: String,
)

/** PUT /api/password/ChangePassword?userId={id} (Администратор, 204). */
data class ChangePasswordRequest(
    val password: String,
)
