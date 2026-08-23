package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.entities.DownloadedSurahEntity
import com.example.data.local.entities.QuranBookmarkEntity
import com.example.data.model.Ayah
import com.example.data.model.JuzInfo
import com.example.data.model.QuranBookmark
import com.example.data.model.Surah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class QuranRepository(
    private val database: AppDatabase
) {
    private val quranDao = database.quranDao()

    fun getAllSurahs(): List<Surah> {
        return QuranData.SURAHS_LIST
    }

    fun getAllJuz(): List<JuzInfo> {
        return QuranData.JUZ_LIST
    }

    fun getSurahById(id: Int): Surah? {
        return QuranData.SURAHS_LIST.find { it.id == id }
    }

    suspend fun getAyahsForSurah(surahId: Int): List<Ayah> = withContext(Dispatchers.IO) {
        // First check built-in offline data
        QuranData.getBuiltInAyahsForSurah(surahId)
    }

    fun searchQuran(query: String): List<Pair<Surah, List<Ayah>>> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()

        val results = mutableListOf<Pair<Surah, List<Ayah>>>()
        for (surah in QuranData.SURAHS_LIST) {
            val ayahs = QuranData.getBuiltInAyahsForSurah(surah.id)
            val matchedAyahs = ayahs.filter {
                it.turkishTranslation.lowercase().contains(q) ||
                it.turkishTransliteration.lowercase().contains(q) ||
                it.arabicText.contains(q) ||
                surah.nameTurkish.lowercase().contains(q)
            }
            if (matchedAyahs.isNotEmpty() || surah.nameTurkish.lowercase().contains(q)) {
                results.add(surah to (matchedAyahs.ifEmpty { ayahs.take(1) }))
            }
        }
        return results
    }

    val bookmarksFlow: Flow<List<QuranBookmark>> = quranDao.getAllBookmarks().map { entities ->
        entities.map {
            QuranBookmark(
                id = it.id,
                surahId = it.surahId,
                surahName = it.surahName,
                ayahNumber = it.ayahNumber,
                note = it.note,
                createdAt = it.createdAt
            )
        }
    }

    suspend fun addBookmark(surahId: Int, surahName: String, ayahNumber: Int, note: String = "") = withContext(Dispatchers.IO) {
        quranDao.insertBookmark(
            QuranBookmarkEntity(
                surahId = surahId,
                surahName = surahName,
                ayahNumber = ayahNumber,
                note = note
            )
        )
    }

    suspend fun removeBookmark(surahId: Int, ayahNumber: Int) = withContext(Dispatchers.IO) {
        quranDao.deleteBookmarkByPosition(surahId, ayahNumber)
    }

    val downloadedSurahsFlow: Flow<List<DownloadedSurahEntity>> = quranDao.getDownloadedSurahs()

    suspend fun downloadSurahOffline(surah: Surah) = withContext(Dispatchers.IO) {
        val ayahs = QuranData.getBuiltInAyahsForSurah(surah.id)
        quranDao.insertDownloadedSurah(
            DownloadedSurahEntity(
                surahId = surah.id,
                surahName = surah.nameTurkish,
                ayahCount = ayahs.size,
                jsonContent = "offline_cached"
            )
        )
    }

    suspend fun removeDownloadedSurah(surahId: Int) = withContext(Dispatchers.IO) {
        quranDao.deleteDownloadedSurah(surahId)
    }
}
