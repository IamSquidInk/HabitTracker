package dev.sqdev.habittracker

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// The current month plus this many earlier months stay visible.
// Older entries are hidden in the app, never deleted from the database.
const val VISIBLE_MONTHS_BACK = 3

private fun monthKeyOf(calendar: Calendar): String =
    SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(calendar.time)

fun currentMonthKey(): String = monthKeyOf(Calendar.getInstance())

/** Newest first, e.g. ["2026-12", "2026-11", "2026-10", "2026-09"]. */
fun recentMonthKeys(): List<String> {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.DAY_OF_MONTH, 1)   // avoids problems on the 29th-31st
    return (0..VISIBLE_MONTHS_BACK).map {
        val key = monthKeyOf(calendar)
        calendar.add(Calendar.MONTH, -1)
        key
    }
}

/** First day of the oldest visible month as yyyy-MM-dd. Entries dated before this are hidden. */
fun visibleSinceDate(): String = recentMonthKeys().last() + "-01"

/** "2026-12" -> "December 2026" */
fun monthLabelFor(key: String): String {
    val parsed = SimpleDateFormat("yyyy-MM", Locale.getDefault()).parse(key) ?: return key
    return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(parsed)
}