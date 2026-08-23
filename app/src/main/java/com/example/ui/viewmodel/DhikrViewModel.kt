package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.DhikrItem
import com.example.data.repository.DhikrRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DhikrUiState(
    val dhikrs: List<DhikrItem> = emptyList(),
    val selectedDhikr: DhikrItem? = null,
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val showAddDialog: Boolean = false,
    val isTargetCompleted: Boolean = false,
    val totalTodayCount: Int = 0
)

class DhikrViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val dhikrRepository = DhikrRepository(database)
    private val context = application.applicationContext

    private val _uiState = MutableStateFlow(DhikrUiState())
    val uiState: StateFlow<DhikrUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            dhikrRepository.allDhikrsFlow.collect { list ->
                val current = _uiState.value.selectedDhikr
                val updatedSelected = if (current != null) {
                    list.find { it.id == current.id } ?: list.firstOrNull()
                } else {
                    list.firstOrNull()
                }
                _uiState.value = _uiState.value.copy(
                    dhikrs = list,
                    selectedDhikr = updatedSelected,
                    totalTodayCount = list.sumOf { it.count }
                )
            }
        }
    }

    fun selectDhikr(dhikr: DhikrItem) {
        _uiState.value = _uiState.value.copy(
            selectedDhikr = dhikr,
            isTargetCompleted = false
        )
    }

    fun increment() {
        val selected = _uiState.value.selectedDhikr ?: return
        viewModelScope.launch {
            val updated = dhikrRepository.incrementDhikr(selected)
            val reachedTarget = updated.count > 0 && updated.count % updated.target == 0

            _uiState.value = _uiState.value.copy(
                selectedDhikr = updated,
                isTargetCompleted = reachedTarget
            )

            if (_uiState.value.vibrationEnabled) {
                triggerHapticFeedback(if (reachedTarget) 150L else 40L)
            }
        }
    }

    fun reset() {
        val selected = _uiState.value.selectedDhikr ?: return
        viewModelScope.launch {
            dhikrRepository.resetDhikr(selected.id)
            _uiState.value = _uiState.value.copy(isTargetCompleted = false)
        }
    }

    fun toggleVibration() {
        _uiState.value = _uiState.value.copy(vibrationEnabled = !_uiState.value.vibrationEnabled)
    }

    fun toggleSound() {
        _uiState.value = _uiState.value.copy(soundEnabled = !_uiState.value.soundEnabled)
    }

    fun setShowAddDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showAddDialog = show)
    }

    fun addCustomDhikr(arabic: String, title: String, meaning: String, target: Int) {
        viewModelScope.launch {
            val newId = dhikrRepository.addCustomDhikr(arabic, title, meaning, target)
            setShowAddDialog(false)
        }
    }

    fun deleteDhikr(dhikr: DhikrItem) {
        viewModelScope.launch {
            dhikrRepository.deleteDhikr(dhikr)
        }
    }

    private fun triggerHapticFeedback(durationMillis: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(durationMillis, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(durationMillis, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(durationMillis)
                }
            }
        } catch (e: Exception) {
            // ignore
        }
    }
}
