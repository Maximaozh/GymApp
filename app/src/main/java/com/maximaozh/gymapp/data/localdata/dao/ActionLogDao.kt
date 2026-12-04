package com.maximaozh.gymapp.data.localdata.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.maximaozh.gymapp.data.localdata.entity.LocalActionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActionLogDao {

    @Query(
        "SELECT * FROM local_action_log WHERE ownerUserId = :ownerUserId " +
                "ORDER BY createdAt DESC LIMIT :limit",
    )
    fun observe(ownerUserId: Int, limit: Int): Flow<List<LocalActionEntity>>

    @Insert
    suspend fun insert(action: LocalActionEntity)

    @Query("DELETE FROM local_action_log WHERE ownerUserId = :ownerUserId")
    suspend fun clearForUser(ownerUserId: Int)
}
