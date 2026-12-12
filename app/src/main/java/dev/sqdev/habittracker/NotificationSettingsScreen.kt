package dev.sqdev.habittracker

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun NotificationSettingsScreen(
    config: NotificationConfig,
    onConfigChange: (NotificationConfig) -> Unit,
    onTurnOff: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val c = StickerTheme.colors
    val context = LocalContext.current


    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StickerHeader(title = "Notifications", onBack = onBack)

        // Evening reminder
        StickerCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
            SettingRow(
                icon = "Bedtime",
                color = c.lilac,
                title = "Evening reminder",
                subtitle = "If you haven't logged a task today"
            ) {
                StickerToggle(
                    checked = config.evening.enabled,
                    onCheckedChange = { onConfigChange(config.copy(evening = config.evening.copy(enabled = it))) }
                )
            }
            if (config.evening.enabled) {
                Spacer(modifier = Modifier.height(12.dp))
                TimeRow(
                    label = "Time",
                    hour = config.evening.hour,
                    minute = config.evening.minute,
                    onPick = { h, m ->
                        onConfigChange(config.copy(evening = config.evening.copy(hour = h, minute = m)))
                    }
                )
            }
        }

        // Chore reminders
        StickerCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
            SettingRow(
                icon = "CleaningServices",
                color = c.mint,
                title = "Chore reminders",
                subtitle = "When a usual chore is overdue"
            ) {
                StickerToggle(
                    checked = config.chores.enabled,
                    onCheckedChange = { onConfigChange(config.copy(chores = config.chores.copy(enabled = it))) }
                )
            }
            if (config.chores.enabled) {
                Spacer(modifier = Modifier.height(12.dp))
                TimeRow(
                    label = "Time",
                    hour = config.chores.hour,
                    minute = config.chores.minute,
                    onPick = { h, m ->
                        onConfigChange(config.copy(chores = config.chores.copy(hour = h, minute = m)))
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Overdue after (days)",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Stepper(
                        value = config.choreIntervalDays,
                        min = 1,
                        max = 14,
                        onChange = { onConfigChange(config.copy(choreIntervalDays = it)) }
                    )
                }
            }
        }

        // Meal reminders
        StickerCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
            SettingRow(
                icon = "LunchDining",
                color = c.peach,
                title = "Meal reminders",
                subtitle = "If no meal is logged in the last $MEAL_WINDOW_HOURS hours"
            ) {}
            config.meals.forEachIndexed { index, slot ->
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        MEAL_SLOT_NAMES.getOrElse(index) { "Meal ${index + 1}" },
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    if (slot.enabled) {
                        TimeButton(
                            hour = slot.hour,
                            minute = slot.minute,
                            onPick = { h, m ->
                                onConfigChange(
                                    config.copy(meals = config.meals.mapIndexed { i, s ->
                                        if (i == index) s.copy(hour = h, minute = m) else s
                                    })
                                )
                            }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    StickerToggle(
                        checked = slot.enabled,
                        onCheckedChange = { on ->
                            onConfigChange(
                                config.copy(meals = config.meals.mapIndexed { i, s ->
                                    if (i == index) s.copy(enabled = on) else s
                                })
                            )
                        }
                    )
                }
            }
        }



        // Turns the whole notification system off (your times and choices are kept)
        StickerButton(
            onClick = onTurnOff,
            modifier = Modifier.fillMaxWidth(),
            fill = c.pink
        ) {
            Text("Turn off all notifications", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}