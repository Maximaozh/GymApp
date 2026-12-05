package com.maximaozh.gymapp.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maximaozh.gymapp.ui.components.ConfirmDialog
import com.maximaozh.gymapp.ui.components.EmptyBox
import com.maximaozh.gymapp.ui.components.ErrorBox
import com.maximaozh.gymapp.ui.components.InfoRow
import com.maximaozh.gymapp.ui.components.LoadingBox
import com.maximaozh.gymapp.ui.components.OfflineBanner
import com.maximaozh.gymapp.ui.components.ScreenScaffold
import com.maximaozh.gymapp.ui.components.UiEvent
import com.maximaozh.gymapp.ui.components.UiEventsCollector
import com.maximaozh.gymapp.ui.util.Validators
import com.maximaozh.gymapp.ui.util.formatPhone
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    events: SharedFlow<UiEvent>,
    serverUrl: String,
    onRefresh: () -> Unit,
    onUpdateFullName: (firstName: String, lastName: String, patronymic: String) -> Unit,
    onUpdateContacts: (email: String, phoneNumber: String) -> Unit,
    onOpenNotes: () -> Unit,
    onOpenHistory: () -> Unit,
    onClearLocalData: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showFullNameDialog by remember { mutableStateOf(false) }
    var showContactsDialog by remember { mutableStateOf(false) }
    var showClearLocalDataDialog by remember { mutableStateOf(false) }

    UiEventsCollector(events = events)

    ScreenScaffold(
        title = "Профиль",
        modifier = modifier,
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
                    text = "Не удалось загрузить профиль",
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

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        InfoRow("ID пользователя", profile.id.toString())
                        InfoRow("ФИО", profile.fullName.ifBlank { "—" })
                        InfoRow("Логин", profile.login)
                        InfoRow(
                            label = "E-mail",
                            value = withConfirmation(
                                profile.email.ifBlank { "—" },
                                profile.isEmailConfirmed,
                            ),
                        )
                        InfoRow(
                            label = "Телефон",
                            value = if (profile.phoneNumber.isNullOrBlank()) {
                                "—"
                            } else {
                                withConfirmation(
                                    formatPhone(profile.phoneNumber),
                                    profile.isPhoneNumberConfirmed,
                                )
                            },
                        )
                        InfoRow("Роль", profile.role)
                        InfoRow("Статус", if (profile.isActive) "Активен" else "Деактивирован")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showFullNameDialog = true },
                        enabled = !state.isSaving,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Изменить ФИО")
                    }
                    OutlinedButton(
                        onClick = { showContactsDialog = true },
                        enabled = !state.isSaving,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Контакты")
                    }
                }

                OutlinedButton(
                    onClick = onOpenNotes,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Мои заметки")
                }
                OutlinedButton(
                    onClick = onOpenHistory,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("История действий")
                }
                OutlinedButton(
                    onClick = { showClearLocalDataDialog = true },
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Очистить локальные данные", color = MaterialTheme.colorScheme.error)
                }

                if (loadError != null) {
                    Text(
                        text = loadError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                Text(
                    text = "Сервер: $serverUrl",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(Modifier.height(4.dp))
                Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                    Text("Выйти из аккаунта")
                }
            }
        }
    }

    if (showFullNameDialog) {
        val profile = state.profile
        if (profile != null) {
            EditFullNameDialog(
                initialLastName = profile.lastName,
                initialFirstName = profile.firstName,
                initialPatronymic = profile.patronymic.orEmpty(),
                isSaving = state.isSaving,
                onDismiss = { showFullNameDialog = false },
                onConfirm = { firstName, lastName, patronymic ->
                    showFullNameDialog = false
                    onUpdateFullName(firstName, lastName, patronymic)
                },
            )
        }
    }

    if (showContactsDialog) {
        val profile = state.profile
        if (profile != null) {
            EditContactsDialog(
                initialEmail = profile.email,
                initialPhone = profile.phoneNumber.orEmpty(),
                isSaving = state.isSaving,
                onDismiss = { showContactsDialog = false },
                onConfirm = { email, phoneNumber ->
                    showContactsDialog = false
                    onUpdateContacts(email, phoneNumber)
                },
            )
        }
    }

    if (showClearLocalDataDialog) {
        ConfirmDialog(
            title = "Очистить локальные данные?",
            text = "Будут удалены ваши заметки и история действий на этом устройстве. " +
                "Данные сервера (клиенты, абонементы, посещения) не затрагиваются.",
            confirmLabel = "Очистить",
            isDestructive = true,
            onConfirm = {
                showClearLocalDataDialog = false
                onClearLocalData()
            },
            onDismiss = { showClearLocalDataDialog = false },
        )
    }
}

private fun withConfirmation(value: String, confirmed: Boolean): String =
    "$value • " + if (confirmed) "подтверждён" else "не подтверждён"

@Composable
private fun EditFullNameDialog(
    initialLastName: String,
    initialFirstName: String,
    initialPatronymic: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (firstName: String, lastName: String, patronymic: String) -> Unit,
) {
    var lastName by remember { mutableStateOf(initialLastName) }
    var firstName by remember { mutableStateOf(initialFirstName) }
    var patronymic by remember { mutableStateOf(initialPatronymic) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Изменить ФИО") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it; error = null },
                    label = { Text("Фамилия") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it; error = null },
                    label = { Text("Имя") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = patronymic,
                    onValueChange = { patronymic = it; error = null },
                    label = { Text("Отчество (необязательно)") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )

                val validationError = error
                if (validationError != null) {
                    Text(
                        text = validationError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving,
                onClick = {
                    val validation = Validators.name(lastName, "Фамилия")
                        ?: Validators.name(firstName, "Имя")
                        ?: Validators.name(patronymic, "Отчество", required = false)
                    if (validation != null) {
                        error = validation
                    } else {
                        onConfirm(firstName, lastName, patronymic)
                    }
                },
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@Composable
private fun EditContactsDialog(
    initialEmail: String,
    initialPhone: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (email: String, phoneNumber: String) -> Unit,
) {
    var email by remember { mutableStateOf(initialEmail) }
    var phone by remember { mutableStateOf(initialPhone) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Изменить контакты") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; error = null },
                    label = { Text("E-mail") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; error = null },
                    label = { Text("Телефон") },
                    placeholder = { Text("+7 912 123-45-67") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "После изменения контактов потребуется подтверждение администратором.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                val validationError = error
                if (validationError != null) {
                    Text(
                        text = validationError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving,
                onClick = {
                    val validation = when {
                        email.isBlank() && phone.isBlank() -> "Укажите e-mail или телефон"
                        email.isNotBlank() -> Validators.email(email) ?: Validators.phone(phone)
                        else -> Validators.phone(phone)
                    }
                    if (validation != null) {
                        error = validation
                    } else {
                        onConfirm(email, phone)
                    }
                },
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}
