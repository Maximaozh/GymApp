package com.maximaozh.gymapp.data.remote.dto

/** GET /api/password/PasswordResetRequestList (Администратор). */
data class ResetRequestListItem(
    val id: Int = 0,
    val userId: Int = 0,
    val login: String = "",
    val fullName: String = "",
    val email: String = "",
    val userIp: String? = null,
    val userAgent: String? = null,
    val createdAt: String? = null,
    val isProcessed: Boolean = false,
    val processedAt: String? = null,
    val processedByUserId: Int? = null,
    val processedByUserFullName: String? = null,
)
