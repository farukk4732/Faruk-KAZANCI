package com.example.data.model

data class QazaRecord(
    val fajrCount: Int = 0,
    val dhuhrCount: Int = 0,
    val asrCount: Int = 0,
    val maghribCount: Int = 0,
    val ishaCount: Int = 0,
    val witrCount: Int = 0,
    val fastingDays: Int = 0,
    val dailyTargetPrayers: Int = 5
) {
    val totalPrayerCount: Int
        get() = fajrCount + dhuhrCount + asrCount + maghribCount + ishaCount + witrCount

    fun estimatedDaysToComplete(dailyPace: Int = 5): Int {
        if (dailyPace <= 0 || totalPrayerCount <= 0) return 0
        return (totalPrayerCount + dailyPace - 1) / dailyPace
    }
}

data class DailyPrayerTracker(
    val dateString: String, // YYYY-MM-DD
    val fajrDone: Boolean = false,
    val dhuhrDone: Boolean = false,
    val asrDone: Boolean = false,
    val maghribDone: Boolean = false,
    val ishaDone: Boolean = false,
    val quranPagesRead: Int = 0,
    val dhikrCount: Int = 0,
    val note: String = ""
) {
    val completedCount: Int
        get() = (if (fajrDone) 1 else 0) +
                (if (dhuhrDone) 1 else 0) +
                (if (asrDone) 1 else 0) +
                (if (maghribDone) 1 else 0) +
                (if (ishaDone) 1 else 0)

    val progress: Float get() = completedCount / 5f
}
