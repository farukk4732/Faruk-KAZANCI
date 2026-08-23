package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.*
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ThemeAccent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "huzur_vakti_preferences")

class PreferencesManager(private val context: Context) {

    private object PreferencesKeys {
        // Location
        val CITY_NAME = stringPreferencesKey("city_name")
        val CITY_COUNTRY = stringPreferencesKey("city_country")
        val CITY_LAT = doublePreferencesKey("city_lat")
        val CITY_LNG = doublePreferencesKey("city_lng")
        val CITY_TZ = doublePreferencesKey("city_tz")
        val USE_GPS = booleanPreferencesKey("use_gps")

        // Calculation
        val CALCULATION_METHOD_ID = intPreferencesKey("calc_method_id")
        val JURISTIC_METHOD = stringPreferencesKey("juristic_method")
        val HIGH_LAT_RULE = stringPreferencesKey("high_lat_rule")

        // Theme
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_ACCENT = stringPreferencesKey("theme_accent")

        // Notifications
        val NOTIF_MASTER = booleanPreferencesKey("notif_master")
        val NOTIF_FAJR = booleanPreferencesKey("notif_fajr")
        val NOTIF_SUNRISE = booleanPreferencesKey("notif_sunrise")
        val NOTIF_DHUHR = booleanPreferencesKey("notif_dhuhr")
        val NOTIF_ASR = booleanPreferencesKey("notif_asr")
        val NOTIF_MAGHRIB = booleanPreferencesKey("notif_maghrib")
        val NOTIF_ISHA = booleanPreferencesKey("notif_isha")
        val NOTIF_ADHAN_SOUND = booleanPreferencesKey("notif_adhan_sound")
        val NOTIF_PRE_MINUTES = intPreferencesKey("notif_pre_minutes")
        val NOTIF_TAHAJJUD = booleanPreferencesKey("notif_tahajjud")
        val NOTIF_DUHA = booleanPreferencesKey("notif_duha")
        val NOTIF_FRIDAY = booleanPreferencesKey("notif_friday")
        val NOTIF_SILENT_MODE = booleanPreferencesKey("notif_silent_mode")

        // Security
        val BIO_ENABLED = booleanPreferencesKey("bio_enabled")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_CODE = stringPreferencesKey("pin_code")
        val LOCK_APP = booleanPreferencesKey("lock_app")
        val LOCK_QAZA = booleanPreferencesKey("lock_qaza")
        val LOCK_NOTES = booleanPreferencesKey("lock_notes")

        // Profile
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_TITLE = stringPreferencesKey("user_title")
        val AVATAR_ID = intPreferencesKey("avatar_id")
        val GOAL_QURAN = intPreferencesKey("goal_quran")
        val GOAL_DHIKR = intPreferencesKey("goal_dhikr")
        val GOAL_SUNNAH = intPreferencesKey("goal_sunnah")

        // Offline & Sync
        val AUTO_SYNC_WIFI = booleanPreferencesKey("auto_sync_wifi")
        val AUTO_SYNC_DAILY = booleanPreferencesKey("auto_sync_daily")
        val LAST_SYNC_TIME = longPreferencesKey("last_sync_time")
    }

    val appSettingsFlow: Flow<AppSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val cityName = preferences[PreferencesKeys.CITY_NAME] ?: City.DEFAULT_CITY.name
            val cityCountry = preferences[PreferencesKeys.CITY_COUNTRY] ?: City.DEFAULT_CITY.country
            val cityLat = preferences[PreferencesKeys.CITY_LAT] ?: City.DEFAULT_CITY.latitude
            val cityLng = preferences[PreferencesKeys.CITY_LNG] ?: City.DEFAULT_CITY.longitude
            val cityTz = preferences[PreferencesKeys.CITY_TZ] ?: City.DEFAULT_CITY.timezoneOffset
            val useGps = preferences[PreferencesKeys.USE_GPS] ?: false

            val city = City(cityName, cityCountry, cityLat, cityLng, cityTz, useGps)

            val methodId = preferences[PreferencesKeys.CALCULATION_METHOD_ID] ?: CalculationMethod.DIYANET.id
            val method = CalculationMethod.entries.find { it.id == methodId } ?: CalculationMethod.DIYANET

