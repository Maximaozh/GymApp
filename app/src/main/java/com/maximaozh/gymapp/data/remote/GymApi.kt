package com.maximaozh.gymapp.data.remote

import com.maximaozh.gymapp.data.remote.dto.ChangePasswordRequest
import com.maximaozh.gymapp.data.remote.dto.ChangeRoleRequest
import com.maximaozh.gymapp.data.remote.dto.ChangeStatusRequest
import com.maximaozh.gymapp.data.remote.dto.CheckInRequest
import com.maximaozh.gymapp.data.remote.dto.CoachDto
import com.maximaozh.gymapp.data.remote.dto.ContactsConfirmationRequest
import com.maximaozh.gymapp.data.remote.dto.CreateMembershipRequest
import com.maximaozh.gymapp.data.remote.dto.ExtendMembershipRequest
import com.maximaozh.gymapp.data.remote.dto.ForgotPasswordRequest
import com.maximaozh.gymapp.data.remote.dto.IdResponse
import com.maximaozh.gymapp.data.remote.dto.LoginRequest
import com.maximaozh.gymapp.data.remote.dto.LoginResponse
import com.maximaozh.gymapp.data.remote.dto.MembershipListItem
import com.maximaozh.gymapp.data.remote.dto.MembershipStatusDto
import com.maximaozh.gymapp.data.remote.dto.MembershipTypeDto
import com.maximaozh.gymapp.data.remote.dto.MessageResponse
import com.maximaozh.gymapp.data.remote.dto.PagedResponse
import com.maximaozh.gymapp.data.remote.dto.RegisterRequest
import com.maximaozh.gymapp.data.remote.dto.RegisterResponse
import com.maximaozh.gymapp.data.remote.dto.ResetRequestListItem
import com.maximaozh.gymapp.data.remote.dto.RoleDto
import com.maximaozh.gymapp.data.remote.dto.UpdateContactsRequest
import com.maximaozh.gymapp.data.remote.dto.UpdateFullNameRequest
import com.maximaozh.gymapp.data.remote.dto.UserListItem
import com.maximaozh.gymapp.data.remote.dto.VisitListItem
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Все маршруты API (префикс /api). baseUrl фиктивный — адрес подставляет BaseUrlInterceptor.
 * Методы с ответом 204 объявлены как suspend fun без возвращаемого типа (Unit).
 * Необязательные query-параметры = null не отправляются.
 */
interface GymApi {

    // ---------- Аутентификация ----------

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    /** Администратор/Работник. Создаёт пользователя с ролью «Клиент». */
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    /** Отзывает текущую сессию. 204. */
    @POST("api/auth/logout")
    suspend fun logout()

    // ---------- Пароли ----------

