package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.service.BiometricAuthManager
import com.example.ui.theme.*

@Composable
fun BiometricLockScreen(
    activity: FragmentActivity,
    onUnlockSuccess: () -> Unit,
    onVerifyPin: (String) -> Boolean
) {
    val biometricAuthManager = remember { BiometricAuthManager(activity) }
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (biometricAuthManager.isBiometricAvailable()) {
            biometricAuthManager.authenticate(
                onSuccess = onUnlockSuccess,
                onError = { errorMessage = it }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ImmersiveBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(ImmersivePrimary.copy(alpha = 0.15f), CircleShape)
                    .border(2.dp, ImmersivePrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = ImmersivePrimary,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Huzur Vakti",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ImmersiveTextPrimary
            )

            Text(
                text = "Uygulama Güvenlik Kilidi",
                style = MaterialTheme.typography.bodyMedium,
                color = ImmersiveTextMuted
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Biometric prompt retry button
            Button(
                onClick = {
                    errorMessage = null
                    biometricAuthManager.authenticate(
                        onSuccess = onUnlockSuccess,
                        onError = { errorMessage = it }
                    )
                },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ImmersivePrimary, contentColor = ImmersiveOnPrimary)
            ) {
                Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text("Biyometrik ile Kilidi Aç", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "veya PIN Kodunuzu Girin",
                style = MaterialTheme.typography.labelMedium,
                color = ImmersiveTextMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = enteredPin,
                onValueChange = {
                    if (it.length <= 4 && it.all { c -> c.isDigit() }) {
                        enteredPin = it
                        if (it.length == 4) {
                            if (onVerifyPin(it)) {
                                onUnlockSuccess()
                            } else {
                                errorMessage = "Geçersiz PIN Kodu!"
                            }
                        }
                    }
                },
                placeholder = { Text("••••", textAlign = TextAlign.Center, color = ImmersiveTextMuted, modifier = Modifier.fillMaxWidth()) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ImmersiveSurfaceCard,
                    unfocusedContainerColor = ImmersiveSurfaceCard,
                    focusedBorderColor = ImmersivePrimary,
                    unfocusedBorderColor = ImmersiveOutline
                ),
                modifier = Modifier.width(180.dp)
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
