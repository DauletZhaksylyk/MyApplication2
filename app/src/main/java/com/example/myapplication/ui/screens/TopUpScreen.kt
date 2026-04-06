package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.vm.AppViewModel

@Composable
fun TopUpScreen(
    vm: AppViewModel,
    onBack: () -> Unit
) {
    var amount by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onBack) { Text("Назад") }

        Text("Пополнение баланса", style = MaterialTheme.typography.titleLarge)

        Text("Баланс: ${vm.formatMoney(vm.cash)}")

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Сумма") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        vm.topUpError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = { vm.topUp(amount) { onBack() } },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Пополнить")
        }
    }
}