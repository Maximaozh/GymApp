package com.maximaozh.gymapp.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.dto.UpdateContactsRequest
import com.maximaozh.gymapp.data.remote.dto.UpdateFullNameRequest
import com.maximaozh.gymapp.data.remote.dto.UserListItem
import com.maximaozh.gymapp.data.repository.AuthRepository
import com.maximaozh.gymapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserListItem? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val saveError: String? = null,
    val message: String? = null,
)

class ProfileViewModel(
    private val userId: Int,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        observeCache()
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val profile = userRepository.refreshUser(userId)
                _state.update { it.copy(profile = profile, isLoading = false, error = null) }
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
            _state.update { it.copy(isSaving = true, saveError = null, message = null) }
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
                        message = "ФИО обновлено",
                    )
                }
            } catch (e: ApiException) {
                if (e.isUnauthorized) {
                    authRepository.forceLogout()
                    return@launch
                }
                _state.update { it.copy(isSaving = false, saveError = e.message) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSaving = false,
                        saveError = "Неожиданная ошибка: ${e.message ?: e::class.simpleName}",
                    )
                }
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
            _state.update { it.copy(saveError = "Укажите e-mail или телефон") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, saveError = null, message = null) }
            try {
                userRepository.updateContacts(userId = userId, request = request)
                val cached = userRepository.getCachedUser(userId)
                _state.update {
                    it.copy(
                        isSaving = false,
                        profile = cached ?: it.profile,
                        message = "Контакты обновлены. Подтверждение сброшено — требуется администратор.",
                    )
                }
            } catch (e: ApiException) {
                if (e.isUnauthorized) {
                    authRepository.forceLogout()
                    return@launch
                }
                _state.update { it.copy(isSaving = false, saveError = e.message) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSaving = false,
                        saveError = "Неожиданная ошибка: ${e.message ?: e::class.simpleName}",
                    )
                }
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
