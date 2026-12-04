package com.maximaozh.gymapp.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.repository.PasswordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ForgotPasswordUiState(
    val login: String = "",
    val isLoading: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

class ForgotPasswordViewModel(
    private val passwordRepository: PasswordRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ForgotPasswordUiState())
    val state: StateFlow<ForgotPasswordUiState> = _state.asStateFlow()

    fun onLoginChange(value: String) {
        _state.value = _state.value.copy(login = value, error = null, message = null)
    }

    fun submit() {
        val current = _state.value
        if (current.isLoading) return
        if (current.login.isBlank()) {
            _state.value = current.copy(error = "Введите логин")
            return
        }

        _state.value = current.copy(isLoading = true, error = null, message = null)

        viewModelScope.launch {
            try {
                val message = passwordRepository.forgotPassword(current.login)
                _state.value = _state.value.copy(isLoading = false, message = message)
            } catch (e: ApiException) {
                _state.value = _state.value.copy(isLoading = false, error = e.message)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Неожиданная ошибка: ${e.message ?: e::class.simpleName}",
                )
            }
        }
    }
}
