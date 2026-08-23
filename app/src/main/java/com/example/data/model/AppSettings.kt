package com.example.data.model

import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ThemeAccent

data class PrayerNotificationConfig(
    val enabled: Boolean = true,
    val playAdhan: Boolean = true,
    val preReminderMinutes: Int = 15, // 0 means disabled
    val vibrate: Boolean = true
)

data class NotificationSettings(
    val masterEnabled: Boolean = true,
    val fajr: PrayerNotificationConfig = PrayerNotificationConfig(),
    val sunrise: PrayerNotificationConfig = PrayerNotificationConfig(playAdhan = false, preReminderMinutes = 10),
    val dhuhr: PrayerNotificationConfig = PrayerNotificationConfig(),
    val asr: PrayerNotificationConfig = PrayerNotificationConfig(),
    val maghrib: PrayerNotificationConfig = PrayerNotificationConfig(),
    val isha: PrayerNotificationConfig = PrayerNotificationConfig(),
    val tahajjudReminder: Boolean = false,
    val duhaReminder: Boolean = false,
    val fridayKahfReminder: Boolean = true,
    val silentModeDuringPrayer: Boolean = false
)

data class BiometricSecuritySettings(
    val isBiometricEnabled: Boolean = false,
    val isPinFallbackEnabled: Boolean = true,
    val pinCode: String = "", // 4-digit PIN
    val lockAppEntry: Boolean = false,
    val lockQazaTracker: Boolean = false,
    val lockPrivateNotes: Boolean = false
)

data class UserProfile(
    val name: String = "Mümin",
    val title: String = "Huzur Vakti Yolcusu",
    val avatarId: Int = 0,
    val dailyQuranGoalPages: Int = 5,
    val dailyDhikrGoal: Int = 300,
    val dailySunnahPrayersGoal: Int = 12
)

data class OfflineSyncSettings(
    val autoSyncOnWifi: Boolean = true,
    val autoSyncDaily: Boolean = true,
    val lastSyncTimestamp: Long = 0L,
    val downloadedSurahsCount: Int = 0,
    val downloadedDaysCount: Int = 30
)

data class AppSettings(
    val selectedCity: City = City.DEFAULT_CITY,
    val useGpsLocation: Boolean = false,
    val calculationMethod: CalculationMethod = CalculationMethod.DIYANET,
    val juristicMethod: JuristicMethod = JuristicMethod.STANDARD,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val themeAccent: ThemeAccent = ThemeAccent.IMMERSIVE,
    val notifications: NotificationSettings = NotificationSettings(),
    val security: BiometricSecuritySettings = BiometricSecuritySettings(),
    val profile: UserProfile = UserProfile(),
    val offlineSync: OfflineSyncSettings = OfflineSyncSettings(),
    val minuteOffsets: Map<String, Int> = emptyMap()
)
