package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.entities.DailyPrayerTrackerEntity
import com.example.data.local.entities.QazaRecordEntity
import com.example.data.model.DailyPrayerTracker
import com.example.data.model.QazaRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class QazaRepository(
    private val database: AppDatabase
) {
    private val qazaDao = database.qazaDao()
    private val trackerDao = database.trackerDao()

    val qazaRecordFlow: Flow<QazaRecord> = qazaDao.getQazaRecord().map { entity ->
        if (entity == null) {
            QazaRecord()
        } else {
            QazaRecord(
                fajrCount = entity.fajrCount,
                dhuhrCount = entity.dhuhrCount,
                asrCount = entity.asrCount,
                maghribCount = entity.maghribCount,
                ishaCount = entity.ishaCount,
                witrCount = entity.witrCount,
                fastingDays = entity.fastingDays
            )
        }
    }

    suspend fun updateQazaRecord(record: QazaRecord) = withContext(Dispatchers.IO) {
        qazaDao.upsertQazaRecord(
            QazaRecordEntity(
                id = 1,
                fajrCount = record.fajrCount.coerceAtLeast(0),
                dhuhrCount = record.dhuhrCount.coerceAtLeast(0),
                asrCount = record.asrCount.coerceAtLeast(0),
                maghribCount = record.maghribCount.coerceAtLeast(0),
                ishaCount = record.ishaCount.coerceAtLeast(0),
                witrCount = record.witrCount.coerceAtLeast(0),
                fastingDays = record.fastingDays.coerceAtLeast(0)
            )
        )
    }

    suspend fun adjustQaza(prayerKey: String, delta: Int) = withContext(Dispatchers.IO) {
        val current = qazaDao.getQazaRecordSync() ?: QazaRecordEntity()
        val updated = when (prayerKey) {
            "fajr" -> current.copy(fajrCount = (current.fajrCount + delta).coerceAtLeast(0))
            "dhuhr" -> current.copy(dhuhrCount = (current.dhuhrCount + delta).coerceAtLeast(0))
            "asr" -> current.copy(asrCount = (current.asrCount + delta).coerceAtLeast(0))
            "maghrib" -> current.copy(maghribCount = (current.maghribCount + delta).coerceAtLeast(0))
            "isha" -> current.copy(ishaCount = (current.ishaCount + delta).coerceAtLeast(0))
            "witr" -> current.copy(witrCount = (current.witrCount + delta).coerceAtLeast(0))
            "fasting" -> current.copy(fastingDays = (current.fastingDays + delta).coerceAtLeast(0))
            "all_one_day" -> current.copy(
                fajrCount = (current.fajrCount + delta).coerceAtLeast(0),
                dhuhrCount = (current.dhuhrCount + delta).coerceAtLeast(0),
                asrCount = (current.asrCount + delta).coerceAtLeast(0),
                maghribCount = (current.maghribCount + delta).coerceAtLeast(0),
                ishaCount = (current.ishaCount + delta).coerceAtLeast(0),
                witrCount = (current.witrCount + delta).coerceAtLeast(0)
            )
            else -> current
        }
        qazaDao.upsertQazaRecord(updated)
    }

    fun getTrackerForDate(dateString: String): Flow<DailyPrayerTracker?> =
        trackerDao.getTrackerForDate(dateString).map { entity ->
            entity?.let {
                DailyPrayerTracker(
                    dateString = it.dateString,
                    fajrDone = it.fajrDone,
                    dhuhrDone = it.dhuhrDone,
                    asrDone = it.asrDone,
                    maghribDone = it.maghribDone,
                    ishaDone = it.ishaDone,
                    quranPagesRead = it.quranPagesRead,
                    dhikrCount = it.dhikrCount,
                    note = it.note
                )
            }
        }

    val recentTrackersFlow: Flow<List<DailyPrayerTracker>> =
        trackerDao.getRecentTrackers().map { list ->
            list.map {
                DailyPrayerTracker(
                    dateString = it.dateString,
                    fajrDone = it.fajrDone,
                    dhuhrDone = it.dhuhrDone,
                    asrDone = it.asrDone,
                    maghribDone = it.maghribDone,
                    ishaDone = it.ishaDone,
                    quranPagesRead = it.quranPagesRead,
                    dhikrCount = it.dhikrCount,
                    note = it.note
                )
            }
        }

    suspend fun saveTracker(tracker: DailyPrayerTracker) = withContext(Dispatchers.IO) {
        trackerDao.upsertTracker(
            DailyPrayerTrackerEntity(
                dateString = tracker.dateString,
                fajrDone = tracker.fajrDone,
                dhuhrDone = tracker.dhuhrDone,
                asrDone = tracker.asrDone,
                maghribDone = tracker.maghribDone,
                ishaDone = tracker.ishaDone,
                quranPagesRead = tracker.quranPagesRead,
                dhikrCount = tracker.dhikrCount,
                note = tracker.note
            )
        )
    }
}
