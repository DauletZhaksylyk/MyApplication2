package com.example.myapplication.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.myapplication.security.QrCodeGenerator
import com.example.myapplication.vm.AppViewModel

@Composable
fun TwoFactorSetupScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onEnabled: () -> Unit
) {
    var code by remember { mutableStateOf("") }

    val otpUrl = vm.pendingOtpAuthUrl
    val secret = vm.pendingTotpSecret

    LaunchedEffect(Unit) {
        vm.beginTwoFactorSetup()
    }

    val qrBitmap = remember(otpUrl) {
        otpUrl?.let { QrCodeGenerator.generate(it) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Подключение Google Authenticator",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text("1. Открой Google Authenticator")
                Text("2. Нажми '+'")
                Text("3. Отсканируй QR-код")
                Text("4. Введи 6-значный код для подтверждения")

                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR Code",
                        modifier = Modifier.size(260.dp)
                    )
                }

                if (!secret.isNullOrBlank()) {
                    Text("Если QR не сканируется, введи секрет вручную:")
                    Text(
                        text = secret,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedTextField(
                    value = code,
                    onValueChange = {
                        code = it.filter { ch -> ch.isDigit() }.take(6)
                    },
                    label = { Text("Код из приложения") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                vm.authError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                Button(
                    onClick = {
                        vm.confirmTwoFactorSetup(code) {
                            onEnabled()
                        }
                    },
                    enabled = code.length == 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Подтвердить")
                }

                TextButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Назад")
                }
            }
        }
    }
}