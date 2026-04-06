package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.myapplication.vm.AppViewModel

private const val MIN_PASSWORD_LEN = 8

@Composable
fun RegisterScreen(
    vm: AppViewModel,
    onBackToLogin: () -> Unit,
    onSuccess: () -> Unit
) {
    var login by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(vm.isAuthed) {
        if (vm.isAuthed) onSuccess()
    }

    Column(Modifier.padding(16.dp)) {
        Text("Регистрация", style = MaterialTheme.typography.headlineSmall)

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = login,
            onValueChange = {
                login = it
                localError = null
            },
            label = { Text("Логин") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = pass,
            onValueChange = {
                pass = it
                localError = null
            },
            label = { Text("Пароль") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        localError?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        vm.authError?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                val trimmedLogin = login.trim()
                when {
                    trimmedLogin.isEmpty() -> {
                        localError = "Логин не должен быть пустым"
                    }

                    pass.length < MIN_PASSWORD_LEN -> {
                        localError = "Пароль должен быть минимум $MIN_PASSWORD_LEN символов"
                    }

                    else -> {
                        localError = null
                        vm.register(trimmedLogin, pass)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Создать аккаунт")
        }

        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = onBackToLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Назад к логину")
        }
    }
}
