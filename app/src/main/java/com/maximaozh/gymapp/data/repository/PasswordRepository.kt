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

    /** Загрузить список заявок (Администратор): сеть, при недоступности сервера — кэш. */
    suspend fun refreshResetRequests(
        page: Int = 1,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        search: String? = null,
        sortBy: String? = null,
        sortDir: String? = null,
        isProcessed: Boolean? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
    ): DataWithSource<PagedResponse<ResetRequestListItem>> =
        networkOrCache(
            network = {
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
            },
            cache = {
                if (page != 1) null
                else cachedResetRequestsPage(
                    search = search,
                    isProcessed = isProcessed,
                    dateFrom = dateFrom,
                    dateTo = dateTo,
                )
            },
        )

    /**
     * Офлайн-срез кэша для первой страницы: поиск/фильтр по обработке/даты по сохранённым строкам.
     */
    private suspend fun cachedResetRequestsPage(
        search: String?,
        isProcessed: Boolean?,
        dateFrom: String?,
        dateTo: String?,
    ): DataWithSource<PagedResponse<ResetRequestListItem>>? {
        val cached = resetRequestDao.getAll()
        if (cached.isEmpty()) return null

        val query = search?.trim()?.lowercase().orEmpty()
        val createdFrom = dateFrom?.takeIf { it.isNotBlank() }.orEmpty()
        val createdTo = dateTo?.takeIf { it.isNotBlank() }.orEmpty()
        val items = cached.asSequence()
            .filter { isProcessed == null || it.isProcessed == isProcessed }
            .filter { createdFrom.isEmpty() || (it.createdAt ?: "") >= createdFrom }
            .filter { createdTo.isEmpty() || (it.createdAt ?: "") <= createdTo }
            .filter { request ->
                query.isEmpty() || listOf(request.login, request.fullName, request.email)
                    .any { it.lowercase().contains(query) }
            }
            .map { it.toDto() }
            .toList()

        return DataWithSource(
            data = PagedResponse(
                items = items,
                page = 1,
                pageSize = items.size,
                totalCount = items.size,
            ),
            fromCache = true,
            cachedAt = cached.maxOfOrNull { it.cachedAt },
        )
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
