package com.maximaozh.gymapp.data.localdata.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Локальная заметка (только на устройстве, на сервер не отправляется).
 * targetUserId == null — личная заметка, иначе заметка о клиенте.
 */
@Entity(
    tableName = "local_notes",
    indices = [Index("ownerUserId"), Index("ownerUserId", "targetUserId")],
)
data class LocalNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUserId: Int,
    val targetUserId: Int? = null,
    val targetTitle: String? = null,
    val text: String,
    val isPinned: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
)
