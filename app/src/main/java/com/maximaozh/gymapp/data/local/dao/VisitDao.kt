package com.maximaozh.gymapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.maximaozh.gymapp.data.local.entity.CachedVisitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {

    @Query("SELECT * FROM cached_visits ORDER BY visitedAt DESC")
    fun observeAll(): Flow<List<CachedVisitEntity>>

    @Query("SELECT * FROM cached_visits WHERE userId = :userId ORDER BY visitedAt DESC")
    fun observeByUser(userId: Int): Flow<List<CachedVisitEntity>>

    /** Снимок кэша для офлайн-режима. */
    @Query("SELECT * FROM cached_visits ORDER BY visitedAt DESC")
    suspend fun getAll(): List<CachedVisitEntity>

    @Upsert
    suspend fun upsertAll(visits: List<CachedVisitEntity>)

    @Query("DELETE FROM cached_visits")
    suspend fun clear()
}
