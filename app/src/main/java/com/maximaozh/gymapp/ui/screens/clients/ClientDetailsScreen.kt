package com.maximaozh.gymapp.ui.screens.clients

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maximaozh.gymapp.data.remote.dto.MembershipListItem
import com.maximaozh.gymapp.data.remote.dto.UserListItem
import com.maximaozh.gymapp.ui.components.ConfirmDialog
import com.maximaozh.gymapp.ui.components.EmptyBox
import com.maximaozh.gymapp.ui.components.ErrorBox
import com.maximaozh.gymapp.ui.components.InfoRow
import com.maximaozh.gymapp.ui.components.LoadingBox
import com.maximaozh.gymapp.ui.components.MembershipStateBadge
import com.maximaozh.gymapp.ui.components.ScreenScaffold
import com.maximaozh.gymapp.ui.util.formatDate
import com.maximaozh.gymapp.ui.util.formatDateTime
import com.maximaozh.gymapp.ui.util.formatPhone

@Composable
fun ClientDetailsScreen(
    state: ClientDetailsUiState,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onCreateMembership: () -> Unit,
    onChangeRole: (targetRoleId: Int) -> Unit,
    onToggleStatus: (isActive: Boolean) -> Unit,
    onConfirmContacts: (confirmEmail: Boolean?, confirmPhone: Boolean?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onRefresh() }

    var showRoleDialog by remember { mutableStateOf(false) }
    var statusTarget by remember { mutableStateOf<Boolean?>(null) }

    ScreenScaffold(
        title = "Карточка клиента",
        modifier = modifier,
        onBack = onBack,
        actions = {
            IconButton(onClick = onRefresh, enabled = !state.isLoading && !state.isSaving) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Обновить")
            }
        },
    ) { padding ->
        val profile = state.profile
        val loadError = state.error

        when {
            profile == null && state.isLoading ->
                LoadingBox(modifier = Modifier.padding(padding).fillMaxSize())

            profile == null && loadError != null ->
                ErrorBox(
                    message = loadError,
                    onRetry = onRefresh,
                    modifier = Modifier.padding(padding).fillMaxSize(),
                )

            profile == null ->
                EmptyBox(
                    text = "Пользователь не найден",
                    modifier = Modifier.padding(padding).fillMaxSize(),
                )

            else -> Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.isSaving) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                ProfileCard(profile)
                MembershipCard(state)

                OutlinedButton(
                    onClick = onCreateMembership,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Создать абонемент")
                }

                if (isAdmin) {
                    Text("Администрирование", style = MaterialTheme.typography.titleSmall)

                    OutlinedButton(
                        onClick = { showRoleDialog = true },
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Сменить роль")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onConfirmContacts(true, null) },
                            enabled = !state.isSaving && !profile.isEmailConfirmed && profile.email.isNotBlank(),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Подтвердить e-mail")
                        }
                        OutlinedButton(
                            onClick = { onConfirmContacts(null, true) },
                            enabled = !state.isSaving && !profile.isPhoneNumberConfirmed && !profile.phoneNumber.isNullOrBlank(),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Подтвердить телефон")
                        }
                    }

                    OutlinedButton(
                        onClick = { statusTarget = !profile.isActive },
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (profile.isActive) "Деактивировать" else "Активировать")
                    }
                }

                val actionError = state.actionError
                if (actionError != null) {
                    Text(
                        text = actionError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                val message = state.message
                if (message != null) {
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                if (loadError != null) {
                    Text(
                        text = loadError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }

    if (showRoleDialog) {
        val roles = state.roles.filter { it.id > 1 }
        AlertDialog(
            onDismissRequest = { showRoleDialog = false },
            title = { Text("Сменить роль") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (roles.isEmpty()) {
                        Text("Справочник ролей недоступен")
                    } else {
                        roles.forEach { role ->
                            TextButton(
                                onClick = {
                                    showRoleDialog = false
                                    onChangeRole(role.id)
                                },
                                enabled = !state.isSaving,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(role.name)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showRoleDialog = false }) { Text("Закрыть") }
            },
        )
    }

    val target = statusTarget
    if (target != null) {
        ConfirmDialog(
            title = if (target) "Активировать пользователя?" else "Деактивировать пользователя?",
            text = if (target) {
                "Пользователь снова сможет войти в приложение."
            } else {
                "Все сессии будут отозваны, вход станет невозможен."
            },
            confirmLabel = if (target) "Активировать" else "Деактивировать",
            isDestructive = !target,
            onConfirm = {
                statusTarget = null
                onToggleStatus(target)
            },
            onDismiss = { statusTarget = null },
        )
    }
}

@Composable
private fun ProfileCard(profile: UserListItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            InfoRow("ID", profile.id.toString())
            InfoRow("ФИО", profile.fullName.ifBlank { "—" })
            InfoRow("Логин", profile.login)
            InfoRow(
                "E-mail",
                withConfirmation(profile.email.ifBlank { "—" }, profile.isEmailConfirmed),
            )
            InfoRow(
                "Телефон",
                if (profile.phoneNumber.isNullOrBlank()) "—"
                else withConfirmation(formatPhone(profile.phoneNumber), profile.isPhoneNumberConfirmed),
            )
            InfoRow("Роль", profile.role)
            InfoRow("Статус", if (profile.isActive) "Активен" else "Деактивирован")
            InfoRow("Создан", formatDateTime(profile.createdAt))
            if (!profile.lockedUntil.isNullOrBlank()) {
                InfoRow("Блокировка до", formatDateTime(profile.lockedUntil))
            }
        }
    }
}

@Composable
private fun MembershipCard(state: ClientDetailsUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Абонемент", style = MaterialTheme.typography.titleMedium)

            val membership = state.membership
            when {
                membership != null -> MembershipDetails(membership)

                state.membershipLoaded -> Text(
                    text = "Нет активного абонемента",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                else -> Text(
                    text = "Данные об абонементе недоступны",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MembershipDetails(membership: MembershipListItem) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = membership.typeName.ifBlank { "Абонемент" },
            style = MaterialTheme.typography.titleSmall,
        )
        MembershipStateBadge(stateCode = membership.state)
    }
    InfoRow(
        label = "Действует",
        value = "${formatDate(membership.startDate)} — ${formatDate(membership.endDate)}",
    )
    InfoRow(label = "Посещения", value = "${membership.visitsUsed} из ${membership.visitLimit}")
    InfoRow(label = "Осталось", value = membership.visitsLeft.toString())
}

private fun withConfirmation(value: String, confirmed: Boolean): String =
    "$value • " + if (confirmed) "подтверждён" else "не подтверждён"
