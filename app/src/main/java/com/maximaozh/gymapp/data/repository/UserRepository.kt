package com.maximaozh.gymapp.data.repository

import com.maximaozh.gymapp.data.local.dao.UserDao
import com.maximaozh.gymapp.data.mapper.toDto
import com.maximaozh.gymapp.data.mapper.toEntity
import com.maximaozh.gymapp.data.remote.ErrorParser
import com.maximaozh.gymapp.data.remote.GymApi
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.dto.ChangeRoleRequest
import com.maximaozh.gymapp.data.remote.dto.ChangeStatusRequest
import com.maximaozh.gymapp.data.remote.dto.ContactsConfirmationRequest
import com.maximaozh.gymapp.data.remote.dto.PagedResponse
import com.maximaozh.gymapp.data.remote.dto.RegisterRequest
import com.maximaozh.gymapp.data.remote.dto.UpdateContactsRequest
import com.maximaozh.gymapp.data.remote.dto.UpdateFullNameRequest
import com.maximaozh.gymapp.data.remote.dto.UserListItem
import com.maximaozh.gymapp.data.remote.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.maximaozh.gymapp.core.SessionStore
import com.maximaozh.gymapp.data.localdata.LocalActionType
import com.maximaozh.gymapp.data.localdata.LocalDataRepository

