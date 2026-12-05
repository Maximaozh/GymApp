package com.maximaozh.gymapp.ui.screens.visits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maximaozh.gymapp.data.remote.dto.VisitListItem
import com.maximaozh.gymapp.ui.components.PagedListSection
import com.maximaozh.gymapp.ui.components.ScreenScaffold
import com.maximaozh.gymapp.ui.util.formatDateTime

@Composable
fun MyVisitsScreen(
    state: MyVisitsUiState,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = "Мои посещения",
        modifier = modifier,
        actions = {
            IconButton(onClick = onRefresh, enabled = !state.isLoading) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Обновить")
            }
        },
    ) { padding ->
        PagedListSection(
            items = state.items,
            totalCount = state.totalCount,
            isLoading = state.isLoading,
            error = state.error,
            emptyText = "Посещений пока нет",
            onLoadMore = onLoadMore,
            onRetry = onRefresh,
            modifier = Modifier.padding(padding),
            isOffline = state.isOffline,
            cachedAt = state.cachedAt,
            key = { it.id },
        ) { visit ->
            VisitCard(visit)
        }
    }
}

@Composable
private fun VisitCard(visit: VisitListItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = formatDateTime(visit.visitedAt),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = "Тренер: ${visit.coachFullName ?: "не указан"}",
                style = MaterialTheme.typography.bodyMedium,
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
