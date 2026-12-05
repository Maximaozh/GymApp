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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import com.maximaozh.gymapp.data.localdata.entity.LocalNoteEntity
import com.maximaozh.gymapp.data.remote.dto.CoachDto
import com.maximaozh.gymapp.data.remote.dto.MembershipListItem
import com.maximaozh.gymapp.data.remote.dto.UserListItem
import com.maximaozh.gymapp.ui.components.ConfirmDialog
import com.maximaozh.gymapp.ui.components.EmptyBox
import com.maximaozh.gymapp.ui.components.ErrorBox
import com.maximaozh.gymapp.ui.components.InfoRow
import com.maximaozh.gymapp.ui.components.LoadingBox
import com.maximaozh.gymapp.ui.components.MembershipStateBadge
import com.maximaozh.gymapp.ui.components.OfflineBanner
import com.maximaozh.gymapp.ui.components.ScreenScaffold
import com.maximaozh.gymapp.ui.components.UiEvent
import com.maximaozh.gymapp.ui.components.UiEventsCollector
import com.maximaozh.gymapp.ui.screens.notes.NoteEditorDialog
import com.maximaozh.gymapp.ui.util.formatDate
import com.maximaozh.gymapp.ui.util.formatDateTime
import com.maximaozh.gymapp.ui.util.formatEpochDateTime
import com.maximaozh.gymapp.ui.util.formatPhone
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun ClientDetailsScreen(
    state: ClientDetailsUiState,
    events: SharedFlow<UiEvent>,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onCheckIn: (coachId: Int?) -> Unit,
    onCreateMembership: () -> Unit,
    onChangeRole: (targetRoleId: Int) -> Unit,
    onToggleStatus: (isActive: Boolean) -> Unit,
    onConfirmContacts: (confirmEmail: Boolean?, confirmPhone: Boolean?) -> Unit,
    onAddNote: (String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onRefresh() }

    var showRoleDialog by remember { mutableStateOf(false) }
    var showCheckInDialog by remember { mutableStateOf(false) }
    var statusTarget by remember { mutableStateOf<Boolean?>(null) }
    var showNoteDialog by remember { mutableStateOf(false) }

    UiEventsCollector(events = events)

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
                if (state.isOffline) {
                    OfflineBanner(cachedAt = state.cachedAt)
                }

                if (state.isSaving) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                ProfileCard(profile)
                MembershipCard(state)
                NotesCard(
                    notes = state.notes,
                    onAdd = { showNoteDialog = true },
                    onDelete = onDeleteNote,
                )

                OutlinedButton(
                    onClick = { showCheckInDialog = true },
                    enabled = !state.isSaving && profile.isActive,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Отметить посещение")
                }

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

    if (showCheckInDialog) {
        CheckInDialog(
            coaches = state.coaches,
            isSaving = state.isSaving,
            onDismiss = { showCheckInDialog = false },
            onConfirm = { coachId ->
                showCheckInDialog = false
                onCheckIn(coachId)
            },
        )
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

    if (showNoteDialog) {
        NoteEditorDialog(
            onDismiss = { showNoteDialog = false },
            onSave = { text ->
                showNoteDialog = false
                onAddNote(text)
            },
        )
    }
}

@Composable
private fun CheckInDialog(
    coaches: List<CoachDto>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (coachId: Int?) -> Unit,
) {
    var selectedCoachId by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Отметить посещение") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                CheckInOption(
                    label = "Без тренера",
                    selected = selectedCoachId == null,
                    onClick = { selectedCoachId = null },
                )
                coaches.forEach { coach ->
                    CheckInOption(
                        label = coach.fullName,
                        selected = selectedCoachId == coach.id,
                        onClick = { selectedCoachId = coach.id },
                    )
                }
                if (coaches.isEmpty()) {
                    Text(
                        text = "Справочник тренеров недоступен",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving,
                onClick = { onConfirm(selectedCoachId) },
            ) {
                Text("Отметить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@Composable
private fun CheckInOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 8.dp),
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

@Composable
private fun NotesCard(
    notes: List<LocalNoteEntity>,
    onAdd: () -> Unit,
    onDelete: (Long) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Заметки",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onAdd) { Text("Добавить") }
            }

            if (notes.isEmpty()) {
                Text(
                    text = "Заметок пока нет",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                notes.forEach { note ->
                    Row(verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = note.text, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = formatEpochDateTime(note.updatedAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onDelete(note.id) }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Удалить заметку",
                            )
                        }
                    }
                }
            }
        }
    }
}
