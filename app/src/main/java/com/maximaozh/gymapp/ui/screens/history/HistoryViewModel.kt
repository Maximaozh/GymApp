package com.maximaozh.gymapp.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.localdata.LocalDataRepository
import com.maximaozh.gymapp.data.localdata.entity.LocalActionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val items: List<LocalActionEntity> = emptyList(),
    val isLoading: Boolean = true,
)

class HistoryViewModel(
    ownerUserId: Int,
    localDataRepository: LocalDataRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HistoryUiState())
    val state: StateFlow<HistoryUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            localDataRepository.observeActions(ownerUserId).collect { items ->
                _state.update { it.copy(items = items, isLoading = false) }
            }
        }
    }
}
