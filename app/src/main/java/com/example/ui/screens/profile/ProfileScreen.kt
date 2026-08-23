package com.example.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onNavigateToSettings: () -> Unit
) {
    val appSettings by viewModel.appSettings.collectAsState()
    val prayerState by viewModel.prayerState.collectAsState()
    val profile = appSettings.profile
    val security = appSettings.security

    var showEditProfileDialog by remember { mutableStateOf(false) }

    val syncDateStr = remember(appSettings.offlineSync.lastSyncTimestamp) {
        val ts = appSettings.offlineSync.lastSyncTimestamp
        if (ts == 0L) {
            "Henüz senkronize edilmedi"
        } else {
            val df = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            df.format(Date(ts))
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            currentProfile = profile,
            onDismiss = { showEditProfileDialog = false },
            onSave = { updated ->
                viewModel.updateUserProfile(updated)
                showEditProfileDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ImmersiveBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Profile Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ImmersiveSurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .background(ImmersivePrimary, CircleShape)
                            .border(2.dp, ImmersiveOutline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (profile.name.isNotBlank()) profile.name.take(1).uppercase() else "H",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveOnPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = profile.name.ifBlank { "Huzur Vakti Yolcusu" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveTextPrimary
                    )

                    Text(
                        text = profile.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ImmersivePrimary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { showEditProfileDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ImmersivePrimary),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Profili Düzenle")
                    }
                }
            }
        }

        // Daily Spiritual Goals Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ImmersiveSurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "🎯 Günlük İbadet Hedeflerim",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ImmersivePrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("📖 Günlük Kur'an Okuma", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = ImmersiveTextPrimary)
                            Text("Hedef: ${profile.dailyQuranGoalPages} Sayfa", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextMuted)
                        }
                        Text("${profile.dailyQuranGoalPages} Sayfa", fontWeight = FontWeight.Bold, color = ImmersivePrimary)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = ImmersiveOutline.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("📿 Günlük Zikir Hedefi", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = ImmersiveTextPrimary)
                            Text("Hedef: ${profile.dailyDhikrGoal} Adet", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextMuted)
                        }
                        Text("${profile.dailyDhikrGoal} Adet", fontWeight = FontWeight.Bold, color = ImmersivePrimary)
                    }
                }
            }
        }

        // Security & Biometrics Status Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ImmersiveSurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Fingerprint,
                                contentDescription = null,
                                tint = if (security.isBiometricEnabled) ImmersivePrimary else ImmersiveTextMuted,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Biyometrik & PIN Güvenliği",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ImmersiveTextPrimary
                                )
                                Text(
                                    text = if (security.isBiometricEnabled) "Aktif (Parmak İzi / PIN koruması)" else "Devre Dışı",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (security.isBiometricEnabled) ImmersivePrimary else ImmersiveTextMuted
                                )
                            }
                        }

                        IconButton(onClick = onNavigateToSettings) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Ayarlara Git", tint = ImmersiveTextMuted)
                        }
                    }
                }
            }
        }

        // Offline Data & Sync Status Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ImmersiveSurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Sync,
                                contentDescription = null,
                                tint = ImmersivePrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Otomatik Senkronizasyon & Veri",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ImmersiveTextPrimary
                                )
                                Text(
                                    text = "Son Senkronizasyon: $syncDateStr",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ImmersiveTextMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Çevrimdışı Önbellek:", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextSecondary)
                        Text("${prayerState.cachedDaysCount} Günlük Vakit Hazır", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = ImmersivePrimary)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun EditProfileDialog(
    currentProfile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(currentProfile.name) }
    var title by remember { mutableStateOf(currentProfile.title) }
    var quranPages by remember { mutableStateOf(currentProfile.dailyQuranGoalPages.toString()) }
    var dhikrTarget by remember { mutableStateOf(currentProfile.dailyDhikrGoal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Profili Düzenle", color = ImmersiveTextPrimary) },
        containerColor = ImmersiveSurfaceCard,
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Adınız / Hitap") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Manevi Ünvan / Niyet") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = quranPages,
                    onValueChange = { quranPages = it },
                    label = { Text("Günlük Kur'an Hedefi (Sayfa)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = dhikrTarget,
                    onValueChange = { dhikrTarget = it },
                    label = { Text("Günlük Zikir Hedefi (Adet)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = currentProfile.copy(
                        name = name,
                        title = title,
                        dailyQuranGoalPages = quranPages.toIntOrNull() ?: 5,
                        dailyDhikrGoal = dhikrTarget.toIntOrNull() ?: 100
                    )
                    onSave(updated)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ImmersivePrimary, contentColor = ImmersiveOnPrimary)
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal", color = ImmersiveTextMuted)
            }
        }
    )
}
