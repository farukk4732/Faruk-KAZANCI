package com.example.ui.viewmodel

import android.app.Application
import android.media.MediaPlayer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Ayah
import com.example.data.model.JuzInfo
import com.example.data.model.QuranBookmark
import com.example.data.model.Surah
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class QuranUiState(
    val selectedTab: Int = 0, // 0: Sureler, 1: Cüzler, 2: Yer İmleri, 3: Arama
    val surahs: List<Surah> = emptyList(),
    val juzList: List<JuzInfo> = emptyList(),
    val activeSurah: Surah? = null,
    val activeAyahs: List<Ayah> = emptyList(),
    val bookmarks: List<QuranBookmark> = emptyList(),
    val downloadedSurahIds: Set<Int> = emptySet(),
    val searchQuery: String = "",
    val searchResults: List<Pair<Surah, List<Ayah>>> = emptyList(),
    val isPlayingAudio: Boolean = false,
    val playingAyahNumber: Int? = null,
    val arabicFontSize: Float = 24f,
    val translationFontSize: Float = 15f,
    val showTransliteration: Boolean = true,
    val isDownloading: Boolean = false,
    val message: String? = null
)

class QuranViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val quranRepository = QuranRepository(database)

    private val _uiState = MutableStateFlow(QuranUiState())
    val uiState: StateFlow<QuranUiState> = _uiState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null

    init {
        _uiState.value = _uiState.value.copy(
            surahs = quranRepository.getAllSurahs(),
            juzList = quranRepository.getAllJuz()
        )

        // Observe bookmarks
        viewModelScope.launch {
            quranRepository.bookmarksFlow.collect { bookmarks ->
                _uiState.value = _uiState.value.copy(bookmarks = bookmarks)
            }
        }

        // Observe downloaded surahs
        viewModelScope.launch {
            quranRepository.downloadedSurahsFlow.collect { list ->
                _uiState.value = _uiState.value.copy(downloadedSurahIds = list.map { it.surahId }.toSet())
            }
        }
    }

    fun setTab(tabIndex: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tabIndex)
    }

    fun openSurah(surah: Surah) {
        viewModelScope.launch {
            val ayahs = quranRepository.getAyahsForSurah(surah.id)
            _uiState.value = _uiState.value.copy(
                activeSurah = surah,
                activeAyahs = ayahs,
                isPlayingAudio = false,
                playingAyahNumber = null
            )
        }
    }

    fun closeSurah() {
        stopAudio()
        _uiState.value = _uiState.value.copy(activeSurah = null, activeAyahs = emptyList())
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        if (query.length >= 2) {
            val results = quranRepository.searchQuran(query)
            _uiState.value = _uiState.value.copy(searchResults = results)
        } else {
            _uiState.value = _uiState.value.copy(searchResults = emptyList())
        }
    }

    fun toggleBookmark(ayah: Ayah) {
        viewModelScope.launch {
            val surah = _uiState.value.activeSurah ?: return@launch
            val isBookmarked = _uiState.value.bookmarks.any { it.surahId == surah.id && it.ayahNumber == ayah.numberInSurah }
            if (isBookmarked) {
                quranRepository.removeBookmark(surah.id, ayah.numberInSurah)
                _uiState.value = _uiState.value.copy(message = "Yer imi kaldırıldı")
            } else {
                quranRepository.addBookmark(surah.id, surah.nameTurkish, ayah.numberInSurah, ayah.turkishTranslation.take(60) + "...")
                _uiState.value = _uiState.value.copy(message = "Yer imlerine eklendi (${surah.nameTurkish} ${ayah.numberInSurah})")
            }
        }
    }

    fun toggleOfflineDownload(surah: Surah) {
        viewModelScope.launch {
            val isDownloaded = _uiState.value.downloadedSurahIds.contains(surah.id)
            if (isDownloaded) {
                quranRepository.removeDownloadedSurah(surah.id)
                _uiState.value = _uiState.value.copy(message = "${surah.nameTurkish} Suresi çevrimdışı önbellekten silindi.")
            } else {
                _uiState.value = _uiState.value.copy(isDownloading = true)
                quranRepository.downloadSurahOffline(surah)
                _uiState.value = _uiState.value.copy(
                    isDownloading = false,
                    message = "✅ ${surah.nameTurkish} Suresi çevrimdışı okuma için cihazınıza kaydedildi."
                )
            }
        }
    }

    fun playAyahAudio(ayah: Ayah) {
        stopAudio()
        _uiState.value = _uiState.value.copy(
            isPlayingAudio = true,
            playingAyahNumber = ayah.numberInSurah
        )
        // Simulated or real streaming audio trigger
    }

    fun togglePlayPause() {
        if (_uiState.value.isPlayingAudio) {
            stopAudio()
        } else {
            val firstAyah = _uiState.value.activeAyahs.firstOrNull()
            if (firstAyah != null) {
                playAyahAudio(firstAyah)
            }
        }
    }

    fun stopAudio() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (e: Exception) {
            // ignore
        }
        _uiState.value = _uiState.value.copy(isPlayingAudio = false, playingAyahNumber = null)
    }

    fun setArabicFontSize(size: Float) {
        _uiState.value = _uiState.value.copy(arabicFontSize = size.coerceIn(18f, 38f))
    }

    fun setTranslationFontSize(size: Float) {
        _uiState.value = _uiState.value.copy(translationFontSize = size.coerceIn(12f, 22f))
    }

    fun toggleTransliteration() {
        _uiState.value = _uiState.value.copy(showTransliteration = !_uiState.value.showTransliteration)
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    override fun onCleared() {
        super.onCleared()
        stopAudio()
    }
}
