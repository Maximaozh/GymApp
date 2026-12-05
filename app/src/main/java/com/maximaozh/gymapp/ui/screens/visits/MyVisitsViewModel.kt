package com.maximaozh.gymapp.ui.screens.visits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.dto.VisitListItem
import com.maximaozh.gymapp.data.repository.AuthRepository
import com.maximaozh.gymapp.data.repository.VisitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyVisitsUiState(
    val items: List<VisitListItem> = emptyList(),
    val totalCount: Int = 0,
    val page: Int = 1,
    val isLoading: Boolean = false,
    val error: String? = null,
    /** true — данные взяты из кэша, потому что сервер недоступен. */
    val isOffline: Boolean = false,
    val cachedAt: Long? = null,
)

class MyVisitsViewModel(
    private val userId: Int,
    private val visitRepository: VisitRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MyVisitsUiState())
    val state: StateFlow<MyVisitsUiState> = _state.asStateFlow()

    init {
        observeCache()
        refresh()
    }

    fun refresh() {
        loadPage(page = 1, append = false)
    }

    fun loadMore() {
        val current = _state.value
        if (current.isLoading || current.items.size >= current.totalCount) return
        loadPage(page = current.page + 1, append = true)
    }

    private fun loadPage(page: Int, append: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val result = visitRepository.refreshUserVisits(
                    userId = userId,
                    page = page,
                    sortBy = "visitedAt",
                    sortDir = "desc",
                )
                _state.update { current ->
                    val merged = if (append) {
                        (current.items + result.data.items).distinctBy { it.id }
                    } else {
                        result.data.items
                    }
                    current.copy(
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

    private fun observeCache() {
        viewModelScope.launch {
            visitRepository.observeCachedVisitsByUser(userId).collect { cached ->
                if (cached.isNotEmpty()) {
                    _state.update { current ->
                        if (current.items.isEmpty()) current.copy(items = cached) else current
                    }
                }
            }
        }
    }
}
