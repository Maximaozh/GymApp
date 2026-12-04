package com.maximaozh.gymapp.data.remote.dto

/** Постраничный ответ API: PagedResponse<T>. */
data class PagedResponse<T>(
    val items: List<T> = emptyList(),
    val page: Int = 1,
    val pageSize: Int = 20,
    val totalCount: Int = 0,
    val totalPages: Int = 0,
)

/** Ответ POST /api/memberships: { "id": 101 }. */
data class IdResponse(
    val id: Int = 0,
)

/** Ответ POST /api/password/ForgotPassword: { "message": "..." }. */
data class MessageResponse(
    val message: String? = null,
)
