package com.maximaozh.gymapp.data.repository

import com.maximaozh.gymapp.data.local.dao.DictionaryDao
import com.maximaozh.gymapp.data.mapper.toDto
import com.maximaozh.gymapp.data.mapper.toEntity
import com.maximaozh.gymapp.data.remote.ErrorParser
import com.maximaozh.gymapp.data.remote.GymApi
import com.maximaozh.gymapp.data.remote.dto.CoachDto
import com.maximaozh.gymapp.data.remote.dto.MembershipStatusDto
import com.maximaozh.gymapp.data.remote.dto.MembershipTypeDto
import com.maximaozh.gymapp.data.remote.dto.RoleDto
import com.maximaozh.gymapp.data.remote.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DictionaryRepository(
    private val api: GymApi,
    private val dictionaryDao: DictionaryDao,
    private val errorParser: ErrorParser,
) {

    val roles: Flow<List<RoleDto>> =
        dictionaryDao.observeRoles().map { list -> list.map { it.toDto() } }

    val membershipTypes: Flow<List<MembershipTypeDto>> =
        dictionaryDao.observeMembershipTypes().map { list -> list.map { it.toDto() } }

    val membershipStatuses: Flow<List<MembershipStatusDto>> =
        dictionaryDao.observeMembershipStatuses().map { list -> list.map { it.toDto() } }

    val coaches: Flow<List<CoachDto>> =
        dictionaryDao.observeCoaches().map { list -> list.map { it.toDto() } }

    suspend fun refreshRoles() {
        safeApiCall(errorParser) {
            dictionaryDao.upsertRoles(api.getRoles().map { it.toEntity() })
        }
    }

    suspend fun refreshMembershipTypes() {
        safeApiCall(errorParser) {
            dictionaryDao.upsertMembershipTypes(api.getMembershipTypes().map { it.toEntity() })
        }
    }

    suspend fun refreshMembershipStatuses() {
        safeApiCall(errorParser) {
            dictionaryDao.upsertMembershipStatuses(api.getMembershipStatuses().map { it.toEntity() })
        }
    }

    suspend fun refreshCoaches() {
        safeApiCall(errorParser) {
            dictionaryDao.upsertCoaches(api.getCoaches().map { it.toEntity() })
        }
    }

    /** Один вызов на старте после входа: подтянуть всё, что нужно для фильтров и check-in. */
    suspend fun refreshAll() {
        refreshRoles()
        refreshMembershipTypes()
        refreshMembershipStatuses()
        refreshCoaches()
    }
}
