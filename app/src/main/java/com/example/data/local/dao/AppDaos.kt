package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerDao {
    @Query("SELECT * FROM prayer_cache WHERE dateString = :dateString AND cityName = :cityName AND calculationMethod = :method LIMIT 1")
    suspend fun getPrayerForDate(dateString: String, cityName: String, method: String): PrayerCacheEntity?

    @Query("SELECT * FROM prayer_cache WHERE cityName = :cityName AND calculationMethod = :method ORDER BY dateString ASC")
    fun getCachedPrayers(cityName: String, method: String): Flow<List<PrayerCacheEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayer(prayer: PrayerCacheEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayers(prayers: List<PrayerCacheEntity>)

    @Query("DELETE FROM prayer_cache WHERE cityName = :cityName")
    suspend fun clearCacheForCity(cityName: String)

    @Query("SELECT COUNT(*) FROM prayer_cache WHERE cityName = :cityName")
    suspend fun getCachedCountForCity(cityName: String): Int
}

@Dao
interface TrackerDao {
    @Query("SELECT * FROM daily_prayer_tracker WHERE dateString = :dateString")
    fun getTrackerForDate(dateString: String): Flow<DailyPrayerTrackerEntity?>

    @Query("SELECT * FROM daily_prayer_tracker WHERE dateString = :dateString")
    suspend fun getTrackerForDateSync(dateString: String): DailyPrayerTrackerEntity?

    @Query("SELECT * FROM daily_prayer_tracker ORDER BY dateString DESC LIMIT 30")
    fun getRecentTrackers(): Flow<List<DailyPrayerTrackerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTracker(tracker: DailyPrayerTrackerEntity)
}

@Dao
interface QazaDao {
    @Query("SELECT * FROM qaza_records WHERE id = 1")
    fun getQazaRecord(): Flow<QazaRecordEntity?>

    @Query("SELECT * FROM qaza_records WHERE id = 1")
    suspend fun getQazaRecordSync(): QazaRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQazaRecord(record: QazaRecordEntity)
}

@Dao
interface DhikrDao {
    @Query("SELECT * FROM dhikrs ORDER BY isPreset DESC, id ASC")
    fun getAllDhikrs(): Flow<List<DhikrEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDhikr(dhikr: DhikrEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(dhikrs: List<DhikrEntity>)

    @Update
    suspend fun updateDhikr(dhikr: DhikrEntity)

    @Delete
    suspend fun deleteDhikr(dhikr: DhikrEntity)

    @Query("UPDATE dhikrs SET count = 0, lap = 0 WHERE id = :id")
    suspend fun resetDhikr(id: Long)
}

@Dao
interface QuranDao {
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    fun getAllBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: QuranBookmarkEntity)

    @Delete
    suspend fun deleteBookmark(bookmark: QuranBookmarkEntity)

    @Query("DELETE FROM quran_bookmarks WHERE surahId = :surahId AND ayahNumber = :ayahNumber")
    suspend fun deleteBookmarkByPosition(surahId: Int, ayahNumber: Int)

    @Query("SELECT * FROM downloaded_surahs")
    fun getDownloadedSurahs(): Flow<List<DownloadedSurahEntity>>

    @Query("SELECT * FROM downloaded_surahs WHERE surahId = :surahId")
    suspend fun getDownloadedSurah(surahId: Int): DownloadedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedSurah(surah: DownloadedSurahEntity)

    @Query("DELETE FROM downloaded_surahs WHERE surahId = :surahId")
    suspend fun deleteDownloadedSurah(surahId: Int)
}
