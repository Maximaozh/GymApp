package com.maximaozh.gymapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.maximaozh.gymapp.data.local.entity.CoachEntity
import com.maximaozh.gymapp.data.local.entity.MembershipStatusEntity
import com.maximaozh.gymapp.data.local.entity.MembershipTypeEntity
import com.maximaozh.gymapp.data.local.entity.RoleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DictionaryDao {

    // --- Роли ---
    @Query("SELECT * FROM roles ORDER BY id")
    fun observeRoles(): Flow<List<RoleEntity>>

    @Upsert
    suspend fun upsertRoles(items: List<RoleEntity>)

    // --- Типы абонементов ---
    @Query("SELECT * FROM membership_types ORDER BY id")
    fun observeMembershipTypes(): Flow<List<MembershipTypeEntity>>

    @Upsert
    suspend fun upsertMembershipTypes(items: List<MembershipTypeEntity>)

    // --- Статусы абонементов ---
    @Query("SELECT * FROM membership_statuses ORDER BY id")
    fun observeMembershipStatuses(): Flow<List<MembershipStatusEntity>>

    @Upsert
    suspend fun upsertMembershipStatuses(items: List<MembershipStatusEntity>)

    // --- Тренеры ---
    @Query("SELECT * FROM coaches ORDER BY fullName")
    fun observeCoaches(): Flow<List<CoachEntity>>

    @Upsert
    suspend fun upsertCoaches(items: List<CoachEntity>)

    @Query("DELETE FROM roles")
    suspend fun clearRoles()

    @Query("DELETE FROM membership_types")
    suspend fun clearMembershipTypes()

    @Query("DELETE FROM membership_statuses")
    suspend fun clearMembershipStatuses()

    @Query("DELETE FROM coaches")
    suspend fun clearCoaches()
}
