package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.Sparkline
import com.example.myapplication.vm.AppViewModel
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(vm: AppViewModel, ticker: String, onBack: () -> Unit) {
    val stock = vm.market.firstOrNull { it.ticker == ticker }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ticker) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Back") }
                }
            )
        }
    ) { pad ->
        if (stock == null) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("Не найдено")
            }
            return@Scaffold
        }

        var qty by remember { mutableStateOf("1") }
        val pos = vm.positions[ticker]

        val sign = if (stock.changePct >= 0) "+" else "-"
        val ch = "${sign}${"%.2f".format(abs(stock.changePct))}%"

        Column(
            modifier = Modifier.padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stock.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(vm.formatMoney(stock.price), fontWeight = FontWeight.SemiBold)
                        Text(
                            ch,
                            color = if (stock.changePct >= 0) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Sparkline(points = stock.history)
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Trade", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Cash: ${vm.formatMoney(vm.cash)}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
                    if (pos != null) {
                        val pnl = vm.unrealizedPnl(ticker)
                        Text(
                            "Position: ${pos.shares} shares • avg ${vm.formatMoney(pos.avgPrice)} • P/L ${(if (pnl >= 0) "+" else "") + vm.formatMoney(pnl)}",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    } else {
                        Text("Position: none", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
                    }

                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it.filter { c -> c.isDigit() }.take(6) },
                        singleLine = true,
                        label = { Text("Количество акций") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { vm.buy(ticker, qty.toIntOrNull() ?: 0) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) { Text("Buy") }

                        OutlinedButton(
                            onClick = { vm.sell(ticker, qty.toIntOrNull() ?: 0) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) { Text("Sell") }
                    }
                }
            }
        }
    }
}