package com.maximaozh.gymapp.ui.screens.clients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.dto.RegisterRequest
import com.maximaozh.gymapp.data.repository.AuthRepository
import com.maximaozh.gymapp.data.repository.UserRepository
import com.maximaozh.gymapp.ui.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ClientFormField {
    LAST_NAME, FIRST_NAME, PATRONYMIC, EMAIL, PHONE, LOGIN, PASSWORD, PASSWORD_CONFIRM,
}

data class CreateClientUiState(
    val lastName: String = "",
    val firstName: String = "",
    val patronymic: String = "",
    val email: String = "",
    val phone: String = "",
    val login: String = "",
    val password: String = "",
    val passwordConfirm: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val createdUserId: Int? = null,
)

class CreateClientViewModel(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CreateClientUiState())
    val state: StateFlow<CreateClientUiState> = _state.asStateFlow()

    fun onFieldChange(field: ClientFormField, value: String) {
        _state.update { current ->
            when (field) {
                ClientFormField.LAST_NAME -> current.copy(lastName = value, error = null)
                ClientFormField.FIRST_NAME -> current.copy(firstName = value, error = null)
                ClientFormField.PATRONYMIC -> current.copy(patronymic = value, error = null)
                ClientFormField.EMAIL -> current.copy(email = value, error = null)
                ClientFormField.PHONE -> current.copy(phone = value, error = null)
                ClientFormField.LOGIN -> current.copy(login = value, error = null)
                ClientFormField.PASSWORD -> current.copy(password = value, error = null)
                ClientFormField.PASSWORD_CONFIRM -> current.copy(passwordConfirm = value, error = null)
            }
        }
    }

    fun submit() {
        val current = _state.value
        if (current.isLoading) return

        val validationError = Validators.name(current.lastName, "Фамилия")
            ?: Validators.name(current.firstName, "Имя")
            ?: Validators.name(current.patronymic, "Отчество", required = false)
            ?: Validators.email(current.email)
            ?: Validators.phone(current.phone)
            ?: Validators.login(current.login)
            ?: Validators.password(current.password)
            ?: Validators.passwordConfirm(current.password, current.passwordConfirm)

        if (validationError != null) {
            _state.update { it.copy(error = validationError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val userId = userRepository.register(
                    RegisterRequest(
                        firstName = current.firstName.trim(),
                        lastName = current.lastName.trim(),
                        patronymic = current.patronymic.trim().ifBlank { null },
                        email = current.email.trim(),
                        phoneNumber = current.phone.trim().ifBlank { null },
                        login = current.login.trim(),
                        password = current.password,
                    ),
                )
                _state.update { it.copy(isLoading = false, createdUserId = userId) }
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
