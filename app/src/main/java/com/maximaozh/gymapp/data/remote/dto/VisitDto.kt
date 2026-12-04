package com.maximaozh.gymapp.data.remote.dto

/** Модель из GET /api/visits и GET /api/users/{userId}/visits. */
data class VisitListItem(
    val id: Int = 0,
    val membershipId: Int = 0,
    val userId: Int = 0,
    val login: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String? = null,
    /** ISO 8601 UTC. */
    val visitedAt: String? = null,
    val coachId: Int? = null,
    val coachFullName: String? = null,
)

/** POST /api/users/{userId}/visits. Тело необязательно, безопасно отправлять {}. */
data class CheckInRequest(
    val coachId: Int? = null,
)
