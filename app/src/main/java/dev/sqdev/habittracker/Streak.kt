package dev.sqdev.habittracker

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// How many days in a row can be missed without breaking the streak. 1 = one rest day is forgiven, 0 = strict.
const val STREAK_GRACE_DAYS = 1

private val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

private fun keyFor(calendar: Calendar): String = keyFormat.format(calendar.time)

/**
 * Days in a row with at least one logged task.
 * Today doesn't count as missed until it's over, so an empty today never breaks the streak.
 * Missed days in a row beyond STREAK_GRACE_DAYS end it. Missed days themselves are not counted.
 */
fun computeStreak(loggedDates: Set<String>, graceDays: Int = STREAK_GRACE_DAYS): Int {
    val day = Calendar.getInstance()
    if (!loggedDates.contains(keyFor(day))) day.add(Calendar.DAY_OF_YEAR, -1)

    var streak = 0
    var missedInARow = 0
    while (missedInARow <= graceDays) {
        if (loggedDates.contains(keyFor(day))) {
            streak++
            missedInARow = 0
        } else {
            missedInARow++
        }
        day.add(Calendar.DAY_OF_YEAR, -1)
    }
    return streak
}

data class StreakDay(val dateKey: String, val label: String, val isToday: Boolean)

/** The last 7 days, oldest first, ending with today. */
fun lastSevenDays(): List<StreakDay> {
    val labelFormat = SimpleDateFormat("EEEEE", Locale.getDefault())
    val day = Calendar.getInstance()
    day.add(Calendar.DAY_OF_YEAR, -6)
    return (0..6).map { index ->
        val entry = StreakDay(keyFor(day), labelFormat.format(day.time), index == 6)
        day.add(Calendar.DAY_OF_YEAR, 1)
        entry
    }
}