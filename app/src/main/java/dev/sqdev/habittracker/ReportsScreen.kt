package dev.sqdev.habittracker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun ReportsScreen(
    productivitySlices: List<DonutSlice>,
    foodSlices: List<DonutSlice>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val monthLabel = remember {
        java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault()).format(java.util.Date())
    }

    // Slice values are task counts (productivity) and meal counts (food)
    val totalTasks = productivitySlices.sumOf { it.value.toDouble() }.toInt()
    val totalMeals = foodSlices.sumOf { it.value.toDouble() }.toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StickerHeader(title = "Reports")

        StickerCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = monthLabel,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        StickerCard(modifier = Modifier.fillMaxWidth()) {
            Text("Productivity", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            DonutChart(
                slices = productivitySlices,
                centerLabel = if (totalTasks > 0) "$totalTasks tasks" else null
            )
        }

        StickerCard(modifier = Modifier.fillMaxWidth()) {
            Text("Food", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            DonutChart(
                slices = foodSlices,
                centerLabel = if (totalMeals > 0) "$totalMeals meals" else null
            )
        }
    }
}