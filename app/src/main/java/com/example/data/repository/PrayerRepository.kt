package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.data.calculator.PrayerTimesCalculator
import com.example.data.local.AppDatabase
import com.example.data.local.entities.PrayerCacheEntity
import com.example.data.model.*
import com.example.data.remote.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PrayerRepository(
    private val context: Context,
    private val database: AppDatabase
) {
    private val prayerDao = database.prayerDao()
    private val api = NetworkClient.prayerApiService

    private fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun getPrayerTimesForDate(
        calendar: Calendar,
        city: City,
        method: CalculationMethod = CalculationMethod.DIYANET,
        juristicMethod: JuristicMethod = JuristicMethod.STANDARD,
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
        minuteOffsets: Map<String, Int> = emptyMap(),
        forceOnlineSync: Boolean = false
    ): DailyPrayerTimes = withContext(Dispatchers.IO) {
        val df = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = df.format(calendar.time)

        // 1. Check local Room cache
        val cached = prayerDao.getPrayerForDate(dateString, city.name, method.title)
        if (cached != null && !forceOnlineSync) {
            return@withContext DailyPrayerTimes(
                dateString = cached.dateString,
                fajr = cached.fajr,
                sunrise = cached.sunrise,
                dhuhr = cached.dhuhr,
                asr = cached.asr,
                maghrib = cached.maghrib,
                isha = cached.isha,
                hijriDate = cached.hijriDate,
                cityName = cached.cityName,
                countryName = cached.countryName,
                calculationMethodName = cached.calculationMethod,
                qiblaAngle = cached.qiblaAngle,
                distanceToKaabaKm = cached.distanceToKaabaKm,
                isCached = true
            )
        }

        // 2. Try online sync if internet available and method is standard
        if (isOnline() && !city.isGps) {
            try {
                val apiDateDf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                val apiDate = apiDateDf.format(calendar.time)
                val school = if (juristicMethod == JuristicMethod.HANAFI) 1 else 0
                val response = api.getTimings(
                    date = apiDate,
                    latitude = city.latitude,
                    longitude = city.longitude,
                    method = method.id,
                    school = school
                )

                if (response.code == 200 && response.data != null) {
                    val timings = response.data.timings
                    val hijri = response.data.date.hijri
                    val hijriStr = if (hijri != null) {
                        "${hijri.day ?: ""} ${hijri.month?.en ?: ""} ${hijri.year ?: ""}"
                    } else {
                        "1447 Hicri"
                    }

                    fun cleanTime(t: String): String = t.split(" ")[0].trim()

                    val daily = DailyPrayerTimes(
                        dateString = dateString,
                        fajr = cleanTime(timings.fajr),
                        sunrise = cleanTime(timings.sunrise),
                        dhuhr = cleanTime(timings.dhuhr),
                        asr = cleanTime(timings.asr),
                        maghrib = cleanTime(timings.maghrib),
                        isha = cleanTime(timings.isha),
                        hijriDate = hijriStr,
                        cityName = city.name,
                        countryName = city.country,
                        calculationMethodName = method.title,
                        qiblaAngle = com.example.data.calculator.QiblaCalculator.calculateQiblaBearing(city.latitude, city.longitude),
                        distanceToKaabaKm = com.example.data.calculator.QiblaCalculator.calculateDistanceToKaaba(city.latitude, city.longitude),
                        isCached = false
                    )

                    // Save to Room cache
                    prayerDao.insertPrayer(
                        PrayerCacheEntity(
                            dateString = daily.dateString,
                            cityName = daily.cityName,
                            countryName = daily.countryName,
                            fajr = daily.fajr,
                            sunrise = daily.sunrise,
                            dhuhr = daily.dhuhr,
                            asr = daily.asr,
                            maghrib = daily.maghrib,
                            isha = daily.isha,
                            hijriDate = daily.hijriDate,
                            calculationMethod = daily.calculationMethodName,
                            qiblaAngle = daily.qiblaAngle,
                            distanceToKaabaKm = daily.distanceToKaabaKm
                        )
                    )

                    return@withContext daily
                }
            } catch (e: Exception) {
                Log.w("PrayerRepository", "AlAdhan API fetch failed, falling back to offline formula: ${e.message}")
            }
        }

        // 3. 100% Offline Astronomical Formula fallback (High Precision!)
        val offlineDaily = PrayerTimesCalculator.calculate(
            calendar = calendar,
            latitude = city.latitude,
            longitude = city.longitude,
            timezone = city.timezoneOffset,
            cityName = city.name,
            countryName = city.country,
            method = method,
            juristicMethod = juristicMethod,
            highLatitudeRule = highLatitudeRule,
            minuteOffsets = minuteOffsets
        )

        // Cache the calculated value
        prayerDao.insertPrayer(
            PrayerCacheEntity(
                dateString = offlineDaily.dateString,
                cityName = offlineDaily.cityName,
                countryName = offlineDaily.countryName,
                fajr = offlineDaily.fajr,
                sunrise = offlineDaily.sunrise,
                dhuhr = offlineDaily.dhuhr,
                asr = offlineDaily.asr,
                maghrib = offlineDaily.maghrib,
                isha = offlineDaily.isha,
                hijriDate = offlineDaily.hijriDate,
                calculationMethod = offlineDaily.calculationMethodName,
                qiblaAngle = offlineDaily.qiblaAngle,
                distanceToKaabaKm = offlineDaily.distanceToKaabaKm
            )
        )

        return@withContext offlineDaily
    }

    /**
     * Pre-downloads/calculates and caches 30 or 365 days of prayer times for complete offline use!
     */
    suspend fun downloadAndCacheOfflineDays(
        city: City,
        method: CalculationMethod,
        juristicMethod: JuristicMethod,
        daysCount: Int = 30
    ): Int = withContext(Dispatchers.IO) {
        val calendar = Calendar.getInstance()
        val entities = mutableListOf<PrayerCacheEntity>()

        for (i in 0 until daysCount) {
            val calcCal = calendar.clone() as Calendar
            calcCal.add(Calendar.DAY_OF_YEAR, i)

            val daily = PrayerTimesCalculator.calculate(
                calendar = calcCal,
                latitude = city.latitude,
                longitude = city.longitude,
                timezone = city.timezoneOffset,
                cityName = city.name,
                countryName = city.country,
                method = method,
                juristicMethod = juristicMethod
            )

            entities.add(
                PrayerCacheEntity(
                    dateString = daily.dateString,
                    cityName = daily.cityName,
                    countryName = daily.countryName,
                    fajr = daily.fajr,
                    sunrise = daily.sunrise,
                    dhuhr = daily.dhuhr,
                    asr = daily.asr,
                    maghrib = daily.maghrib,
                    isha = daily.isha,
                    hijriDate = daily.hijriDate,
                    calculationMethod = daily.calculationMethodName,
                    qiblaAngle = daily.qiblaAngle,
                    distanceToKaabaKm = daily.distanceToKaabaKm
                )
            )
        }

        prayerDao.insertPrayers(entities)
        return@withContext entities.size
    }

    suspend fun getCachedCount(cityName: String): Int = withContext(Dispatchers.IO) {
        prayerDao.getCachedCountForCity(cityName)
    }
}
