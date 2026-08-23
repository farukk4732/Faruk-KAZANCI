package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AlAdhanTimingsResponse(
    val code: Int,
    val status: String,
    val data: AlAdhanData?
)

@JsonClass(generateAdapter = true)
data class AlAdhanCalendarResponse(
    val code: Int,
    val status: String,
    val data: List<AlAdhanData>?
)

@JsonClass(generateAdapter = true)
data class AlAdhanData(
    val timings: AlAdhanTimings,
    val date: AlAdhanDateInfo,
    val meta: AlAdhanMeta?
)

@JsonClass(generateAdapter = true)
data class AlAdhanTimings(
    @Json(name = "Fajr") val fajr: String,
    @Json(name = "Sunrise") val sunrise: String,
    @Json(name = "Dhuhr") val dhuhr: String,
    @Json(name = "Asr") val asr: String,
    @Json(name = "Maghrib") val maghrib: String,
    @Json(name = "Isha") val isha: String,
    @Json(name = "Imsak") val imsak: String? = null,
    @Json(name = "Midnight") val midnight: String? = null
)

@JsonClass(generateAdapter = true)
data class AlAdhanDateInfo(
    val readable: String?,
    val timestamp: String?,
    val gregorian: AlAdhanGregorian?,
    val hijri: AlAdhanHijri?
)

@JsonClass(generateAdapter = true)
data class AlAdhanGregorian(
    val date: String,
    val day: String?,
    val month: AlAdhanMonth?,
    val year: String?
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijri(
    val date: String,
    val day: String?,
    val month: AlAdhanMonth?,
    val year: String?,
    val designation: AlAdhanDesignation?
)

@JsonClass(generateAdapter = true)
data class AlAdhanMonth(
    val number: Int,
    val en: String?,
    val ar: String?
)

@JsonClass(generateAdapter = true)
data class AlAdhanDesignation(
    val abbreviated: String?,
    val expanded: String?
)

@JsonClass(generateAdapter = true)
data class AlAdhanMeta(
    val latitude: Double?,
    val longitude: Double?,
    val timezone: String?,
    val method: AlAdhanMethodInfo?
)

@JsonClass(generateAdapter = true)
data class AlAdhanMethodInfo(
    val id: Int?,
    val name: String?
)

interface PrayerApiService {
    @GET("timings/{date}")
    suspend fun getTimings(
        @Path("date") date: String, // DD-MM-YYYY
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int,
        @Query("school") school: Int // 0 for Shafi/Standard, 1 for Hanafi
    ): AlAdhanTimingsResponse

    @GET("calendar/{year}/{month}")
    suspend fun getMonthlyCalendar(
        @Path("year") year: Int,
        @Path("month") month: Int,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int,
        @Query("school") school: Int
    ): AlAdhanCalendarResponse
}

object NetworkClient {
    private const val ALADHAN_BASE_URL = "https://api.aladhan.com/v1/"

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val prayerApiService: PrayerApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ALADHAN_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(PrayerApiService::class.java)
    }
}
