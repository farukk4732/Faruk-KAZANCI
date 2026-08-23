package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.DailyPrayerTracker
import com.example.data.model.QazaRecord
import com.example.data.repository.QazaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class TrackerUiState(
    val todayDateString: String = "",
    val todayTracker: DailyPrayerTracker = DailyPrayerTracker(""),
    val qazaRecord: QazaRecord = QazaRecord(),
    val dailyPace: Int = 5,
    val showBulkAdjustDialog: Boolean = false,
    val showSecurityLock: Boolean = false
)

class TrackerViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val qazaRepository = QazaRepository(database)

    private val df = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val todayStr = df.format(Date())

    private val _uiState = MutableStateFlow(
        TrackerUiState(
            todayDateString = todayStr,
            todayTracker = DailyPrayerTracker(todayStr)
        )
    )
    val uiState: StateFlow<TrackerUiState> = _uiState.asStateFlow()

    init {
        // Observe Qaza Record
        viewModelScope.launch {
            qazaRepository.qazaRecordFlow.collect { record ->
                _uiState.value = _uiState.value.copy(qazaRecord = record)
            }
        }

        // Observe Today Tracker
        viewModelScope.launch {
            qazaRepository.getTrackerForDate(todayStr).collect { tracker ->
                if (tracker != null) {
                    _uiState.value = _uiState.value.copy(todayTracker = tracker)
                }
            }
        }
    }

    fun toggleDailyPrayer(prayerType: String) {
        val current = _uiState.value.todayTracker
        val updated = when (prayerType) {
            "fajr" -> current.copy(fajrDone = !current.fajrDone)
            "dhuhr" -> current.copy(dhuhrDone = !current.dhuhrDone)
            "asr" -> current.copy(asrDone = !current.asrDone)
            "maghrib" -> current.copy(maghribDone = !current.maghribDone)
            "isha" -> current.copy(ishaDone = !current.ishaDone)
            else -> current
        }
        _uiState.value = _uiState.value.copy(todayTracker = updated)
        viewModelScope.launch {
            qazaRepository.saveTracker(updated)
        }
    }

    fun adjustQaza(prayerKey: String, delta: Int) {
        viewModelScope.launch {
            qazaRepository.adjustQaza(prayerKey, delta)
        }
    }

    fun updateDailyPace(pace: Int) {
        _uiState.value = _uiState.value.copy(dailyPace = pace.coerceIn(1, 50))
    }

    fun setBulkAdjustDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showBulkAdjustDialog = show)
    }

    fun setAllQazaCounts(fajr: Int, dhuhr: Int, asr: Int, maghrib: Int, isha: Int, witr: Int, fasting: Int) {
        viewModelScope.launch {
            val record = QazaRecord(
                fajrCount = fajr,
                dhuhrCount = dhuhr,
                asrCount = asr,
                maghribCount = maghrib,
                ishaCount = isha,
                witrCount = witr,
                fastingDays = fasting
            )
            qazaRepository.updateQazaRecord(record)
            setBulkAdjustDialog(false)
        }
    }
}
