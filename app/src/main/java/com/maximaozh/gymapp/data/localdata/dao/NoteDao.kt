package com.maximaozh.gymapp.data.localdata.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.maximaozh.gymapp.data.localdata.entity.LocalNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query(
        "SELECT * FROM local_notes WHERE ownerUserId = :ownerUserId AND targetUserId IS NULL " +
                "ORDER BY isPinned DESC, updatedAt DESC",
    )
    fun observePersonal(ownerUserId: Int): Flow<List<LocalNoteEntity>>

    @Query(
        "SELECT * FROM local_notes WHERE ownerUserId = :ownerUserId AND targetUserId = :targetUserId " +
                "ORDER BY isPinned DESC, updatedAt DESC",
    )
    fun observeForClient(ownerUserId: Int, targetUserId: Int): Flow<List<LocalNoteEntity>>

    @Insert
    suspend fun insert(note: LocalNoteEntity): Long

    @Update
    suspend fun update(note: LocalNoteEntity)

    @Delete
    suspend fun delete(note: LocalNoteEntity)

    @Query("DELETE FROM local_notes WHERE ownerUserId = :ownerUserId")
    suspend fun clearForUser(ownerUserId: Int)
}
