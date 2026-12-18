package dev.sqdev.habittracker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun IconPickerDialog(
    onIconSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val c = StickerTheme.colors

    StickerDialog(
        onDismissRequest = onDismiss,
        title = "Choose an icon",
        buttons = {
            StickerButton(onClick = onDismiss, fill = c.card, contentColor = c.ink) {
                Text("Close", style = MaterialTheme.typography.labelLarge)
            }
        }
    ) {
        LazyColumn(modifier = Modifier.height(380.dp)) {
            MATERIAL_ICON_SECTIONS.forEach { (label, names) ->
                item(key = "header_$label") {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = c.muted,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }
                item(key = "grid_$label") {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(6),
                        modifier = Modifier.height((56 * ((names.size + 5) / 6)).dp),
                        userScrollEnabled = false
                    ) {
                        items(names) { name ->
                            Box(
                                modifier = Modifier
                                    .height(56.dp)
                                    .padding(3.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.bg)
                                    .clickable {
                                        onIconSelected(name)
                                        onDismiss()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                CategoryIcon(name, tint = c.ink, size = 28.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}