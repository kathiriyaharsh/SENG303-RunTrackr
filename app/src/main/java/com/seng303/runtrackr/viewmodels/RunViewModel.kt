package com.seng303.runtrackr.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.seng303.runtrackr.models.AppDatabase
import com.seng303.runtrackr.models.Run
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RunViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val runDao = db.runDao()

    private val _currentRun = MutableStateFlow(Run(distanceKm = 0, durationMinutes = 0, dateTime = System.currentTimeMillis(), notes = ""))
    val currentRun: StateFlow<Run> = _currentRun

    fun setRun(newRun: Run) {
        _currentRun.value = newRun
    }

    fun updateDistance(distance: Int) {
        _currentRun.value = _currentRun.value.copy(distanceKm = distance)
    }

    fun updateDuration(duration: Int) {
        _currentRun.value = _currentRun.value.copy(durationMinutes = duration)
    }

    fun updateNotes(notes: String) {
        _currentRun.value = _currentRun.value.copy(notes = notes)
    }

    fun updateDateTime(dateTime: Long) {
        _currentRun.value = _currentRun.value.copy(dateTime = dateTime)
    }

    fun saveRun(onComplete: () -> Unit) {
        viewModelScope.launch {
            runDao.insertRun(_currentRun.value)
            onComplete()
        }
    }
    fun newRun() {
        _currentRun.value = Run(
            distanceKm = 0,
            durationMinutes = 0,
            dateTime = System.currentTimeMillis(),
            notes = ""
        )
    }
    fun deleteRun(onComplete: () -> Unit) {
        viewModelScope.launch {
            runDao.deleteRun(_currentRun.value)
            onComplete()
        }
    }

}
