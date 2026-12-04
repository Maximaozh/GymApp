package com.maximaozh.gymapp.ui.screens.memberships

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.dto.CreateMembershipRequest
import com.maximaozh.gymapp.data.remote.dto.MembershipTypeDto
import com.maximaozh.gymapp.data.repository.AuthRepository
import com.maximaozh.gymapp.data.repository.DictionaryRepository
import com.maximaozh.gymapp.data.repository.MembershipRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

data class CreateMembershipUiState(
    val types: List<MembershipTypeDto> = emptyList(),
    val selectedTypeId: Int? = null,
    val activeUntilMillis: Long? = null,
    val visitsLimit: String = "12",
    val isLoading: Boolean = false,
    val error: String? = null,
    val createdMembershipId: Int? = null,
)

class CreateMembershipViewModel(
    private val userId: Int,
    private val membershipRepository: MembershipRepository,
    private val dictionaryRepository: DictionaryRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CreateMembershipUiState())
    val state: StateFlow<CreateMembershipUiState> = _state.asStateFlow()

    init {
        observeTypes()
        refreshTypes()
    }

    fun onTypeSelected(typeId: Int) {
        _state.update { it.copy(selectedTypeId = typeId, error = null) }
    }

    fun onDateSelected(millis: Long) {
        _state.update { it.copy(activeUntilMillis = millis, error = null) }
    }

    fun onLimitChange(value: String) {
        _state.update { it.copy(visitsLimit = value.filter { ch -> ch.isDigit() }, error = null) }
    }

    fun submit() {
        val current = _state.value
        if (current.isLoading) return

        val typeId = current.selectedTypeId
        val dateMillis = current.activeUntilMillis
        val limit = current.visitsLimit.toIntOrNull()

        val validationError = when {
            typeId == null -> "Выберите тип абонемента"
            dateMillis == null -> "Укажите дату окончания"
            !Instant.ofEpochMilli(dateMillis).isAfter(Instant.now()) -> "Дата окончания должна быть в будущем"
            limit == null -> "Укажите лимит посещений"
            limit !in 1..5000 -> "Лимит: от 1 до 5000"
            else -> null
        }

        if (validationError != null) {
            _state.update { it.copy(error = validationError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val id = membershipRepository.createMembership(
                    CreateMembershipRequest(
                        userId = userId,
                        typeId = typeId!!,
                        activeUntil = Instant.ofEpochMilli(dateMillis!!).toString(),
                        visitsLimit = limit!!,
                    ),
                )
                _state.update { it.copy(isLoading = false, createdMembershipId = id) }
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

    private fun observeTypes() {
        viewModelScope.launch {
            dictionaryRepository.membershipTypes.collect { types ->
                _state.update { current ->
                    current.copy(
                        types = types,
                        selectedTypeId = current.selectedTypeId ?: types.firstOrNull()?.id,
                    )
                }
            }
        }
    }

    private fun refreshTypes() {
        viewModelScope.launch {
            try {
                dictionaryRepository.refreshMembershipTypes()
            } catch (e: ApiException) {
                if (e.isUnauthorized) authRepository.forceLogout()
            }
        }
    }
}
