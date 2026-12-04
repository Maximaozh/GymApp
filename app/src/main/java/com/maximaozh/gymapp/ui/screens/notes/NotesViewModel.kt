package com.maximaozh.gymapp.ui.screens.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.localdata.LocalDataRepository
import com.maximaozh.gymapp.data.localdata.entity.LocalNoteEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotesUiState(
    val notes: List<LocalNoteEntity> = emptyList(),
    val search: String = "",
    val isLoading: Boolean = true,
)

class NotesViewModel(
    private val ownerUserId: Int,
    private val localDataRepository: LocalDataRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(NotesUiState())
    val state: StateFlow<NotesUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            localDataRepository.observePersonalNotes(ownerUserId).collect { notes ->
                _state.update { it.copy(notes = notes, isLoading = false) }
            }
        }
    }

    fun onSearchChange(value: String) {
        _state.update { it.copy(search = value) }
    }

    fun addNote(text: String) {
        viewModelScope.launch {
            localDataRepository.addNote(ownerUserId, targetUserId = null, targetTitle = null, text = text)
        }
    }

    fun updateNote(noteId: Long, text: String) {
        val note = _state.value.notes.firstOrNull { it.id == noteId } ?: return
        viewModelScope.launch { localDataRepository.updateNoteText(note, text) }
    }

    fun togglePinned(noteId: Long) {
        val note = _state.value.notes.firstOrNull { it.id == noteId } ?: return
        viewModelScope.launch { localDataRepository.togglePinned(note) }
    }

    fun deleteNote(noteId: Long) {
        val note = _state.value.notes.firstOrNull { it.id == noteId } ?: return
        viewModelScope.launch { localDataRepository.deleteNote(note) }
    }
}
