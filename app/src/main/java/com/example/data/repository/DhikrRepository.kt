package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.entities.DhikrEntity
import com.example.data.model.DhikrItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DhikrRepository(
    private val database: AppDatabase
) {
    private val dhikrDao = database.dhikrDao()

    val allDhikrsFlow: Flow<List<DhikrItem>> = dhikrDao.getAllDhikrs().map { entities ->
        if (entities.isEmpty()) {
            DhikrItem.PRESETS
        } else {
            entities.map {
                DhikrItem(
                    id = it.id,
                    arabicText = it.arabicText,
                    turkishTitle = it.turkishTitle,
                    meaning = it.meaning,
                    virtue = it.virtue,
                    count = it.count,
                    target = it.target,
                    lap = it.lap,
                    isPreset = it.isPreset
                )
            }
        }
    }

    suspend fun incrementDhikr(dhikr: DhikrItem): DhikrItem = withContext(Dispatchers.IO) {
        val newCount = dhikr.count + 1
        val newLap = if (dhikr.target > 0 && newCount >= (dhikr.lap + 1) * dhikr.target) {
            dhikr.lap + 1
        } else {
            dhikr.lap
        }

        val updated = dhikr.copy(count = newCount, lap = newLap)
        dhikrDao.updateDhikr(
            DhikrEntity(
                id = updated.id,
                arabicText = updated.arabicText,
                turkishTitle = updated.turkishTitle,
                meaning = updated.meaning,
                virtue = updated.virtue,
                count = updated.count,
                target = updated.target,
                lap = updated.lap,
                isPreset = updated.isPreset
            )
        )
        updated
    }

    suspend fun resetDhikr(id: Long) = withContext(Dispatchers.IO) {
        dhikrDao.resetDhikr(id)
    }

    suspend fun addCustomDhikr(arabicText: String, title: String, meaning: String, target: Int): Long = withContext(Dispatchers.IO) {
        dhikrDao.insertDhikr(
            DhikrEntity(
                arabicText = arabicText.ifBlank { "ذِكْرٌ" },
                turkishTitle = title,
                meaning = meaning,
                virtue = "Kullanıcı özel zikri",
                count = 0,
                target = if (target > 0) target else 33,
                lap = 0,
                isPreset = false
            )
        )
    }

    suspend fun deleteDhikr(dhikr: DhikrItem) = withContext(Dispatchers.IO) {
        dhikrDao.deleteDhikr(
            DhikrEntity(
                id = dhikr.id,
                arabicText = dhikr.arabicText,
                turkishTitle = dhikr.turkishTitle,
                meaning = dhikr.meaning,
                virtue = dhikr.virtue,
                count = dhikr.count,
                target = dhikr.target,
                lap = dhikr.lap,
                isPreset = dhikr.isPreset
            )
        )
    }
}
