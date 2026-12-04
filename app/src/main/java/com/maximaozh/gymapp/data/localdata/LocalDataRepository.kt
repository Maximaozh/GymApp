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
        logNote(ownerUserId, LocalActionType.NOTE_CREATED, targetTitle, value)
    }

    suspend fun updateNoteText(note: LocalNoteEntity, text: String) {
        val value = text.trim()
        if (value.isEmpty()) return
        noteDao.update(note.copy(text = value, updatedAt = System.currentTimeMillis()))
        logNote(note.ownerUserId, LocalActionType.NOTE_UPDATED, note.targetTitle, value)
    }

    suspend fun togglePinned(note: LocalNoteEntity) {
        noteDao.update(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteNote(note: LocalNoteEntity) {
        noteDao.delete(note)
        logNote(note.ownerUserId, LocalActionType.NOTE_DELETED, note.targetTitle, note.text)
    }

    /** Пишет событие по заметке в журнал; сбой журнала не должен ломать саму операцию. */
    private suspend fun logNote(
        ownerUserId: Int,
        type: LocalActionType,
        targetTitle: String?,
        text: String,
    ) {
        val preview = if (text.length <= NOTE_PREVIEW_LENGTH) {
            text
        } else {
            text.take(NOTE_PREVIEW_LENGTH) + "…"
        }
        val scope = if (targetTitle.isNullOrBlank()) "Личная" else "Клиент: $targetTitle"
        runCatching { log(ownerUserId, type, "$scope — $preview") }
    }

    /** Удаляет все локальные данные пользователя: заметки и журнал действий. */
    suspend fun clearForUser(ownerUserId: Int) {
        noteDao.clearForUser(ownerUserId)
        actionLogDao.clearForUser(ownerUserId)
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
        private const val NOTE_PREVIEW_LENGTH = 60
    }
}
