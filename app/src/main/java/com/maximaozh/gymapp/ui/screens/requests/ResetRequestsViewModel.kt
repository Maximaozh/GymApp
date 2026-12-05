package com.maximaozh.gymapp.ui.screens.requests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.dto.ResetRequestListItem
import com.maximaozh.gymapp.data.repository.AuthRepository
import com.maximaozh.gymapp.data.repository.PasswordRepository
import com.maximaozh.gymapp.ui.components.UiEvent
import com.maximaozh.gymapp.ui.util.Validators
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResetRequestsUiState(
    val items: List<ResetRequestListItem> = emptyList(),
    val totalCount: Int = 0,
    val page: Int = 1,
    val onlyUnprocessed: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSaving: Boolean = false,
    /** true — данные взяты из кэша, потому что сервер недоступен. */
    val isOffline: Boolean = false,
    val cachedAt: Long? = null,
)

class ResetRequestsViewModel(
    private val passwordRepository: PasswordRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ResetRequestsUiState())
    val state: StateFlow<ResetRequestsUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)

    /** Разовые сообщения об установке пароля. */
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    fun onFilterChange(onlyUnprocessed: Boolean) {
        if (_state.value.onlyUnprocessed == onlyUnprocessed) return
        _state.update { it.copy(onlyUnprocessed = onlyUnprocessed) }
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

    /** Установить новый пароль. Сервер закроет заявку и отзовёт все сессии пользователя. */
    fun setPassword(userId: Int, newPassword: String) {
        if (_state.value.isSaving) return

        val validationError = Validators.password(newPassword)
        if (validationError != null) {
            _events.tryEmit(UiEvent.Error(validationError))
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            try {
                passwordRepository.changePassword(userId, newPassword)
                _state.update { it.copy(isSaving = false) }
                _events.tryEmit(
                    UiEvent.Message("Пароль установлен. Сессии пользователя отозваны, заявка закрыта."),
                )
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
                val result = passwordRepository.refreshResetRequests(
                    page = page,
                    sortBy = "createdAt",
                    sortDir = "desc",
                    isProcessed = if (current.onlyUnprocessed) false else null,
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
}
