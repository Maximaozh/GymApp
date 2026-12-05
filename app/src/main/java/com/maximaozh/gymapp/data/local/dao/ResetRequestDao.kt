package com.maximaozh.gymapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.maximaozh.gymapp.data.local.entity.CachedResetRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResetRequestDao {

    @Query("SELECT * FROM cached_reset_requests ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CachedResetRequestEntity>>

    /** Снимок кэша для офлайн-режима. */
    @Query("SELECT * FROM cached_reset_requests ORDER BY createdAt DESC")
    suspend fun getAll(): List<CachedResetRequestEntity>

    @Upsert
    suspend fun upsertAll(requests: List<CachedResetRequestEntity>)

    @Query("DELETE FROM cached_reset_requests")
    suspend fun clear()
}
