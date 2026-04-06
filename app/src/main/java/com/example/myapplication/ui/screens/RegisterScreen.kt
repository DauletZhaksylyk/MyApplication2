package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.vm.AppViewModel

@Composable
fun RegisterScreen(
    vm: AppViewModel,
    onBackToLogin: () -> Unit,
    onSuccess: () -> Unit
) {
    val MIN_PASSWORD_LEN = 8

    var login by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    // Если авторизовались (после register) — уходим на HOME
    LaunchedEffect(vm.isAuthed) {
        if (vm.isAuthed) onSuccess()
    }

    Column(Modifier.padding(16.dp)) {
        Text("Регистрация", style = MaterialTheme.typography.headlineSmall)

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = login,
            onValueChange = { login = it },
            label = { Text("Логин") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = pass,
            onValueChange = { pass = it },
            label = { Text("Пароль") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        vm.authError?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { vm.register(login.trim(), pass) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Создать аккаунт") }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onBackToLogin, modifier = Modifier.fillMaxWidth()) {
            Text("Назад к логину")
        }

        Button(
            onClick = {
                val l = login.trim()
                when {
                    l.isEmpty() -> localError = "Логин не должен быть пустым"
                    pass.length < MIN_PASSWORD_LEN -> localError = "Пароль должен быть минимум $MIN_PASSWORD_LEN символов"
                    else -> {
                        localError = null
                        vm.register(l, pass)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Создать аккаунт") }

        localError?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}