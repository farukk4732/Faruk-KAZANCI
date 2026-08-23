package com.example.data.calculator

import com.example.data.model.CalculationMethod
import com.example.data.model.DailyPrayerTimes
import com.example.data.model.HighLatitudeRule
import com.example.data.model.JuristicMethod
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.*

object PrayerTimesCalculator {

    private fun degreesToRadians(d: Double): Double = d * Math.PI / 180.0
    private fun radiansToDegrees(r: Double): Double = r * 180.0 / Math.PI

    private fun fixAngle(a: Double): Double {
        var res = a - 360.0 * floor(a / 360.0)
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h - 24.0 * floor(h / 24.0)
        if (res < 0) res += 24.0
        return res
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private data class SunCoordinates(
        val declination: Double, // in degrees
        val equationOfTime: Double // in minutes
    )

    private fun calculateSunCoordinates(jd: Double): SunCoordinates {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degreesToRadians(g)) + 0.020 * sin(degreesToRadians(2 * g)))

        val e = 23.439 - 0.00000036 * d
        val ra = fixAngle(radiansToDegrees(atan2(cos(degreesToRadians(e)) * sin(degreesToRadians(l)), cos(degreesToRadians(l))))) / 15.0

        val declination = radiansToDegrees(asin(sin(degreesToRadians(e)) * sin(degreesToRadians(l))))
        val equationOfTime = q / 15.0 - ra

