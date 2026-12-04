package com.maximaozh.gymapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Справочный кэш посещений (свои и те, что видел персонал). */
@Entity(tableName = "cached_visits")
data class CachedVisitEntity(
    @PrimaryKey val id: Int,
    val membershipId: Int,
    val userId: Int,
    val login: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String?,
    val visitedAt: String?,
    val coachId: Int?,
    val coachFullName: String?,
    val cachedAt: Long,
)
