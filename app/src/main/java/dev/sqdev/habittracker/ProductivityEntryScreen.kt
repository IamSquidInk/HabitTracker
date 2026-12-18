package dev.sqdev.habittracker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

/**
 * New entry: tap a task, confirm "Record this task?", done.
 * When editingEntry != null this is the edit screen instead: pick the task and date, then save.
 */
@Composable
fun ProductivityEntryScreen(
    categories: List<Category>,
    selectedCategory: Category?,
    onCategorySelected: (Category) -> Unit,
    editingEntry: ProductivityEntry? = null,
    onRecord: (Long) -> Unit,
    onDone: () -> Unit,
    onSaveEdit: (Long, String) -> Unit,
    onCreateCategory: (String, String, TaskSection, (Category) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val c = StickerTheme.colors

    val usualChores = categories.filter { it.section == TaskSection.USUAL }
    val uniqueActivities = categories.filter { it.section == TaskSection.UNIQUE }

    var pendingTask by remember { mutableStateOf<Category?>(null) }
    var showNewTask by remember { mutableStateOf(false) }
    // The task that was just recorded; while set, the pop and confetti play, then it asks about another entry
    var celebrating by remember { mutableStateOf<Category?>(null) }
    var entryDate by remember { mutableStateOf(editingEntry?.date ?: todayDateString()) }

    val isEditing = editingEntry != null
    val onTaskTap: (Category) -> Unit = { task ->
        if (isEditing) onCategorySelected(task) else pendingTask = task
    }

    if (showNewTask) {
        NewCategoryDialog(
            title = "New task",
            defaultIcon = "Star",
            sectionChoice = true,
            onDismiss = { showNewTask = false },
            onCreate = { name, icon, section ->
                showNewTask = false
                onCreateCategory(name, icon, section) { created ->
                    // Logging: go straight to "Record this task?". Editing: select it.
                    if (isEditing) onCategorySelected(created) else pendingTask = created
                }
            }
        )
    }

    pendingTask?.let { task ->
        StickerDialog(
            onDismissRequest = { pendingTask = null },
            title = "Record this task?",
            buttons = {
                StickerButton(
                    onClick = { pendingTask = null },
                    fill = c.card,
                    contentColor = c.ink
                ) {
                    Text("No", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.width(8.dp))
                StickerButton(
                    onClick = {
                        pendingTask = null
                        onRecord(task.id)
                        celebrating = task
                    },
                    fill = c.mint
                ) {
                    Text("Yes", style = MaterialTheme.typography.labelLarge)
                }
            }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StickerSwatch(emoji = task.icon, color = categoryColor(task.id))
                Spacer(modifier = Modifier.width(12.dp))
                Text(task.name, style = MaterialTheme.typography.titleSmall)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

            StickerHeader(
                title = if (isEditing) "Edit entry" else "Record a task",
                onBack = onBack
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                TaskSectionBlock(
                    title = "Usual chores",
                    tasks = usualChores,
                    selectedCategory = selectedCategory,
                    onTaskTap = onTaskTap,
                    onAddNew = null
                )
                Spacer(modifier = Modifier.height(16.dp))
                TaskSectionBlock(
                    title = "Unique activities",
                    tasks = uniqueActivities,
                    selectedCategory = selectedCategory,
                    onTaskTap = onTaskTap,
                    onAddNew = { showNewTask = true }
                )
            }

            if (isEditing) {
                Spacer(modifier = Modifier.height(8.dp))
                StickerCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            DatePickerField(date = entryDate, onDateChange = { entryDate = it })
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        StickerButton(
                            onClick = {
                                selectedCategory?.let { onSaveEdit(it.id, entryDate) }
                            },
                            enabled = selectedCategory != null,
                            fill = c.mint
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Save")
                        }
                    }
                }
            }
        }

        celebrating?.let { task ->
            CelebrationOverlay(
                icon = task.icon,
                color = categoryColor(task.id),
                text = "Recorded!",
                onYes = { celebrating = null },   // stay here and record another one
                onNo = onDone                      // back to the ledger
            )
        }
    }
}

@Composable
private fun TaskSectionBlock(
    title: String,
    tasks: List<Category>,
    selectedCategory: Category?,
    onTaskTap: (Category) -> Unit,
    onAddNew: (() -> Unit)?
) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(8.dp))
    if (tasks.isEmpty()) {
        Text(
            if (onAddNew != null) "Nothing here yet. Tap New to add one." else "Nothing here yet.",
            style = MaterialTheme.typography.bodyMedium,
            color = StickerTheme.colors.muted
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
    CategoryGrid(
        categories = tasks,
        selectedCategory = selectedCategory,
        onCategorySelected = onTaskTap,
        onAddNew = onAddNew
    )
}