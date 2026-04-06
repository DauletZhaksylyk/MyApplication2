package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
    onSetupTwoFactor: () -> Unit
) {
    var q by remember { mutableStateOf("") }

    val filtered = remember(q, vm.market) {
        val s = q.trim().lowercase()
        if (s.isEmpty()) vm.market
        else vm.market.filter {
            it.ticker.lowercase().contains(s) || it.name.lowercase().contains(s)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Market") },
                actions = {
                    TextButton(onClick = onLogout) { Text("Logout") }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeader("Account", vm.formatMoney(vm.portfolioValue()))
                    Text(
                        "Cash: ${vm.formatMoney(vm.cash)}",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                    )
                }
            }

            OutlinedTextField(
                value = q,
                onValueChange = { q = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Поиск тикера/компании") }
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

            Text(
                "Stocks",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered) { s ->
                    val sign = if (s.changePct >= 0) "+" else "-"
                    val ch = "${sign}${"%.2f".format(abs(s.changePct))}%"

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenDetails(s.ticker) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(s.ticker, fontWeight = FontWeight.Bold)
                                Text(
                                    s.name,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                )
                            }
                            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                                Text(vm.formatMoney(s.price), fontWeight = FontWeight.SemiBold)
                                Text(
                                    ch,
                                    color = if (s.changePct >= 0) {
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

                items(vm.positions.values.toList()) { p ->
                    val pnl = vm.unrealizedPnl(p.ticker)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(p.ticker, fontWeight = FontWeight.Bold)
                                Text(
                                    "${p.shares} shares • avg ${vm.formatMoney(p.avgPrice)}",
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