package dev.sqdev.habittracker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun TimeNumpad(
    onDigitPress: (String) -> Unit,
    onBackspace: () -> Unit
) {
    val c = StickerTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("⌫", "0", "")
        )

        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { key ->
                    if (key.isNotEmpty()) {
                        val isBackspace = key == "⌫"
                        StickerButton(
                            onClick = {
                                if (isBackspace) onBackspace() else onDigitPress(key)
                            },
                            modifier = Modifier.weight(1f),
                            fill = if (isBackspace) c.pink else c.card,
                            contentColor = if (isBackspace) c.onPastel else c.ink,
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp)
                        ) {
                            if (isBackspace) {
                                Icon(Icons.Default.Backspace, contentDescription = "Delete")
                            } else {
                                Text(key, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

enum class NumpadField { HOURS, MINUTES }