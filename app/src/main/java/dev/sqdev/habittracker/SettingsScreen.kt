package dev.sqdev.habittracker

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onManageCategories: () -> Unit,
    promotionThreshold: Int,
    onPromotionThresholdChange: (Int) -> Unit,
    notificationConfig: NotificationConfig,
    onNotificationConfigChange: (NotificationConfig) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val c = StickerTheme.colors
    val context = LocalContext.current

    // Android 13+ asks for permission before an app can show notifications
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onNotificationConfigChange(notificationConfig.copy(enabled = true))
        } else {
            Toast.makeText(
                context,
                "Notifications are blocked for this app. You can allow them in your phone's settings.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val setNotificationsOn: (Boolean) -> Unit = { turnOn ->
        val needsPermission = turnOn &&
                Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onNotificationConfigChange(notificationConfig.copy(enabled = turnOn))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StickerHeader(title = "Settings")

        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            SettingRow(icon = "Bedtime", color = c.lilac, title = "Dark theme") {
                StickerToggle(checked = isDarkTheme, onCheckedChange = { onToggleTheme() })
            }
        }

        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            onClick = onManageCategories
        ) {
            SettingRow(icon = "Category", color = c.mint, title = "Manage categories") {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
            }
        }

        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            SettingRow(icon = "Star", color = c.butter, title = "Promote after", subtitle = "logs in a month") {
                Stepper(
                    value = promotionThreshold,
                    min = 1,
                    max = 30,
                    onChange = onPromotionThresholdChange
                )
            }
        }

        Text("Notifications", style = MaterialTheme.typography.titleMedium)

        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            SettingRow(
                icon = "Notifications",
                color = c.pink,
                title = "Notifications",
                subtitle = "Reminders to log and do chores"
            ) {
                StickerToggle(checked = notificationConfig.enabled, onCheckedChange = setNotificationsOn)
            }
        }

        if (notificationConfig.enabled) {

            // Evening reminder
            StickerCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(12.dp)
            ) {
                SettingRow(
                    icon = "Bedtime",
                    color = c.lilac,
                    title = "Evening reminder",
                    subtitle = "If you haven't logged today"
                ) {
                    StickerToggle(
                        checked = notificationConfig.eveningEnabled,
                        onCheckedChange = { onNotificationConfigChange(notificationConfig.copy(eveningEnabled = it)) }
                    )
                }
                if (notificationConfig.eveningEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    TimeRow(
                        label = "Time",
                        hour = notificationConfig.eveningHour,
                        minute = notificationConfig.eveningMinute,
                        onPick = { h, m ->
                            onNotificationConfigChange(notificationConfig.copy(eveningHour = h, eveningMinute = m))
                        }
                    )
                }
            }

            // Chore reminders
            StickerCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(12.dp)
            ) {
                SettingRow(
                    icon = "CleaningServices",
                    color = c.mint,
                    title = "Chore reminders",
                    subtitle = "When a usual chore is overdue"
                ) {
                    StickerToggle(
                        checked = notificationConfig.choreEnabled,
                        onCheckedChange = { onNotificationConfigChange(notificationConfig.copy(choreEnabled = it)) }
                    )
                }
                if (notificationConfig.choreEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    TimeRow(
                        label = "Time",
                        hour = notificationConfig.choreHour,
                        minute = notificationConfig.choreMinute,
                        onPick = { h, m ->
                            onNotificationConfigChange(notificationConfig.copy(choreHour = h, choreMinute = m))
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
                            value = notificationConfig.choreIntervalDays,
                            min = 1,
                            max = 14,
                            onChange = { onNotificationConfigChange(notificationConfig.copy(choreIntervalDays = it)) }
                        )
                    }
                }
            }

            // TEMPORARY: sends sample notifications right now so you can see how they look.
            // Delete this card when you're done testing.
            StickerCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(12.dp)
            ) {
                Text("Send a test", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StickerButton(
                        onClick = {
                            if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                                Notifier.show(
                                    context, Notifier.ID_EVENING,
                                    "Anything to log today?",
                                    "This is a test. Log a task to keep your streak going."
                                )
                            } else {
                                Toast.makeText(context, "Notifications are blocked for this app.", Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        fill = c.lilac
                    ) {
                        Text("Evening", style = MaterialTheme.typography.labelLarge)
                    }
                    StickerButton(
                        onClick = {
                            if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                                Notifier.show(
                                    context, Notifier.ID_CHORES,
                                    "2 chores are due",
                                    "This is a test. Clean litter box (4 days), Wash dishes (3 days)"
                                )
                            } else {
                                Toast.makeText(context, "Notifications are blocked for this app.", Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        fill = c.mint
                    ) {
                        Text("Chores", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun SettingRow(
    icon: String,
    color: Color,
    title: String,
    subtitle: String? = null,
    trailing: @Composable () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StickerSwatch(emoji = icon, color = color)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = StickerTheme.colors.muted
                )
            }
        }
        trailing()
    }
}

@Composable
private fun Stepper(
    value: Int,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit
) {
    val c = StickerTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        StickerButton(
            onClick = { onChange(value - 1) },
            enabled = value > min,
            fill = c.card,
            contentColor = c.ink,
            modifier = Modifier.size(48.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(Icons.Default.Remove, contentDescription = "Less")
        }
        Text(
            "$value",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        StickerButton(
            onClick = { onChange(value + 1) },
            enabled = value < max,
            fill = c.card,
            contentColor = c.ink,
            modifier = Modifier.size(48.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "More")
        }
    }
}

@Composable
private fun TimeRow(
    label: String,
    hour: Int,
    minute: Int,
    onPick: (Int, Int) -> Unit
) {
    val c = StickerTheme.colors
    val context = LocalContext.current

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        StickerButton(
            onClick = {
                TimePickerDialog(context, { _, h, m -> onPick(h, m) }, hour, minute, false).show()
            },
            fill = c.card,
            contentColor = c.ink,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(formatTime(hour, minute), style = MaterialTheme.typography.labelLarge)
        }
    }
}

private fun formatTime(hour: Int, minute: Int): String {
    val hour12 = if (hour % 12 == 0) 12 else hour % 12
    val amPm = if (hour < 12) "AM" else "PM"
    return "$hour12:${minute.toString().padStart(2, '0')} $amPm"
}