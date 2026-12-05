package com.maximaozh.gymapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.maximaozh.gymapp.data.local.entity.CachedUserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM cached_users WHERE id = :userId")
    fun observeById(userId: Int): Flow<CachedUserEntity?>

    @Query("SELECT * FROM cached_users WHERE id = :userId")
    suspend fun getById(userId: Int): CachedUserEntity?

    /** Снимок кэша для офлайн-режима. */
    @Query("SELECT * FROM cached_users ORDER BY lastName, firstName")
    suspend fun getAll(): List<CachedUserEntity>

    @Upsert
    suspend fun upsert(user: CachedUserEntity)

    @Upsert
    suspend fun upsertAll(users: List<CachedUserEntity>)

    @Query("DELETE FROM cached_users")
    suspend fun clear()
}
