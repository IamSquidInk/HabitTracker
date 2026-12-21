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

private fun daysInMonth(monthKey: String): Int {
    val parts = monthKey.split("-")
    val calendar = Calendar.getInstance()
    calendar.clear()
    calendar.set(parts[0].toInt(), parts[1].toInt() - 1, 1)
    return calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
}

/**
 * The weeks of a month, as day numbers: Week 1 = days 1-7, Week 2 = 8-14, and so on.
 * A leftover of only 1-2 days at the end joins the week before it.
 */
fun weekRanges(monthKey: String): List<IntRange> {
    val total = daysInMonth(monthKey)
    val ranges = mutableListOf<IntRange>()
    var start = 1
    while (start <= total) {
        ranges.add(start..minOf(start + 6, total))
        start += 7
    }
    if (ranges.size > 1 && ranges.last().count() < 3) {
        val leftover = ranges.removeAt(ranges.lastIndex)
        val previous = ranges.removeAt(ranges.lastIndex)
        ranges.add(previous.first..leftover.last)
    }
    return ranges
}

/** The latest week you can look at: the week containing today for this month, the last week for older months. */
fun lastWeekIndexFor(monthKey: String): Int {
    val ranges = weekRanges(monthKey)
    if (monthKey != currentMonthKey()) return ranges.lastIndex
    val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
    return ranges.indexOfFirst { today in it }.coerceAtLeast(0)
}

/** The week shown first when a month is opened. */
fun defaultWeekIndex(monthKey: String): Int = lastWeekIndexFor(monthKey)

/** For example "Nov 8 - 14". */
fun weekRangeLabel(monthKey: String, index: Int): String {
    val range = weekRanges(monthKey).getOrNull(index) ?: return ""
    val parts = monthKey.split("-")
    val calendar = Calendar.getInstance()
    calendar.clear()
    calendar.set(parts[0].toInt(), parts[1].toInt() - 1, 1)
    val monthShort = SimpleDateFormat("MMM", Locale.getDefault()).format(calendar.time)
    return "$monthShort ${range.first} - ${range.last}"
}