class UserRepository(
    private val api: GymApi,
    private val userDao: UserDao,
    private val errorParser: ErrorParser,
    private val sessionStore: SessionStore,
    private val localDataRepository: LocalDataRepository,
) {

    /** Кэш карточки пользователя (например, свой профиль без сети). */
    fun observeCachedUser(userId: Int): Flow<UserListItem?> =
        userDao.observeById(userId).map { it?.toDto() }

    suspend fun getCachedUser(userId: Int): UserListItem? = userDao.getById(userId)?.toDto()

    /** Список пользователей (Администратор/Работник): сеть, при недоступности сервера — кэш. */
    suspend fun refreshUsers(
        page: Int = 1,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        search: String? = null,
        sortBy: String? = null,
        sortDir: String? = null,
        isActive: Boolean? = null,
        isLocked: Boolean? = null,
        roleId: Int? = null,
        createdDateFrom: String? = null,
        createdDateTo: String? = null,
    ): DataWithSource<PagedResponse<UserListItem>> =
        networkOrCache(
            network = {
                safeApiCall(errorParser) {
                    val result = api.getUsers(
                        page = page,
                        pageSize = pageSize,
                        search = search?.trim()?.takeIf { it.isNotEmpty() },
                        sortBy = sortBy,
                        sortDir = sortDir,
                        isActive = isActive,
                        isLocked = isLocked,
                        roleId = roleId,
                        createdDateFrom = createdDateFrom,
                        createdDateTo = createdDateTo,
                    )
                    userDao.upsertAll(result.items.map { it.toEntity() })
                    result
                }
            },
            cache = {
                if (page != 1) null
                else cachedUsersPage(
                    search = search,
                    isActive = isActive,
                    isLocked = isLocked,
                    roleId = roleId,
                    createdDateFrom = createdDateFrom,
                    createdDateTo = createdDateTo,
                )
            },
        )

    /** Карточка пользователя: сеть, при недоступности сервера — кэш. */
    suspend fun refreshUser(userId: Int): DataWithSource<UserListItem> =
        networkOrCache(
            network = {
                safeApiCall(errorParser) {
                    val user = api.getUser(userId)
                    userDao.upsert(user.toEntity())
                    user
                }
            },
            cache = {
                userDao.getById(userId)?.let { entity ->
                    DataWithSource(
                        data = entity.toDto(),
                        fromCache = true,
                        cachedAt = entity.cachedAt,
                    )
                }
            },
        )

    /**
     * Офлайн-срез кэша для первой страницы: поиск и фильтры повторяются по сохранённым строкам.
     * null — кэш пуст или задан фильтр по роли (id роли в кэше нет), тогда показываем сетевую ошибку.
     */
    private suspend fun cachedUsersPage(
        search: String?,
        isActive: Boolean?,
        isLocked: Boolean?,
        roleId: Int?,
        createdDateFrom: String?,
        createdDateTo: String?,
    ): DataWithSource<PagedResponse<UserListItem>>? {
        if (roleId != null) return null

        val cached = userDao.getAll()
        if (cached.isEmpty()) return null

        val query = search?.trim()?.lowercase().orEmpty()
        val createdFrom = createdDateFrom?.takeIf { it.isNotBlank() }.orEmpty()
        val createdTo = createdDateTo?.takeIf { it.isNotBlank() }.orEmpty()
        val items = cached.asSequence()
            .filter { user ->
                query.isEmpty() || listOf(
                    user.login,
                    user.email,
                    "${user.lastName} ${user.firstName} ${user.patronymic.orEmpty()}",
                    user.phoneNumber.orEmpty(),
                ).any { it.lowercase().contains(query) }
            }
            .filter { isActive == null || it.isActive == isActive }
            .filter { isLocked == null || (it.lockedUntil != null) == isLocked }
            .filter { createdFrom.isEmpty() || (it.createdAt ?: "") >= createdFrom }
            .filter { createdTo.isEmpty() || (it.createdAt ?: "") <= createdTo }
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

    /** Создание клиента (Администратор/Работник). Возвращает userId. */
    suspend fun register(request: RegisterRequest): Int {
        val userId = safeApiCall(errorParser) { api.register(request).userId }
        logAction(LocalActionType.CLIENT_CREATED, "Клиент №$userId (${request.login})")
        return userId
    }

    suspend fun updateFullName(userId: Int, request: UpdateFullNameRequest) {
        safeApiCall(errorParser) { api.updateFullName(userId, request) }
        logAction(LocalActionType.FULL_NAME_UPDATED, "Пользователь №$userId")
        refreshUserQuietly(userId)
    }

    suspend fun updateContacts(userId: Int, request: UpdateContactsRequest) {
        safeApiCall(errorParser) { api.updateContacts(userId, request) }
        logAction(LocalActionType.CONTACTS_UPDATED, "Пользователь №$userId")
        refreshUserQuietly(userId)
    }

    /** Администратор: подтвердить e-mail/телефон. */
    suspend fun confirmContacts(userId: Int, confirmEmail: Boolean?, confirmPhone: Boolean?) {
        safeApiCall(errorParser) {
            api.confirmContacts(userId, ContactsConfirmationRequest(confirmEmail, confirmPhone))
        }
        logAction(
            LocalActionType.CONTACTS_CONFIRMED,
            "Пользователь №$userId (e-mail: ${confirmEmail == true}, телефон: ${confirmPhone == true})",
        )
        refreshUserQuietly(userId)
    }

    /** Администратор: смена роли (targetRoleId > 1). */
    suspend fun changeRole(userId: Int, targetRoleId: Int) {
        safeApiCall(errorParser) { api.changeRole(userId, ChangeRoleRequest(targetRoleId)) }
        logAction(LocalActionType.ROLE_CHANGED, "Пользователь №$userId → роль id=$targetRoleId")
        refreshUserQuietly(userId)
    }

    /** Администратор: активация/деактивация. */
    suspend fun changeStatus(userId: Int, isActive: Boolean) {
        safeApiCall(errorParser) { api.changeStatus(userId, ChangeStatusRequest(isActive)) }
        logAction(
            LocalActionType.STATUS_CHANGED,
            "Пользователь №$userId: " + if (isActive) "активирован" else "деактивирован",
        )
        refreshUserQuietly(userId)
    }

    /** Запись в локальный журнал действий (не влияет на сетевую логику). */
    private suspend fun logAction(type: LocalActionType, details: String) {
        val actor = sessionStore.userId ?: return
        runCatching { localDataRepository.log(actor, type, details) }
    }

    /** Догрузить карточку после изменения; ошибку сети не показываем — кэш обновится позже. */
    private suspend fun refreshUserQuietly(userId: Int) {
        try {
            refreshUser(userId)
        } catch (e: ApiException) {
            // изменение уже применено на сервере
        }
    }

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}