        return SunCoordinates(declination, equationOfTime * 60.0)
    }

    private fun computeMidDay(sun: SunCoordinates, timezone: Double, longitude: Double): Double {
        val t = 12.0 + timezone - longitude / 15.0 - sun.equationOfTime / 60.0
        return fixHour(t)
    }

    private fun computeTime(sun: SunCoordinates, midDay: Double, angle: Double, latitude: Double, isMorning: Boolean): Double {
        val latRad = degreesToRadians(latitude)
        val decRad = degreesToRadians(sun.declination)
        val angleRad = degreesToRadians(angle)

        val cosH = (sin(-angleRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
        if (cosH > 1.0 || cosH < -1.0) {
            // Extreme latitude
            return if (isMorning) midDay - 3.0 else midDay + 3.0
        }
        val h = radiansToDegrees(acos(cosH)) / 15.0
        return fixHour(if (isMorning) midDay - h else midDay + h)
    }

    private fun computeAsrTime(sun: SunCoordinates, midDay: Double, latitude: Double, shadowFactor: Double): Double {
        val latRad = degreesToRadians(latitude)
        val decRad = degreesToRadians(sun.declination)
        val angleRad = atan(1.0 / (shadowFactor + tan(abs(latRad - decRad))))

        val cosH = (sin(angleRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
        if (cosH > 1.0 || cosH < -1.0) {
            return midDay + 3.0
        }
        val h = radiansToDegrees(acos(cosH)) / 15.0
        return fixHour(midDay + h)
    }

    fun calculate(
        calendar: Calendar,
        latitude: Double,
        longitude: Double,
        timezone: Double,
        cityName: String,
        countryName: String,
        method: CalculationMethod = CalculationMethod.DIYANET,
        juristicMethod: JuristicMethod = JuristicMethod.STANDARD,
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
        minuteOffsets: Map<String, Int> = emptyMap()
    ): DailyPrayerTimes {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDay(year, month, day)
        val sun = calculateSunCoordinates(jd)

        val dhuhrHour = computeMidDay(sun, timezone, longitude)
        val sunriseHour = computeTime(sun, dhuhrHour, 0.833, latitude, true)
        val sunsetHour = computeTime(sun, dhuhrHour, 0.833, latitude, false)

        var fajrHour = computeTime(sun, dhuhrHour, method.fajrAngle, latitude, true)
        val asrHour = computeAsrTime(sun, dhuhrHour, latitude, juristicMethod.shadowFactor)
        val maghribHour = if (method == CalculationMethod.TEHRAN) {
            computeTime(sun, dhuhrHour, method.maghribAngle, latitude, false)
        } else {
            sunsetHour
        }

        var ishaHour = if (method.ishaFixedMinutes != null) {
            maghribHour + (method.ishaFixedMinutes / 60.0)
        } else {
            computeTime(sun, dhuhrHour, method.ishaAngle, latitude, false)
        }

        // Adjust for high latitudes if needed
        val nightDuration = fixHour(sunriseHour + 24.0 - sunsetHour)
        if (nightDuration > 0) {
            val maxFajrOffset = when (highLatitudeRule) {
                HighLatitudeRule.MIDDLE_OF_THE_NIGHT -> nightDuration / 2.0
                HighLatitudeRule.ONE_SEVENTH -> nightDuration / 7.0
                HighLatitudeRule.ANGLE_BASED -> (nightDuration * method.fajrAngle) / 60.0
            }
            val calculatedFajrOffset = fixHour(sunriseHour + 24.0 - fajrHour)
            if (calculatedFajrOffset > maxFajrOffset) {
                fajrHour = fixHour(sunriseHour - maxFajrOffset)
            }

            val maxIshaOffset = when (highLatitudeRule) {
                HighLatitudeRule.MIDDLE_OF_THE_NIGHT -> nightDuration / 2.0
                HighLatitudeRule.ONE_SEVENTH -> nightDuration / 7.0
                HighLatitudeRule.ANGLE_BASED -> (nightDuration * (if (method.ishaAngle > 0) method.ishaAngle else 17.0)) / 60.0
            }
            val calculatedIshaOffset = fixHour(ishaHour + 24.0 - sunsetHour)
            if (calculatedIshaOffset > maxIshaOffset) {
                ishaHour = fixHour(sunsetHour + maxIshaOffset)
            }
        }

        // Format to HH:mm with custom user offsets
        fun hourToString(hourVal: Double, key: String): String {
            val totalMinutes = (fixHour(hourVal) * 60.0).roundToInt() + (minuteOffsets[key] ?: 0)
            val normalized = ((totalMinutes % 1440) + 1440) % 1440
            val h = normalized / 60
            val m = normalized % 60
            return String.format(Locale.getDefault(), "%02d:%02d", h, m)
        }

        val df = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = df.format(calendar.time)

        val qiblaAngle = QiblaCalculator.calculateQiblaBearing(latitude, longitude)
        val distanceKm = QiblaCalculator.calculateDistanceToKaaba(latitude, longitude)
        val hijriDate = HijriDateHelper.getHijriDateString(calendar)

        return DailyPrayerTimes(
            dateString = dateString,
            fajr = hourToString(fajrHour, "fajr"),
            sunrise = hourToString(sunriseHour, "sunrise"),
            dhuhr = hourToString(dhuhrHour, "dhuhr"),
            asr = hourToString(asrHour, "asr"),
            maghrib = hourToString(maghribHour, "maghrib"),
            isha = hourToString(ishaHour, "isha"),
            hijriDate = hijriDate,
            cityName = cityName,
            countryName = countryName,
            calculationMethodName = method.title,
            qiblaAngle = qiblaAngle,
            distanceToKaabaKm = distanceKm,
            isCached = false
        )
    }
}

object HijriDateHelper {
    private val HIJRI_MONTHS = listOf(
        "Muharrem", "Safer", "Rebiülevvel", "Rebiülahir",
        "Cemaziyelevvel", "Cemaziyelahir", "Recep", "Şaban",
        "Ramazan", "Şevval", "Zilkade", "Zilhicce"
    )

    fun getHijriDateString(calendar: Calendar): String {
        // Kuwaiti algorithm approximation for Hijri calendar conversion
        val jd = PrayerTimesCalculator.run {
            val y = calendar.get(Calendar.YEAR)
            val m = calendar.get(Calendar.MONTH) + 1
            val d = calendar.get(Calendar.DAY_OF_MONTH)
            var year = y
            var month = m
            if (month <= 2) {
                year -= 1
                month += 12
            }
            val a = floor(year / 100.0)
            val b = 2 - a + floor(a / 4.0)
            floor(365.25 * (year + 4716)) + floor(30.6001 * (month + 1)) + d + b - 1524.5
        }

        val l = jd.toLong() - 1948440 + 10632
        val n = (l - 1) / 10631
        val lPrime = l - 10631 * n + 354
        val j = ((10985 - lPrime) / 5316) * ((50 * lPrime + 17719) / 1770) + (lPrime / 5670) * ((43 * lPrime + 15238) / 1770)
        val lSecond = lPrime - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val m = (24 * lSecond) / 709
        val d = lSecond - (709 * m) / 24
        val y = 30 * n + j - 30

        val hijriMonthIndex = ((m - 1).toInt()).coerceIn(0, 11)
        val hijriMonthName = HIJRI_MONTHS[hijriMonthIndex]
        val hijriDay = d.toInt()
        val hijriYear = y.toInt()

        return "$hijriDay $hijriMonthName $hijriYear"
    }
}
