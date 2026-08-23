package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "prayer_cache",
    indices = [Index(value = ["dateString", "cityName", "calculationMethod"], unique = true)]
)
data class PrayerCacheEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateString: String,
    val cityName: String,
    val countryName: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val hijriDate: String,
    val calculationMethod: String,
    val qiblaAngle: Double = 0.0,
    val distanceToKaabaKm: Double = 0.0,
    val cachedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_prayer_tracker")
data class DailyPrayerTrackerEntity(
    @PrimaryKey
    val dateString: String,
    val fajrDone: Boolean = false,
    val dhuhrDone: Boolean = false,
    val asrDone: Boolean = false,
    val maghribDone: Boolean = false,
    val ishaDone: Boolean = false,
    val quranPagesRead: Int = 0,
    val dhikrCount: Int = 0,
    val note: String = ""
)

@Entity(tableName = "qaza_records")
data class QazaRecordEntity(
    @PrimaryKey
    val id: Int = 1,
    val fajrCount: Int = 0,
    val dhuhrCount: Int = 0,
    val asrCount: Int = 0,
    val maghribCount: Int = 0,
    val ishaCount: Int = 0,
    val witrCount: Int = 0,
    val fastingDays: Int = 0
)

@Entity(tableName = "dhikrs")
data class DhikrEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val arabicText: String,
    val turkishTitle: String,
    val meaning: String,
    val virtue: String = "",
    val count: Int = 0,
    val target: Int = 33,
    val lap: Int = 0,
    val isPreset: Boolean = true
)

@Entity(tableName = "quran_bookmarks")
data class QuranBookmarkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val surahId: Int,
    val surahName: String,
    val ayahNumber: Int,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_surahs")
data class DownloadedSurahEntity(
    @PrimaryKey
    val surahId: Int,
    val surahName: String,
    val ayahCount: Int,
    val jsonContent: String,
    val downloadedAt: Long = System.currentTimeMillis()
)
