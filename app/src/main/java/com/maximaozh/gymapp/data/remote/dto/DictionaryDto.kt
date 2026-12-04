package com.maximaozh.gymapp.data.remote.dto

/** GET /api/dictionaries/roles */
data class RoleDto(
    val id: Int = 0,
    val name: String = "",
    val description: String = "",
)

/** GET /api/dictionaries/membership-types */
data class MembershipTypeDto(
    val id: Int = 0,
    val name: String = "",
    val description: String = "",
    val bonusProgram: String? = null,
)

/** GET /api/dictionaries/membership-statuses */
data class MembershipStatusDto(
    val id: Int = 0,
    val name: String = "",
    val allowsVisit: Boolean = false,
)

/** GET /api/dictionaries/coaches (активные работники: id + ФИО). */
data class CoachDto(
    val id: Int = 0,
    val fullName: String = "",
)
