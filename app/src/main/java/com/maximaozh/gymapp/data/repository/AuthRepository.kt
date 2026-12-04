package com.maximaozh.gymapp.data.repository

import com.maximaozh.gymapp.core.AuthEvent
import com.maximaozh.gymapp.core.ServerConfig
import com.maximaozh.gymapp.core.Session
import com.maximaozh.gymapp.core.SessionStore
import com.maximaozh.gymapp.data.local.GymDatabase
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.ErrorParser
import com.maximaozh.gymapp.data.remote.GymApi
import com.maximaozh.gymapp.data.remote.dto.LoginRequest
import com.maximaozh.gymapp.data.remote.safeApiCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext

class AuthRepository(
    private val api: GymApi,
    private val serverConfig: ServerConfig,
    private val sessionStore: SessionStore,
    private val database: GymDatabase,
    private val errorParser: ErrorParser,
) {

    val session: StateFlow<Session?> get() = sessionStore.session
    val currentSession: Session? get() = sessionStore.current
    val userId: Int? get() = sessionStore.userId
    val isLoggedIn: Boolean get() = sessionStore.isLoggedIn

    private val _events = MutableSharedFlow<AuthEvent>(extraBufferCapacity = 1)

    /** Разовые события входа/выхода — подписывается AppNav. */
    val events: SharedFlow<AuthEvent> = _events.asSharedFlow()

    /**
     * Вход. Если адрес сервера указан — сохраняется сразу, чтобы запрос ушёл по нему.
     * Ошибки: 401 — неверный логин/пароль, 403 — учётка деактивирована, 423 — блокировка.
     */
    suspend fun login(serverUrl: String?, login: String, password: String): Session {
        if (!serverUrl.isNullOrBlank()) {
            val normalized = ServerConfig.normalize(serverUrl)
                ?: throw ApiException(400, "Некорректный адрес сервера")
            serverConfig.serverUrl = normalized
        }

        val response = safeApiCall(errorParser) {
            api.login(LoginRequest(login = login.trim(), password = password))
        }

        val user = response.user
            ?: throw ApiException(400, "Сервер вернул некорректный ответ")

        val session = Session(
            token = response.token,
            userId = user.id,
            role = user.role,
            login = login.trim(),
            email = user.email,
            fullName = listOf(user.lastName, user.firstName)
                .filter { it.isNotBlank() }
                .joinToString(" "),
            expiresAt = response.expiresAt,
            sessionId = response.sessionId,
        )

        clearCache()
        sessionStore.save(session)
        return session
    }

    /** Выход: отзывает сессию на сервере (если получится), затем всегда чистит локальные данные. */
    suspend fun logout() {
        try {
            safeApiCall(errorParser) { api.logout() }
        } catch (e: ApiException) {
            // сессия могла быть уже отозвана — выход всё равно должен состояться
        }
        sessionStore.clear()
        clearCache()
        _events.tryEmit(AuthEvent.LoggedOut)
    }

    private suspend fun clearCache() {
        withContext(Dispatchers.IO) { database.clearAllTables() }
    }

    suspend fun forceLogout() {
        sessionStore.clear()
        clearCache()
        _events.tryEmit(AuthEvent.SessionExpired)
    }
}
