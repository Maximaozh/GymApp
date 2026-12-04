package com.maximaozh.gymapp.data.repository

import com.maximaozh.gymapp.data.local.dao.ResetRequestDao
import com.maximaozh.gymapp.data.mapper.toDto
import com.maximaozh.gymapp.data.mapper.toEntity
import com.maximaozh.gymapp.data.remote.ErrorParser
import com.maximaozh.gymapp.data.remote.GymApi
import com.maximaozh.gymapp.data.remote.dto.ChangePasswordRequest
import com.maximaozh.gymapp.data.remote.dto.ForgotPasswordRequest
import com.maximaozh.gymapp.data.remote.dto.PagedResponse
import com.maximaozh.gymapp.data.remote.dto.ResetRequestListItem
import com.maximaozh.gymapp.core.SessionStore
import com.maximaozh.gymapp.data.localdata.LocalActionType
import com.maximaozh.gymapp.data.localdata.LocalDataRepository
import com.maximaozh.gymapp.data.remote.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PasswordRepository(
    private val api: GymApi,
    private val resetRequestDao: ResetRequestDao,
    private val errorParser: ErrorParser,
    private val sessionStore: SessionStore,
    private val localDataRepository: LocalDataRepository,
) {

    /** Справочный кэш заявок («такая заявка была»), доступен без сети. */
    val cachedResetRequests: Flow<List<ResetRequestListItem>> =
        resetRequestDao.observeAll().map { list -> list.map { it.toDto() } }

    /** Анонимно. Всегда успешный ответ «если логин существует…». */
    suspend fun forgotPassword(login: String): String =
        safeApiCall(errorParser) {
            api.forgotPassword(ForgotPasswordRequest(login = login.trim())).message
                ?: "Если логин существует, заявка на сброс создана"
        }

    /** Загрузить список заявок (Администратор) и обновить кэш. */
    suspend fun refreshResetRequests(
        page: Int = 1,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        search: String? = null,
        sortBy: String? = null,
        sortDir: String? = null,
        isProcessed: Boolean? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
    ): PagedResponse<ResetRequestListItem> =
        safeApiCall(errorParser) {
            val result = api.getPasswordResetRequests(
                page = page,
                pageSize = pageSize,
                search = search?.trim()?.takeIf { it.isNotEmpty() },
                sortBy = sortBy,
                sortDir = sortDir,
                isProcessed = isProcessed,
                dateFrom = dateFrom,
                dateTo = dateTo,
            )
            resetRequestDao.upsertAll(result.items.map { it.toEntity() })
            result
        }

    /** Установить новый пароль пользователю (Администратор). */
    suspend fun changePassword(userId: Int, newPassword: String) {
        safeApiCall(errorParser) {
            api.changePassword(userId, ChangePasswordRequest(password = newPassword))
        }
        logAction(LocalActionType.PASSWORD_CHANGED, "Пользователь №$userId")
    }

    /** Запись в локальный журнал действий (не влияет на сетевую логику). */
    private suspend fun logAction(type: LocalActionType, details: String) {
        val actor = sessionStore.userId ?: return
        runCatching { localDataRepository.log(actor, type, details) }
    }

    private companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}
