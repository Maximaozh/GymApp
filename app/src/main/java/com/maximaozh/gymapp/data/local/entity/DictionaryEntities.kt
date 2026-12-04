package com.maximaozh.gymapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "roles")
data class RoleEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String,
    val cachedAt: Long,
)

@Entity(tableName = "membership_types")
data class MembershipTypeEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String,
    val bonusProgram: String?,
    val cachedAt: Long,
)

@Entity(tableName = "membership_statuses")
data class MembershipStatusEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val allowsVisit: Boolean,
    val cachedAt: Long,
)

@Entity(tableName = "coaches")
data class CoachEntity(
    @PrimaryKey val id: Int,
    val fullName: String,
    val cachedAt: Long,
)
