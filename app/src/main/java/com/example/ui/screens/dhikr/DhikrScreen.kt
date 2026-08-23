package com.example.ui.screens.dhikr

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DhikrItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.DhikrViewModel

@Composable
fun DhikrScreen(viewModel: DhikrViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedDhikr = uiState.selectedDhikr

    var showResetConfirm by remember { mutableStateOf(false) }

    if (uiState.showAddDialog) {
        AddCustomDhikrDialog(
            onDismiss = { viewModel.setShowAddDialog(false) },
            onAdd = { ar, tr, mean, target ->
                viewModel.addCustomDhikr(ar, tr, mean, target)
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Sayacı Sıfırla", color = ImmersiveTextPrimary) },
            text = { Text("Bu zikrin sayacını sıfırlamak istediğinize emin misiniz?", color = ImmersiveTextSecondary) },
            containerColor = ImmersiveSurfaceCard,
            confirmButton = {
                TextButton(onClick = {
                    viewModel.reset()
                    showResetConfirm = false
                }) {
                    Text("Sıfırla", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("İptal", color = ImmersiveTextMuted)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ImmersiveBackground)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Bar & Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Akıllı Zikirmatik",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ImmersiveTextPrimary
                )
                Text(
                    text = "Bugünkü Toplam: ${uiState.totalTodayCount} Zikir",
                    style = MaterialTheme.typography.bodySmall,
                    color = ImmersivePrimary
                )
            }

            Row {
                IconButton(onClick = { viewModel.toggleVibration() }) {
                    Icon(
                        imageVector = if (uiState.vibrationEnabled) Icons.Default.Vibration else Icons.Default.Smartphone,
                        contentDescription = "Titreşim",
                        tint = if (uiState.vibrationEnabled) ImmersivePrimary else ImmersiveTextMuted
                    )
                }
                IconButton(onClick = { viewModel.setShowAddDialog(true) }) {
                    Icon(
                        Icons.Default.AddCircleOutline,
                        contentDescription = "Yeni Zikir Ekle",
                        tint = ImmersivePrimary
                    )
                }
            }
        }

        // Dhikr Presets Carousel
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(uiState.dhikrs, key = { it.id }) { dhikr ->
                val isSelected = dhikr.id == selectedDhikr?.id
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectDhikr(dhikr) },
                    label = { Text(dhikr.turkishTitle) },
                    shape = RoundedCornerShape(20.dp),
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ImmersivePrimary,
                        selectedLabelColor = ImmersiveOnPrimary,
                        containerColor = ImmersiveSurfaceCard,
                        labelColor = ImmersiveTextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = if (isSelected) ImmersivePrimary else ImmersiveOutline.copy(alpha = 0.4f)
                    )
                )
            }
        }

        // Active Dhikr Details Card
        if (selectedDhikr != null) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ImmersiveSurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = selectedDhikr.arabicText,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = ImmersivePrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = selectedDhikr.turkishTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "\"${selectedDhikr.meaning}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = ImmersiveTextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Big Touch Counter Circle
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ImmersivePrimaryContainer.copy(alpha = 0.9f),
                            ImmersiveSurfaceCard
                        )
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    viewModel.increment()
                },
            contentAlignment = Alignment.Center
        ) {
            // Target Progress Arc
            val progress = selectedDhikr?.progress ?: 0f
            val animatedProgress by animateFloatAsState(targetValue = progress, label = "dhikr_progress")

            CircularProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxSize().padding(8.dp),
                strokeWidth = 8.dp,
                color = ImmersivePrimary,
                trackColor = ImmersiveOutline.copy(alpha = 0.3f),
                strokeCap = StrokeCap.Round
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${selectedDhikr?.count ?: 0}",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ImmersiveOnPrimaryContainer
                )
                Text(
                    text = "Hedef: ${selectedDhikr?.target ?: 33} • Tur: ${selectedDhikr?.lap ?: 0}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ImmersiveTextMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ImmersivePrimary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "Dokun",
                        style = MaterialTheme.typography.labelSmall,
                        color = ImmersivePrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Bottom Actions (Reset + Delete if custom)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { showResetConfirm = true },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ImmersivePrimary),
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Sayacı Sıfırla")
            }

            if (selectedDhikr != null && !selectedDhikr.isPreset) {
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(onClick = { viewModel.deleteDhikr(selectedDhikr) }) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Zikri Sil", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AddCustomDhikrDialog(
    onDismiss: () -> Unit,
    onAdd: (arabic: String, title: String, meaning: String, target: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var arabic by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("33") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Özel Zikir Ekle", color = ImmersiveTextPrimary) },
        containerColor = ImmersiveSurfaceCard,
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Zikir Başlığı (Türkçe)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = arabic,
                    onValueChange = { arabic = it },
                    label = { Text("Arapça Metin (İsteğe bağlı)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = { Text("Anlamı / Fazileti") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    label = { Text("Hedef Sayı (Örn: 33, 99, 100)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val target = targetText.toIntOrNull() ?: 33
                        onAdd(arabic, title, meaning, target)
                    }
                },
                enabled = title.isNotBlank(),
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
