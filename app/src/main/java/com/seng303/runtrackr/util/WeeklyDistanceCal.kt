package com.seng303.runtrackr.util

import android.icu.util.Calendar
import com.seng303.runtrackr.models.Run
import kotlin.collections.forEach

fun aggregateWeeklyDistances(runs: List<Run>, weeks: Int = 12): List<Double> {
    val millisPerWeek = 7 * 24 * 60 * 60 * 1000L

    // Used AI for some logic with modification.
    val calendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)

        // Go back to Monday of current week
        while (get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            add(Calendar.DAY_OF_YEAR, -1)
        }
    }

    val startOfThisWeek = calendar.timeInMillis
    val weeklyTotals = MutableList(weeks) { 0.0 }

    runs.forEach { run ->
        val cal = Calendar.getInstance().apply {
            timeInMillis = run.dateTime
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            while (get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
                add(Calendar.DAY_OF_YEAR, -1)
            }
        }

        val runWeekStart = cal.timeInMillis
        val diff = startOfThisWeek - runWeekStart
        val weeksAgo = (diff / millisPerWeek).toInt()

        if (weeksAgo in 0 until weeks) {
            weeklyTotals[weeks - 1 - weeksAgo] += run.distanceKm
        }
    }
    return weeklyTotals
}
