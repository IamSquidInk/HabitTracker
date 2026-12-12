package dev.sqdev.habittracker

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import dev.sqdev.habittracker.ui.theme.StickerTheme

/** A swatch, a title (and optional subtitle), and something on the right. */
@Composable
fun SettingRow(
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
fun Stepper(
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

/** Button showing a time like "8:00 PM"; tapping it opens the system time picker. */
@Composable
fun TimeButton(
    hour: Int,
    minute: Int,
    onPick: (Int, Int) -> Unit
) {
    val c = StickerTheme.colors
    val context = LocalContext.current

    StickerButton(
        onClick = {
            TimePickerDialog(context, { _, h, m -> onPick(h, m) }, hour, minute, false).show()
        },
        fill = c.card,
        contentColor = c.ink,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(formatTime(hour, minute), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun TimeRow(
    label: String,
    hour: Int,
    minute: Int,
    onPick: (Int, Int) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        TimeButton(hour, minute, onPick)
    }
}

fun formatTime(hour: Int, minute: Int): String {
    val hour12 = if (hour % 12 == 0) 12 else hour % 12
    val amPm = if (hour < 12) "AM" else "PM"
    return "$hour12:${minute.toString().padStart(2, '0')} $amPm"
}