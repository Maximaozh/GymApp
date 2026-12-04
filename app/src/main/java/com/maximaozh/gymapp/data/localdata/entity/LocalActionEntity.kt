package com.maximaozh.gymapp.data.localdata.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Локальный журнал действий пользователя (что делал в приложении). */
@Entity(
    tableName = "local_action_log",
    indices = [Index("ownerUserId")],
)
data class LocalActionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUserId: Int,
    val action: String,
    val details: String,
    val createdAt: Long,
)
