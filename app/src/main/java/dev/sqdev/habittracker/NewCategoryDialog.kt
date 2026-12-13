package dev.sqdev.habittracker

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

/**
 * Quick "make a new category" pop-up used by the entry screens.
 * With sectionChoice = true it also asks whether this is a Unique activity (default) or a Usual chore.
 */
@Composable
fun NewCategoryDialog(
    title: String,
    defaultIcon: String,
    onDismiss: () -> Unit,
    sectionChoice: Boolean = false,
    onCreate: (name: String, icon: String, section: TaskSection) -> Unit
) {
    val c = StickerTheme.colors
    val focusManager = LocalFocusManager.current

    var name by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf(defaultIcon) }
    var section by remember { mutableStateOf(TaskSection.UNIQUE) }
    var showIconPicker by remember { mutableStateOf(false) }

    if (showIconPicker) {
        IconPickerDialog(
            onIconSelected = { icon = it },
            onDismiss = { showIconPicker = false }
        )
    }

    StickerDialog(
        onDismissRequest = onDismiss,
        title = title,
        buttons = {
            StickerButton(onClick = onDismiss, fill = c.card, contentColor = c.ink) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.width(8.dp))
            StickerButton(
                onClick = { if (name.isNotBlank()) onCreate(name.trim(), icon, section) },
                enabled = name.isNotBlank(),
                fill = c.mint
            ) {
                Text("Add", style = MaterialTheme.typography.labelLarge)
            }
        }
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            StickerButton(
                onClick = { showIconPicker = true },
                modifier = Modifier.size(56.dp),
                fill = c.lilac,
                contentPadding = PaddingValues(0.dp)
            ) {
                CategoryIcon(icon, size = 30.dp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            StickerTextField(
                value = name,
                onValueChange = { name = it },
                label = "Name",
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
            )
        }

        if (sectionChoice) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Type", style = MaterialTheme.typography.labelMedium, color = c.muted)
            Spacer(modifier = Modifier.height(4.dp))
            StickerSwitcher(
                options = listOf("Unique", "Usual"),
                selectedIndex = if (section == TaskSection.UNIQUE) 0 else 1,
                onSelect = { section = if (it == 0) TaskSection.UNIQUE else TaskSection.USUAL }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (section == TaskSection.UNIQUE)
                    "Unique activities move to Usual chores once you log them often."
                else
                    "Usual chores stay put until you move them.",
                style = MaterialTheme.typography.bodySmall,
                color = c.muted
            )
        }
    }
}