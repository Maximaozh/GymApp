package com.maximaozh.gymapp.data.remote.dto

import com.squareup.moshi.Json

/** Модель из GET /api/memberships и GET /api/users/{userId}/memberships/active. */
data class MembershipListItem(
    val id: Int = 0,
    val userId: Int = 0,
    val login: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String? = null,
    val typeName: String = "",
    val startDate: String? = null,
    val endDate: String? = null,
    val visitLimit: Int = 0,
    val visitsUsed: Int = 0,
    val visitsLeft: Int = 0,
    val isCancelled: Boolean = false,
    /** Вычисляемое состояние (см. [MembershipState]). */
    val state: Int = 0,
)

/** Числовые значения поля state абонемента (enum в API сериализуется числом). */
enum class MembershipState(val code: Int) {
    ACTIVE(0),
    EXPIRED(1),
    CANCELLED(2),
    USED_LIMIT(3);

    companion object {
        fun fromCode(code: Int): MembershipState? =
            MembershipState.entries.firstOrNull { it.code == code }
    }
}

/** POST /api/memberships (Администратор/Работник). activeUntil — ISO 8601 UTC, в будущем. */
data class CreateMembershipRequest(
    val userId: Int,
    val typeId: Int,
    val activeUntil: String,
    val visitsLimit: Int,
)

/**
 * PUT /api/memberships/{membershipId}/end-date.
 */
data class ExtendMembershipRequest(
    @Json(name = "targetdate") val targetDate: String? = null,
    val targetLimit: Int? = null,
)
