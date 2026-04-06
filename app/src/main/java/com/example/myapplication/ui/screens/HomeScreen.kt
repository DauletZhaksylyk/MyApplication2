package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.SectionHeader
import com.example.myapplication.vm.AppViewModel
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: AppViewModel,
    onOpenDetails: (String) -> Unit,
    onTopUp: () -> Unit,
    onLogout: () -> Unit,
    onSetupTwoFactor: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    val filtered = remember(query, vm.market) {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) vm.market
        else vm.market.filter {
            it.ticker.lowercase().contains(normalized) || it.name.lowercase().contains(normalized)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (vm.currentLogin.isBlank()) "Market"
                        else "Market • ${vm.currentLogin}"
                    )
                },
                actions = {
                    TextButton(onClick = onLogout) { Text("Logout") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeader("Account", vm.formatMoney(vm.portfolioValue()))
                    Text(
                        "Cash: ${vm.formatMoney(vm.cash)}",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                    )
                    if (vm.isAdmin) {
                        Text(
                            "Administrator access enabled",
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Поиск тикера или компании") }
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onTopUp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Пополнить")
                }

                OutlinedButton(
                    onClick = onSetupTwoFactor,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("2FA / QR")
                }
            }

            if (vm.isAdmin) {
                OutlinedButton(
                    onClick = onOpenAdmin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Открыть админ-панель")
                }
            }

            Text(
                "Stocks",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered) { stock ->
                    val sign = if (stock.changePct >= 0) "+" else "-"
                    val change = "${sign}${"%.2f".format(abs(stock.changePct))}%"

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenDetails(stock.ticker) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(stock.ticker, fontWeight = FontWeight.Bold)
                                Text(
                                    stock.name,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(vm.formatMoney(stock.price), fontWeight = FontWeight.SemiBold)
                                Text(
                                    change,
                                    color = if (stock.changePct >= 0) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }

                item {
                    Text(
                        "Portfolio",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(vm.positions.values.toList()) { position ->
                    val pnl = vm.unrealizedPnl(position.ticker)

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(position.ticker, fontWeight = FontWeight.Bold)
                                Text(
                                    "${position.shares} shares • avg ${vm.formatMoney(position.avgPrice)}",
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                )
                            }
                            Text(
                                (if (pnl >= 0) "+" else "") + vm.formatMoney(pnl),
                                fontWeight = FontWeight.SemiBold,
                                color = if (pnl >= 0) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
