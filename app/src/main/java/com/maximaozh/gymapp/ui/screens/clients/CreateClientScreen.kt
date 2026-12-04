package com.maximaozh.gymapp.ui.screens.clients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.maximaozh.gymapp.ui.components.ScreenScaffold

@Composable
fun CreateClientScreen(
    state: CreateClientUiState,
    onBack: () -> Unit,
    onFieldChange: (ClientFormField, String) -> Unit,
    onSubmit: () -> Unit,
    onCreated: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(state.createdUserId) {
        if (state.createdUserId != null) onCreated()
    }

    ScreenScaffold(
        title = "Новый клиент",
        modifier = modifier,
        onBack = onBack,
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = state.lastName,
                onValueChange = { onFieldChange(ClientFormField.LAST_NAME, it) },
                label = { Text("Фамилия") },
                singleLine = true,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.firstName,
                onValueChange = { onFieldChange(ClientFormField.FIRST_NAME, it) },
                label = { Text("Имя") },
                singleLine = true,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.patronymic,
                onValueChange = { onFieldChange(ClientFormField.PATRONYMIC, it) },
                label = { Text("Отчество (необязательно)") },
                singleLine = true,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.email,
                onValueChange = { onFieldChange(ClientFormField.EMAIL, it) },
                label = { Text("E-mail") },
                singleLine = true,
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.phone,
                onValueChange = { onFieldChange(ClientFormField.PHONE, it) },
                label = { Text("Телефон (необязательно)") },
                placeholder = { Text("+7 912 123-45-67") },
                singleLine = true,
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.login,
                onValueChange = { onFieldChange(ClientFormField.LOGIN, it) },
                label = { Text("Логин") },
                singleLine = true,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.password,
                onValueChange = { onFieldChange(ClientFormField.PASSWORD, it) },
                label = { Text("Пароль") },
                singleLine = true,
                enabled = !state.isLoading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.passwordConfirm,
                onValueChange = { onFieldChange(ClientFormField.PASSWORD_CONFIRM, it) },
                label = { Text("Повторите пароль") },
                singleLine = true,
                enabled = !state.isLoading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Пароль: 8–64 символа, заглавная и строчная буквы, цифра и один из символов !@#$%?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val error = state.error
            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Spacer(Modifier.size(4.dp))

            Button(
                onClick = onSubmit,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("Создание…")
                } else {
                    Text("Зарегистрировать клиента")
                }
            }
        }
    }
}
