package com.maximaozh.gymapp.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.dto.MembershipListItem
import com.maximaozh.gymapp.data.remote.dto.UserListItem
import com.maximaozh.gymapp.data.repository.AuthRepository
import com.maximaozh.gymapp.data.repository.MembershipRepository
import com.maximaozh.gymapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val profile: UserListItem? = null,
    val activeMembership: MembershipListItem? = null,
    /** true — ответ по абонементу уже получен (в т.ч. 404 «нет активного»). */
    val membershipLoaded: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    /** true — данные взяты из кэша, потому что сервер недоступен. */
    val isOffline: Boolean = false,
    val cachedAt: Long? = null,
)

class HomeViewModel(
    private val userId: Int,
    private val userRepository: UserRepository,
    private val membershipRepository: MembershipRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        observeCache()
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val profileResult = userRepository.refreshUser(userId)
                val membershipResult = membershipRepository.refreshActiveMembership(userId)
                _state.update {
                    it.copy(
                        profile = profileResult.data,
                        activeMembership = membershipResult.data,
                        membershipLoaded = true,
                        isLoading = false,
                        error = null,
                        isOffline = profileResult.fromCache || membershipResult.fromCache,
                        cachedAt = listOfNotNull(profileResult.cachedAt, membershipResult.cachedAt).maxOrNull(),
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

    /** Пока сеть грузится (или недоступна) показываем справочный кэш. */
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
        viewModelScope.launch {
            membershipRepository.observeCachedLatestMembership(userId).collect { cached ->
                if (cached != null) {
                    _state.update { current ->
                        if (!current.membershipLoaded && current.activeMembership == null) {
                            current.copy(activeMembership = cached)
                        } else {
                            current
                        }
                    }
                }
            }
        }
    }
}
