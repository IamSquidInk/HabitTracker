package dev.sqdev.habittracker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun RewardsScreen(
    streakDays: Int,
    loggedDates: Set<String>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val c = StickerTheme.colors

    val week = remember { lastSevenDays() }
    val loggedToday = loggedDates.contains(todayDateString())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StickerHeader(title = "Rewards")

        // Streak card
        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            fill = c.butter,
            contentColor = c.onPastel
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        if (streakDays == 1) "1 DAY STREAK" else "$streakDays DAY STREAK",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = when {
                            loggedToday -> "You've logged today. Nice!"
                            streakDays > 0 -> "Log a task today to keep it going."
                            else -> "Log a task to start a streak."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Last 7 days
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                week.forEach { day ->
                    val logged = loggedDates.contains(day.dateKey)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .stickerCard(
                                    fill = if (logged) c.mint else c.card,
                                    outline = c.outline,
                                    shadow = c.shadow,
                                    radius = 17.dp,
                                    offset = 0.dp,
                                    borderWidth = if (day.isToday) 3.5.dp else 2.5.dp
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (logged) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Logged",
                                    tint = c.onPastel,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(day.label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Placeholder: weekly goal and the sticker collection will go here
        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StickerSwatch(emoji = "Star", color = c.lilac)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Coming soon", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Your sticker collection will live here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted
                    )
                }
            }
        }
    }
}