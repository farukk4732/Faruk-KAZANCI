package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.*
import com.example.data.repository.PrayerRepository
import com.example.service.PrayerNotificationManager
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ThemeAccent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppScreen(val title: String) {
    PRAYER_TIMES("Vakitler"),
    QIBLA("Kıble"),
    QURAN("Kur'an"),
    DHIKR("Zikirmatik"),
    TRACKER("İbadet & Kaza"),
    PROFILE("Profil"),
    SETTINGS("Ayarlar")
}

data class PrayerUiState(
    val isLoading: Boolean = false,
    val prayerTimes: DailyPrayerTimes? = null,
    val nextPrayerInfo: NextPrayerInfo? = null,
    val kerahatStatus: String? = null,
    val selectedDate: Calendar = Calendar.getInstance(),
    val cachedDaysCount: Int = 0,
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val errorMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application, viewModelScope)
    val preferencesManager = PreferencesManager(application)
    val prayerRepository = PrayerRepository(application, database)
    val notificationManager = PrayerNotificationManager(application)

    val appSettings: StateFlow<AppSettings> = preferencesManager.appSettingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    private val _currentScreen = MutableStateFlow(AppScreen.PRAYER_TIMES)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _prayerState = MutableStateFlow(PrayerUiState(isLoading = true))
    val prayerState: StateFlow<PrayerUiState> = _prayerState.asStateFlow()

    // Security Lock State
    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private var countdownJob: Job? = null

    init {
        // Observe settings changes to refresh prayer times
        viewModelScope.launch {
            appSettings.collectLatest { settings ->
                if (settings.security.isBiometricEnabled && settings.security.lockAppEntry) {
                    _isAppLocked.value = true
                }
                loadPrayerTimes(settings, forceSync = false)
                updateCachedCount(settings.selectedCity.name)
            }
        }

        startLiveCountdown()
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun unlockApp() {
        _isAppLocked.value = false
    }

    fun lockApp() {
        _isAppLocked.value = true
    }

    fun verifyPin(enteredPin: String): Boolean {
        val currentPin = appSettings.value.security.pinCode
        return if (currentPin.isBlank() || enteredPin == currentPin) {
            _isAppLocked.value = false
            true
        } else {
            false
        }
    }

    fun changeCity(city: City) {
        viewModelScope.launch {
            preferencesManager.updateCity(city)
        }
    }

    fun changeCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            preferencesManager.updateCalculationMethod(method)
        }
    }

    fun changeJuristicMethod(method: JuristicMethod) {
        viewModelScope.launch {
            preferencesManager.updateJuristicMethod(method)
        }
    }

    fun changeThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            preferencesManager.updateThemeMode(mode)
        }
    }

    fun changeThemeAccent(accent: ThemeAccent) {
        viewModelScope.launch {
            preferencesManager.updateThemeAccent(accent)
        }
    }

    fun updateNotifications(settings: NotificationSettings) {
        viewModelScope.launch {
            preferencesManager.updateNotificationSettings(settings)
        }
    }

    fun updateSecurity(security: BiometricSecuritySettings) {
        viewModelScope.launch {
            preferencesManager.updateSecuritySettings(security)
        }
    }

    fun updateUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            preferencesManager.updateUserProfile(profile)
        }
    }

    fun selectDate(calendar: Calendar) {
        _prayerState.value = _prayerState.value.copy(selectedDate = calendar)
        loadPrayerTimes(appSettings.value, forceSync = false)
    }

    fun refreshPrayerTimes() {
        loadPrayerTimes(appSettings.value, forceSync = true)
    }

    private fun loadPrayerTimes(settings: AppSettings, forceSync: Boolean) {
        viewModelScope.launch {
            _prayerState.value = _prayerState.value.copy(isLoading = true, errorMessage = null)
            try {
                val times = prayerRepository.getPrayerTimesForDate(
                    calendar = _prayerState.value.selectedDate,
                    city = settings.selectedCity,
                    method = settings.calculationMethod,
                    juristicMethod = settings.juristicMethod,
                    highLatitudeRule = settings.highLatitudeRule,
                    minuteOffsets = settings.minuteOffsets,
                    forceOnlineSync = forceSync
                )

                val nextInfo = times.getNextPrayerInfo()
                val kerahat = times.getKerahatStatus()

                _prayerState.value = _prayerState.value.copy(
                    isLoading = false,
                    prayerTimes = times,
                    nextPrayerInfo = nextInfo,
                    kerahatStatus = kerahat
                )
                preferencesManager.updateLastSyncTime(System.currentTimeMillis())
            } catch (e: Exception) {
                _prayerState.value = _prayerState.value.copy(
                    isLoading = false,
                    errorMessage = "Vakitler yüklenirken hata: ${e.localizedMessage}"
                )
            }
        }
    }

    private fun startLiveCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val currentTimes = _prayerState.value.prayerTimes
                if (currentTimes != null) {
                    val nextInfo = currentTimes.getNextPrayerInfo()
                    val kerahat = currentTimes.getKerahatStatus()
                    _prayerState.value = _prayerState.value.copy(
                        nextPrayerInfo = nextInfo,
                        kerahatStatus = kerahat
                    )
                }
            }
        }
    }

    fun downloadOfflineDays(days: Int = 30) {
        viewModelScope.launch {
            _prayerState.value = _prayerState.value.copy(isSyncing = true, syncMessage = "$days günlük vakitler indiriliyor...")
            try {
                val settings = appSettings.value
                val count = prayerRepository.downloadAndCacheOfflineDays(
                    city = settings.selectedCity,
                    method = settings.calculationMethod,
                    juristicMethod = settings.juristicMethod,
                    daysCount = days
                )
                updateCachedCount(settings.selectedCity.name)
                _prayerState.value = _prayerState.value.copy(
                    isSyncing = false,
                    syncMessage = "✅ $count günlük namaz vakti çevrimdışı kullanım için hazır!"
                )
            } catch (e: Exception) {
                _prayerState.value = _prayerState.value.copy(
                    isSyncing = false,
                    syncMessage = "İndirme hatası: ${e.localizedMessage}"
                )
            }
        }
    }

    private suspend fun updateCachedCount(cityName: String) {
        val count = prayerRepository.getCachedCount(cityName)
        _prayerState.value = _prayerState.value.copy(cachedDaysCount = count)
    }

    fun sendTestNotification() {
        val prayer = _prayerState.value.nextPrayerInfo?.nextPrayer?.turkishName ?: "Öğle"
        val time = _prayerState.value.prayerTimes?.getTime(_prayerState.value.nextPrayerInfo?.nextPrayer ?: PrayerType.DHUHR) ?: "13:00"
        val city = appSettings.value.selectedCity.name
        notificationManager.showTestNotification(prayer, time, city)
    }
}
