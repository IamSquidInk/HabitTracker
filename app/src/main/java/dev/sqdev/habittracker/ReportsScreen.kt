package dev.sqdev.habittracker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun ReportsScreen(
    productivitySlices: List<DonutSlice>,
    foodSlices: List<DonutSlice>,
    weeklyActivity: List<DayActivity>,
    selectedMonth: String,
    onMonthChange: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val c = StickerTheme.colors

    val months = remember { recentMonthKeys() }          // newest first
    val index = months.indexOf(selectedMonth).coerceAtLeast(0)
    val canGoBack = index < months.size - 1
    val canGoForward = index > 0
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
        StickerHeader(title = "Reports")

        // Month selector: arrows to step through months, tap the middle to pick one
        Row(verticalAlignment = Alignment.CenterVertically) {
            StickerButton(
                onClick = { onMonthChange(months[index + 1]) },
                enabled = canGoBack,
                modifier = Modifier.size(52.dp),
                fill = c.card,
                contentColor = c.ink,
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Earlier month")
            }
            StickerCard(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
                onClick = { showMonthPicker = true }
            ) {
                Text(
                    text = monthLabelFor(selectedMonth),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            StickerButton(
                onClick = { onMonthChange(months[index - 1]) },
                enabled = canGoForward,
                modifier = Modifier.size(52.dp),
                fill = c.card,
                contentColor = c.ink,
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Later month")
            }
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

        // The last 7 days, no matter which month is picked above
        StickerCard(modifier = Modifier.fillMaxWidth()) {
            Text("This week", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            WeeklyActivityChart(data = weeklyActivity)
        }
    }
}