package com.maximaozh.gymapp.ui.screens.clients

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maximaozh.gymapp.data.remote.dto.UserListItem
import com.maximaozh.gymapp.ui.components.PagedListSection
import com.maximaozh.gymapp.ui.components.ScreenScaffold
import com.maximaozh.gymapp.ui.util.formatPhone

@Composable
fun ClientsScreen(
    state: ClientsUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (ActiveFilter) -> Unit,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    onClientClick: (Int) -> Unit,
    onCreateClient: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onRefresh() }

    ScreenScaffold(
        title = "Клиенты",
        modifier = modifier,
        actions = {
            IconButton(onClick = onRefresh, enabled = !state.isLoading) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Обновить")
            }
            IconButton(onClick = onCreateClient) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Новый клиент")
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
                    selected = state.activeFilter == ActiveFilter.ALL,
                    onClick = { onFilterChange(ActiveFilter.ALL) },
                    label = { Text("Все") },
                )
                FilterChip(
                    selected = state.activeFilter == ActiveFilter.ACTIVE,
                    onClick = { onFilterChange(ActiveFilter.ACTIVE) },
                    label = { Text("Активные") },
                )
                FilterChip(
                    selected = state.activeFilter == ActiveFilter.INACTIVE,
                    onClick = { onFilterChange(ActiveFilter.INACTIVE) },
                    label = { Text("Неактивные") },
                )
            }

            PagedListSection(
                items = state.items,
                totalCount = state.totalCount,
                isLoading = state.isLoading,
                error = state.error,
                emptyText = "Клиенты не найдены",
                onLoadMore = onLoadMore,
                onRetry = onRefresh,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                isOffline = state.isOffline,
                cachedAt = state.cachedAt,
                key = { it.id },
            ) { user ->
                ClientRow(user = user, onClick = { onClientClick(user.id) })
            }
        }
    }
}

@Composable
private fun ClientRow(user: UserListItem, onClick: () -> Unit) {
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
                    text = user.fullName.ifBlank { user.login },
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                if (!user.isActive) {
                    Text(
                        text = "деактивирован",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            Text(
                text = "${user.login} • ${user.role}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${formatPhone(user.phoneNumber)} • ${user.email}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
