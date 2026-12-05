package com.maximaozh.gymapp.ui.screens.home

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
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maximaozh.gymapp.data.remote.dto.MembershipListItem
import com.maximaozh.gymapp.data.remote.dto.UserListItem
import com.maximaozh.gymapp.ui.components.EmptyBox
import com.maximaozh.gymapp.ui.components.ErrorBox
import com.maximaozh.gymapp.ui.components.InfoRow
import com.maximaozh.gymapp.ui.components.LoadingBox
import com.maximaozh.gymapp.ui.components.MembershipStateBadge
import com.maximaozh.gymapp.ui.components.OfflineBanner
import com.maximaozh.gymapp.ui.components.ScreenScaffold
import com.maximaozh.gymapp.ui.util.formatDate
import com.maximaozh.gymapp.ui.util.formatPhone
import com.maximaozh.gymapp.ui.util.formatVisitsCount

@Composable
fun HomeScreen(
    state: HomeUiState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        title = "Главная",
        modifier = modifier,
        actions = {
            IconButton(onClick = onRefresh, enabled = !state.isLoading) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Обновить")
            }
        },
    ) { padding ->
        val profile = state.profile
        val error = state.error
        when {
            profile == null && state.isLoading ->
                LoadingBox(modifier = Modifier.padding(padding).fillMaxSize())

            profile == null && error != null ->
                ErrorBox(
                    message = error,
                    onRetry = onRefresh,
                    modifier = Modifier.padding(padding).fillMaxSize(),
                )

            profile == null ->
                EmptyBox(
                    text = "Не удалось загрузить данные профиля",
                    modifier = Modifier.padding(padding).fillMaxSize(),
                )

            else -> Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (state.isOffline) {
                    OfflineBanner(cachedAt = state.cachedAt)
                }

                ProfileCard(profile)
                MembershipCard(state)

                if (error != null) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    TextButton(onClick = onRefresh) { Text("Повторить") }
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(profile: UserListItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Здравствуйте, ${profile.firstName}!",
                style = MaterialTheme.typography.titleMedium,
            )
            InfoRow("ФИО", profile.fullName.ifBlank { "—" })
            InfoRow("Логин", profile.login)
            InfoRow("E-mail", profile.email.ifBlank { "—" })
            InfoRow("Телефон", formatPhone(profile.phoneNumber))
        }
    }
}

@Composable
private fun MembershipCard(state: HomeUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Абонемент", style = MaterialTheme.typography.titleMedium)

            val membership = state.activeMembership
            when {
                membership != null -> MembershipDetails(membership)

                state.membershipLoaded -> Text(
                    text = "Активного абонемента нет",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                state.isLoading -> Text(
                    text = "Проверяем абонемент…",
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
    InfoRow(label = "Осталось", value = formatVisitsCount(membership.visitsLeft))

    if (membership.visitLimit > 0) {
        LinearProgressIndicator(
            progress = {
                (membership.visitsUsed.toFloat() / membership.visitLimit).coerceIn(0f, 1f)
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
