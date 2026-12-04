package com.maximaozh.gymapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Справочный кэш абонементов (в т.ч. активный абонемент клиента). */
@Entity(tableName = "cached_memberships")
data class CachedMembershipEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val login: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String?,
    val typeName: String,
    val startDate: String?,
    val endDate: String?,
    val visitLimit: Int,
    val visitsUsed: Int,
    val visitsLeft: Int,
    val isCancelled: Boolean,
    val state: Int,
    val cachedAt: Long,
)
