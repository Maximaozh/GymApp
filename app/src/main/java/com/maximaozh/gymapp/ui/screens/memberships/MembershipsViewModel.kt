package com.maximaozh.gymapp.ui.screens.memberships

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.dto.ExtendMembershipRequest
import com.maximaozh.gymapp.data.remote.dto.MembershipListItem
import com.maximaozh.gymapp.data.repository.AuthRepository
import com.maximaozh.gymapp.data.repository.MembershipRepository
import com.maximaozh.gymapp.ui.components.UiEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

enum class MembershipFilter { ALL, ACTIVE, CANCELLED, USED }

data class MembershipsUiState(
    val items: List<MembershipListItem> = emptyList(),
    val totalCount: Int = 0,
    val page: Int = 1,
    val search: String = "",
    val filter: MembershipFilter = MembershipFilter.ALL,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSaving: Boolean = false,
    /** true — данные взяты из кэша, потому что сервер недоступен. */
    val isOffline: Boolean = false,
    val cachedAt: Long? = null,
)

class MembershipsViewModel(
    private val membershipRepository: MembershipRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MembershipsUiState())
    val state: StateFlow<MembershipsUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)

    /** Разовые сообщения о продлении/изменении лимита. */
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var searchJob: Job? = null

    fun onSearchChange(value: String) {
        _state.update { it.copy(search = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadPage(page = 1, append = false)
        }
    }

    fun onFilterChange(filter: MembershipFilter) {
        if (_state.value.filter == filter) return
        _state.update { it.copy(filter = filter) }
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

    /** Продление/изменение лимита. Хотя бы один параметр должен быть задан. */
    fun extend(membershipId: Int, targetDateMillis: Long?, limitText: String) {
        if (_state.value.isSaving) return

        val limit = limitText.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()

        val validationError = when {
            limitText.isNotBlank() && limit == null -> "Лимит: введите число"
            limit != null && limit !in 1..4999 -> "Лимит: от 1 до 4999"
            targetDateMillis == null && limit == null -> "Укажите новую дату или лимит"
            targetDateMillis != null && !Instant.ofEpochMilli(targetDateMillis).isAfter(Instant.now()) ->
                "Дата должна быть в будущем"
            else -> null
        }

        if (validationError != null) {
            _events.tryEmit(UiEvent.Error(validationError))
            return
        }

        val targetDate = targetDateMillis?.let { Instant.ofEpochMilli(it).toString() }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            try {
                membershipRepository.extendMembership(
                    membershipId = membershipId,
                    request = ExtendMembershipRequest(targetDate = targetDate, targetLimit = limit),
                )
                _state.update { it.copy(isSaving = false) }
                _events.tryEmit(UiEvent.Message("Абонемент обновлён"))
                refresh()
            } catch (e: ApiException) {
                if (e.isUnauthorized) {
                    authRepository.forceLogout()
                    return@launch
                }
                _state.update { it.copy(isSaving = false) }
                _events.tryEmit(UiEvent.Error(e.message))
            } catch (e: Exception) {
                _state.update { it.copy(isSaving = false) }
                _events.tryEmit(UiEvent.Error("Неожиданная ошибка: ${e.message ?: e::class.simpleName}"))
            }
        }
    }

    private fun loadPage(page: Int, append: Boolean) {
        val current = _state.value
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val result = membershipRepository.refreshMemberships(
                    page = page,
                    search = current.search,
                    sortBy = "startDate",
                    sortDir = "desc",
                    isActive = if (current.filter == MembershipFilter.ACTIVE) true else null,
                    isCancelled = if (current.filter == MembershipFilter.CANCELLED) true else null,
                    isUsed = if (current.filter == MembershipFilter.USED) true else null,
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

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
