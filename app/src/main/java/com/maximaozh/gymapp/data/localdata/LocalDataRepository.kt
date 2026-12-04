package com.maximaozh.gymapp.data.localdata

import com.maximaozh.gymapp.data.localdata.dao.ActionLogDao
import com.maximaozh.gymapp.data.localdata.dao.NoteDao
import com.maximaozh.gymapp.data.localdata.entity.LocalActionEntity
import com.maximaozh.gymapp.data.localdata.entity.LocalNoteEntity
import kotlinx.coroutines.flow.Flow

/** Единая точка доступа к локальным данным (не кэш сервера). */
class LocalDataRepository(
    private val noteDao: NoteDao,
    private val actionLogDao: ActionLogDao,
) {

    // ---------- Заметки ----------

    fun observePersonalNotes(ownerUserId: Int): Flow<List<LocalNoteEntity>> =
        noteDao.observePersonal(ownerUserId)

    fun observeClientNotes(ownerUserId: Int, clientId: Int): Flow<List<LocalNoteEntity>> =
        noteDao.observeForClient(ownerUserId, clientId)

    suspend fun addNote(
        ownerUserId: Int,
        targetUserId: Int?,
        targetTitle: String?,
        text: String,
    ) {
        val value = text.trim()
        if (value.isEmpty()) return

        val now = System.currentTimeMillis()
        noteDao.insert(
            LocalNoteEntity(
                ownerUserId = ownerUserId,
                targetUserId = targetUserId,
                targetTitle = targetTitle,
                text = value,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    suspend fun updateNoteText(note: LocalNoteEntity, text: String) {
        val value = text.trim()
        if (value.isEmpty()) return
        noteDao.update(note.copy(text = value, updatedAt = System.currentTimeMillis()))
    }

    suspend fun togglePinned(note: LocalNoteEntity) {
        noteDao.update(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteNote(note: LocalNoteEntity) {
        noteDao.delete(note)
    }

    // ---------- Журнал действий ----------

    fun observeActions(ownerUserId: Int, limit: Int = DEFAULT_HISTORY_LIMIT): Flow<List<LocalActionEntity>> =
        actionLogDao.observe(ownerUserId, limit)

    suspend fun log(ownerUserId: Int, type: LocalActionType, details: String) {
        actionLogDao.insert(
            LocalActionEntity(
                ownerUserId = ownerUserId,
                action = type.code,
                details = details,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    companion object {
        const val DEFAULT_HISTORY_LIMIT = 200
    }
}
