package com.maximaozh.gymapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Справочный кэш пользователей: свой профиль и карточки, которые открывал персонал. */
@Entity(tableName = "cached_users")
data class CachedUserEntity(
    @PrimaryKey val id: Int,
    val firstName: String,
    val lastName: String,
    val patronymic: String?,
    val login: String,
    val email: String,
    val isEmailConfirmed: Boolean,
    val phoneNumber: String?,
    val isPhoneNumberConfirmed: Boolean,
    val isActive: Boolean,
    val role: String,
    val createdAt: String?,
    val lockedUntil: String?,

    val cachedAt: Long,
)
