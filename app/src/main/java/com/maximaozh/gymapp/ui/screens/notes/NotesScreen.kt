package com.maximaozh.gymapp.ui.screens.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maximaozh.gymapp.data.localdata.entity.LocalNoteEntity
import com.maximaozh.gymapp.ui.components.ConfirmDialog
import com.maximaozh.gymapp.ui.components.EmptyBox
import com.maximaozh.gymapp.ui.components.LoadingBox
import com.maximaozh.gymapp.ui.components.ScreenScaffold
import com.maximaozh.gymapp.ui.util.formatEpochDateTime

@Composable
fun NotesScreen(
    state: NotesUiState,
    onBack: () -> Unit,
    onSearchChange: (String) -> Unit,
    onAdd: (String) -> Unit,
    onUpdate: (Long, String) -> Unit,
    onTogglePin: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditor by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<LocalNoteEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<LocalNoteEntity?>(null) }

    ScreenScaffold(
        title = "Мои заметки",
        modifier = modifier,
        onBack = onBack,
        actions = {
            IconButton(onClick = { editTarget = null; showEditor = true }) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Новая заметка")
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
                label = { Text("Поиск по заметкам") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            )

            val visible = state.notes.filter { it.text.contains(state.search, ignoreCase = true) }

            when {
                state.isLoading -> LoadingBox(modifier = Modifier.fillMaxSize())

                visible.isEmpty() -> EmptyBox(
                    text = if (state.search.isBlank()) "Заметок пока нет" else "Ничего не найдено",
                    modifier = Modifier.fillMaxSize(),
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(items = visible, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            onEdit = { editTarget = note; showEditor = true },
                            onTogglePin = { onTogglePin(note.id) },
                            onDelete = { deleteTarget = note },
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        NoteEditorDialog(
            initialText = editTarget?.text.orEmpty(),
            onDismiss = { showEditor = false },
            onSave = { text ->
                val target = editTarget
                showEditor = false
                if (target == null) onAdd(text) else onUpdate(target.id, text)
            },
        )
    }

    val toDelete = deleteTarget
    if (toDelete != null) {
        ConfirmDialog(
            title = "Удалить заметку?",
            text = toDelete.text,
            confirmLabel = "Удалить",
            isDestructive = true,
            onConfirm = {
                deleteTarget = null
                onDelete(toDelete.id)
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun NoteCard(
    note: LocalNoteEntity,
    onEdit: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (note.isPinned) "★ Закреплено" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatEpochDateTime(note.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(text = note.text, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onTogglePin) {
                    Text(if (note.isPinned) "Открепить" else "Закрепить")
                }
                TextButton(onClick = onEdit) { Text("Изменить") }
                TextButton(onClick = onDelete) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
