package com.maximaozh.gymapp.data.localdata

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.maximaozh.gymapp.data.localdata.dao.ActionLogDao
import com.maximaozh.gymapp.data.localdata.dao.NoteDao
import com.maximaozh.gymapp.data.localdata.entity.LocalActionEntity
import com.maximaozh.gymapp.data.localdata.entity.LocalNoteEntity

/**
 * Вторая база: локальные данные пользователя (заметки, журнал действий).
 */
@Database(
    entities = [LocalNoteEntity::class, LocalActionEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class LocalDataDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao
    abstract fun actionLogDao(): ActionLogDao

    companion object {
        private const val DB_NAME = "local.db"

        fun build(context: Context): LocalDataDatabase =
            Room.databaseBuilder(context, LocalDataDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration(true)
                .build()
    }
}
