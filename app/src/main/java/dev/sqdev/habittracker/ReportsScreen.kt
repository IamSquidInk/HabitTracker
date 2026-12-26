package dev.sqdev.habittracker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import dev.sqdev.habittracker.ui.theme.StickerSky
import dev.sqdev.habittracker.ui.theme.StickerTheme
import java.util.Calendar

@Composable
fun ReportsScreen(
    productivitySlices: List<DonutSlice>,
    foodSlices: List<DonutSlice>,
    weeklyActivity: List<DayActivity>,
    taskDates: List<String>,   // one yyyy-MM-dd per logged task, for the stats and calendar
    reportWeek: Int,
    onWeekChange: (Int) -> Unit,
    selectedMonth: String,
    onMonthChange: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val c = StickerTheme.colors

    val months = remember { recentMonthKeys() }          // newest first
    var showMonthPicker by remember { mutableStateOf(false) }

    // Slice values are task counts (productivity) and meal counts (food)
    val totalTasks = productivitySlices.sumOf { it.value.toDouble() }.toInt()
    val totalMeals = foodSlices.sumOf { it.value.toDouble() }.toInt()

    if (showMonthPicker) {
        StickerDialog(
            onDismissRequest = { showMonthPicker = false },
            title = "Choose a month",
            buttons = {
                StickerButton(onClick = { showMonthPicker = false }, fill = c.card, contentColor = c.ink) {
                    Text("Close", style = MaterialTheme.typography.labelLarge)
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                months.forEach { key ->
                    val selected = key == selectedMonth
                    StickerButton(
                        onClick = {
                            onMonthChange(key)
                            showMonthPicker = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        fill = if (selected) c.butter else c.card,
                        contentColor = if (selected) c.onPastel else c.ink
                    ) {
                        Text(monthLabelFor(key), style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Entries older than this are hidden, not deleted.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title, with the month as one button on the right (tap to choose)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f)) { StickerHeader(title = "Reports") }
            StickerButton(onClick = { showMonthPicker = true }, fill = c.pink) {
                Icon(Icons.Default.DateRange, contentDescription = "Choose month", modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(shortMonth(selectedMonth), style = MaterialTheme.typography.titleMedium)
            }
        }

        // Stats strip: tasks, change from last month, meals
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val (change, versus) = changeFromLastMonth(taskDates, selectedMonth, months)
            StatTile(totalTasks.toString(), "tasks", StickerSky, Modifier.weight(1f))
            StatTile(change, versus, c.mint, Modifier.weight(1f))
            StatTile(totalMeals.toString(), "meals", c.butter, Modifier.weight(1f))
        }

        StickerCard(modifier = Modifier.fillMaxWidth()) {
            Text("Productivity", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            DonutChart(
                slices = productivitySlices,
                centerNumber = if (totalTasks > 0) totalTasks else null,
                centerUnit = "tasks"
            )
        }

        StickerCard(modifier = Modifier.fillMaxWidth()) {
            Text("Food", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            DonutChart(
                slices = foodSlices,
                centerNumber = if (totalMeals > 0) totalMeals else null,
                centerUnit = "meals"
            )
        }

        StickerCard(modifier = Modifier.fillMaxWidth()) {
            Text("Calendar", style = MaterialTheme.typography.titleMedium)
            Text("Darker means more tasks", style = MaterialTheme.typography.bodySmall, color = c.muted)
            Spacer(modifier = Modifier.height(10.dp))
            MonthHeatmap(selectedMonth, taskDates)
        }

        // One week of the month picked above; step through its weeks with the arrows
        StickerCard(modifier = Modifier.fillMaxWidth()) {
            Text("Weekly activity", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            val lastWeek = lastWeekIndexFor(selectedMonth)
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlainArrow(
                    icon = Icons.Default.KeyboardArrowLeft,
                    description = "Earlier week",
                    enabled = reportWeek > 0,
                    onClick = { onWeekChange(reportWeek - 1) }
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Week ${reportWeek + 1}", style = MaterialTheme.typography.titleSmall)
                    Text(
                        weekRangeLabel(selectedMonth, reportWeek),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted
                    )
                }
                PlainArrow(
                    icon = Icons.Default.KeyboardArrowRight,
                    description = "Later week",
                    enabled = reportWeek < lastWeek,
                    onClick = { onWeekChange(reportWeek + 1) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            WeeklyActivityChart(data = weeklyActivity)
        }
    }
}

/** A quiet < or > without a button box around it. */
@Composable
private fun PlainArrow(
    icon: ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val c = StickerTheme.colors
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = if (enabled) c.ink else c.ink.copy(alpha = 0.25f)
        )
    }
}

/** "2026-12" -> "Dec 2026" */
private fun shortMonth(key: String): String {
    val label = monthLabelFor(key)
    return label.substringBefore(" ").take(3) + " " + label.substringAfter(" ")
}

/** The number and label for the middle tile. The current month is compared up to the same day. */
private fun changeFromLastMonth(dates: List<String>, month: String, months: List<String>): Pair<String, String> {
    val previous = months.getOrNull(months.indexOf(month) + 1) ?: return "-" to "no earlier month"
    val lastDay = if (month == currentMonthKey()) Calendar.getInstance().get(Calendar.DAY_OF_MONTH) else 31
    val before = dates.count { it.startsWith(previous) && it.takeLast(2).toInt() <= lastDay }
    if (before == 0) return "-" to "no earlier logs"
    val difference = dates.count { it.startsWith(month) } - before
    val name = monthLabelFor(previous).substringBefore(" ").take(3)
    return (if (difference > 0) "+$difference" else difference.toString()) to "vs $name"
}

@Composable
private fun StatTile(value: String, label: String, fill: Color, modifier: Modifier = Modifier) {
    StickerCard(
        modifier = modifier,
        fill = fill,
        contentColor = StickerTheme.colors.onPastel,
        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp)
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text(label, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, maxLines = 1, modifier = Modifier.fillMaxWidth())
    }
}

/** A Sunday-first grid of the month, shaded by how many tasks each day has. */
@Composable
private fun MonthHeatmap(month: String, dates: List<String>) {
    val c = StickerTheme.colors
    val counts = remember(month, dates) {
        dates.filter { it.startsWith(month) }.groupingBy { it.takeLast(2).toInt() }.eachCount()
    }
    val calendar = Calendar.getInstance()
    calendar.clear()
    calendar.set(month.take(4).toInt(), month.takeLast(2).toInt() - 1, 1)
    val blanks = calendar.get(Calendar.DAY_OF_WEEK) - 1
    val cells: List<Int?> = List(blanks) { null } + (1..calendar.getActualMaximum(Calendar.DAY_OF_MONTH)).toList()

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                Text(it, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        cells.chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (slot in 0 until 7) {
                    val day = week.getOrNull(slot)
                    if (day == null) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val count = counts[day] ?: 0
                        val fill = when {
                            count == 0 -> c.card
                            count <= 2 -> Color(0xFFD6F5DF)
                            count <= 4 -> Color(0xFF8EE0A6)
                            else -> Color(0xFF4FC078)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .stickerCard(
                                    fill = fill,
                                    outline = c.outline,
                                    shadow = c.shadow,
                                    radius = 8.dp,
                                    offset = 0.dp,
                                    borderWidth = 2.dp
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                day.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (count == 0) c.ink else c.onPastel
                            )
                        }
                    }
                }
            }
        }
    }
}