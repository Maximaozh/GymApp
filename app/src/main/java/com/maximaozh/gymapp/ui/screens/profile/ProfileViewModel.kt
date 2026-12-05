package com.maximaozh.gymapp.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.dto.UpdateContactsRequest
import com.maximaozh.gymapp.data.remote.dto.UpdateFullNameRequest
import com.maximaozh.gymapp.data.remote.dto.UserListItem
import com.maximaozh.gymapp.data.localdata.LocalDataRepository
import com.maximaozh.gymapp.data.repository.AuthRepository
import com.maximaozh.gymapp.data.repository.UserRepository
import com.maximaozh.gymapp.ui.components.UiEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserListItem? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    /** true — данные взяты из кэша, потому что сервер недоступен. */
    val isOffline: Boolean = false,
    val cachedAt: Long? = null,
)

class ProfileViewModel(
    private val userId: Int,
    private val userRepository: UserRepository,
    private val localDataRepository: LocalDataRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)

    /** Разовые сообщения об успехе/ошибке сохранения. */
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        observeCache()
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val result = userRepository.refreshUser(userId)
                _state.update {
                    it.copy(
                        profile = result.data,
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

    fun updateFullName(firstName: String, lastName: String, patronymic: String) {
        if (_state.value.isSaving) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            try {
                userRepository.updateFullName(
                    userId = userId,
                    request = UpdateFullNameRequest(
                        firstName = firstName.trim(),
                        lastName = lastName.trim(),
                        patronymic = patronymic.trim(),
                    ),
                )
                val cached = userRepository.getCachedUser(userId)
                _state.update {
                    it.copy(
                        isSaving = false,
                        profile = cached ?: it.profile,
                        isOffline = false,
                        cachedAt = null,
                    )
                }
                _events.tryEmit(UiEvent.Message("ФИО обновлено"))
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

    fun updateContacts(email: String, phoneNumber: String) {
        if (_state.value.isSaving) return

        val request = UpdateContactsRequest(
            email = email.trim().ifBlank { null },
            phoneNumber = phoneNumber.trim().ifBlank { null },
        )

        if (request.email == null && request.phoneNumber == null) {
            _events.tryEmit(UiEvent.Error("Укажите e-mail или телефон"))
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            try {
                userRepository.updateContacts(userId = userId, request = request)
                val cached = userRepository.getCachedUser(userId)
                _state.update {
                    it.copy(
                        isSaving = false,
                        profile = cached ?: it.profile,
                        isOffline = false,
                        cachedAt = null,
                    )
                }
                _events.tryEmit(
                    UiEvent.Message("Контакты обновлены. Подтверждение сброшено — требуется администратор."),
                )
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

    /** Полная очистка локальных данных текущего пользователя (заметки и журнал). */
    fun clearLocalData() {
        viewModelScope.launch {
            try {
                localDataRepository.clearForUser(userId)
                _events.tryEmit(UiEvent.Message("Локальные данные очищены"))
            } catch (e: Exception) {
                _events.tryEmit(UiEvent.Error("Не удалось очистить: ${e.message ?: e::class.simpleName}"))
            }
        }
    }

    private fun observeCache() {
        viewModelScope.launch {
            userRepository.observeCachedUser(userId).collect { cached ->
                if (cached != null) {
                    _state.update { current ->
                        if (current.profile == null) current.copy(profile = cached) else current
                    }
                }
            }
        }
    }
}
