package com.maximaozh.gymapp.ui.screens.memberships

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.maximaozh.gymapp.data.remote.dto.MembershipListItem
import com.maximaozh.gymapp.ui.components.MembershipStateBadge
import com.maximaozh.gymapp.ui.components.PagedListSection
import com.maximaozh.gymapp.ui.components.ScreenScaffold
import com.maximaozh.gymapp.ui.util.formatDate
import java.time.Instant

@Composable
fun MembershipsScreen(
    state: MembershipsUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (MembershipFilter) -> Unit,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    onExtend: (membershipId: Int, targetDateMillis: Long?, limitText: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onRefresh() }

    var extendTarget by remember { mutableStateOf<MembershipListItem?>(null) }

    ScreenScaffold(
        title = "Абонементы",
        modifier = modifier,
        actions = {
            IconButton(onClick = onRefresh, enabled = !state.isLoading) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Обновить")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            OutlinedTextField(
                value = state.search,
                onValueChange = onSearchChange,
                label = { Text("Поиск: ФИО, логин, e-mail, телефон") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.filter == MembershipFilter.ALL,
                    onClick = { onFilterChange(MembershipFilter.ALL) },
                    label = { Text("Все") },
                )
                FilterChip(
                    selected = state.filter == MembershipFilter.ACTIVE,
                    onClick = { onFilterChange(MembershipFilter.ACTIVE) },
                    label = { Text("Активные") },
                )
                FilterChip(
                    selected = state.filter == MembershipFilter.CANCELLED,
                    onClick = { onFilterChange(MembershipFilter.CANCELLED) },
                    label = { Text("Отменённые") },
                )
                FilterChip(
                    selected = state.filter == MembershipFilter.USED,
                    onClick = { onFilterChange(MembershipFilter.USED) },
                    label = { Text("Исчерпанные") },
                )
            }

            Text(
                text = "Нажмите на абонемент, чтобы продлить или изменить лимит. Новый абонемент создаётся из карточки клиента.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            val actionError = state.actionError
            if (actionError != null) {
                Text(
                    text = actionError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            val message = state.message
            if (message != null) {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            PagedListSection(
                items = state.items,
                totalCount = state.totalCount,
                isLoading = state.isLoading,
                error = state.error,
                emptyText = "Абонементы не найдены",
                onLoadMore = onLoadMore,
                onRetry = onRefresh,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                key = { it.id },
            ) { membership ->
                MembershipRow(
                    membership = membership,
                    onClick = { extendTarget = membership },
                )
            }
        }
    }

    val target = extendTarget
    if (target != null) {
        ExtendMembershipDialog(
            membership = target,
            isSaving = state.isSaving,
            onDismiss = { extendTarget = null },
            onConfirm = { dateMillis, limitText ->
                extendTarget = null
                onExtend(target.id, dateMillis, limitText)
            },
        )
    }
}

@Composable
private fun MembershipRow(membership: MembershipListItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = membership.fullName.ifBlank { membership.login },
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                MembershipStateBadge(stateCode = membership.state)
            }
            Text(
                text = "${membership.typeName} • ${membership.login}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Действует: ${formatDate(membership.startDate)} — ${formatDate(membership.endDate)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Посещения: ${membership.visitsUsed} из ${membership.visitLimit}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExtendMembershipDialog(
    membership: MembershipListItem,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (targetDateMillis: Long?, limitText: String) -> Unit,
) {
    var dateMillis by remember { mutableStateOf<Long?>(null) }
    var limitText by remember { mutableStateOf(membership.visitLimit.toString()) }
    var error by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Продлить абонемент") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Сейчас действует до ${formatDate(membership.endDate)}, лимит ${membership.visitLimit}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = dateMillis?.let { "Новая дата: ${formatDate(Instant.ofEpochMilli(it).toString())}" }
                            ?: "Выбрать новую дату",
                    )
                }

                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it.filter { ch -> ch.isDigit() }; error = null },
                    label = { Text("Лимит посещений") },
                    singleLine = true,
                    enabled = !isSaving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                    val limit = limitText.trim().toIntOrNull()
                    val targetDate = dateMillis          // ← local val, smart-castable
                    val validation = when {
                        limit == null -> "Лимит: введите число"
                        limit !in 1..4999 -> "Лимит: от 1 до 4999"
                        targetDate == null && limit == membership.visitLimit ->
                            "Укажите новую дату или измените лимит"
                        targetDate != null && !Instant.ofEpochMilli(targetDate).isAfter(Instant.now()) ->
                            "Дата должна быть в будущем"
                        else -> null
                    }
                    if (validation != null) {
                        error = validation
                    } else {
                        onConfirm(targetDate, limitText)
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

    if (showDatePicker) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateMillis = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Отмена") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}
