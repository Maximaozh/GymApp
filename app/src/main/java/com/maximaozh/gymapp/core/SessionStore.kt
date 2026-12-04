package com.maximaozh.gymapp.core

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object Roles {
    const val ADMIN = "Администратор"
    const val STAFF = "Работник"
    const val CLIENT = "Клиент"
}

data class Session(
    val token: String,
    val userId: Int,
    val role: String,
    val login: String,
    val email: String,
    val fullName: String,
    val expiresAt: String? = null,
    val sessionId: Int? = null,
) {
    val isAdmin: Boolean get() = role == Roles.ADMIN
    val isStaff: Boolean get() = role == Roles.ADMIN || role == Roles.STAFF
    val isClient: Boolean get() = role == Roles.CLIENT
}

class SessionStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _session = MutableStateFlow(readSession())

    val session: StateFlow<Session?> = _session.asStateFlow()

    val current: Session? get() = _session.value
    val token: String? get() = _session.value?.token
    val userId: Int? get() = _session.value?.userId
    val isLoggedIn: Boolean get() = _session.value != null

    fun save(session: Session) {
        prefs.edit()
            .putString(KEY_TOKEN, session.token)
            .putInt(KEY_USER_ID, session.userId)
            .putString(KEY_ROLE, session.role)
            .putString(KEY_LOGIN, session.login)
            .putString(KEY_EMAIL, session.email)
            .putString(KEY_FULL_NAME, session.fullName)
            .putString(KEY_EXPIRES_AT, session.expiresAt)
            .putInt(KEY_SESSION_ID, session.sessionId ?: -1)
            .apply()
        _session.value = session
    }

    fun clear() {
        prefs.edit().clear().apply()
        _session.value = null
    }

    private fun readSession(): Session? {
        val token = prefs.getString(KEY_TOKEN, null) ?: return null
        val userId = prefs.getInt(KEY_USER_ID, -1)
        if (userId <= 0) return null

        val role = prefs.getString(KEY_ROLE, null).orEmpty()
        return Session(
            token = token,
            userId = userId,
            role = role.ifBlank { Roles.CLIENT },
            login = prefs.getString(KEY_LOGIN, "").orEmpty(),
            email = prefs.getString(KEY_EMAIL, "").orEmpty(),
            fullName = prefs.getString(KEY_FULL_NAME, "").orEmpty(),
            expiresAt = prefs.getString(KEY_EXPIRES_AT, null),
            sessionId = prefs.getInt(KEY_SESSION_ID, -1).takeIf { it > 0 },
        )
    }

    private companion object {
        const val PREFS_NAME = "gym_session"
        const val KEY_TOKEN = "token"
        const val KEY_USER_ID = "user_id"
        const val KEY_ROLE = "role"
        const val KEY_LOGIN = "login"
        const val KEY_EMAIL = "email"
        const val KEY_FULL_NAME = "full_name"
        const val KEY_EXPIRES_AT = "expires_at"
        const val KEY_SESSION_ID = "session_id"
    }
}
