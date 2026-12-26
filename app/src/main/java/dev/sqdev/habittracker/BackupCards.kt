package dev.sqdev.habittracker

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerSky
import dev.sqdev.habittracker.ui.theme.StickerTheme

/** The "Back up" and "Restore" cards on the Profile page. The system file picker chooses where the file goes. */
@Composable
fun BackupCards(viewModel: LedgerViewModel) {
    val c = StickerTheme.colors
    val context = LocalContext.current
    var confirmRestore by remember { mutableStateOf(false) }
    val say: (String) -> Unit = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }

    val saveFile = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) viewModel.exportBackup(uri, say) }

    val openFile = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) viewModel.importBackup(uri, say) }

    var expanded by remember { mutableStateOf(false) }

    StickerCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        onClick = { expanded = !expanded }
    ) {
        SettingRow(icon = "Star", color = StickerSky, title = "Backup and restore", subtitle = "Keep your data safe") {
            Icon(
                if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse" else "Expand"
            )
        }

        // The two choices pop out under the title
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + scaleIn(initialScale = 0.8f) + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StickerButton(
                    onClick = { saveFile.launch("habit-backup-${todayDateString()}.json") },
                    modifier = Modifier.weight(1f),
                    fill = c.mint
                ) { Text("Back up") }
                StickerButton(
                    onClick = { confirmRestore = true },
                    modifier = Modifier.weight(1f),
                    fill = c.lilac
                ) { Text("Restore") }
            }
        }
    }

    if (confirmRestore) {
        StickerDialog(
            onDismissRequest = { confirmRestore = false },
            title = "Restore a backup?",
            buttons = {
                StickerButton(onClick = { confirmRestore = false }, fill = c.card, contentColor = c.ink) {
                    Text("Cancel")
                }
                StickerButton(
                    onClick = {
                        confirmRestore = false
                        openFile.launch(arrayOf("*/*"))
                    },
                    fill = c.pink
                ) { Text("Choose file") }
            }
        ) {
            Text("This replaces everything in the app with what's in the file.")
        }
    }
}