            val juristicName = preferences[PreferencesKeys.JURISTIC_METHOD] ?: JuristicMethod.STANDARD.name
            val juristic = try { JuristicMethod.valueOf(juristicName) } catch (e: Exception) { JuristicMethod.STANDARD }

            val highLatName = preferences[PreferencesKeys.HIGH_LAT_RULE] ?: HighLatitudeRule.ANGLE_BASED.name
            val highLat = try { HighLatitudeRule.valueOf(highLatName) } catch (e: Exception) { HighLatitudeRule.ANGLE_BASED }

            val themeModeName = preferences[PreferencesKeys.THEME_MODE] ?: AppThemeMode.SYSTEM.name
            val themeMode = try { AppThemeMode.valueOf(themeModeName) } catch (e: Exception) { AppThemeMode.SYSTEM }

            val themeAccentName = preferences[PreferencesKeys.THEME_ACCENT] ?: ThemeAccent.EMERALD.name
            val themeAccent = try { ThemeAccent.valueOf(themeAccentName) } catch (e: Exception) { ThemeAccent.EMERALD }

            val masterNotif = preferences[PreferencesKeys.NOTIF_MASTER] ?: true
            val adhanSound = preferences[PreferencesKeys.NOTIF_ADHAN_SOUND] ?: true
            val preMinutes = preferences[PreferencesKeys.NOTIF_PRE_MINUTES] ?: 15

            val notifs = NotificationSettings(
                masterEnabled = masterNotif,
                fajr = PrayerNotificationConfig(preferences[PreferencesKeys.NOTIF_FAJR] ?: true, adhanSound, preMinutes),
                sunrise = PrayerNotificationConfig(preferences[PreferencesKeys.NOTIF_SUNRISE] ?: true, false, 10),
                dhuhr = PrayerNotificationConfig(preferences[PreferencesKeys.NOTIF_DHUHR] ?: true, adhanSound, preMinutes),
                asr = PrayerNotificationConfig(preferences[PreferencesKeys.NOTIF_ASR] ?: true, adhanSound, preMinutes),
                maghrib = PrayerNotificationConfig(preferences[PreferencesKeys.NOTIF_MAGHRIB] ?: true, adhanSound, preMinutes),
                isha = PrayerNotificationConfig(preferences[PreferencesKeys.NOTIF_ISHA] ?: true, adhanSound, preMinutes),
                tahajjudReminder = preferences[PreferencesKeys.NOTIF_TAHAJJUD] ?: false,
                duhaReminder = preferences[PreferencesKeys.NOTIF_DUHA] ?: false,
                fridayKahfReminder = preferences[PreferencesKeys.NOTIF_FRIDAY] ?: true,
                silentModeDuringPrayer = preferences[PreferencesKeys.NOTIF_SILENT_MODE] ?: false
            )

            val security = BiometricSecuritySettings(
                isBiometricEnabled = preferences[PreferencesKeys.BIO_ENABLED] ?: false,
                isPinFallbackEnabled = preferences[PreferencesKeys.PIN_ENABLED] ?: true,
                pinCode = preferences[PreferencesKeys.PIN_CODE] ?: "",
                lockAppEntry = preferences[PreferencesKeys.LOCK_APP] ?: false,
                lockQazaTracker = preferences[PreferencesKeys.LOCK_QAZA] ?: false,
                lockPrivateNotes = preferences[PreferencesKeys.LOCK_NOTES] ?: false
            )

            val profile = UserProfile(
                name = preferences[PreferencesKeys.USER_NAME] ?: "Mümin",
                title = preferences[PreferencesKeys.USER_TITLE] ?: "Huzur Vakti Yolcusu",
                avatarId = preferences[PreferencesKeys.AVATAR_ID] ?: 0,
                dailyQuranGoalPages = preferences[PreferencesKeys.GOAL_QURAN] ?: 5,
                dailyDhikrGoal = preferences[PreferencesKeys.GOAL_DHIKR] ?: 300,
                dailySunnahPrayersGoal = preferences[PreferencesKeys.GOAL_SUNNAH] ?: 12
            )

