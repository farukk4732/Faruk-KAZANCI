package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.data.model.CalculationMethod
import com.example.data.model.JuristicMethod
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val appSettings by viewModel.appSettings.collectAsState()
    val prayerState by viewModel.prayerState.collectAsState()

    var showMethodDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showNotificationFeedback by remember { mutableStateOf(false) }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            title = { Text("Hesaplama Yöntemi Seçin", color = ImmersiveTextPrimary) },
            containerColor = ImmersiveSurfaceCard,
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    items(CalculationMethod.values().size) { idx ->
                        val method = CalculationMethod.values()[idx]
                        val isSelected = method == appSettings.calculationMethod
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.changeCalculationMethod(method)
                                    showMethodDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    viewModel.changeCalculationMethod(method)
                                    showMethodDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = ImmersivePrimary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(method.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = ImmersiveTextPrimary)
                                Text(method.description, style = MaterialTheme.typography.bodySmall, color = ImmersiveTextMuted)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMethodDialog = false }) {
                    Text("Kapat", color = ImmersivePrimary)
                }
            }
        )
    }

    if (showPinDialog) {
        var pinInput by remember { mutableStateOf(appSettings.security.pinCode) }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("4 Haneli Güvenlik PIN Kodu", color = ImmersiveTextPrimary) },
            containerColor = ImmersiveSurfaceCard,
            text = {
                Column {
                    Text("Uygulama kilidini açmak için 4 haneli bir PIN kodu belirleyin:", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextSecondary)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) pinInput = it },
                        label = { Text("PIN Kodu") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateSecurity(appSettings.security.copy(pinCode = pinInput))
                        showPinDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ImmersivePrimary, contentColor = ImmersiveOnPrimary)
                ) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("İptal", color = ImmersiveTextMuted)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ayarlar & Özelleştirme", fontWeight = FontWeight.Bold, color = ImmersiveTextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = ImmersiveTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ImmersiveBackground)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ImmersiveBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Calculation Methods & School
            item {
                Text("🌍 Hesaplama & Fıkıh Yöntemleri", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ImmersivePrimary)
            }

            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = ImmersiveSurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showMethodDialog = true },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Hesaplama Enstitüsü", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = ImmersiveTextPrimary)
                                Text(appSettings.calculationMethod.title, style = MaterialTheme.typography.bodySmall, color = ImmersivePrimary)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ImmersiveTextMuted)
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = ImmersiveOutline.copy(alpha = 0.35f))
                        Spacer(modifier = Modifier.height(14.dp))

                        Text("İkindi (Asr) Mezhep Hesabı", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = ImmersiveTextPrimary)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = appSettings.juristicMethod == JuristicMethod.STANDARD,
                                onClick = { viewModel.changeJuristicMethod(JuristicMethod.STANDARD) },
                                label = { Text("Standart (Şafii/Maliki/Hanbeli)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImmersivePrimary,
                                    selectedLabelColor = ImmersiveOnPrimary,
                                    containerColor = ImmersiveSurface,
                                    labelColor = ImmersiveTextSecondary
                                )
                            )
                            FilterChip(
                                selected = appSettings.juristicMethod == JuristicMethod.HANAFI,
                                onClick = { viewModel.changeJuristicMethod(JuristicMethod.HANAFI) },
                                label = { Text("Hanefi (Asr-ı Sani)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImmersivePrimary,
                                    selectedLabelColor = ImmersiveOnPrimary,
                                    containerColor = ImmersiveSurface,
                                    labelColor = ImmersiveTextSecondary
                                )
                            )
                        }
                    }
                }
            }

            // 2. Notification Management
            item {
                Text("🔔 Bildirim & Ezan Yönetimi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ImmersivePrimary)
            }

            item {
                val notif = appSettings.notifications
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
                            Text("Tüm Bildirimleri Aç", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = ImmersiveTextPrimary)
                            Switch(
                                checked = notif.masterEnabled,
                                onCheckedChange = { viewModel.updateNotifications(notif.copy(masterEnabled = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = ImmersivePrimary, checkedTrackColor = ImmersivePrimaryContainer)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Cuma Kehf Suresi Hatırlatıcı", style = MaterialTheme.typography.bodyMedium, color = ImmersiveTextSecondary)
                            Switch(
                                checked = notif.fridayKahfReminder,
                                onCheckedChange = { viewModel.updateNotifications(notif.copy(fridayKahfReminder = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = ImmersivePrimary, checkedTrackColor = ImmersivePrimaryContainer)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Teheccüd Uyarısı", style = MaterialTheme.typography.bodyMedium, color = ImmersiveTextSecondary)
                            Switch(
                                checked = notif.tahajjudReminder,
                                onCheckedChange = { viewModel.updateNotifications(notif.copy(tahajjudReminder = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = ImmersivePrimary, checkedTrackColor = ImmersivePrimaryContainer)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                viewModel.sendTestNotification()
                                showNotificationFeedback = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ImmersivePrimary, contentColor = ImmersiveOnPrimary)
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test Bildirimi Gönder")
                        }

                        if (showNotificationFeedback) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("✅ Test bildirimi gönderildi!", color = ImmersivePrimary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // 3. Dark Mode & Theme Customization
            item {
                Text("🎨 Tema & Karanlık Mod", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ImmersivePrimary)
            }

            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = ImmersiveSurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Görünüm Modu", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = ImmersiveTextPrimary)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = appSettings.themeMode == AppThemeMode.DARK,
                                onClick = { viewModel.changeThemeMode(AppThemeMode.DARK) },
                                label = { Text("Karanlık") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImmersivePrimary,
                                    selectedLabelColor = ImmersiveOnPrimary,
                                    containerColor = ImmersiveSurface,
                                    labelColor = ImmersiveTextSecondary
                                )
                            )
                            FilterChip(
                                selected = appSettings.themeMode == AppThemeMode.AMOLED,
                                onClick = { viewModel.changeThemeMode(AppThemeMode.AMOLED) },
                                label = { Text("AMOLED") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImmersivePrimary,
                                    selectedLabelColor = ImmersiveOnPrimary,
                                    containerColor = ImmersiveSurface,
                                    labelColor = ImmersiveTextSecondary
                                )
                            )
                            FilterChip(
                                selected = appSettings.themeMode == AppThemeMode.LIGHT,
                                onClick = { viewModel.changeThemeMode(AppThemeMode.LIGHT) },
                                label = { Text("Açık") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImmersivePrimary,
                                    selectedLabelColor = ImmersiveOnPrimary,
                                    containerColor = ImmersiveSurface,
                                    labelColor = ImmersiveTextSecondary
                                )
                            )
                            FilterChip(
                                selected = appSettings.themeMode == AppThemeMode.SYSTEM,
                                onClick = { viewModel.changeThemeMode(AppThemeMode.SYSTEM) },
                                label = { Text("Sistem") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImmersivePrimary,
                                    selectedLabelColor = ImmersiveOnPrimary,
                                    containerColor = ImmersiveSurface,
                                    labelColor = ImmersiveTextSecondary
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text("Vurgu Rengi", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = ImmersiveTextPrimary)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = appSettings.themeAccent == ThemeAccent.IMMERSIVE,
                                onClick = { viewModel.changeThemeAccent(ThemeAccent.IMMERSIVE) },
                                label = { Text("✨ İmmersive") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImmersivePrimary,
                                    selectedLabelColor = ImmersiveOnPrimary,
                                    containerColor = ImmersiveSurface,
                                    labelColor = ImmersiveTextSecondary
                                )
                            )
                            FilterChip(
                                selected = appSettings.themeAccent == ThemeAccent.EMERALD,
                                onClick = { viewModel.changeThemeAccent(ThemeAccent.EMERALD) },
                                label = { Text("🌿 Zümrüt") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImmersivePrimary,
                                    selectedLabelColor = ImmersiveOnPrimary,
                                    containerColor = ImmersiveSurface,
                                    labelColor = ImmersiveTextSecondary
                                )
                            )
                            FilterChip(
                                selected = appSettings.themeAccent == ThemeAccent.GOLD,
                                onClick = { viewModel.changeThemeAccent(ThemeAccent.GOLD) },
                                label = { Text("🌟 Altın") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImmersivePrimary,
                                    selectedLabelColor = ImmersiveOnPrimary,
                                    containerColor = ImmersiveSurface,
                                    labelColor = ImmersiveTextSecondary
                                )
                            )
                        }
                    }
                }
            }

            // 4. Biometric & Security Options
            item {
                Text("🔒 Güvenlik & Biyometrik Giriş", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ImmersivePrimary)
            }

            item {
                val sec = appSettings.security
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Biyometrik Kilit (Parmak İzi / Yüz)", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = ImmersiveTextPrimary)
                                Text("Uygulama açılışında kimlik doğrulama", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextMuted)
                            }
                            Switch(
                                checked = sec.isBiometricEnabled,
                                onCheckedChange = { viewModel.updateSecurity(sec.copy(isBiometricEnabled = it, lockAppEntry = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = ImmersivePrimary, checkedTrackColor = ImmersivePrimaryContainer)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPinDialog = true },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Yedek Güvenlik PIN Kodu", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = ImmersiveTextPrimary)
                                Text(if (sec.pinCode.isNotBlank()) "PIN Kodu Ayarlandı (••••)" else "PIN Kodu Belirlenmedi", style = MaterialTheme.typography.bodySmall, color = ImmersivePrimary)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ImmersiveTextMuted)
                        }
                    }
                }
            }

            // 5. Offline Data & Sync Hub
            item {
                Text("💾 Çevrimdışı İndirme & Senkronizasyon", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ImmersivePrimary)
            }

            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = ImmersiveSurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "İnternet bağlantınız olmasa dahi namaz vakitlerini ve ezan alarmlarını hatasız kullanabilmek için toplu veri indirin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ImmersiveTextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { viewModel.downloadOfflineDays(30) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = ImmersiveSurface, contentColor = ImmersivePrimary)
                            ) {
                                Text("30 Gün İndir")
                            }

                            FilledTonalButton(
                                onClick = { viewModel.downloadOfflineDays(365) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = ImmersiveSurface, contentColor = ImmersivePrimary)
                            ) {
                                Text("1 Yıllık İndir")
                            }
                        }

                        if (prayerState.isSyncing) {
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = ImmersivePrimary)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}
