package com.seng303.runtrackr.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "runs")
data class Run(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val distanceKm: Int,
    val durationMinutes: Int,
    val dateTime: Long,
    val notes: String = ""
)
