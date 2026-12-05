package com.maximaozh.gymapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.maximaozh.gymapp.data.local.entity.CachedMembershipEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MembershipDao {

    @Query("SELECT * FROM cached_memberships ORDER BY startDate DESC")
    fun observeAll(): Flow<List<CachedMembershipEntity>>

    @Query("SELECT * FROM cached_memberships WHERE userId = :userId ORDER BY startDate DESC")
    fun observeByUser(userId: Int): Flow<List<CachedMembershipEntity>>

    /** Последний известный абонемент пользователя (для «Главной» клиента). */
    @Query("SELECT * FROM cached_memberships WHERE userId = :userId ORDER BY startDate DESC LIMIT 1")
    fun observeLatestByUser(userId: Int): Flow<CachedMembershipEntity?>

    /** Снимок кэша для офлайн-режима. */
    @Query("SELECT * FROM cached_memberships ORDER BY startDate DESC")
    suspend fun getAll(): List<CachedMembershipEntity>

    @Query("SELECT * FROM cached_memberships WHERE userId = :userId ORDER BY startDate DESC LIMIT 1")
    suspend fun getLatestByUser(userId: Int): CachedMembershipEntity?

    @Upsert
    suspend fun upsertAll(memberships: List<CachedMembershipEntity>)

    @Query("DELETE FROM cached_memberships")
    suspend fun clear()
}
