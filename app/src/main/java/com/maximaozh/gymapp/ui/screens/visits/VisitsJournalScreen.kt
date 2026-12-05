package com.maximaozh.gymapp.ui.screens.visits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maximaozh.gymapp.data.remote.dto.VisitListItem
import com.maximaozh.gymapp.ui.components.PagedListSection
import com.maximaozh.gymapp.ui.components.ScreenScaffold
import com.maximaozh.gymapp.ui.util.formatDateTime

@Composable
fun VisitsJournalScreen(
    state: VisitsJournalUiState,
    onSearchChange: (String) -> Unit,
    onCoachSelected: (Int?) -> Unit,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onRefresh() }

    var showCoachDialog by remember { mutableStateOf(false) }

    ScreenScaffold(
        title = "Журнал посещений",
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

            val selectedCoach = state.coaches.firstOrNull { it.id == state.selectedCoachId }
            OutlinedButton(
                onClick = { showCoachDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Text(
                    text = selectedCoach?.let { "Тренер: ${it.fullName}" } ?: "Все тренеры",
                )
            }

            Text(
                text = "Отметка посещения — в карточке клиента (вкладка «Клиенты»).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            PagedListSection(
                items = state.items,
                totalCount = state.totalCount,
                isLoading = state.isLoading,
                error = state.error,
                emptyText = "Посещений не найдено",
                onLoadMore = onLoadMore,
                onRetry = onRefresh,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                isOffline = state.isOffline,
                cachedAt = state.cachedAt,
                key = { it.id },
            ) { visit ->
                VisitRow(visit)
            }
        }
    }

    if (showCoachDialog) {
        AlertDialog(
            onDismissRequest = { showCoachDialog = false },
            title = { Text("Фильтр по тренеру") },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    TextButton(
                        onClick = {
                            showCoachDialog = false
                            onCoachSelected(null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Все тренеры")
                    }
                    state.coaches.forEach { coach ->
                        TextButton(
                            onClick = {
                                showCoachDialog = false
                                onCoachSelected(coach.id)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(coach.fullName)
                        }
                    }
                    if (state.coaches.isEmpty()) {
                        Text(
                            text = "Справочник тренеров недоступен",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCoachDialog = false }) { Text("Закрыть") }
            },
        )
    }
}

@Composable
private fun VisitRow(visit: VisitListItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = formatDateTime(visit.visitedAt),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = "Клиент: ${visit.fullName.ifBlank { visit.login }}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Тренер: ${visit.coachFullName ?: "не указан"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Абонемент №${visit.membershipId}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
