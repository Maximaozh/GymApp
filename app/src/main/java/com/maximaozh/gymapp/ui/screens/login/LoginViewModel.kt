package com.maximaozh.gymapp.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maximaozh.gymapp.core.ServerConfig
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val serverUrl: String = "",
    val login: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    serverConfig: ServerConfig,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState(serverUrl = serverConfig.serverUrl))
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onServerUrlChange(value: String) {
        _state.value = _state.value.copy(serverUrl = value, error = null)
    }

    fun onLoginChange(value: String) {
        _state.value = _state.value.copy(login = value, error = null)
    }

    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(password = value, error = null)
    }

    fun submit() {
        val current = _state.value
        if (current.isLoading) return

        val serverUrl = current.serverUrl.trim()
        if (ServerConfig.normalize(serverUrl) == null) {
            _state.value = current.copy(
                error = "Укажите корректный адрес сервера, например 192.168.31.21:5175",
            )
            return
        }

        if (current.login.isBlank() || current.password.isBlank()) {
            _state.value = current.copy(error = "Введите логин и пароль")
            return
        }

        _state.value = current.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                authRepository.login(serverUrl, current.login.trim(), current.password)
                // Сессия сохранена → AppNav сам переключится на основной экран.
            } catch (e: ApiException) {
                _state.value = _state.value.copy(isLoading = false, error = loginErrorMessage(e))
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Неожиданная ошибка: ${e.message ?: e::class.simpleName}",
                )
            }
        }
    }

    private fun loginErrorMessage(e: ApiException): String = when {
        e.code == 401 -> "Неверный логин или пароль"
        e.code == 403 -> "Учётная запись деактивирована"
        e.code == 423 -> "Слишком много неудачных попыток. Вход заблокирован на 15 минут"
        e.isNetwork -> "Сервер недоступен. Проверьте адрес сервера и подключение"
        else -> e.message
    }
}
