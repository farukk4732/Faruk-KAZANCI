package com.example.ui.screens.tracker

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
import com.example.data.model.QazaRecord
import com.example.ui.theme.*
import com.example.ui.viewmodel.TrackerViewModel

@Composable
fun TrackerScreen(viewModel: TrackerViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val today = uiState.todayTracker
    val qaza = uiState.qazaRecord

    if (uiState.showBulkAdjustDialog) {
        BulkQazaAdjustDialog(
            currentRecord = qaza,
            onDismiss = { viewModel.setBulkAdjustDialog(false) },
            onSave = { fajr, dhuhr, asr, maghrib, isha, witr, fasting ->
                viewModel.setAllQazaCounts(fajr, dhuhr, asr, maghrib, isha, witr, fasting)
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
        // Header
        item {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = "İbadet & Kaza Takipçisi",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ImmersiveTextPrimary
                )
                Text(
                    text = "Günlük farz namazlar ve geçmiş kaza namazları takibi",
                    style = MaterialTheme.typography.bodySmall,
                    color = ImmersiveTextMuted
                )
            }
        }

        // Daily Prayers Checklist Card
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
                        Text(
                            text = "Bugünkü Namazlarım (${today.completedCount}/5)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ImmersivePrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (today.completedCount == 5) ImmersivePrimary else ImmersivePrimary.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (today.completedCount == 5) "Tamamlandı ✨" else "%${(today.progress * 100).toInt()}",
                                color = if (today.completedCount == 5) ImmersiveOnPrimary else ImmersivePrimary,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { today.progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = ImmersivePrimary,
                        trackColor = ImmersiveOutline.copy(alpha = 0.3f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        DailyPrayerChip("Sabah", today.fajrDone) { viewModel.toggleDailyPrayer("fajr") }
                        DailyPrayerChip("Öğle", today.dhuhrDone) { viewModel.toggleDailyPrayer("dhuhr") }
                        DailyPrayerChip("İkindi", today.asrDone) { viewModel.toggleDailyPrayer("asr") }
                        DailyPrayerChip("Akşam", today.maghribDone) { viewModel.toggleDailyPrayer("maghrib") }
                        DailyPrayerChip("Yatsı", today.ishaDone) { viewModel.toggleDailyPrayer("isha") }
                    }
                }
            }
        }

        // Qaza Summary & Estimation Banner
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ImmersivePrimaryContainer,
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersivePrimary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Toplam Kaza Borcu",
                                style = MaterialTheme.typography.bodySmall,
                                color = ImmersiveOnPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "${qaza.totalPrayerCount} Vakit Namaz",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ImmersiveOnPrimaryContainer
                            )
                        }

                        FilledTonalButton(
                            onClick = { viewModel.setBulkAdjustDialog(true) },
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = ImmersiveSurfaceCard, contentColor = ImmersivePrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Toplu Düzenle")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    val estDays = qaza.estimatedDaysToComplete(uiState.dailyPace)
                    val estMonths = estDays / 30
                    val estDaysRem = estDays % 30
                    Text(
                        text = "⏳ Günde ${uiState.dailyPace} vakit kaza kılarak yaklaşık $estDays günde ($estMonths ay $estDaysRem gün) tamamlayabilirsiniz.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ImmersiveOnPrimaryContainer.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.adjustQaza("all_one_day", -1) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ImmersivePrimary, contentColor = ImmersiveOnPrimary)
                    ) {
                        Icon(Icons.Default.CheckCircleOutline, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("1 Günlük Tüm Kazaları Kıldım (-1 Gün)")
                    }
                }
            }
        }

        // Qaza Prayers Grid Cards
        item {
            Text(
                text = "Vakit Kaza Sayacı",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ImmersivePrimary
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QazaCounterCard("Sabah Namazı", qaza.fajrCount, onAdd = { viewModel.adjustQaza("fajr", 1) }, onSub = { viewModel.adjustQaza("fajr", -1) })
                QazaCounterCard("Öğle Namazı", qaza.dhuhrCount, onAdd = { viewModel.adjustQaza("dhuhr", 1) }, onSub = { viewModel.adjustQaza("dhuhr", -1) })
                QazaCounterCard("İkindi Namazı", qaza.asrCount, onAdd = { viewModel.adjustQaza("asr", 1) }, onSub = { viewModel.adjustQaza("asr", -1) })
                QazaCounterCard("Akşam Namazı", qaza.maghribCount, onAdd = { viewModel.adjustQaza("maghrib", 1) }, onSub = { viewModel.adjustQaza("maghrib", -1) })
                QazaCounterCard("Yatsı Namazı", qaza.ishaCount, onAdd = { viewModel.adjustQaza("isha", 1) }, onSub = { viewModel.adjustQaza("isha", -1) })
                QazaCounterCard("Vitir Namazı", qaza.witrCount, onAdd = { viewModel.adjustQaza("witr", 1) }, onSub = { viewModel.adjustQaza("witr", -1) })
                QazaCounterCard("Kaza Orucu (Gün)", qaza.fastingDays, onAdd = { viewModel.adjustQaza("fasting", 1) }, onSub = { viewModel.adjustQaza("fasting", -1) })
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun DailyPrayerChip(title: String, isDone: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isDone) ImmersivePrimary else ImmersiveSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isDone) ImmersivePrimary else ImmersiveOutline.copy(alpha = 0.4f)),
        contentColor = if (isDone) ImmersiveOnPrimary else ImmersiveTextSecondary
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (isDone) ImmersiveOnPrimary else ImmersiveTextMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun QazaCounterCard(
    title: String,
    count: Int,
    onAdd: () -> Unit,
    onSub: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ImmersiveSurfaceCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ImmersiveTextPrimary
                )
                Text(
                    text = "Kalan: $count",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (count == 0) ImmersivePrimary else ImmersiveTextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onSub,
                    enabled = count > 0,
                    modifier = Modifier.size(36.dp).background(ImmersiveSurface, CircleShape)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Eksilt", modifier = Modifier.size(18.dp), tint = ImmersiveTextPrimary)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "$count",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ImmersiveTextPrimary,
                    modifier = Modifier.widthIn(min = 40.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.width(12.dp))

                IconButton(
                    onClick = onAdd,
                    modifier = Modifier.size(36.dp).background(ImmersivePrimary.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Arttır", tint = ImmersivePrimary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun BulkQazaAdjustDialog(
    currentRecord: QazaRecord,
    onDismiss: () -> Unit,
    onSave: (fajr: Int, dhuhr: Int, asr: Int, maghrib: Int, isha: Int, witr: Int, fasting: Int) -> Unit
) {
    var fajr by remember { mutableStateOf(currentRecord.fajrCount.toString()) }
    var dhuhr by remember { mutableStateOf(currentRecord.dhuhrCount.toString()) }
    var asr by remember { mutableStateOf(currentRecord.asrCount.toString()) }
    var maghrib by remember { mutableStateOf(currentRecord.maghribCount.toString()) }
    var isha by remember { mutableStateOf(currentRecord.ishaCount.toString()) }
    var witr by remember { mutableStateOf(currentRecord.witrCount.toString()) }
    var fasting by remember { mutableStateOf(currentRecord.fastingDays.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Toplu Kaza Borcu Belirleme", color = ImmersiveTextPrimary) },
        containerColor = ImmersiveSurfaceCard,
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)) {
                item {
                    Text("Geçmişten kalan tahmini kaza borçlarınızı giriniz:", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextSecondary)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(value = fajr, onValueChange = { fajr = it }, label = { Text("Sabah Kazası") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = dhuhr, onValueChange = { dhuhr = it }, label = { Text("Öğle Kazası") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = asr, onValueChange = { asr = it }, label = { Text("İkindi Kazası") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = maghrib, onValueChange = { maghrib = it }, label = { Text("Akşam Kazası") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = isha, onValueChange = { isha = it }, label = { Text("Yatsı Kazası") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = witr, onValueChange = { witr = it }, label = { Text("Vitir Kazası") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = fasting, onValueChange = { fasting = it }, label = { Text("Kaza Orucu (Gün)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        fajr.toIntOrNull() ?: 0,
                        dhuhr.toIntOrNull() ?: 0,
                        asr.toIntOrNull() ?: 0,
                        maghrib.toIntOrNull() ?: 0,
                        isha.toIntOrNull() ?: 0,
                        witr.toIntOrNull() ?: 0,
                        fasting.toIntOrNull() ?: 0
                    )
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
