package com.maximaozh.gymapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Список с пагинацией «Загрузить ещё» и состояниями загрузки/ошибки/пустоты.
 *
 * @param items уже загруженные элементы (первая страница + догруженные)
 * @param totalCount totalCount с сервера
 * @param isLoading идёт загрузка (первой страницы или следующей)
 * @param error ошибка последней загрузки (null — всё хорошо)
 * @param isOffline true — показаны сохранённые данные (сервер недоступен)
 * @param cachedAt время сохранения кэша (epoch millis) для плашки
 * @param key ключ элемента для LazyColumn (обычно `{ it.id }`)
 */
@Composable
fun <T> PagedListSection(
    items: List<T>,
    totalCount: Int,
    isLoading: Boolean,
    error: String?,
    emptyText: String,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    isOffline: Boolean = false,
    cachedAt: Long? = null,
    key: ((T) -> Any)? = null,
    itemContent: @Composable (T) -> Unit,
) {
    when {
        items.isEmpty() && isLoading -> CenterBox(modifier) { LoadingBox() }

        items.isEmpty() && error != null ->
            CenterBox(modifier) { ErrorBox(message = error, onRetry = onRetry) }

        items.isEmpty() && isOffline -> Column(modifier = modifier.fillMaxSize()) {
            OfflineBanner(
                cachedAt = cachedAt,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            EmptyBox(
                text = emptyText,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
        }

        items.isEmpty() -> CenterBox(modifier) { EmptyBox(text = emptyText) }

        else -> Column(modifier = modifier.fillMaxSize()) {
            if (isOffline) {
                OfflineBanner(
                    cachedAt = cachedAt,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }

            if (!isOffline && totalCount > 0) {
                Text(
                    text = "Показано ${items.size} из $totalCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(items = items, key = key) { item -> itemContent(item) }

                if (items.size < totalCount) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                OutlinedButton(onClick = onLoadMore) {
                                    Text("Загрузить ещё")
                                }
                            }
                        }
                    }
                }

                val errorText = error
                if (errorText != null) {
                    item {
                        Text(
                            text = errorText,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CenterBox(
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
