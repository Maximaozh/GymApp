package com.maximaozh.gymapp.ui.screens.visits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.dto.CoachDto
import com.maximaozh.gymapp.data.remote.dto.VisitListItem
import com.maximaozh.gymapp.data.repository.AuthRepository
import com.maximaozh.gymapp.data.repository.DictionaryRepository
import com.maximaozh.gymapp.data.repository.VisitRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VisitsJournalUiState(
    val items: List<VisitListItem> = emptyList(),
    val totalCount: Int = 0,
    val page: Int = 1,
    val search: String = "",
    val coaches: List<CoachDto> = emptyList(),
    val selectedCoachId: Int? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    /** true — данные взяты из кэша, потому что сервер недоступен. */
    val isOffline: Boolean = false,
    val cachedAt: Long? = null,
)

class VisitsJournalViewModel(
    private val visitRepository: VisitRepository,
    private val dictionaryRepository: DictionaryRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(VisitsJournalUiState())
    val state: StateFlow<VisitsJournalUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        observeCoaches()
        refreshCoaches()
    }

    fun onSearchChange(value: String) {
        _state.update { it.copy(search = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadPage(page = 1, append = false)
        }
    }

    fun onCoachSelected(coachId: Int?) {
        if (_state.value.selectedCoachId == coachId) return
        _state.update { it.copy(selectedCoachId = coachId) }
        refresh()
    }

    fun refresh() {
        searchJob?.cancel()
        loadPage(page = 1, append = false)
    }

    fun loadMore() {
        val current = _state.value
        if (current.isLoading || current.items.size >= current.totalCount) return
        loadPage(page = current.page + 1, append = true)
    }

    private fun loadPage(page: Int, append: Boolean) {
        val current = _state.value
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val result = visitRepository.refreshVisits(
                    page = page,
                    search = current.search,
                    sortBy = "visitedAt",
                    sortDir = "desc",
                    coachId = current.selectedCoachId,
                )
                _state.update { state ->
                    val merged = if (append) {
                        (state.items + result.data.items).distinctBy { it.id }
                    } else {
                        result.data.items
                    }
                    state.copy(
                        items = merged,
                        totalCount = result.data.totalCount,
                        page = page,
                        isLoading = false,
                        error = null,
                        isOffline = result.fromCache,
                        cachedAt = result.cachedAt,
                    )
                }
            } catch (e: ApiException) {
                if (e.isUnauthorized) {
                    authRepository.forceLogout()
                    return@launch
                }
                _state.update { it.copy(isLoading = false, error = e.message) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Неожиданная ошибка: ${e.message ?: e::class.simpleName}",
                    )
                }
            }
        }
    }

    private fun observeCoaches() {
        viewModelScope.launch {
            dictionaryRepository.coaches.collect { coaches ->
                _state.update { it.copy(coaches = coaches) }
            }
        }
    }

    private fun refreshCoaches() {
        viewModelScope.launch {
            try {
                dictionaryRepository.refreshCoaches()
            } catch (e: ApiException) {
                if (e.isUnauthorized) authRepository.forceLogout()
            }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