            val offlineSync = OfflineSyncSettings(
                autoSyncOnWifi = preferences[PreferencesKeys.AUTO_SYNC_WIFI] ?: true,
                autoSyncDaily = preferences[PreferencesKeys.AUTO_SYNC_DAILY] ?: true,
                lastSyncTimestamp = preferences[PreferencesKeys.LAST_SYNC_TIME] ?: 0L
            )

            AppSettings(
                selectedCity = city,
                useGpsLocation = useGps,
                calculationMethod = method,
                juristicMethod = juristic,
                highLatitudeRule = highLat,
                themeMode = themeMode,
                themeAccent = themeAccent,
                notifications = notifs,
                security = security,
                profile = profile,
                offlineSync = offlineSync
            )
        }

    suspend fun updateCity(city: City) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.CITY_NAME] = city.name
            prefs[PreferencesKeys.CITY_COUNTRY] = city.country
            prefs[PreferencesKeys.CITY_LAT] = city.latitude
            prefs[PreferencesKeys.CITY_LNG] = city.longitude
            prefs[PreferencesKeys.CITY_TZ] = city.timezoneOffset
            prefs[PreferencesKeys.USE_GPS] = city.isGps
        }
    }

    suspend fun updateCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.CALCULATION_METHOD_ID] = method.id
        }
    }

    suspend fun updateJuristicMethod(method: JuristicMethod) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.JURISTIC_METHOD] = method.name
        }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.THEME_MODE] = mode.name
        }
    }

    suspend fun updateThemeAccent(accent: ThemeAccent) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.THEME_ACCENT] = accent.name
        }
    }

    suspend fun updateNotificationSettings(settings: NotificationSettings) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.NOTIF_MASTER] = settings.masterEnabled
            prefs[PreferencesKeys.NOTIF_FAJR] = settings.fajr.enabled
            prefs[PreferencesKeys.NOTIF_SUNRISE] = settings.sunrise.enabled
            prefs[PreferencesKeys.NOTIF_DHUHR] = settings.dhuhr.enabled
            prefs[PreferencesKeys.NOTIF_ASR] = settings.asr.enabled
            prefs[PreferencesKeys.NOTIF_MAGHRIB] = settings.maghrib.enabled
            prefs[PreferencesKeys.NOTIF_ISHA] = settings.isha.enabled
            prefs[PreferencesKeys.NOTIF_ADHAN_SOUND] = settings.fajr.playAdhan
            prefs[PreferencesKeys.NOTIF_PRE_MINUTES] = settings.fajr.preReminderMinutes
            prefs[PreferencesKeys.NOTIF_TAHAJJUD] = settings.tahajjudReminder
            prefs[PreferencesKeys.NOTIF_DUHA] = settings.duhaReminder
            prefs[PreferencesKeys.NOTIF_FRIDAY] = settings.fridayKahfReminder
            prefs[PreferencesKeys.NOTIF_SILENT_MODE] = settings.silentModeDuringPrayer
        }
    }

    suspend fun updateSecuritySettings(security: BiometricSecuritySettings) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.BIO_ENABLED] = security.isBiometricEnabled
            prefs[PreferencesKeys.PIN_ENABLED] = security.isPinFallbackEnabled
            prefs[PreferencesKeys.PIN_CODE] = security.pinCode
            prefs[PreferencesKeys.LOCK_APP] = security.lockAppEntry
            prefs[PreferencesKeys.LOCK_QAZA] = security.lockQazaTracker
            prefs[PreferencesKeys.LOCK_NOTES] = security.lockPrivateNotes
        }
    }

    suspend fun updateUserProfile(profile: UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.USER_NAME] = profile.name
            prefs[PreferencesKeys.USER_TITLE] = profile.title
            prefs[PreferencesKeys.AVATAR_ID] = profile.avatarId
            prefs[PreferencesKeys.GOAL_QURAN] = profile.dailyQuranGoalPages
            prefs[PreferencesKeys.GOAL_DHIKR] = profile.dailyDhikrGoal
            prefs[PreferencesKeys.GOAL_SUNNAH] = profile.dailySunnahPrayersGoal
        }
    }

    suspend fun updateLastSyncTime(timestamp: Long) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.LAST_SYNC_TIME] = timestamp
        }
    }
}
