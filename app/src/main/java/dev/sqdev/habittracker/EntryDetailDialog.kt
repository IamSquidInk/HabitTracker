package dev.sqdev.habittracker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.sqdev.habittracker.ui.theme.StickerTheme

/** Replaces EntryDetailSheet: the entry details now pop up in the middle of the screen. */
@Composable
fun EntryDetailDialog(
    icon: String,
    title: String,
    trailing: String,
    details: List<Pair<String, String>>,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    accent: Color = StickerTheme.colors.butter
) {
    val c = StickerTheme.colors

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        StickerCard(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StickerSwatch(emoji = icon, color = accent, size = 52.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (trailing.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(trailing, style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            StickerCard(
                modifier = Modifier.fillMaxWidth(),
                fill = c.bg,
                radius = 16.dp,
                contentPadding = PaddingValues(12.dp)
            ) {
                details.forEach { (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = c.muted)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(value, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val buttonPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                StickerButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    fill = c.butter,
                    contentPadding = buttonPadding
                ) {
                    Text("Edit", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                StickerButton(
                    onClick = onDuplicate,
                    modifier = Modifier.weight(1f),
                    fill = c.mint,
                    contentPadding = buttonPadding
                ) {
                    Text("Duplicate", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                StickerButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    fill = c.pink,
                    contentPadding = buttonPadding
                ) {
                    Text("Delete", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}