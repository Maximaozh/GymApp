package com.maximaozh.gymapp.data.repository

import com.maximaozh.gymapp.data.local.dao.VisitDao
import com.maximaozh.gymapp.data.mapper.toDto
import com.maximaozh.gymapp.data.mapper.toEntity
import com.maximaozh.gymapp.data.remote.ErrorParser
import com.maximaozh.gymapp.data.remote.GymApi
import com.maximaozh.gymapp.data.remote.dto.CheckInRequest
import com.maximaozh.gymapp.data.remote.dto.PagedResponse
import com.maximaozh.gymapp.data.remote.dto.VisitListItem
import com.maximaozh.gymapp.core.SessionStore
import com.maximaozh.gymapp.data.localdata.LocalActionType
import com.maximaozh.gymapp.data.localdata.LocalDataRepository
import com.maximaozh.gymapp.data.remote.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VisitRepository(
    private val api: GymApi,
    private val visitDao: VisitDao,
    private val errorParser: ErrorParser,
    private val sessionStore: SessionStore,
    private val localDataRepository: LocalDataRepository,
) {

    val cachedVisits: Flow<List<VisitListItem>> =
        visitDao.observeAll().map { list -> list.map { it.toDto() } }

    fun observeCachedVisitsByUser(userId: Int): Flow<List<VisitListItem>> =
        visitDao.observeByUser(userId).map { list -> list.map { it.toDto() } }

    /** Журнал посещений (Администратор/Работник): сеть, при недоступности сервера — кэш. */
    suspend fun refreshVisits(
        page: Int = 1,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        search: String? = null,
        sortBy: String? = null,
        sortDir: String? = null,
        userId: Int? = null,
        membershipId: Int? = null,
        coachId: Int? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
    ): DataWithSource<PagedResponse<VisitListItem>> =
        networkOrCache(
            network = {
                safeApiCall(errorParser) {
                    val result = api.getVisits(
                        page = page,
                        pageSize = pageSize,
                        search = search?.trim()?.takeIf { it.isNotEmpty() },
                        sortBy = sortBy,
                        sortDir = sortDir,
                        userId = userId,
                        membershipId = membershipId,
                        coachId = coachId,
                        dateFrom = dateFrom,
                        dateTo = dateTo,
                    )
                    visitDao.upsertAll(result.items.map { it.toEntity() })
                    result
                }
            },
            cache = {
                if (page != 1) null
                else cachedVisitsPage(
                    search = search,
                    userId = userId,
                    membershipId = membershipId,
                    coachId = coachId,
                    dateFrom = dateFrom,
                    dateTo = dateTo,
                )
            },
        )

    /** Посещения конкретного пользователя (свои — клиент, любые — персонал). */
    suspend fun refreshUserVisits(
        userId: Int,
        page: Int = 1,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        sortBy: String? = null,
        sortDir: String? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
    ): DataWithSource<PagedResponse<VisitListItem>> =
        networkOrCache(
            network = {
                safeApiCall(errorParser) {
                    val result = api.getUserVisits(
                        userId = userId,
                        page = page,
                        pageSize = pageSize,
                        sortBy = sortBy,
                        sortDir = sortDir,
                        dateFrom = dateFrom,
                        dateTo = dateTo,
                    )
                    visitDao.upsertAll(result.items.map { it.toEntity() })
                    result
                }
            },
            cache = {
                if (page != 1) null
                else cachedVisitsPage(
                    search = null,
                    userId = userId,
                    membershipId = null,
                    coachId = null,
                    dateFrom = dateFrom,
                    dateTo = dateTo,
                )
            },
        )

    /**
     * Офлайн-срез кэша для первой страницы: поиск и фильтры повторяются по сохранённым строкам.
     */
    private suspend fun cachedVisitsPage(
        search: String?,
        userId: Int?,
        membershipId: Int?,
        coachId: Int?,
        dateFrom: String?,
        dateTo: String?,
    ): DataWithSource<PagedResponse<VisitListItem>>? {
        val cached = visitDao.getAll()
        if (cached.isEmpty()) return null

        val query = search?.trim()?.lowercase().orEmpty()
        val visitedFrom = dateFrom?.takeIf { it.isNotBlank() }.orEmpty()
        val visitedTo = dateTo?.takeIf { it.isNotBlank() }.orEmpty()
        val items = cached.asSequence()
            .filter { userId == null || it.userId == userId }
            .filter { membershipId == null || it.membershipId == membershipId }
            .filter { coachId == null || it.coachId == coachId }
            .filter { visitedFrom.isEmpty() || (it.visitedAt ?: "") >= visitedFrom }
            .filter { visitedTo.isEmpty() || (it.visitedAt ?: "") <= visitedTo }
            .filter { visit ->
                query.isEmpty() || listOf(
                    visit.login,
                    visit.fullName,
                    visit.email,
                    visit.phoneNumber.orEmpty(),
                ).any { it.lowercase().contains(query) }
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

    /** Отметка посещения (Администратор/Работник). coachId = null — без тренера. */
    suspend fun checkIn(userId: Int, coachId: Int?) {
        safeApiCall(errorParser) { api.checkIn(userId, CheckInRequest(coachId = coachId)) }
        logAction(
            LocalActionType.VISIT_CHECKED_IN,
            "Пользователь №$userId, тренер: " + (coachId?.let { "№$it" } ?: "не указан"),
        )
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
