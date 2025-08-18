package com.seng303.runtrackr.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.seng303.runtrackr.models.AppDatabase
import com.seng303.runtrackr.models.Goal
import com.seng303.runtrackr.models.Run
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val runDao = db.runDao()
    private val goalDao = db.goalDao()

    val runs: StateFlow<List<Run>> = runDao.getAllRuns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyGoal: StateFlow<Int> = goalDao.getGoal()
        .map { it?.weeklyDistance ?: 5 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5)

    fun updateGoal(newGoal: Int) {
        viewModelScope.launch {
            val existingGoal = goalDao.getGoal().first()
            if (existingGoal == null) {
                goalDao.insertGoal(Goal(weeklyDistance = newGoal))
            } else {
                goalDao.updateGoal(existingGoal.copy( weeklyDistance = newGoal))
            }
        }
    }

    fun resetAllRuns() {
        viewModelScope.launch {
            runDao.clearAllRuns()
        }
    }
}
