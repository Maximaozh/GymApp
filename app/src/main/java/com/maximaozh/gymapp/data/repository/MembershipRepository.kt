package com.maximaozh.gymapp.data.repository

import com.maximaozh.gymapp.data.local.dao.MembershipDao
import com.maximaozh.gymapp.data.mapper.toDto
import com.maximaozh.gymapp.data.mapper.toEntity
import com.maximaozh.gymapp.data.remote.ApiException
import com.maximaozh.gymapp.data.remote.ErrorParser
import com.maximaozh.gymapp.data.remote.GymApi
import com.maximaozh.gymapp.data.remote.dto.CreateMembershipRequest
import com.maximaozh.gymapp.data.remote.dto.ExtendMembershipRequest
import com.maximaozh.gymapp.data.remote.dto.MembershipListItem
import com.maximaozh.gymapp.data.remote.dto.PagedResponse
import com.maximaozh.gymapp.core.SessionStore
import com.maximaozh.gymapp.data.localdata.LocalActionType
import com.maximaozh.gymapp.data.localdata.LocalDataRepository
import com.maximaozh.gymapp.data.remote.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MembershipRepository(
    private val api: GymApi,
    private val membershipDao: MembershipDao,
    private val errorParser: ErrorParser,
    private val sessionStore: SessionStore,
    private val localDataRepository: LocalDataRepository,
) {

    val cachedMemberships: Flow<List<MembershipListItem>> =
        membershipDao.observeAll().map { list -> list.map { it.toDto() } }

    fun observeCachedMembershipsByUser(userId: Int): Flow<List<MembershipListItem>> =
        membershipDao.observeByUser(userId).map { list -> list.map { it.toDto() } }

    /** Последний известный абонемент пользователя (Главная клиента / карточка). */
    fun observeCachedLatestMembership(userId: Int): Flow<MembershipListItem?> =
        membershipDao.observeLatestByUser(userId).map { it?.toDto() }

    /** Список абонементов (Администратор/Работник): сеть + кэш. */
    suspend fun refreshMemberships(
        page: Int = 1,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        search: String? = null,
        sortBy: String? = null,
        sortDir: String? = null,
        userId: Int? = null,
        isCancelled: Boolean? = null,
        isActive: Boolean? = null,
        isUsed: Boolean? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
    ): PagedResponse<MembershipListItem> =
        safeApiCall(errorParser) {
            val result = api.getMemberships(
                page = page,
                pageSize = pageSize,
                search = search?.trim()?.takeIf { it.isNotEmpty() },
                sortBy = sortBy,
                sortDir = sortDir,
                userId = userId,
                isCancelled = isCancelled,
                isActive = isActive,
                isUsed = isUsed,
                dateFrom = dateFrom,
                dateTo = dateTo,
            )
            membershipDao.upsertAll(result.items.map { it.toEntity() })
            result
        }

    /**
     * Активный абонемент пользователя (по статусу, без проверки дат/лимита).
     * null — абонемента нет (404), остальные ошибки пробрасываются.
     */
    suspend fun refreshActiveMembership(userId: Int): MembershipListItem? =
        try {
            safeApiCall(errorParser) {
                val membership = api.getActiveMembership(userId)
                membershipDao.upsertAll(listOf(membership.toEntity()))
                membership
            }
        } catch (e: ApiException) {
            if (e.isNotFound) null else throw e
        }

    /** Создать абонемент. Возвращает id нового абонемента. */
    suspend fun createMembership(request: CreateMembershipRequest): Int {
        val id = safeApiCall(errorParser) { api.createMembership(request).id }
        logAction(LocalActionType.MEMBERSHIP_CREATED, "Абонемент №$id для пользователя №${request.userId}")
        return id
    }

    /** Продлить/изменить лимит (ключ targetdate — в DTO уже учтён). */
    suspend fun extendMembership(membershipId: Int, request: ExtendMembershipRequest) {
        safeApiCall(errorParser) { api.extendMembership(membershipId, request) }
        logAction(LocalActionType.MEMBERSHIP_EXTENDED, "Абонемент №$membershipId")
    }

    /** Запись в локальный журнал действий (не влияет на сетевую логику). */
    private suspend fun logAction(type: LocalActionType, details: String) {
        val actor = sessionStore.userId ?: return
        runCatching { localDataRepository.log(actor, type, details) }
    }

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}
