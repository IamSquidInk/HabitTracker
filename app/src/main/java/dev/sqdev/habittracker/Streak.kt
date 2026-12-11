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

enum class DayStatus { LOGGED, REST, MISSED, TODAY_LOGGED, TODAY_OPEN }

data class StreakDay(val label: String, val status: DayStatus, val isToday: Boolean)

/**
 * The last 7 days, oldest first, ending with today.
 * A missed day shows as a "rest" day when it sits between two logged days (or right before today),
 * which is exactly the gap the streak forgives.
 */
fun lastSevenDays(loggedDates: Set<String>, graceDays: Int = STREAK_GRACE_DAYS): List<StreakDay> {
    val labelFormat = SimpleDateFormat("EEEEE", Locale.getDefault())
    val day = Calendar.getInstance()
    day.add(Calendar.DAY_OF_YEAR, -7)   // one extra day before the week, only used as a neighbor

    val keys = mutableListOf<String>()
    val labels = mutableListOf<String>()
    repeat(8) {
        keys.add(keyFor(day))
        labels.add(labelFormat.format(day.time))
        day.add(Calendar.DAY_OF_YEAR, 1)
    }

    return (1..7).map { i ->
        val logged = loggedDates.contains(keys[i])
        val isToday = i == 7
        val status = when {
            isToday && logged -> DayStatus.TODAY_LOGGED
            isToday -> DayStatus.TODAY_OPEN
            logged -> DayStatus.LOGGED
            graceDays >= 1 &&
                    loggedDates.contains(keys[i - 1]) &&
                    (i == 6 || loggedDates.contains(keys[i + 1])) -> DayStatus.REST
            else -> DayStatus.MISSED
        }
        StreakDay(labels[i], status, isToday)
    }
}