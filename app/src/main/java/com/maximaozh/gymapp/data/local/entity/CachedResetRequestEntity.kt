package com.maximaozh.gymapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Справочный кэш заявок на сброс пароля: «да, такая заявка была». */
@Entity(tableName = "cached_reset_requests")
data class CachedResetRequestEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val login: String,
    val fullName: String,
    val email: String,
    val userIp: String?,
    val userAgent: String?,
    val createdAt: String?,
    val isProcessed: Boolean,
    val processedAt: String?,
    val processedByUserId: Int?,
    val processedByUserFullName: String?,
    val cachedAt: Long,
)
