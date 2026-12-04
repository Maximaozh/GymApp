package com.maximaozh.gymapp.data.mapper

import com.maximaozh.gymapp.data.local.entity.CachedMembershipEntity
import com.maximaozh.gymapp.data.local.entity.CachedResetRequestEntity
import com.maximaozh.gymapp.data.local.entity.CachedUserEntity
import com.maximaozh.gymapp.data.local.entity.CachedVisitEntity
import com.maximaozh.gymapp.data.local.entity.CoachEntity
import com.maximaozh.gymapp.data.local.entity.MembershipStatusEntity
import com.maximaozh.gymapp.data.local.entity.MembershipTypeEntity
import com.maximaozh.gymapp.data.local.entity.RoleEntity
import com.maximaozh.gymapp.data.remote.dto.CoachDto
import com.maximaozh.gymapp.data.remote.dto.MembershipListItem
import com.maximaozh.gymapp.data.remote.dto.MembershipStatusDto
import com.maximaozh.gymapp.data.remote.dto.MembershipTypeDto
import com.maximaozh.gymapp.data.remote.dto.ResetRequestListItem
import com.maximaozh.gymapp.data.remote.dto.RoleDto
import com.maximaozh.gymapp.data.remote.dto.UserListItem
import com.maximaozh.gymapp.data.remote.dto.VisitListItem

// ---------- Пользователь ----------

fun UserListItem.toEntity(cachedAt: Long = System.currentTimeMillis()) = CachedUserEntity(
    id = id,
    firstName = firstName,
    lastName = lastName,
    patronymic = patronymic,
    login = login,
    email = email,
    isEmailConfirmed = isEmailConfirmed,
    phoneNumber = phoneNumber,
    isPhoneNumberConfirmed = isPhoneNumberConfirmed,
    isActive = isActive,
    role = role,
    createdAt = createdAt,
    lockedUntil = lockedUntil,
    cachedAt = cachedAt,
)

fun CachedUserEntity.toDto() = UserListItem(
    id = id,
    firstName = firstName,
    lastName = lastName,
    patronymic = patronymic,
    login = login,
    email = email,
    isEmailConfirmed = isEmailConfirmed,
    phoneNumber = phoneNumber,
    isPhoneNumberConfirmed = isPhoneNumberConfirmed,
    isActive = isActive,
    role = role,
    createdAt = createdAt,
    lockedUntil = lockedUntil,
)

// ---------- Абонемент ----------

fun MembershipListItem.toEntity(cachedAt: Long = System.currentTimeMillis()) =
    CachedMembershipEntity(
        id = id,
        userId = userId,
        login = login,
        fullName = fullName,
        email = email,
        phoneNumber = phoneNumber,
        typeName = typeName,
        startDate = startDate,
        endDate = endDate,
        visitLimit = visitLimit,
        visitsUsed = visitsUsed,
        visitsLeft = visitsLeft,
        isCancelled = isCancelled,
        state = state,
        cachedAt = cachedAt,
    )

fun CachedMembershipEntity.toDto() = MembershipListItem(
    id = id,
    userId = userId,
    login = login,
    fullName = fullName,
    email = email,
    phoneNumber = phoneNumber,
    typeName = typeName,
    startDate = startDate,
    endDate = endDate,
    visitLimit = visitLimit,
    visitsUsed = visitsUsed,
    visitsLeft = visitsLeft,
    isCancelled = isCancelled,
    state = state,
)

// ---------- Посещение ----------

fun VisitListItem.toEntity(cachedAt: Long = System.currentTimeMillis()) = CachedVisitEntity(
    id = id,
    membershipId = membershipId,
    userId = userId,
    login = login,
    fullName = fullName,
    email = email,
    phoneNumber = phoneNumber,
    visitedAt = visitedAt,
    coachId = coachId,
    coachFullName = coachFullName,
    cachedAt = cachedAt,
)

fun CachedVisitEntity.toDto() = VisitListItem(
    id = id,
    membershipId = membershipId,
    userId = userId,
    login = login,
    fullName = fullName,
    email = email,
    phoneNumber = phoneNumber,
    visitedAt = visitedAt,
    coachId = coachId,
    coachFullName = coachFullName,
)

// ---------- Заявка на сброс ----------

fun ResetRequestListItem.toEntity(cachedAt: Long = System.currentTimeMillis()) =
    CachedResetRequestEntity(
        id = id,
        userId = userId,
        login = login,
        fullName = fullName,
        email = email,
        userIp = userIp,
        userAgent = userAgent,
        createdAt = createdAt,
        isProcessed = isProcessed,
        processedAt = processedAt,
        processedByUserId = processedByUserId,
        processedByUserFullName = processedByUserFullName,
        cachedAt = cachedAt,
    )

fun CachedResetRequestEntity.toDto() = ResetRequestListItem(
    id = id,
    userId = userId,
    login = login,
    fullName = fullName,
    email = email,
    userIp = userIp,
    userAgent = userAgent,
    createdAt = createdAt,
    isProcessed = isProcessed,
    processedAt = processedAt,
    processedByUserId = processedByUserId,
    processedByUserFullName = processedByUserFullName,
)

// ---------- Справочники ----------

fun RoleDto.toEntity(cachedAt: Long = System.currentTimeMillis()) =
    RoleEntity(id = id, name = name, description = description, cachedAt = cachedAt)

fun RoleEntity.toDto() = RoleDto(id = id, name = name, description = description)

fun MembershipTypeDto.toEntity(cachedAt: Long = System.currentTimeMillis()) =
    MembershipTypeEntity(
        id = id,
        name = name,
        description = description,
        bonusProgram = bonusProgram,
        cachedAt = cachedAt,
    )

fun MembershipTypeEntity.toDto() = MembershipTypeDto(
    id = id,
    name = name,
    description = description,
    bonusProgram = bonusProgram,
)

fun MembershipStatusDto.toEntity(cachedAt: Long = System.currentTimeMillis()) =
    MembershipStatusEntity(id = id, name = name, allowsVisit = allowsVisit, cachedAt = cachedAt)

fun MembershipStatusEntity.toDto() =
    MembershipStatusDto(id = id, name = name, allowsVisit = allowsVisit)

fun CoachDto.toEntity(cachedAt: Long = System.currentTimeMillis()) =
    CoachEntity(id = id, fullName = fullName, cachedAt = cachedAt)

fun CoachEntity.toDto() = CoachDto(id = id, fullName = fullName)
