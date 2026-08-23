package com.example.ui.screens.prayer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyPrayerTimes
import com.example.data.model.NextPrayerInfo
import com.example.data.model.PrayerType
import com.example.ui.components.CitySelectionDialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    viewModel: MainViewModel,
    onNavigateToSettings: () -> Unit
) {
    val prayerState by viewModel.prayerState.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()
    var showCityDialog by remember { mutableStateOf(false) }

    val prayerTimes = prayerState.prayerTimes
    val nextInfo = prayerState.nextPrayerInfo
    val kerahat = prayerState.kerahatStatus

    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy, EEEE", Locale("tr")) }
    val currentDateStr = remember(prayerState.selectedDate) { dateFormat.format(prayerState.selectedDate.time) }

    if (showCityDialog) {
        CitySelectionDialog(
            currentCity = appSettings.selectedCity,
            onCitySelected = { viewModel.changeCity(it) },
            onDismiss = { showCityDialog = false }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ImmersiveBackground)
    ) {
        // 1. Top Immersive Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Location & Hijri Date Column
                Column(
                    modifier = Modifier.clickable { showCityDialog = true }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = "Konum",
                            tint = ImmersivePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${appSettings.selectedCity.displayName}, TR",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ImmersiveTextPrimary,
                            letterSpacing = 0.3.sp
                        )
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = ImmersiveTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = (prayerTimes?.hijriDate ?: "15 ŞABAN 1447").uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ImmersiveTextMuted,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.8.sp,
                        modifier = Modifier.padding(start = 2.dp, top = 2.dp)
                    )
                }

                // Header Action Badges (Security status & Profile/Settings)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(ImmersiveSurfaceVariant, CircleShape)
                            .clickable { viewModel.lockApp() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (appSettings.security.isBiometricEnabled) Icons.Default.Fingerprint else Icons.Default.Lock,
                            contentDescription = "Güvenlik Kilidi",
                            tint = ImmersivePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(ImmersivePrimary, CircleShape)
                            .border(2.dp, ImmersiveOutline, CircleShape)
                            .clickable { viewModel.navigateTo(AppScreen.PROFILE) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (appSettings.profile.name.isNotBlank()) appSettings.profile.name.take(1).uppercase() else "H",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveOnPrimary
                        )
                    }
                }
            }
        }

        // 2. Immersive Hero Next Prayer Card (with Rich Violet Gradient & Watermark)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF381E72),
                                Color(0xFF281452),
                                ImmersiveBackground
                            )
                        )
                    )
                    .border(1.dp, ImmersiveOutline, RoundedCornerShape(32.dp))
                    .padding(vertical = 28.dp, horizontal = 24.dp)
            ) {
                // Subtle decorative watermark night crescent
                Icon(
                    imageVector = Icons.Default.NightsStay,
                    contentDescription = null,
                    tint = ImmersivePrimary.copy(alpha = 0.12f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(110.dp)
                        .offset(x = 18.dp, y = (-12).dp)
                        .rotate(14f)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SIRADAKİ VAKİT",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ImmersivePrimary,
                        letterSpacing = 3.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = nextInfo?.nextPrayer?.turkishName ?: "İmsak",
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp),
                        fontWeight = FontWeight.Light,
                        color = ImmersiveTextPrimary,
                        letterSpacing = (-0.5).sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val nextPrayerTime = nextInfo?.nextPrayer?.let { prayerTimes?.getTime(it) } ?: "05:42"
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = nextPrayerTime,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveOnPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "kalan ${nextInfo?.formattedRemaining ?: "01:24:12"}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = ImmersiveTextMuted,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Progress bar
                    if (nextInfo != null) {
                        LinearProgressIndicator(
                            progress = { nextInfo.progress },
                            modifier = Modifier
                                .width(200.dp)
                                .height(5.dp)
                                .clip(CircleShape),
                            color = ImmersivePrimary,
                            trackColor = ImmersiveOutline.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Frosted Glass Sync Badge
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ImmersivePrimary.copy(alpha = 0.10f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ImmersivePrimary.copy(alpha = 0.25f)),
                        modifier = Modifier.clickable { viewModel.refreshPrayerTimes() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Sync,
                                contentDescription = "Senkronizasyon",
                                tint = ImmersivePrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (prayerState.isSyncing) "SENKRONİZE EDİLİYOR..." else "OTOMATİK SENKRONİZE EDİLDİ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ImmersivePrimary,
                                letterSpacing = 1.2.sp,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // 3. Quick Action Hub (Kıble, Kur'an-ı Kerim, Zikirmatik, İbadet)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick Action: Qibla
                    QuickActionCard(
                        title = "Kıble Pusulası",
                        subtitle = "231° GB • Canlı Pusula",
                        icon = Icons.Default.Explore,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.QIBLA) }
                    )

                    // Quick Action: Quran
                    QuickActionCard(
                        title = "Kur'an-ı Kerim",
                        subtitle = "114 Sure & Hatim",
                        icon = Icons.Default.MenuBook,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.QURAN) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick Action: Dhikr
                    QuickActionCard(
                        title = "Zikirmatik",
                        subtitle = "Akıllı Tesbih & Tur",
                        icon = Icons.Default.TouchApp,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.DHIKR) }
                    )

                    // Quick Action: Tracker
                    QuickActionCard(
                        title = "İbadet & Kaza",
                        subtitle = "5 Vakit Takibi",
                        icon = Icons.Default.EventAvailable,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.TRACKER) }
                    )
                }
            }
        }

        // Kerahat Alert Warning Banner (If active)
        if (kerahat != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = kerahat,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 4. Daily Prayer Times Section (Immersive Card Container with rounded top 32.dp)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = ImmersiveSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Header of Daily Prayer times with Offline Mode badge
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp, start = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GÜNLÜK VAKİTLER",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ImmersivePrimary,
                            letterSpacing = 1.2.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable { viewModel.downloadOfflineDays(30) }
                        ) {
                            Icon(
                                Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = ImmersivePrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (prayerState.cachedDaysCount > 0) "Çevrimdışı Mod (${prayerState.cachedDaysCount} Gün)" else "Çevrimdışı İndir",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ImmersivePrimary
                            )
                        }
                    }

                    if (prayerTimes != null) {
                        val prayers = listOf(
                            Triple(PrayerType.FAJR, prayerTimes.fajr, FajrColor),
                            Triple(PrayerType.SUNRISE, prayerTimes.sunrise, SunriseColor),
                            Triple(PrayerType.DHUHR, prayerTimes.dhuhr, DhuhrColor),
                            Triple(PrayerType.ASR, prayerTimes.asr, AsrColor),
                            Triple(PrayerType.MAGHRIB, prayerTimes.maghrib, MaghribColor),
                            Triple(PrayerType.ISHA, prayerTimes.isha, IshaColor)
                        )

                        prayers.forEach { (type, timeStr, accentColor) ->
                            val isNext = nextInfo?.nextPrayer == type
                            ImmersivePrayerTimeRow(
                                prayerType = type,
                                timeString = timeStr,
                                isNext = isNext
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    } else if (prayerState.isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ImmersivePrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Sunnah & Auxiliary Times (Duha / Tahajjud)
                    if (prayerTimes != null) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ImmersiveSurfaceCard,
                            border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "✨ Mübarek Nafile Vakitleri",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ImmersivePrimary
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("☀️ Kuşluk (Duhâ)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = ImmersiveTextPrimary)
                                        Text("Güneşten 45 dk sonra", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextMuted)
                                        Text(prayerTimes.duhaStartTime, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SunriseColor)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("🌙 Gece Teheccüd", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = ImmersiveTextPrimary)
                                        Text("Gecenin son 1/3'i", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextMuted)
                                        Text(prayerTimes.tahajjudStartTime, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = IshaColor)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Calculation Method & Institution Footnote
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "📐 ${appSettings.calculationMethod.title.take(30)} • ${appSettings.juristicMethod.title.take(15)}",
                            color = ImmersiveTextMuted,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = ImmersiveSurfaceCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(ImmersivePrimary.copy(alpha = 0.12f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = ImmersivePrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = ImmersiveTextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = ImmersiveTextMuted
                )
            }
        }
    }
}

@Composable
fun ImmersivePrayerTimeRow(
    prayerType: PrayerType,
    timeString: String,
    isNext: Boolean
) {
    if (isNext) {
        // Active Highlight Card: Rich lavender #D0BCFF background with deep purple #381E72 text & glow
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ImmersivePrimary,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = prayerType.turkishName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ImmersiveOnPrimary
                    )
                    Text(
                        text = "(${prayerType.arabicName})",
                        style = MaterialTheme.typography.bodySmall,
                        color = ImmersiveOnPrimary.copy(alpha = 0.75f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveOnPrimary
                    )
                    Icon(
                        Icons.Default.NotificationsActive,
                        contentDescription = "Aktif",
                        tint = ImmersiveOnPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    } else {
        // Inactive Card: Sleek dark surface with subtle border
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ImmersiveOutline.copy(alpha = 0.20f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = prayerType.turkishName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = ImmersiveTextPrimary
                    )
                    Text(
                        text = prayerType.arabicName,
                        style = MaterialTheme.typography.bodySmall,
                        color = ImmersiveTextMuted
                    )
                }

                Text(
                    text = timeString,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ImmersiveTextSecondary
                )
            }
        }
    }
}
