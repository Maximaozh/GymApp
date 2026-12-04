package com.maximaozh.gymapp.ui.nav

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// ---------- Авторизация ----------

@Serializable
data object LoginKey : NavKey

@Serializable
data object ForgotPasswordKey : NavKey

// ---------- Вкладки ----------

@Serializable
data object HomeKey : NavKey

@Serializable
data object MyVisitsKey : NavKey

@Serializable
data object ProfileKey : NavKey

@Serializable
data object ClientsKey : NavKey

@Serializable
data object MembershipsKey : NavKey

@Serializable
data object VisitsKey : NavKey

@Serializable
data object ResetRequestsKey : NavKey

// ---------- Детальные экраны ----------

@Serializable
data class ClientDetailsKey(val userId: Int) : NavKey

@Serializable
data object CreateClientKey : NavKey

@Serializable
data class CreateMembershipKey(val userId: Int) : NavKey

@Serializable
data object NotesKey : NavKey

@Serializable
data object HistoryKey : NavKey