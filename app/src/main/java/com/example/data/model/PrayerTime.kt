package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class PrayerType(val turkishName: String, val arabicName: String, val order: Int) {
    FAJR("İmsak", "الفجر", 0),
    SUNRISE("Güneş", "الشروق", 1),
    DHUHR("Öğle", "الظهر", 2),
    ASR("İkindi", "العصر", 3),
    MAGHRIB("Akşam", "المغرب", 4),
    ISHA("Yatsı", "العشاء", 5)
}

data class NextPrayerInfo(
    val currentPrayer: PrayerType?,
    val nextPrayer: PrayerType,
    val remainingMillis: Long,
    val totalIntervalMillis: Long,
    val progress: Float
) {
    val remainingHours: Long get() = remainingMillis / (1000 * 60 * 60)
    val remainingMinutes: Long get() = (remainingMillis % (1000 * 60 * 60)) / (1000 * 60)
    val remainingSeconds: Long get() = (remainingMillis % (1000 * 60)) / 1000

    val formattedRemaining: String get() = String.format(Locale.getDefault(), "%02d:%02d:%02d", remainingHours, remainingMinutes, remainingSeconds)
}

data class DailyPrayerTimes(
    val dateString: String, // YYYY-MM-DD
    val fajr: String,      // HH:mm
    val sunrise: String,   // HH:mm
    val dhuhr: String,     // HH:mm
    val asr: String,       // HH:mm
    val maghrib: String,   // HH:mm
    val isha: String,      // HH:mm
    val hijriDate: String, // e.g. "15 Şaban 1447"
    val cityName: String,
    val countryName: String,
    val calculationMethodName: String,
    val qiblaAngle: Double = 0.0,
    val distanceToKaabaKm: Double = 0.0,
    val isCached: Boolean = false
) {
    fun getTime(type: PrayerType): String {
        return when (type) {
            PrayerType.FAJR -> fajr
            PrayerType.SUNRISE -> sunrise
            PrayerType.DHUHR -> dhuhr
            PrayerType.ASR -> asr
            PrayerType.MAGHRIB -> maghrib
            PrayerType.ISHA -> isha
        }
    }

    // Kuşluk (Duha) vakti: Güneş doğuşundan ~45 dk sonra başlar
    val duhaStartTime: String get() {
        return addMinutesToTimeString(sunrise, 45)
    }

    // Gece Teheccüd vakti: Yatsı ile İmsak arasındaki gecenin son üçte biri
    val tahajjudStartTime: String get() {
        val ishaMin = parseTimeToMinutes(isha)
        val fajrMin = parseTimeToMinutes(fajr) + 24 * 60
        val nightDuration = fajrMin - ishaMin
        val tahajjudMin = (ishaMin + (nightDuration * 2 / 3)) % (24 * 60)
        return formatMinutesToTime(tahajjudMin)
    }

    // Kerahat Vakitleri kontrolü
    fun getKerahatStatus(): String? {
        val now = Calendar.getInstance()
        val currentMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        val sunMin = parseTimeToMinutes(sunrise)
        val dhuhrMin = parseTimeToMinutes(dhuhr)
        val maghribMin = parseTimeToMinutes(maghrib)

        return when {
            currentMin >= sunMin && currentMin < sunMin + 45 -> "Kerahat Vakti (Güneş Doğuşu +45 dk) - Farz ve nafile namaz kılınmaz"
            currentMin >= dhuhrMin - 45 && currentMin < dhuhrMin -> "Kerahat Vakti (Öğleye 45 dk kala - İstiva) - Nafile namaz kılınmaz"
            currentMin >= maghribMin - 45 && currentMin < maghribMin -> "Kerahat Vakti (Akşama 45 dk kala - İsfirar) - O günün ikindisi hariç namaz kılınmaz"
            else -> null
        }
    }

    fun getNextPrayerInfo(currentTime: Calendar = Calendar.getInstance()): NextPrayerInfo {
        val currentMin = currentTime.get(Calendar.HOUR_OF_DAY) * 60 + currentTime.get(Calendar.MINUTE)
        val currentSec = currentTime.get(Calendar.SECOND)
        val currentMillisOfDay = (currentMin * 60 + currentSec) * 1000L

        val timesMap = listOf(
            PrayerType.FAJR to parseTimeToMinutes(fajr),
            PrayerType.SUNRISE to parseTimeToMinutes(sunrise),
            PrayerType.DHUHR to parseTimeToMinutes(dhuhr),
            PrayerType.ASR to parseTimeToMinutes(asr),
            PrayerType.MAGHRIB to parseTimeToMinutes(maghrib),
            PrayerType.ISHA to parseTimeToMinutes(isha)
        )

        for (i in timesMap.indices) {
            val (prayer, min) = timesMap[i]
            val prayerMillis = min * 60 * 1000L
            if (currentMillisOfDay < prayerMillis) {
                val prevPrayer = if (i > 0) timesMap[i - 1].first else PrayerType.ISHA
                val prevMillis = if (i > 0) timesMap[i - 1].second * 60 * 1000L else (timesMap.last().second - 24 * 60) * 60 * 1000L
                val interval = prayerMillis - prevMillis
                val remaining = prayerMillis - currentMillisOfDay
                val progress = if (interval > 0) 1f - (remaining.toFloat() / interval.toFloat()) else 0f
                return NextPrayerInfo(
                    currentPrayer = prevPrayer,
                    nextPrayer = prayer,
                    remainingMillis = remaining,
                    totalIntervalMillis = interval,
                    progress = progress.coerceIn(0f, 1f)
                )
            }
        }

        // After Isha: Next prayer is tomorrow's Fajr
        val fajrMinTomorrow = parseTimeToMinutes(fajr) + 24 * 60
        val fajrMillisTomorrow = fajrMinTomorrow * 60 * 1000L
        val ishaMillisToday = timesMap.last().second * 60 * 1000L
        val interval = fajrMillisTomorrow - ishaMillisToday
        val remaining = fajrMillisTomorrow - currentMillisOfDay
        val progress = if (interval > 0) 1f - (remaining.toFloat() / interval.toFloat()) else 0f

        return NextPrayerInfo(
            currentPrayer = PrayerType.ISHA,
            nextPrayer = PrayerType.FAJR,
            remainingMillis = remaining,
            totalIntervalMillis = interval,
            progress = progress.coerceIn(0f, 1f)
        )
    }

    companion object {
        fun parseTimeToMinutes(timeStr: String): Int {
            val parts = timeStr.split(":")
            if (parts.size >= 2) {
                val h = parts[0].trim().toIntOrNull() ?: 0
                val m = parts[1].trim().take(2).toIntOrNull() ?: 0
                return h * 60 + m
            }
            return 0
        }

        fun formatMinutesToTime(totalMin: Int): String {
            val normalized = ((totalMin % 1440) + 1440) % 1440
            val h = normalized / 60
            val m = normalized % 60
            return String.format(Locale.getDefault(), "%02d:%02d", h, m)
        }

        fun addMinutesToTimeString(timeStr: String, minutesToAdd: Int): String {
            val mins = parseTimeToMinutes(timeStr) + minutesToAdd
            return formatMinutesToTime(mins)
        }
    }
}
