package com.maximaozh.gymapp.ui.screens.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.dto.CoachDto
import com.maximaozh.gymapp.data.remote.dto.MembershipListItem
import com.maximaozh.gymapp.data.remote.dto.RoleDto
import com.maximaozh.gymapp.data.remote.dto.UserListItem
import com.maximaozh.gymapp.data.repository.AuthRepository
import com.maximaozh.gymapp.data.repository.DictionaryRepository
import com.maximaozh.gymapp.data.repository.MembershipRepository
import com.maximaozh.gymapp.data.repository.UserRepository
import com.maximaozh.gymapp.data.repository.VisitRepository
import com.maximaozh.gymapp.ui.components.UiEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.maximaozh.gymapp.data.localdata.LocalDataRepository
import com.maximaozh.gymapp.data.localdata.entity.LocalNoteEntity

data class ClientDetailsUiState(
    val profile: UserListItem? = null,
    val membership: MembershipListItem? = null,
    val membershipLoaded: Boolean = false,
    val roles: List<RoleDto> = emptyList(),
    val coaches: List<CoachDto> = emptyList(),
    val notes: List<LocalNoteEntity> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    /** true — данные взяты из кэша, потому что сервер недоступен. */
    val isOffline: Boolean = false,
    val cachedAt: Long? = null,
)

class ClientDetailsViewModel(
    private val userId: Int,
    private val userRepository: UserRepository,
    private val membershipRepository: MembershipRepository,
    private val dictionaryRepository: DictionaryRepository,
    private val visitRepository: VisitRepository,
    private val actorUserId: Int,
    private val localDataRepository: LocalDataRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ClientDetailsUiState())
    val state: StateFlow<ClientDetailsUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)

    /** Разовые сообщения о результатах действий персонала. */
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        observeCache()
        observeRoles()
        observeCoaches()
        observeNotes()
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
                        membership = membershipResult.data,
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

        // Справочники нужны только для действий персонала — грузим «тихо»
        viewModelScope.launch { runCatching { dictionaryRepository.refreshRoles() } }
        viewModelScope.launch { runCatching { dictionaryRepository.refreshCoaches() } }
    }

    /** Отметка посещения (Администратор/Работник). coachId = null — без тренера. */
    fun checkIn(coachId: Int?) {
        runAction("Посещение отмечено") { visitRepository.checkIn(userId, coachId) }
    }

    fun changeRole(targetRoleId: Int) {
        runAction("Роль изменена") { userRepository.changeRole(userId, targetRoleId) }
    }

    fun changeStatus(isActive: Boolean) {
        val message = if (isActive) "Пользователь активирован" else "Пользователь деактивирован"
        runAction(message) { userRepository.changeStatus(userId, isActive) }
    }

    fun confirmContacts(confirmEmail: Boolean?, confirmPhone: Boolean?) {
        runAction("Контакты подтверждены") {
            userRepository.confirmContacts(userId, confirmEmail, confirmPhone)
        }
    }

    /** Локальная заметка об этом клиенте (на сервер не отправляется). */
    fun addNote(text: String) {
        viewModelScope.launch {
            localDataRepository.addNote(
                ownerUserId = actorUserId,
                targetUserId = userId,
                targetTitle = _state.value.profile?.fullName,
                text = text,
            )
        }
    }

    fun deleteNote(noteId: Long) {
        val note = _state.value.notes.firstOrNull { it.id == noteId } ?: return
        viewModelScope.launch { localDataRepository.deleteNote(note) }
    }

    private fun runAction(successMessage: String, block: suspend () -> Unit) {
        if (_state.value.isSaving) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            try {
                block()
                _state.update { it.copy(isSaving = false) }
                _events.tryEmit(UiEvent.Message(successMessage))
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
                        if (!current.membershipLoaded) current.copy(membership = cached) else current
                    }
                }
            }
        }
    }

    private fun observeRoles() {
        viewModelScope.launch {
            dictionaryRepository.roles.collect { roles ->
                _state.update { it.copy(roles = roles) }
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

    private fun observeNotes() {
        viewModelScope.launch {
            localDataRepository.observeClientNotes(actorUserId, userId).collect { notes ->
                _state.update { it.copy(notes = notes) }
            }
        }
    }
}