    /** Анонимно. 202 + {message}. */
    @POST("api/password/ForgotPassword")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): MessageResponse

    /** Администратор. userId — query-параметр. 204. */
    @PUT("api/password/ChangePassword")
    suspend fun changePassword(
        @Query("userId") userId: Int,
        @Body body: ChangePasswordRequest,
    )

    /** Администратор. Список заявок на сброс. */
    @GET("api/password/PasswordResetRequestList")
    suspend fun getPasswordResetRequests(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("search") search: String? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("sortDir") sortDir: String? = null,
        @Query("isProcessed") isProcessed: Boolean? = null,
        @Query("dateFrom") dateFrom: String? = null,
        @Query("dateTo") dateTo: String? = null,
    ): PagedResponse<ResetRequestListItem>

    // ---------- Пользователи ----------

    /** Администратор/Работник. */
    @GET("api/users")
    suspend fun getUsers(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("search") search: String? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("sortDir") sortDir: String? = null,
        @Query("isActive") isActive: Boolean? = null,
        @Query("isLocked") isLocked: Boolean? = null,
        @Query("roleId") roleId: Int? = null,
        @Query("createdDateFrom") createdDateFrom: String? = null,
        @Query("createdDateTo") createdDateTo: String? = null,
    ): PagedResponse<UserListItem>

    /** Сам пользователь или персонал. */
    @GET("api/users/{userId}")
    suspend fun getUser(
        @Path("userId") userId: Int,
    ): UserListItem

    /** Сам пользователь или Администратор. 204. */
    @PUT("api/users/{userId}/full-name")
    suspend fun updateFullName(
        @Path("userId") userId: Int,
        @Body body: UpdateFullNameRequest,
    )

    /** Сам пользователь или Администратор. 204. */
    @PUT("api/users/{userId}/contacts")
    suspend fun updateContacts(
        @Path("userId") userId: Int,
        @Body body: UpdateContactsRequest,
    )

    /** Администратор. 204. */
    @PUT("api/users/{userId}/contacts-confirmation")
    suspend fun confirmContacts(
        @Path("userId") userId: Int,
        @Body body: ContactsConfirmationRequest,
    )

    /** Администратор (targetRoleId > 1). 204. */
    @PUT("api/users/{userId}/role")
    suspend fun changeRole(
        @Path("userId") userId: Int,
        @Body body: ChangeRoleRequest,
    )

    /** Администратор. 204. */
    @PUT("api/users/{userId}/status")
    suspend fun changeStatus(
        @Path("userId") userId: Int,
        @Body body: ChangeStatusRequest,
    )

    // ---------- Абонементы ----------

    /** Администратор/Работник. 200 + {id}. */
    @POST("api/memberships")
    suspend fun createMembership(@Body body: CreateMembershipRequest): IdResponse

    /** Администратор/Работник. 204. */
    @PUT("api/memberships/{membershipId}/end-date")
    suspend fun extendMembership(
        @Path("membershipId") membershipId: Int,
        @Body body: ExtendMembershipRequest,
    )

    /** Администратор/Работник. */
    @GET("api/memberships")
    suspend fun getMemberships(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("search") search: String? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("sortDir") sortDir: String? = null,
        @Query("userId") userId: Int? = null,
        @Query("isCancelled") isCancelled: Boolean? = null,
        @Query("isActive") isActive: Boolean? = null,
        @Query("isUsed") isUsed: Boolean? = null,
        @Query("dateFrom") dateFrom: String? = null,
        @Query("dateTo") dateTo: String? = null,
    ): PagedResponse<MembershipListItem>

    /** Сам пользователь или персонал. 404, если активного абонемента нет. */
    @GET("api/users/{userId}/memberships/active")
    suspend fun getActiveMembership(
        @Path("userId") userId: Int,
    ): MembershipListItem

    // ---------- Посещения ----------

    /** Администратор/Работник. Журнал посещений. */
    @GET("api/visits")
    suspend fun getVisits(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("search") search: String? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("sortDir") sortDir: String? = null,
        @Query("userId") userId: Int? = null,
        @Query("membershipId") membershipId: Int? = null,
        @Query("coachId") coachId: Int? = null,
        @Query("dateFrom") dateFrom: String? = null,
        @Query("dateTo") dateTo: String? = null,
    ): PagedResponse<VisitListItem>

    /** Сам пользователь или персонал (userId из path перекрывает query). */
    @GET("api/users/{userId}/visits")
    suspend fun getUserVisits(
        @Path("userId") userId: Int,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("search") search: String? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("sortDir") sortDir: String? = null,
        @Query("membershipId") membershipId: Int? = null,
        @Query("coachId") coachId: Int? = null,
        @Query("dateFrom") dateFrom: String? = null,
        @Query("dateTo") dateTo: String? = null,
    ): PagedResponse<VisitListItem>

    /** Администратор/Работник. Отметка посещения. 204. */
    @POST("api/users/{userId}/visits")
    suspend fun checkIn(
        @Path("userId") userId: Int,
        @Body body: CheckInRequest,
    )

    // ---------- Справочники ----------

    @GET("api/dictionaries/roles")
    suspend fun getRoles(): List<RoleDto>

    @GET("api/dictionaries/membership-types")
    suspend fun getMembershipTypes(): List<MembershipTypeDto>

    @GET("api/dictionaries/membership-statuses")
    suspend fun getMembershipStatuses(): List<MembershipStatusDto>

    @GET("api/dictionaries/coaches")
    suspend fun getCoaches(): List<CoachDto>
}
