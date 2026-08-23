package com.example.ui.screens.quran

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Ayah
import com.example.data.model.JuzInfo
import com.example.data.model.QuranBookmark
import com.example.data.model.Surah
import com.example.ui.theme.*
import com.example.ui.viewmodel.QuranUiState
import com.example.ui.viewmodel.QuranViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(viewModel: QuranViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.message) {
        uiState.message?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    if (uiState.activeSurah != null) {
        SurahReaderScreen(
            surah = uiState.activeSurah!!,
            ayahs = uiState.activeAyahs,
            uiState = uiState,
            viewModel = viewModel,
            onBack = { viewModel.closeSurah() }
        )
    } else {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ImmersiveBackground)
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = "Kur'an-ı Kerim",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = ImmersiveTextPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )

                    // Tab Selector (Sureler, Cüzler, Yer İmleri, Arama)
                    TabRow(
                        selectedTabIndex = uiState.selectedTab,
                        containerColor = ImmersiveBackground,
                        contentColor = ImmersivePrimary
                    ) {
                        Tab(
                            selected = uiState.selectedTab == 0,
                            onClick = { viewModel.setTab(0) },
                            text = { Text("Sureler (114)", fontWeight = if (uiState.selectedTab == 0) FontWeight.Bold else FontWeight.Normal) },
                            selectedContentColor = ImmersivePrimary,
                            unselectedContentColor = ImmersiveTextMuted
                        )
                        Tab(
                            selected = uiState.selectedTab == 1,
                            onClick = { viewModel.setTab(1) },
                            text = { Text("Cüzler (30)", fontWeight = if (uiState.selectedTab == 1) FontWeight.Bold else FontWeight.Normal) },
                            selectedContentColor = ImmersivePrimary,
                            unselectedContentColor = ImmersiveTextMuted
                        )
                        Tab(
                            selected = uiState.selectedTab == 2,
                            onClick = { viewModel.setTab(2) },
                            text = { Text("Yer İmleri (${uiState.bookmarks.size})", fontWeight = if (uiState.selectedTab == 2) FontWeight.Bold else FontWeight.Normal) },
                            selectedContentColor = ImmersivePrimary,
                            unselectedContentColor = ImmersiveTextMuted
                        )
                        Tab(
                            selected = uiState.selectedTab == 3,
                            onClick = { viewModel.setTab(3) },
                            icon = { Icon(Icons.Default.Search, contentDescription = "Arama") },
                            selectedContentColor = ImmersivePrimary,
                            unselectedContentColor = ImmersiveTextMuted
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(ImmersiveBackground)
            ) {
                when (uiState.selectedTab) {
                    0 -> SurahsListTab(
                        surahs = uiState.surahs,
                        downloadedIds = uiState.downloadedSurahIds,
                        onSurahClick = { viewModel.openSurah(it) },
                        onDownloadClick = { viewModel.toggleOfflineDownload(it) }
                    )
                    1 -> JuzListTab(
                        juzList = uiState.juzList,
                        onJuzClick = { juz ->
                            val targetSurah = uiState.surahs.find { it.nameTurkish.contains(juz.startSurahName, ignoreCase = true) } ?: uiState.surahs.first()
                            viewModel.openSurah(targetSurah)
                        }
                    )
                    2 -> BookmarksTab(
                        bookmarks = uiState.bookmarks,
                        onBookmarkClick = { b ->
                            val surah = uiState.surahs.find { it.id == b.surahId }
                            if (surah != null) viewModel.openSurah(surah)
                        },
                        onDeleteClick = { b ->
                            viewModel.toggleBookmark(Ayah(0, b.surahId, b.ayahNumber, "", "", ""))
                        }
                    )
                    3 -> QuranSearchTab(
                        query = uiState.searchQuery,
                        results = uiState.searchResults,
                        onQueryChange = { viewModel.updateSearchQuery(it) },
                        onSurahClick = { viewModel.openSurah(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun SurahsListTab(
    surahs: List<Surah>,
    downloadedIds: Set<Int>,
    onSurahClick: (Surah) -> Unit,
    onDownloadClick: (Surah) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        items(surahs, key = { it.id }) { surah ->
            val isDownloaded = downloadedIds.contains(surah.id)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ImmersiveSurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onSurahClick(surah) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(ImmersivePrimary.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = surah.id.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ImmersivePrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = surah.nameTurkish,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ImmersiveTextPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "(${surah.meaningTurkish})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ImmersiveTextMuted
                                )
                            }
                            Text(
                                text = "${surah.revelationPlace} • ${surah.ayahCount} Ayet • Sayfa ${surah.pageNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ImmersiveTextSecondary
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = surah.nameArabic,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ImmersivePrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { onDownloadClick(surah) }) {
                            Icon(
                                imageVector = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.DownloadForOffline,
                                contentDescription = if (isDownloaded) "İndirildi" else "Çevrimdışı İndir",
                                tint = if (isDownloaded) ImmersivePrimary else ImmersiveTextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JuzListTab(
    juzList: List<JuzInfo>,
    onJuzClick: (JuzInfo) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        items(juzList, key = { it.juzNumber }) { juz ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ImmersiveSurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onJuzClick(juz) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(ImmersivePrimary.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${juz.juzNumber}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ImmersivePrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = "${juz.juzNumber}. Cüz",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ImmersiveTextPrimary
                            )
                            Text(
                                text = "${juz.startSurahName} Suresi • Başlangıç: Sayfa ${juz.startPage}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ImmersiveTextSecondary
                            )
                        }
                    }

                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ImmersiveTextMuted)
                }
            }
        }
    }
}

@Composable
fun BookmarksTab(
    bookmarks: List<QuranBookmark>,
    onBookmarkClick: (QuranBookmark) -> Unit,
    onDeleteClick: (QuranBookmark) -> Unit
) {
    if (bookmarks.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.BookmarkBorder, contentDescription = null, modifier = Modifier.size(56.dp), tint = ImmersiveTextMuted)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Henüz kaydedilmiş yer iminiz yok", style = MaterialTheme.typography.bodyLarge, color = ImmersiveTextSecondary)
                Text("Ayetlerin yanındaki yer imi butonuna dokunarak kaydedebilirsiniz", style = MaterialTheme.typography.bodySmall, color = ImmersiveTextMuted)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            items(bookmarks, key = { it.id }) { bookmark ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ImmersiveSurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onBookmarkClick(bookmark) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${bookmark.surahName} Suresi - ${bookmark.ayahNumber}. Ayet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ImmersivePrimary
                            )
                            if (bookmark.note.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = bookmark.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ImmersiveTextSecondary
                                )
                            }
                        }

                        IconButton(onClick = { onDeleteClick(bookmark) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuranSearchTab(
    query: String,
    results: List<Pair<Surah, List<Ayah>>>,
    onQueryChange: (String) -> Unit,
    onSurahClick: (Surah) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Sure adı veya meal içinde ara...", color = ImmersiveTextMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ImmersivePrimary) },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ImmersiveSurfaceCard,
                unfocusedContainerColor = ImmersiveSurfaceCard,
                focusedBorderColor = ImmersivePrimary,
                unfocusedBorderColor = ImmersiveOutline
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (results.isEmpty() && query.isNotBlank()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Eşleşen sonuç bulunamadı", color = ImmersiveTextMuted)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(results) { (surah, ayahs) ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ImmersiveSurfaceCard,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { onSurahClick(surah) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${surah.nameTurkish} Suresi (${surah.nameArabic})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ImmersivePrimary
                                )
                                Text(
                                    text = "${surah.ayahCount} Ayet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ImmersiveTextMuted
                                )
                            }
                            ayahs.firstOrNull()?.let { ayah ->
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${ayah.numberInSurah}. Ayet: \"${ayah.turkishTranslation}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ImmersiveTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    surah: Surah,
    ayahs: List<Ayah>,
    uiState: QuranUiState,
    viewModel: QuranViewModel,
    onBack: () -> Unit
) {
    var showFontDialog by remember { mutableStateOf(false) }

    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = { Text("Yazı Boyutu ve Görünüm", color = ImmersiveTextPrimary) },
            containerColor = ImmersiveSurfaceCard,
            text = {
                Column {
                    Text("Arapça Metin Boyutu: ${uiState.arabicFontSize.toInt()}sp", color = ImmersiveTextSecondary)
                    Slider(
                        value = uiState.arabicFontSize,
                        onValueChange = { viewModel.setArabicFontSize(it) },
                        valueRange = 18f..38f,
                        colors = SliderDefaults.colors(thumbColor = ImmersivePrimary, activeTrackColor = ImmersivePrimary)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Meal Boyutu: ${uiState.translationFontSize.toInt()}sp", color = ImmersiveTextSecondary)
                    Slider(
                        value = uiState.translationFontSize,
                        onValueChange = { viewModel.setTranslationFontSize(it) },
                        valueRange = 12f..22f,
                        colors = SliderDefaults.colors(thumbColor = ImmersivePrimary, activeTrackColor = ImmersivePrimary)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Okunuşu Göster", color = ImmersiveTextSecondary)
                        Switch(
                            checked = uiState.showTransliteration,
                            onCheckedChange = { viewModel.toggleTransliteration() },
                            colors = SwitchDefaults.colors(checkedThumbColor = ImmersivePrimary, checkedTrackColor = ImmersivePrimaryContainer)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontDialog = false }) {
                    Text("Tamam", color = ImmersivePrimary)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${surah.nameTurkish} Suresi (${surah.nameArabic})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveTextPrimary
                        )
                        Text(
                            text = "${surah.revelationPlace} • ${surah.ayahCount} Ayet",
                            style = MaterialTheme.typography.bodySmall,
                            color = ImmersiveTextMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = ImmersiveTextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { showFontDialog = true }) {
                        Icon(Icons.Default.FormatSize, contentDescription = "Yazı Boyutu", tint = ImmersivePrimary)
                    }
                    IconButton(onClick = { viewModel.toggleOfflineDownload(surah) }) {
                        val isDownloaded = uiState.downloadedSurahIds.contains(surah.id)
                        Icon(
                            imageVector = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                            contentDescription = "İndir",
                            tint = if (isDownloaded) ImmersivePrimary else ImmersiveTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ImmersiveBackground)
            )
        },
        bottomBar = {
            // Audio Playback Controller
            Surface(
                tonalElevation = 8.dp,
                color = ImmersiveSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, ImmersiveOutline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.togglePlayPause() },
                            modifier = Modifier
                                .size(42.dp)
                                .background(ImmersivePrimary, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (uiState.isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Oynat / Durdur",
                                tint = ImmersiveOnPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (uiState.isPlayingAudio) "Ayet Dinleniyor (${uiState.playingAyahNumber ?: 1})" else "Sureyi Dinle (Mişari Raşid)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ImmersiveTextPrimary
                            )
                            Text(
                                text = "Çevrimdışı ve Canlı Dinleme",
                                style = MaterialTheme.typography.bodySmall,
                                color = ImmersiveTextMuted
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ImmersiveBackground)
                .padding(horizontal = 16.dp)
        ) {
            // Bismillah Header (Except Surah 9 At-Tawbah)
            if (surah.id != 9 && surah.id != 1) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = ImmersivePrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            items(ayahs, key = { it.numberInSurah }) { ayah ->
                val isBookmarked = uiState.bookmarks.any { it.surahId == surah.id && it.ayahNumber == ayah.numberInSurah }
                val isPlaying = uiState.isPlayingAudio && uiState.playingAyahNumber == ayah.numberInSurah

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isPlaying) ImmersivePrimaryContainer.copy(alpha = 0.5f) else ImmersiveSurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isPlaying) ImmersivePrimary else ImmersiveOutline.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Top row of Ayah (Ayah badge + actions)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(ImmersivePrimary.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${ayah.numberInSurah}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ImmersivePrimary
                                )
                            }

                            Row {
                                IconButton(onClick = { viewModel.playAyahAudio(ayah) }) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.VolumeUp else Icons.Default.PlayCircleOutline,
                                        contentDescription = "Dinle",
                                        tint = if (isPlaying) ImmersivePrimary else ImmersiveTextMuted
                                    )
                                }
                                IconButton(onClick = { viewModel.toggleBookmark(ayah) }) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Yer İmi",
                                        tint = if (isBookmarked) ImmersivePrimary else ImmersiveTextMuted
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Arabic Text
                        Text(
                            text = ayah.arabicText,
                            fontSize = uiState.arabicFontSize.sp,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveTextPrimary,
                            textAlign = TextAlign.Right,
                            lineHeight = (uiState.arabicFontSize * 1.6f).sp,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Transliteration (Okunuş)
                        if (uiState.showTransliteration && ayah.turkishTransliteration.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = ayah.turkishTransliteration,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ImmersivePrimary,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }

                        // Turkish Translation (Meal)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ayah.turkishTranslation,
                            fontSize = uiState.translationFontSize.sp,
                            color = ImmersiveTextSecondary,
                            lineHeight = (uiState.translationFontSize * 1.4f).sp
                        )
                    }
                }
            }
        }
    }
}
