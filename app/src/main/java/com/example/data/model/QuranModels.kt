package com.example.data.model

data class Surah(
    val id: Int,
    val nameTurkish: String,
    val nameArabic: String,
    val nameEnglish: String,
    val meaningTurkish: String,
    val ayahCount: Int,
    val revelationPlace: String, // "Mekke" or "Medine"
    val pageNumber: Int,
    val juzNumber: Int,
    val isDownloaded: Boolean = false
)

data class Ayah(
    val id: Int,
    val surahId: Int,
    val numberInSurah: Int,
    val arabicText: String,
    val turkishTransliteration: String, // Okunuşu
    val turkishTranslation: String,     // Diyanet Meali
    val tafsirSummary: String = "",
    val audioUrl: String = "",
    val isFavorite: Boolean = false,
    val isBookmarked: Boolean = false
)

data class JuzInfo(
    val juzNumber: Int,
    val startSurahName: String,
    val startAyah: Int,
    val startPage: Int
)

data class QuranBookmark(
    val id: Long = 0,
    val surahId: Int,
    val surahName: String,
    val ayahNumber: Int,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
