package com.maximaozh.gymapp.ui.screens.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maximaozh.gymapp.data.localdata.LocalActionType
import com.maximaozh.gymapp.data.localdata.entity.LocalActionEntity
import com.maximaozh.gymapp.ui.components.EmptyBox
import com.maximaozh.gymapp.ui.components.LoadingBox
import com.maximaozh.gymapp.ui.components.ScreenScaffold
import com.maximaozh.gymapp.ui.util.formatEpochDateTime

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = "История действий",
        modifier = modifier,
        onBack = onBack,
    ) { padding ->
        when {
            state.isLoading -> LoadingBox(modifier = Modifier.padding(padding).fillMaxSize())

            state.items.isEmpty() -> EmptyBox(
                text = "Пока пусто — здесь будут ваши действия в приложении",
                modifier = Modifier.padding(padding).fillMaxSize(),
            )

            else -> Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
            ) {
                Text(
                    text = "Журнал хранится только на этом устройстве.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(items = state.items, key = { it.id }) { item ->
                        HistoryRow(item)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(item: LocalActionEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row {
                Text(
                    text = LocalActionType.titleOf(item.action),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatEpochDateTime(item.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = item.details,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
